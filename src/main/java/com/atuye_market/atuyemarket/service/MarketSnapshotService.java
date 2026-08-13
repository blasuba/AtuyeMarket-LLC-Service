package com.atuye_market.atuyemarket.service;

import com.atuye_market.atuyemarket.model.MarketSnapshot;
import com.atuye_market.atuyemarket.model.Company;
import com.atuye_market.atuyemarket.repository.MarketSnapshotRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.*;

@Service
public class MarketSnapshotService {
    private final MarketSnapshotRepository repo;

    // in-memory map companyId -> list of emitters
    private final Map<Long, List<SseEmitter>> emitters = new HashMap<>();

    public MarketSnapshotService(MarketSnapshotRepository repo) {
        this.repo = repo;
    }

    public MarketSnapshot create(MarketSnapshot s) {
        MarketSnapshot saved = repo.save(s);
        notifySubscribers(saved);
        return saved;
    }

    public List<MarketSnapshot> findByCompany(Company company) {
        return repo.findByCompanyOrderByTimestampDesc(company);
    }

    public SseEmitter createEmitter(Long companyId) {
        SseEmitter emitter = new SseEmitter(0L); // no timeout
        synchronized (emitters) {
            emitters.computeIfAbsent(companyId, k -> new ArrayList<>()).add(emitter);
        }
        emitter.onCompletion(() -> {
            synchronized (emitters) {
                List<SseEmitter> list = emitters.get(companyId);
                if (list != null) list.remove(emitter);
            }
        });
        emitter.onTimeout(() -> {
            synchronized (emitters) {
                List<SseEmitter> list = emitters.get(companyId);
                if (list != null) list.remove(emitter);
            }
        });
        return emitter;
    }

    private void notifySubscribers(MarketSnapshot snapshot) {
        List<SseEmitter> list;
        synchronized (emitters) {
            list = emitters.getOrDefault(snapshot.getCompany().getId(), Collections.emptyList());
        }
        for (SseEmitter e : list) {
            try {
                e.send(SseEmitter.event().name("snapshot").data(snapshot));
            } catch (Exception ex) {
                // remove emitter on error
                e.completeWithError(ex);
                synchronized (emitters) {
                    List<SseEmitter> l = emitters.get(snapshot.getCompany().getId());
                    if (l != null) l.remove(e);
                }
            }
        }
    }
}


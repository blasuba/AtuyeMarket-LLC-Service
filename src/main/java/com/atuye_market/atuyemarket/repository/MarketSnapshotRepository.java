package com.atuye_market.atuyemarket.repository;

import com.atuye_market.atuyemarket.model.Company;
import com.atuye_market.atuyemarket.model.MarketSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MarketSnapshotRepository extends JpaRepository<MarketSnapshot, Long> {
    List<MarketSnapshot> findByCompanyOrderByTimestampDesc(Company company);
}

package com.atuye_market.atuyemarket.config;

import com.atuye_market.atuyemarket.model.Company;
import com.atuye_market.atuyemarket.model.Product;
import com.atuye_market.atuyemarket.model.Contact;
import com.atuye_market.atuyemarket.repository.CompanyRepository;
import com.atuye_market.atuyemarket.repository.ProductRepository;
import com.atuye_market.atuyemarket.repository.ContactRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

@Configuration
public class AdminDataSeeder {

    @Bean
    public CommandLineRunner seedData(CompanyRepository companyRepo,
                                      ProductRepository productRepo,
                                      ContactRepository contactRepo) {
        return args -> {
            if (companyRepo.count() == 0) {
                LocalDateTime now = LocalDateTime.now();

                Company c = new Company();
                c.setName("Acme Inc");
                c.setTicker("ACME");
                c.setDescription("Sample seeded company");
                c.setActive(true);
                // set timestamps required by entity
                c.setCreatedAt(now);
                c.setUpdatedAt(now);
                companyRepo.save(c);

                Product p = new Product();
                p.setName("Sample Product");
                p.setDescription("Seeded product");
                // set a price (Product.price is primitive double, avoid default zero if you prefer)
                p.setPrice(9.99);
                // Product#setCompany is a no-op in current model — skip linking
                productRepo.save(p);

                Contact contact = new Contact();
                contact.setName("Alice");
                contact.setEmail("alice@example.com");
                contact.setMessage("Hello from seeder");
                // set createdAt required by entity
                contact.setCreatedAt(now);
                contactRepo.save(contact);
            }
        };
    }
}

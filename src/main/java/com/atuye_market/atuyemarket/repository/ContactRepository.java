// java
package com.atuye_market.atuyemarket.repository;

import com.atuye_market.atuyemarket.model.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {
}
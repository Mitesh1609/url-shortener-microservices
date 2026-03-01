package com.example.repository;

import com.example.model.Click;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ClickRepository extends JpaRepository<Click, Long> {

    @Query("SELECT COUNT(c) FROM Click c WHERE c.shortCode = :shortCode")
    Long countByShortCode(String shortCode);
}

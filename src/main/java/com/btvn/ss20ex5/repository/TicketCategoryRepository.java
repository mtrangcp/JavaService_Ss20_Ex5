package com.btvn.ss20ex5.repository;

import com.btvn.ss20ex5.mdel.entity.TicketCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface TicketCategoryRepository extends JpaRepository<TicketCategory, Long> {
    @Query("SELECT tc FROM TicketCategory tc JOIN FETCH tc.concert")
    List<TicketCategory> findAllWithConcert();
}
package com.btvn.ss20ex5.repository;

import com.btvn.ss20ex5.mdel.entity.BookingOrder;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BookingOrderRepository extends JpaRepository<BookingOrder, Long> {}
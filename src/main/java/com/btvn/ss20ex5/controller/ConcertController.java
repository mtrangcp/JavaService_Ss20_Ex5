package com.btvn.ss20ex5.controller;

import com.btvn.ss20ex5.mdel.dto.CheckoutRequest;
import com.btvn.ss20ex5.mdel.dto.ConcertTicketsDTO;
import com.btvn.ss20ex5.mdel.entity.BookingOrder;
import com.btvn.ss20ex5.service.ConcertService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/concert")
public class ConcertController {

    private final ConcertService concertService;

    public ConcertController(ConcertService concertService) {
        this.concertService = concertService;
    }

    @GetMapping("/tickets/available")
    public ResponseEntity<List<ConcertTicketsDTO>> getAvailableTickets() {
        return ResponseEntity.ok(concertService.getAvailableTickets());
    }

    @PostMapping("/bookings/checkout")
    public ResponseEntity<BookingOrder> checkout(@RequestBody CheckoutRequest request) {
        return ResponseEntity.ok(concertService.checkout(request));
    }
}
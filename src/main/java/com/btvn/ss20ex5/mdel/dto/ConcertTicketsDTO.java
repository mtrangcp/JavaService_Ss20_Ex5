package com.btvn.ss20ex5.mdel.dto;

import java.util.List;

public record ConcertTicketsDTO(Long concertId, String concertName, List<TicketCategoryDTO> availableTickets) {
}

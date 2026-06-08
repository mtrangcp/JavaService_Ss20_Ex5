package com.btvn.ss20ex5.mdel.dto;

import java.util.List;

public record CheckoutRequest (List<CheckoutItemDTO> items) {
}

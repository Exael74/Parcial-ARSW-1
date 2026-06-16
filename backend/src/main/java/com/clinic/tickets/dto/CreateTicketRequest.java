package com.clinic.tickets.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateTicketRequest(@NotBlank String service) {
}

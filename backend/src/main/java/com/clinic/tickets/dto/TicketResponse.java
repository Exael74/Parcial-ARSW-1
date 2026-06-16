package com.clinic.tickets.dto;

import com.clinic.tickets.model.Ticket;
import com.clinic.tickets.model.TicketStatus;

import java.time.Instant;

public record TicketResponse(String ticketId, String service, TicketStatus status, Instant createdAt) {

    public static TicketResponse from(Ticket ticket) {
        return new TicketResponse(ticket.getTicketId(), ticket.getService(), ticket.getStatus(), ticket.getCreatedAt());
    }
}

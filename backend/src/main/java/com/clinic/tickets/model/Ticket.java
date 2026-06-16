package com.clinic.tickets.model;

import java.time.Instant;

public class Ticket {
    private final String ticketId;
    private final String service;
    private final Instant createdAt;
    private TicketStatus status;

    public Ticket(String ticketId, String service, Instant createdAt, TicketStatus status) {
        this.ticketId = ticketId;
        this.service = service;
        this.createdAt = createdAt;
        this.status = status;
    }

    public String getTicketId() {
        return ticketId;
    }

    public String getService() {
        return service;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }
}



package com.clinic.tickets.service;

import com.clinic.tickets.dto.TicketResponse;
import com.clinic.tickets.model.Ticket;
import com.clinic.tickets.model.TicketStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class TicketService {

    private final List<Ticket> tickets = new ArrayList<>();
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public synchronized Ticket createTicket(String service) {
        Ticket ticket = new Ticket(UUID.randomUUID().toString(), service, Instant.now(), TicketStatus.CREATED);
        tickets.add(ticket);
        return ticket;
    }

    public synchronized Optional<Ticket> callNextTicket() {
        for (Ticket ticket : tickets) {
            if (ticket.getStatus() == TicketStatus.CREATED) {
                ticket.setStatus(TicketStatus.CALLED);
                publishTicketCalled(ticket);
                return Optional.of(ticket);
            }
        }
        return Optional.empty();
    }

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(ex -> emitters.remove(emitter));
        return emitter;
    }

    private void publishTicketCalled(Ticket ticket) {
        TicketResponse payload = TicketResponse.from(ticket);
        List<SseEmitter> deadEmitters = new ArrayList<>();

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event().name("TICKET_CALLED").data(payload));
            } catch (IOException e) {
                deadEmitters.add(emitter);
            }
        }

        emitters.removeAll(deadEmitters);
    }
}

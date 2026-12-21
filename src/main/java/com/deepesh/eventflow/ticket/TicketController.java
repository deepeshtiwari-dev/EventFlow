package com.deepesh.eventflow.ticket;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class TicketController {
    private final TicketService service;
    public TicketController(TicketService service) { this.service = service; }

    @PostMapping("/api/events/{eventId}/ticket-types")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ORGANIZER')")
    public TicketDtos.TicketTypeResponse createType(@PathVariable Long eventId,
            @Valid @RequestBody TicketDtos.TicketTypeRequest request, Authentication auth) {
        return service.createType(eventId, request, auth.getName());
    }
    @GetMapping("/api/events/{eventId}/ticket-types")
    public List<TicketDtos.TicketTypeResponse> listTypes(@PathVariable Long eventId) {
        return service.listTypes(eventId);
    }
    @PostMapping("/api/tickets/purchase")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ATTENDEE')")
    public List<TicketDtos.TicketResponse> purchase(@Valid @RequestBody TicketDtos.PurchaseRequest request, Authentication auth) {
        return service.purchase(request, auth.getName());
    }
    @GetMapping("/api/tickets/me")
    @PreAuthorize("hasRole('ATTENDEE')")
    public List<TicketDtos.TicketResponse> myTickets(Authentication auth) { return service.myTickets(auth.getName()); }
    @PostMapping("/api/tickets/{code}/validate")
    @PreAuthorize("hasAnyRole('STAFF','ORGANIZER')")
    public TicketDtos.TicketResponse validate(@PathVariable String code, Authentication auth) {
        boolean staff = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_STAFF"));
        return service.validate(code, auth.getName(), staff);
    }
}
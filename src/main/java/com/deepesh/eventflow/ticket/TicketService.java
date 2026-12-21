package com.deepesh.eventflow.ticket;

import com.deepesh.eventflow.event.Event;
import com.deepesh.eventflow.event.EventRepository;
import com.deepesh.eventflow.event.EventStatus;
import com.deepesh.eventflow.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;

@Service
@Transactional
public class TicketService {
    private final EventRepository events;
    private final TicketTypeRepository ticketTypes;
    private final TicketRepository tickets;
    private final UserRepository users;

    public TicketService(EventRepository events, TicketTypeRepository ticketTypes, TicketRepository tickets, UserRepository users) {
        this.events=events; this.ticketTypes=ticketTypes; this.tickets=tickets; this.users=users;
    }

    public TicketDtos.TicketTypeResponse createType(Long eventId, TicketDtos.TicketTypeRequest request, String email) {
        Event event=ownedEvent(eventId,email);
        if(event.getStatus()!=EventStatus.DRAFT) throw new ResponseStatusException(HttpStatus.CONFLICT,"Ticket types can only be added while the event is a draft");
        return typeResponse(ticketTypes.save(new TicketType(event,request.name().trim(),request.price(),request.quantity())));
    }

    @Transactional(readOnly=true)
    public List<TicketDtos.TicketTypeResponse> listTypes(Long eventId) {
        Event event=events.findById(eventId).filter(e->e.getStatus()==EventStatus.PUBLISHED)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Published event not found"));
        return ticketTypes.findByEventId(event.getId()).stream().map(this::typeResponse).toList();
    }

    public List<TicketDtos.TicketResponse> purchase(TicketDtos.PurchaseRequest request,String email) {
        var attendee=users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        TicketType type=ticketTypes.findByIdForUpdate(request.ticketTypeId())
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Ticket type not found"));
        Event event=type.getEvent();
        if(event.getStatus()!=EventStatus.PUBLISHED || !event.getStartsAt().isAfter(Instant.now()))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Tickets are not available for this event");
        if(request.quantity()<1 || request.quantity()>10)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"You can purchase between 1 and 10 tickets");
        try { type.decrement(request.quantity()); }
        catch(IllegalArgumentException ex) { throw new ResponseStatusException(HttpStatus.CONFLICT,"Insufficient ticket inventory"); }
        return IntStream.range(0,request.quantity()).mapToObj(i->tickets.save(new Ticket(type,attendee)))
                .map(this::ticketResponse).toList();
    }

    @Transactional(readOnly=true)
    public List<TicketDtos.TicketResponse> myTickets(String email) {
        return tickets.findByAttendeeEmailOrderByPurchasedAtDesc(email).stream().map(this::ticketResponse).toList();
    }

    public TicketDtos.TicketResponse validate(String code,String email,boolean staff) {
        Ticket ticket=tickets.findByTicketCodeForUpdate(code)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Ticket not found"));
        if(!staff && !ticket.getTicketType().getEvent().getOrganizer().getEmail().equals(email))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You do not own this event");
        try { ticket.validate(); }
        catch(IllegalStateException ex) { throw new ResponseStatusException(HttpStatus.CONFLICT,"Ticket has already been used or cancelled"); }
        return ticketResponse(ticket);
    }

    private Event ownedEvent(Long id,String email) {
        Event event=events.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Event not found"));
        if(!event.getOrganizer().getEmail().equals(email)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You do not own this event");
        return event;
    }
    private TicketDtos.TicketTypeResponse typeResponse(TicketType t) {
        return new TicketDtos.TicketTypeResponse(t.getId(),t.getEvent().getId(),t.getName(),t.getPrice(),t.getTotalQuantity(),t.getAvailableQuantity());
    }
    private TicketDtos.TicketResponse ticketResponse(Ticket t) {
        TicketType type=t.getTicketType(); Event event=type.getEvent();
        return new TicketDtos.TicketResponse(t.getId(),t.getTicketCode(),event.getId(),event.getTitle(),type.getId(),type.getName(),type.getPrice(),t.getStatus().name(),t.getPurchasedAt());
    }
}
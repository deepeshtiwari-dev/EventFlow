package com.deepesh.eventflow.event;

import com.deepesh.eventflow.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class EventService {
    private final EventRepository events;
    private final UserRepository users;

    public EventService(EventRepository events, UserRepository users) {
        this.events = events;
        this.users = users;
    }

    public EventDtos.EventResponse create(EventDtos.EventRequest request, String email) {
        validateDates(request);
        var organizer = users.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return toResponse(events.save(new Event(request.title(), request.description(),
                request.venue(), request.startsAt(), request.endsAt(), organizer)));
    }

    @Transactional(readOnly = true)
    public List<EventDtos.EventResponse> listPublished() {
        return events.findByStatusOrderByStartsAtAsc(EventStatus.PUBLISHED)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EventDtos.EventResponse getPublished(Long id) {
        Event event = events.findById(id)
                .filter(e -> e.getStatus() == EventStatus.PUBLISHED)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        return toResponse(event);
    }

    public EventDtos.EventResponse update(Long id, EventDtos.EventRequest request, String email) {
        validateDates(request);
        Event event = ownedEvent(id, email);
        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cancelled event cannot be updated");
        }
        event.update(request.title(), request.description(), request.venue(),
                request.startsAt(), request.endsAt());
        return toResponse(event);
    }

    public EventDtos.EventResponse publish(Long id, String email) {
        Event event = ownedEvent(id, email);
        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cancelled event cannot be published");
        }
        event.publish();
        return toResponse(event);
    }

    public void cancel(Long id, String email) {
        ownedEvent(id, email).cancel();
    }

    private Event ownedEvent(Long id, String email) {
        Event event = events.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        if (!event.getOrganizer().getEmail().equals(email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not own this event");
        }
        return event;
    }

    private void validateDates(EventDtos.EventRequest request) {
        if (!request.startsAt().isAfter(Instant.now()) ||
                !request.endsAt().isAfter(request.startsAt())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Start must be in the future and end must be after start");
        }
    }

    private EventDtos.EventResponse toResponse(Event event) {
        return new EventDtos.EventResponse(event.getId(), event.getTitle(), event.getDescription(),
                event.getVenue(), event.getStartsAt(), event.getEndsAt(),
                event.getStatus().name(), event.getOrganizer().getEmail());
    }
}

package com.deepesh.eventflow.event;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public List<EventDtos.EventResponse> listPublished() {
        return eventService.listPublished();
    }

    @GetMapping("/{id}")
    public EventDtos.EventResponse getPublished(@PathVariable Long id) {
        return eventService.getPublished(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ORGANIZER')")
    public EventDtos.EventResponse create(@Valid @RequestBody EventDtos.EventRequest request,
                                          Authentication authentication) {
        return eventService.create(request, authentication.getName());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ORGANIZER')")
    public EventDtos.EventResponse update(@PathVariable Long id,
                                          @Valid @RequestBody EventDtos.EventRequest request,
                                          Authentication authentication) {
        return eventService.update(id, request, authentication.getName());
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasRole('ORGANIZER')")
    public EventDtos.EventResponse publish(@PathVariable Long id, Authentication authentication) {
        return eventService.publish(id, authentication.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ORGANIZER')")
    public void cancel(@PathVariable Long id, Authentication authentication) {
        eventService.cancel(id, authentication.getName());
    }
}

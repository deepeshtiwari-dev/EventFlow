package com.deepesh.eventflow.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class EventDtos {
    private EventDtos() {}
    public record EventRequest(
            @NotBlank @Size(max = 140) String title,
            @NotBlank @Size(max = 4000) String description,
            @NotBlank @Size(max = 180) String venue,
            @NotNull Instant startsAt,
            @NotNull Instant endsAt) {}
    public record EventResponse(Long id, String title, String description, String venue,
                                Instant startsAt, Instant endsAt, String status, String organizerEmail) {}
}

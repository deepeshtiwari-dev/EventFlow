package com.deepesh.eventflow.ticket;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

public final class TicketDtos {
    private TicketDtos() {}
    public record TicketTypeRequest(@NotBlank @Size(max=80) String name,
            @NotNull @DecimalMin("0.00") BigDecimal price, @Min(1) int quantity) {}
    public record TicketTypeResponse(Long id, Long eventId, String name, BigDecimal price,
            int totalQuantity, int availableQuantity) {}
    public record PurchaseRequest(@NotNull Long ticketTypeId, @Min(1) @Max(10) int quantity) {}
    public record TicketResponse(Long id, String ticketCode, Long eventId, String eventTitle,
            Long ticketTypeId, String ticketTypeName, BigDecimal price, String status, Instant purchasedAt) {}
}
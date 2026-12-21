package com.deepesh.eventflow.ticket;

import com.deepesh.eventflow.event.Event;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ticket_types")
public class TicketType {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;
    @Column(nullable = false, length = 80)
    private String name;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    @Column(nullable = false)
    private int totalQuantity;
    @Column(nullable = false)
    private int availableQuantity;
    @Version
    private long version;

    protected TicketType() {}

    public TicketType(Event event, String name, BigDecimal price, int quantity) {
        this.event = event;
        this.name = name;
        this.price = price;
        this.totalQuantity = quantity;
        this.availableQuantity = quantity;
    }

    public Long getId() { return id; }
    public Event getEvent() { return event; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public int getTotalQuantity() { return totalQuantity; }
    public int getAvailableQuantity() { return availableQuantity; }

    public void decrement(int quantity) {
        if (quantity < 1 || quantity > availableQuantity) {
            throw new IllegalArgumentException("Insufficient ticket inventory");
        }
        availableQuantity -= quantity;
    }
}

package com.deepesh.eventflow.event;

import com.deepesh.eventflow.user.User;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "events")
public class Event {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 140)
    private String title;
    @Column(nullable = false, length = 4000)
    private String description;
    @Column(nullable = false, length = 180)
    private String venue;
    @Column(nullable = false)
    private Instant startsAt;
    @Column(nullable = false)
    private Instant endsAt;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventStatus status = EventStatus.DRAFT;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organizer_id", nullable = false)
    private User organizer;
    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Event() {}

    public Event(String title, String description, String venue, Instant startsAt, Instant endsAt, User organizer) {
        this.title = title;
        this.description = description;
        this.venue = venue;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.organizer = organizer;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getVenue() { return venue; }
    public Instant getStartsAt() { return startsAt; }
    public Instant getEndsAt() { return endsAt; }
    public EventStatus getStatus() { return status; }
    public User getOrganizer() { return organizer; }

    public void update(String title, String description, String venue, Instant startsAt, Instant endsAt) {
        this.title = title;
        this.description = description;
        this.venue = venue;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
    }
    public void publish() { this.status = EventStatus.PUBLISHED; }
    public void cancel() { this.status = EventStatus.CANCELLED; }
}

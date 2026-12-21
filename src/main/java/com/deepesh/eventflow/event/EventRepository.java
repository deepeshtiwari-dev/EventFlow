package com.deepesh.eventflow.event;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByStatusOrderByStartsAtAsc(EventStatus status);
    List<Event> findByOrganizerEmailOrderByStartsAtDesc(String email);
}

package com.deepesh.eventflow.ticket;

import com.deepesh.eventflow.user.User;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="tickets", uniqueConstraints=@UniqueConstraint(columnNames="ticket_code"))
public class Ticket {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="ticket_code",nullable=false,unique=true,length=36) private String ticketCode=UUID.randomUUID().toString();
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="ticket_type_id",nullable=false) private TicketType ticketType;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="attendee_id",nullable=false) private User attendee;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private TicketStatus status=TicketStatus.ACTIVE;
 @Column(nullable=false,updatable=false) private Instant purchasedAt=Instant.now();
 private Instant validatedAt;
 protected Ticket(){}
 public Ticket(TicketType type,User attendee){this.ticketType=type;this.attendee=attendee;}
 public Long getId(){return id;} public String getTicketCode(){return ticketCode;} public TicketType getTicketType(){return ticketType;}
 public User getAttendee(){return attendee;} public TicketStatus getStatus(){return status;} public Instant getPurchasedAt(){return purchasedAt;}
 public void validate(){if(status!=TicketStatus.ACTIVE)throw new IllegalStateException("Ticket is not active");status=TicketStatus.USED;validatedAt=Instant.now();}
}
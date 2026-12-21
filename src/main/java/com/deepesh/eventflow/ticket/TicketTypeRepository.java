package com.deepesh.eventflow.ticket;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface TicketTypeRepository extends JpaRepository<TicketType,Long>{
 List<TicketType> findByEventId(Long eventId);
 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select t from TicketType t where t.id=:id")
 Optional<TicketType> findByIdForUpdate(@Param("id") Long id);
}
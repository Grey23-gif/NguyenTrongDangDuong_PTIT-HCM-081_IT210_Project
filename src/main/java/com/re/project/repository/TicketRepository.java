package com.re.project.repository;

import com.re.project.model.Ticket;
import com.re.project.model.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    boolean existsByShowtimeIdAndSeatIdAndStatus(
            Long showtimeId,
            Long seatId,
            TicketStatus status
    );
}

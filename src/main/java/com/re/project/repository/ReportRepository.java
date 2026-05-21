package com.re.project.repository;

import com.re.project.model.Booking;
import com.re.project.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReportRepository extends JpaRepository<Booking, Long> {

    @Query("""
        SELECT COALESCE(SUM(b.totalPrice), 0)
        FROM Booking b
        WHERE b.status = 'CONFIRMED'
    """)
    Double totalRevenue();

    @Query("""
        SELECT COUNT(b)
        FROM Booking b
        WHERE b.status = 'CONFIRMED'
    """)
    Long totalConfirmedBookings();

    @Query("""
        SELECT COUNT(b)
        FROM Booking b
        WHERE b.status = 'CANCELLED'
    """)
    Long totalCancelledBookings();

    @Query("""
        SELECT t.showtime.movie.title, SUM(t.price)
        FROM Ticket t
        WHERE t.booking.status = 'CONFIRMED'
        GROUP BY t.showtime.movie.title
        ORDER BY SUM(t.price) DESC
    """)
    List<Object[]> revenueByMovie();
}
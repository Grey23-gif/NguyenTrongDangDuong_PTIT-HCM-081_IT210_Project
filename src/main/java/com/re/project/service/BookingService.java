package com.re.project.service;

import com.re.project.model.*;
import com.re.project.repository.*;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;
    private final ShowtimeRepository showtimeRepository;
    private final SeatRepository seatRepository;
    private final HttpSession session;

    public Booking findById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn đặt vé"));
    }

    public List<Booking> findAll() {
        return bookingRepository.findAll();
    }

    public List<Booking> getMyBookings() {
        User user = (User) session.getAttribute("currentUser");

        if (user == null) {
            throw new RuntimeException("Bạn chưa đăng nhập");
        }

        return bookingRepository.findAll()
                .stream()
                .filter(b -> b.getUser() != null && b.getUser().getId().equals(user.getId()))
                .toList();
    }

    public List<Seat> getSeatsForShowtime(Long showtimeId) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy suất chiếu"));

        return seatRepository.findByRoomId(showtime.getRoom().getId());
    }

    public boolean isSeatBooked(Long showtimeId, Long seatId) {
        return ticketRepository.existsByShowtimeIdAndSeatIdAndStatus(
                showtimeId,
                seatId,
                TicketStatus.ACTIVE
        );
    }

    @Transactional
    public Booking bookTicket(Long showtimeId, List<Long> seatIds) {
        User user = (User) session.getAttribute("currentUser");

        if (user == null) {
            throw new RuntimeException("Bạn chưa đăng nhập");
        }

        if (seatIds == null || seatIds.isEmpty()) {
            throw new RuntimeException("Vui lòng chọn ít nhất 1 ghế");
        }

        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy suất chiếu"));

        for (Long seatId : seatIds) {
            boolean booked = ticketRepository.existsByShowtimeIdAndSeatIdAndStatus(
                    showtimeId,
                    seatId,
                    TicketStatus.ACTIVE
            );

            if (booked) {
                throw new RuntimeException("Có ghế đã được người khác đặt");
            }
        }

        Double ticketPrice = showtime.getMovie().getPrice();
        Double totalPrice = ticketPrice * seatIds.size();

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setBookingTime(LocalDateTime.now());
        booking.setTotalPrice(totalPrice);
        booking.setStatus(BookingStatus.PENDING);

        List<Ticket> tickets = new ArrayList<>();

        for (Long seatId : seatIds) {
            Seat seat = seatRepository.findById(seatId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy ghế"));

            Ticket ticket = new Ticket();
            ticket.setBooking(booking);
            ticket.setShowtime(showtime);
            ticket.setSeat(seat);
            ticket.setPrice(ticketPrice);
            ticket.setStatus(TicketStatus.ACTIVE);

            tickets.add(ticket);
        }

        booking.setTickets(tickets);

        return bookingRepository.save(booking);
    }

    @Transactional
    public void confirmPayment(Long bookingId) {
        Booking booking = findById(bookingId);
        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);
    }

    @Transactional
    public void cancelBooking(Long bookingId) {
        Booking booking = findById(bookingId);

        if (booking.getTickets().isEmpty()) {
            throw new RuntimeException("Đơn không có vé");
        }

        Showtime showtime = booking.getTickets().get(0).getShowtime();

        if (showtime.getStartTime().minusHours(24).isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Chỉ được hủy vé trước giờ chiếu 24 tiếng");
        }

        booking.setStatus(BookingStatus.CANCELLED);

        for (Ticket ticket : booking.getTickets()) {
            ticket.setStatus(TicketStatus.CANCELLED);
        }

        bookingRepository.save(booking);
    }
}
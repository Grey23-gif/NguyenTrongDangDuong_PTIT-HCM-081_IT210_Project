package com.re.project.controller.customer;

import com.re.project.model.Booking;
import com.re.project.model.Role;
import com.re.project.model.Showtime;
import com.re.project.model.User;
import com.re.project.repository.MovieRepository;
import com.re.project.repository.ShowtimeRepository;
import com.re.project.service.BookingService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/customer")
public class CustomerController {

    private final MovieRepository movieRepository;
    private final ShowtimeRepository showtimeRepository;
    private final BookingService bookingService;

    @GetMapping("/movies")
    public String movies(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null || currentUser.getRole() != Role.CUSTOMER) {
            return "redirect:/login";
        }

        model.addAttribute("movies", movieRepository.findAll());
        return "customer/movie-list";
    }

    @GetMapping("/showtimes/{movieId}")
    public String showtimes(@PathVariable Long movieId,
                            HttpSession session,
                            Model model) {
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null || currentUser.getRole() != Role.CUSTOMER) {
            return "redirect:/login";
        }

        model.addAttribute(
                "showtimes",
                showtimeRepository.findByMovieIdAndStartTimeAfter(
                        movieId,
                        LocalDateTime.now()
                )
        );

        return "customer/showtime-list";
    }

    @GetMapping("/book/{showtimeId}")
    public String book(@PathVariable Long showtimeId,
                       HttpSession session,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null || currentUser.getRole() != Role.CUSTOMER) {
            return "redirect:/login";
        }

        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy suất chiếu"));

        if (showtime.getStartTime().isBefore(LocalDateTime.now())) {
            redirectAttributes.addFlashAttribute("error", "Suất chiếu đã quá giờ");
            return "redirect:/customer/showtimes/" + showtime.getMovie().getId();
        }

        model.addAttribute("showtimeId", showtimeId);
        model.addAttribute("seats", bookingService.getSeatsForShowtime(showtimeId));
        model.addAttribute("bookingService", bookingService);

        return "customer/seat-select";
    }

    @PostMapping("/book/confirm")
    public String confirm(@RequestParam Long showtimeId,
                          @RequestParam(required = false) List<Long> seatIds,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {

        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null || currentUser.getRole() != Role.CUSTOMER) {
            return "redirect:/login";
        }

        try {
            Booking booking = bookingService.bookTicket(showtimeId, seatIds);

            return "redirect:/payment/method/" + booking.getId();

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/customer/book/" + showtimeId;
        }
    }

    @GetMapping("/bookings")
    public String bookings(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null || currentUser.getRole() != Role.CUSTOMER) {
            return "redirect:/login";
        }

        model.addAttribute("bookings", bookingService.getMyBookings());
        return "customer/booking-history";
    }

    @GetMapping("/bookings/cancel/{id}")
    public String cancel(@PathVariable Long id,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null || currentUser.getRole() != Role.CUSTOMER) {
            return "redirect:/login";
        }

        try {
            bookingService.cancelBooking(id);
            redirectAttributes.addFlashAttribute("success", "Hủy vé thành công");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/customer/bookings";
    }
}
package com.re.project.controller.payment;

import com.re.project.model.Booking;
import com.re.project.model.BookingStatus;
import com.re.project.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/payment")
public class PaymentController {

    private final BookingRepository bookingRepository;

    @GetMapping("/method/{bookingId}")
    public String method(@PathVariable Long bookingId, Model model) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn"));

        model.addAttribute("booking", booking);

        return "customer/payment-method";
    }

    @PostMapping("/method")
    public String chooseMethod(@RequestParam Long bookingId,
                               @RequestParam String method) {

        if ("ONLINE".equals(method)) {
            return "redirect:/payment/checkout/" + bookingId;
        }

        return "redirect:/customer/bookings";
    }

    @GetMapping("/checkout/{bookingId}")
    public String checkout(@PathVariable Long bookingId, Model model) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn"));

        model.addAttribute("booking", booking);

        return "customer/payment-checkout";
    }

    @PostMapping("/callback")
    public String callback(@RequestParam Long bookingId,
                           @RequestParam String result) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn"));

        if ("success".equals(result)) {
            booking.setStatus(BookingStatus.CONFIRMED);
        } else {
            booking.setStatus(BookingStatus.CANCELLED);
        }

        bookingRepository.save(booking);

        return "redirect:/customer/bookings";
    }
}
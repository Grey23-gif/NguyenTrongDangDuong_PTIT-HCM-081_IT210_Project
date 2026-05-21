package com.re.project.controller.staff;

import com.re.project.model.Role;
import com.re.project.model.User;
import com.re.project.service.BookingService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/staff")
public class StaffController {

    private final BookingService bookingService;

    @GetMapping("/orders")
    public String orders(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            return "redirect:/login";
        }

        if (currentUser.getRole() != Role.STAFF) {
            return "redirect:/login";
        }

        model.addAttribute("bookings", bookingService.findAll());
        return "staff/order-list";
    }

    @GetMapping("/orders/search")
    public String search(@RequestParam Long id, Model model) {
        model.addAttribute("booking", bookingService.findById(id));
        return "staff/order-detail";
    }

    @GetMapping("/orders/confirm/{id}")
    public String confirm(@PathVariable Long id,
                          RedirectAttributes redirectAttributes) {
        bookingService.confirmPayment(id);
        redirectAttributes.addFlashAttribute("success", "Xác nhận thanh toán thành công");
        return "redirect:/staff/orders";
    }

    @GetMapping("/orders/print/{id}")
    public String print(@PathVariable Long id, Model model) {
        model.addAttribute("booking", bookingService.findById(id));
        return "staff/ticket-print";
    }
}
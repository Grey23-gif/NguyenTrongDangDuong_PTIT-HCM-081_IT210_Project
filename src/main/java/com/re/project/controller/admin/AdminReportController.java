package com.re.project.controller.admin;

import com.re.project.model.Role;
import com.re.project.model.User;
import com.re.project.service.ReportService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class AdminReportController {

    private final ReportService reportService;

    @GetMapping("/admin/reports")
    public String reports(HttpSession session, Model model) {

        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null || currentUser.getRole() != Role.ADMIN) {
            return "redirect:/login";
        }

        model.addAttribute("totalRevenue", reportService.totalRevenue());
        model.addAttribute("totalConfirmedBookings", reportService.totalConfirmedBookings());
        model.addAttribute("totalCancelledBookings", reportService.totalCancelledBookings());
        model.addAttribute("revenueByMovie", reportService.revenueByMovie());

        return "admin/report";
    }
}
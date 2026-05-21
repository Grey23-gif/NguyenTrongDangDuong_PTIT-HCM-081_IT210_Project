package com.re.project.controller.profile;

import com.re.project.model.User;
import com.re.project.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/profile")
public class ProfileController {

    private final UserRepository userRepository;

    @GetMapping
    public String profile(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            return "redirect:/login";
        }

        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        model.addAttribute("user", user);
        model.addAttribute("role", user.getRole().name());

        return "fragments/profile";
    }

    @PostMapping("/update")
    public String update(@ModelAttribute User user,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {

        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            return "redirect:/login";
        }

        User oldUser = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        if (userRepository.existsByEmailAndIdNot(user.getEmail(), oldUser.getId())) {
            redirectAttributes.addFlashAttribute("error", "Email đã tồn tại");
            return "redirect:/profile";
        }

        if (userRepository.existsByPhoneAndIdNot(user.getPhone(), oldUser.getId())) {
            redirectAttributes.addFlashAttribute("error", "Số điện thoại đã tồn tại");
            return "redirect:/profile";
        }

        oldUser.setFullName(user.getFullName());
        oldUser.setEmail(user.getEmail());
        oldUser.setPhone(user.getPhone());

        userRepository.save(oldUser);

        session.setAttribute("currentUser", oldUser);

        redirectAttributes.addFlashAttribute("success", "Cập nhật hồ sơ thành công");

        return "redirect:/profile";
    }
}
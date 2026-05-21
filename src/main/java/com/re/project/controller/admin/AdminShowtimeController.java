package com.re.project.controller.admin;

import com.re.project.model.Showtime;
import com.re.project.repository.MovieRepository;
import com.re.project.repository.RoomRepository;
import com.re.project.service.ShowTimeService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/showtimes")
public class AdminShowtimeController {

    private final ShowTimeService showtimeService;
    private final MovieRepository movieRepository;
    private final RoomRepository roomRepository;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("showtimes", showtimeService.findAll());
        return "admin/showtime-list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("showtime", new Showtime());
        model.addAttribute("movies", movieRepository.findAll());
        model.addAttribute("rooms", roomRepository.findAll());
        return "admin/showtime-form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("showtime", showtimeService.findById(id));
        model.addAttribute("movies", movieRepository.findAll());
        model.addAttribute("rooms", roomRepository.findAll());
        return "admin/showtime-form";
    }

    @PostMapping("/save")
    public String save(
            @RequestParam(required = false) Long id,
            @RequestParam Long movieId,
            @RequestParam Long roomId,
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
            @RequestParam LocalDateTime startTime,
            @RequestParam(required = false) Integer cleaningMinutes,
            RedirectAttributes redirectAttributes
    ) {
        try {
            showtimeService.save(id, movieId, roomId, startTime, cleaningMinutes);
            redirectAttributes.addFlashAttribute("success", "Lưu suất chiếu thành công");
            return "redirect:/admin/showtimes";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());

            if (id == null) {
                return "redirect:/admin/showtimes/create";
            }

            return "redirect:/admin/showtimes/edit/" + id;
        }
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        showtimeService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Xóa suất chiếu thành công");
        return "redirect:/admin/showtimes";
    }
}
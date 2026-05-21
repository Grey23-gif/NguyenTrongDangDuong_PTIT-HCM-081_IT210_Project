package com.re.project.controller.admin;

import com.re.project.model.Movie;
import com.re.project.model.Role;
import com.re.project.model.User;
import com.re.project.repository.GenreRepository;
import com.re.project.service.MovieService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/movies")
public class AdminMovieController {
    private final MovieService movieService;
    private final GenreRepository genreRepository;

    @GetMapping
    public String list(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            return "redirect:/login";
        }

        if (currentUser.getRole() != Role.ADMIN) {
            return "redirect:/login";
        }

        model.addAttribute("movies", movieService.findAll());
        return "admin/movie-list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("movie", new Movie());
        model.addAttribute("genres", genreRepository.findAll());

        return "admin/movie-form";
    }

    @PostMapping("/save")
    public String save(
            @Valid @ModelAttribute("movie") Movie movie,
            BindingResult bindingResult,
            Model model
    ) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("genres", genreRepository.findAll());
            return "admin/movie-form";
        }

        movieService.saveMovie(movie);
        return "redirect:/admin/movies";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("movie", movieService.findById(id));
        model.addAttribute("genres", genreRepository.findAll());
        return "admin/movie-form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return "redirect:/admin/movies";
    }
}

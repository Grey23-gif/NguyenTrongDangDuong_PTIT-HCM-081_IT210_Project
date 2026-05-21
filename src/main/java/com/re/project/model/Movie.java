package com.re.project.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "movies")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên phim để trống")
    private String title;

    @NotNull(message = "Thời lượng không được để trống")
    @Min(value = 1, message = "Thời lượng phải lớn hơn 0")
    private Integer durations;

    @NotNull(message = "Thời lượng không được để trống")
    @Min(value = 45000, message = "Gía phải lớn hơn 45000")
    private Double price;

    @NotBlank(message = "Mô tả không được để trống")
    private String descriptions;

    @NotBlank(message = "Link ảnh không được để trống")
    @Column(columnDefinition = "TEXT")
    private String urlImg;

    @NotEmpty(message = "Vui lòng chọn ít nhất 1 thể loại")
    @ManyToMany
    @JoinTable(
            name = "movie_genre",
            joinColumns = @JoinColumn(name = "movie_id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id")
    )
    private List<Genre> genres = new ArrayList<>();
}

package com.re.project.service;

import com.re.project.model.Movie;
import com.re.project.model.Room;
import com.re.project.model.Showtime;
import com.re.project.repository.MovieRepository;
import com.re.project.repository.RoomRepository;
import com.re.project.repository.ShowtimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class    ShowTimeService {

    private final ShowtimeRepository showtimeRepository;
    private final MovieRepository movieRepository;
    private final RoomRepository roomRepository;

    public List<Showtime> findAll() {
        return showtimeRepository.findAll();
    }

    public Showtime findById(Long id) {
        return showtimeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy suất chiếu"));
    }

    public void save(Long id, Long movieId, Long roomId, LocalDateTime startTime, Integer cleaningMinutes) {

        if (startTime.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Không được tạo suất chiếu trước thời gian hiện tại");
        }

        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phim"));

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phòng"));

        if (cleaningMinutes == null) {
            cleaningMinutes = 15;
        }

        LocalDateTime endTime = startTime
                .plusMinutes(movie.getDurations())
                .plusMinutes(cleaningMinutes);

        List<Showtime> conflicts = showtimeRepository.findConflictShowtimes(
                roomId,
                id,
                startTime,
                endTime
        );

        if (!conflicts.isEmpty()) {
            throw new RuntimeException(
                    "Phòng " + room.getName() + " đã có suất chiếu bị trùng thời gian"
            );
        }

        Showtime showtime;

        if (id == null) {
            showtime = new Showtime();
        } else {
            showtime = findById(id);
        }

        showtime.setMovie(movie);
        showtime.setRoom(room);
        showtime.setStartTime(startTime);
        showtime.setEndTime(endTime);
        showtime.setCleaningMinutes(cleaningMinutes);

        showtimeRepository.save(showtime);
    }

    public void delete(Long id) {
        showtimeRepository.deleteById(id);
    }

    public List<Showtime> findAvailableShowtimes() {
        return showtimeRepository.findAll()
                .stream()
                .filter(s -> s.getStartTime().isAfter(LocalDateTime.now()))
                .toList();
    }
}
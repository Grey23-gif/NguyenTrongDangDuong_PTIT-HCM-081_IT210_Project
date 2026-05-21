package com.re.project.repository;

import com.re.project.model.Showtime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {
    @Query("""
        SELECT s FROM Showtime s
        WHERE s.room.id = :roomId
        AND (:showtimeId IS NULL OR s.id <> :showtimeId)
        AND s.startTime < :newEndTime
        AND s.endTime > :newStartTime
    """)
    List<Showtime> findConflictShowtimes(
            Long roomId,
            Long showtimeId,
            LocalDateTime newStartTime,
            LocalDateTime newEndTime
    );

    List<Showtime> findByMovieId(Long movieId);
    List<Showtime> findByMovieIdAndStartTimeAfter(Long movieId, LocalDateTime now);
}

package com.re.project.config;

import com.re.project.model.*;
import com.re.project.repository.GenreRepository;
import com.re.project.repository.RoomRepository;
import com.re.project.repository.SeatRepository;
import com.re.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final RoomRepository roomRepository;
    private final GenreRepository genreRepository;
    private final UserRepository userRepository;
    private final SeatRepository seatRepository;

    @Override
    public void run(String... args) throws Exception {
        if (genreRepository.count() == 0) {

            Genre g1 = new Genre();
            g1.setName("Hành động");

            Genre g2 = new Genre();
            g2.setName("Kinh dị");

            Genre g3 = new Genre();
            g3.setName("Hoạt hình");

            genreRepository.save(g1);
            genreRepository.save(g2);
            genreRepository.save(g3);
        }

        if (roomRepository.count() == 0) {

            Room r1 = new Room();
            r1.setName("Phòng 1");

            Room r2 = new Room();
            r2.setName("Phòng 2");

            roomRepository.save(r1);
            roomRepository.save(r2);
        }

        if (userRepository.count() == 0) {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

            User admin = new User();
            admin.setUsername("admin123");
            admin.setPassword(encoder.encode("123456"));
            admin.setRole(Role.ADMIN);
            admin.setFullName("Nguyễn Văn A");
            admin.setEmail("admin123@gmail.com");
            admin.setPhone("0989611403");


            User staff =  new User();
            staff.setUsername("staff123");
            staff.setPassword(encoder.encode("123456"));
            staff.setRole(Role.STAFF);
            staff.setFullName("Nguyễn Thành B");
            staff.setEmail("staff123@gmail.com");
            staff.setPhone("0938314618");

            userRepository.save(admin);
            userRepository.save(staff);
        }

        if (seatRepository.count() == 0) {

            for (Room room : roomRepository.findAll()) {
                for (int i = 1; i <= 6; i++) {

                    Seat seat = new Seat();
                    seat.setName("A" + i);
                    seat.setRoom(room);

                    seatRepository.save(seat);
                }

                for (int i = 1; i <= 6; i++) {

                    Seat seat = new Seat();
                    seat.setName("B" + i);
                    seat.setRoom(room);

                    seatRepository.save(seat);
                }

                for (int i = 1; i <= 6; i++) {

                    Seat seat = new Seat();
                    seat.setName("C" + i);
                    seat.setRoom(room);

                    seatRepository.save(seat);
                }

                for (int i = 1; i <= 6; i++) {

                    Seat seat = new Seat();
                    seat.setName("D" + i);
                    seat.setRoom(room);

                    seatRepository.save(seat);
                }
            }
        }
    }
}

package com.cloudnative.movieticket;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class BookingController {

    @Autowired
    private ShowtimeRepository showtimeRepository;
    @Autowired
    private TicketRepository ticketRepository;

    @GetMapping("/movies")
    public ResponseEntity<String> getMovies() {
        return ResponseEntity.ok("API hoạt động bình thường!");
    }

    @PostMapping("/book")
    @Transactional
    public ResponseEntity<String> bookTicket(@RequestParam Long showtimeId, @RequestParam String name) {

        // 1. MÔ PHỎNG TẢI NẶNG (Ép CPU)
        double dummy = 0;
        for (int i = 0; i < 1500000; i++) {
            dummy += Math.tan(Math.atan(dummy + i));
        }

        // 2. LOGIC ĐẶT VÉ CHỐNG TRÙNG
        Showtime showtime = showtimeRepository.findByIdWithLock(showtimeId)
                .orElseThrow(() -> new RuntimeException("Suất chiếu không tồn tại"));

        if (showtime.getAvailableSeats() <= 0) {
            return ResponseEntity.badRequest().body("Hết vé!");
        }

        showtime.setAvailableSeats(showtime.getAvailableSeats() - 1);
        showtimeRepository.save(showtime);

        Ticket ticket = new Ticket(showtimeId, name);
        ticketRepository.save(ticket);

        return ResponseEntity.ok("Đặt vé thành công cho " + name);
    }
}
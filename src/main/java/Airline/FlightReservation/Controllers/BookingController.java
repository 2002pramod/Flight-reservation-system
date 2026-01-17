package Airline.FlightReservation.Controllers;


import Airline.FlightReservation.Entities.Booking;
import Airline.FlightReservation.Services.BookingService;
import Airline.FlightReservation.dto.request.BookingRequestDTO;
import Airline.FlightReservation.Entities.Flight;
import Airline.FlightReservation.Entities.User;
import Airline.FlightReservation.Repositories.BookingRepository;
import Airline.FlightReservation.Repositories.FlightRepository;
import Airline.FlightReservation.Repositories.UserRepository;
import Airline.FlightReservation.Services.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/booking")
public class BookingController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private BookingService bookingService;

    @PostMapping("/book")
    public ResponseEntity<String> createBooking(@RequestBody BookingRequestDTO request) {
        bookingService.createBooking(request);
        return ResponseEntity.ok("Booking Confirmed,Check your email for your reference");
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getBookingsByUserId(@PathVariable Long userId) {
        List<Booking> bookings=bookingRepository.findByUserId(userId);
        if(bookings.isEmpty()) {
            Map<String,String> map=new HashMap<>();
            map.put("message","You have no bookings");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(map);
        }

        return ResponseEntity.ok(bookings);
    }

    @GetMapping("{id}")
    public ResponseEntity<?> getBookingById(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(bookingService.getBookingById(id));
    }

    @DeleteMapping("/user/{id}")
    public ResponseEntity<?> deleteBookingByUserId(@PathVariable Long id) {
        bookingService.deleteBookingByUserId(id);
        return ResponseEntity.status(HttpStatus.OK).body("All Bookings are cancled,Check your email for reference");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBookingById(@PathVariable Long id) {
        bookingService.deleteBookingById(id);
        return ResponseEntity.status(HttpStatus.OK).body("Booking cancelled successfully");
    }

    @GetMapping("/seates/{flightId}")
    public ResponseEntity<List<Integer>> getBookedSeatesById(@PathVariable Long flightId) {
       return ResponseEntity.ok( bookingService.getBookedSeatsById(flightId));
    }
}

package Airline.FlightReservation.Controllers;

import Airline.FlightReservation.Entities.*;
import Airline.FlightReservation.Repositories.BookingRepository;
import Airline.FlightReservation.Repositories.FlightRepository;
import Airline.FlightReservation.Repositories.UserRepository;
import Airline.FlightReservation.dto.response.BookingResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @PostMapping("/addflight")
    public ResponseEntity<Flight> addFlight(@RequestBody Flight flight) {
        Flight newFlight=new Flight();
        newFlight.setFlightNumber(flight.getFlightNumber());
        newFlight.setOrigin(flight.getOrigin());
        newFlight.setArrivalTime(flight.getArrivalTime());
        newFlight.setDepartureTime(flight.getDepartureTime());
        newFlight.setAvailableSeats(flight.getAvailableSeats());
        newFlight.setDestination(flight.getDestination());
        newFlight.setPrice(flight.getPrice());
        return ResponseEntity.ok(flightRepository.save(flight));
    }

    @DeleteMapping("/deleteflight/{id}")
    public ResponseEntity<?> deleteFlightByID(@PathVariable Long id) {
        if(!flightRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("FLight is not present for this id");
        }
        flightRepository.deleteById(id);
        return ResponseEntity.ok("FLight deleted Successfully");
    }
    @GetMapping("/flights")
    public ResponseEntity<List<Flight>> getAllFlights() {
        return ResponseEntity.ok(flightRepository.findAll());
    }

    @GetMapping("/users")
    public ResponseEntity<Map<String,Object>> getAllUsers() {
        List<Map<String,Object>> users=userRepository.findAll().stream().map(user->{
            Map<String,Object> map=new HashMap<>();
            map.put("id",user.getId());
            map.put("email",user.getEmail());
            map.put("first_name",user.getFirst_name());
            map.put("last_name",user.getFirst_name());
            map.put("phone_number",user.getPhone_number());
            map.put("role",user.getRole());
            return map;
        }).collect(Collectors.toList());

        Map<String,Object> response=new HashMap<>();
        response.put("users",users);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    @DeleteMapping("/deleteuser/{id}")
    public ResponseEntity<?> deleteUserById(@PathVariable Long id) {
      if(!userRepository.existsById(id)) {
          return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User not exist for this id");
      }
      userRepository.deleteById(id);
      return ResponseEntity.status(HttpStatus.OK).body("User deleted Successfully");
    }

    @GetMapping("/bookings")
    public ResponseEntity<?> getAllBookings() {
        List<Booking> bookings=bookingRepository.findAll();
        return ResponseEntity.status(HttpStatus.OK).body(bookings.stream().map(this::convertToDTO).collect(Collectors.toList()));
    }
    @DeleteMapping("/deletebooking/{id}")
    public ResponseEntity<?> deleteBookingById(@PathVariable Long id) {
        if(!bookingRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Booking not exist for this id");
        }
        bookingRepository.deleteById(id);
        return ResponseEntity.status(HttpStatus.OK).body("Booking deleted Successfully");
    }

    private BookingResponseDTO convertToDTO(Booking booking) {
        return new BookingResponseDTO(booking.getId(),
                booking.getFlight().getId(),
                booking.getUser().getId(),
                booking.getFlightNumber(),
                booking.getOrigin(),
                booking.getDestination(),
                booking.getBookingDate(),
                booking.getStatus(),
                booking.getSeatNumber());
    }

}

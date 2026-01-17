package Airline.FlightReservation.Services;

import Airline.FlightReservation.Entities.Booking;
import Airline.FlightReservation.Entities.Flight;
import Airline.FlightReservation.Entities.User;
import Airline.FlightReservation.Exceptions.BookingNotFoundException;
import Airline.FlightReservation.Exceptions.FlightNotFoundException;
import Airline.FlightReservation.Exceptions.NoSeatAvailableException;
import Airline.FlightReservation.Exceptions.UserNotFoundException;
import Airline.FlightReservation.Repositories.BookingRepository;
import Airline.FlightReservation.Repositories.FlightRepository;
import Airline.FlightReservation.Repositories.UserRepository;
import Airline.FlightReservation.dto.request.BookingRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepository;

    public  List<Integer> getBookedSeatsById(Long flightId) {
        List<Booking> bookings=bookingRepository.findByFlightId_Id(flightId);
        List<Integer> bookedSeates=bookings.stream()
                .map(Booking::getSeatNumber)
                .collect(Collectors.toList());
        return bookedSeates;
    }

    public void deleteBookingById(Long id) {
        Booking booked=bookingRepository.findById(id).orElseThrow(()->new BookingNotFoundException("Booking not found"));

        bookingRepository.deleteById(booked.getId());
        Flight flight=booked.getFlight();
        flight.setAvailableSeats(flight.getAvailableSeats()+1);
        flightRepository.save(flight);
        emailService.sendBookingCancelation(booked);
    }

    public void deleteBookingByUserId(Long id) {
        List<Booking> bookings=bookingRepository.findByUserId(id);
        if(bookings.isEmpty()) {
            throw new BookingNotFoundException("Booking not found");
        }
        List<Booking> booked=bookingRepository.findByUserId(id);
        for(Booking tmp:booked) {
            Optional<Flight> flight = flightRepository.findById(tmp.getFlight().getId());
            if (flight.isEmpty()) {
                throw new FlightNotFoundException("Flight not found");
            }
            Flight tmpFlight = flight.get();
            tmpFlight.setAvailableSeats(tmpFlight.getAvailableSeats() + 1);
            flightRepository.save(tmpFlight);
            bookingRepository.deleteById(tmp.getId());
            emailService.sendBookingCancelation(tmp);
        }
    }

    public Object getBookingById(Long id) {
        Booking booking=bookingRepository.findById(id).orElseThrow(()->new BookingNotFoundException("Booking not found"));
        return booking;
    }

    public void createBooking(BookingRequestDTO request) {
        User user=userRepository.findById(request.getUserId()).orElseThrow(()->new UserNotFoundException("User not found"));
        Flight flight=flightRepository.findById(request.getFlightId()).orElseThrow(()->new FlightNotFoundException("Flight not found"));


        if (flight.getAvailableSeats() <= 0) {
            throw new NoSeatAvailableException("No seat available for this flight");
        }
        Booking booking=new Booking();
        booking.setBookingDate(request.getBookingDate());
        booking.setFlight(flight);
        booking.setDestination(flight.getDestination());
        booking.setOrigin(flight.getOrigin());
        booking.setUser(user);
        booking.setSeatNumber(request.getSeatNumber());
        booking.setFlightNumber(flight.getFlightNumber());
        booking.setStatus("CONFIRMED");
        bookingRepository.save(booking);


        flight.setAvailableSeats(flight.getAvailableSeats()-1);
        flightRepository.save(flight);
        try {
            emailService.sendBookingConfirmation(booking);
        }
        catch (RuntimeException e) {
            System.err.println("Failed to send booking confirmation email: " + e.getMessage());
            e.printStackTrace(); // This helps in debugging SMTP issues
        }
    }
}

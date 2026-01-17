package Airline.FlightReservation.Controllers;


import Airline.FlightReservation.Entities.Booking;
import Airline.FlightReservation.Entities.User;
import Airline.FlightReservation.Repositories.BookingRepository;
import Airline.FlightReservation.Repositories.UserRepository;
import Airline.FlightReservation.Services.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private BookingController bookingController;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PutMapping("/update")
    public ResponseEntity<?> updateUser(@RequestBody User user) {
        if(!userRepository.existsById(user.getId())) {
          return   ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found for this id");
        }
        Optional<User> tmpUser=userRepository.findById(user.getId());
        if(tmpUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User Not found");
        }
        User existingUser=tmpUser.get();

        if(user.getPassword()==null) {
            user.setPassword(existingUser.getPassword());
        }
        else {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        userRepository.save(user);
        return ResponseEntity.status(HttpStatus.OK).body(userRepository.findById(user.getId()));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        if(!userRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }
       List<Booking> bookings=bookingRepository.findByUserId(id);
        if(!bookings.isEmpty()) {
           bookingController.deleteBookingByUserId(id);
        }
        Optional<User> tmpUser=userRepository.findById(id);
        if(tmpUser.isEmpty()) {
            return  ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }
        User user=tmpUser.get();
        userRepository.deleteById(id);
         emailService.sendAccountDeletingEmail(user);
        return ResponseEntity.status(HttpStatus.OK).body("User deleted successfully");
    }
}

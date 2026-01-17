package Airline.FlightReservation.Services;

import Airline.FlightReservation.Entities.User;
import Airline.FlightReservation.Exceptions.EmailAlreadyExistException;
import Airline.FlightReservation.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User register(User request) throws EmailAlreadyExistException{
            Optional<User> existingUser=userRepository.findByEmail(request.getEmail());
            if(existingUser.isPresent()) {
                throw new EmailAlreadyExistException("Email is already registered");
            }
        User user=new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone_number(request.getPhone_number());
        user.setRole(request.getRole());
        user.setFirst_name(request.getFirst_name());
        user.setLast_name(request.getLast_name());

        return userRepository.save(user);
    }
}


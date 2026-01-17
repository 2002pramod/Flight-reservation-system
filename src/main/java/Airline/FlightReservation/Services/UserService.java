package Airline.FlightReservation.Services;

import Airline.FlightReservation.Entities.User;
import Airline.FlightReservation.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional getUserById(Long id) {
        return userRepository.findById(id);
    }

    public User addUser(User user) {
        return userRepository.save(user);
    }

    public String deleteUserById(Long id) {
        userRepository.deleteById(id);
        return "User Deleted successfully";
    }
}

package Airline.FlightReservation.Controllers;


import Airline.FlightReservation.Entities.User;
import Airline.FlightReservation.Exceptions.EmailAlreadyExistException;
import Airline.FlightReservation.Repositories.UserRepository;
import Airline.FlightReservation.Security.JwtUtil;
import Airline.FlightReservation.Services.AuthService;
import Airline.FlightReservation.Services.EmailService;
import Airline.FlightReservation.Services.MyUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
   private AuthService authService;

    @Autowired
    private AuthenticationManager authenticationManager;


    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private MyUserDetailsService myUserDetailsService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User request) {
        try {
          User user= authService.register(request);
           emailService.sendAccountOpeningEmail(user);
        }
        catch (EmailAlreadyExistException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email already registered");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body("User Created Successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String email,@RequestParam String password) {
        Optional<User> user=userRepository.findByEmail(email);
      if(user.isEmpty()) {
          Map<String,Object> map=new HashMap<>();
          map.put("message","You are not registered");
          return ResponseEntity.status(HttpStatus.NOT_FOUND).body(map);
      }
try
{
    authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email,password));
    UserDetails userDetails1=userDetailsService.loadUserByUsername(email);
    String token= jwtUtil.generateToken(userDetails1.getUsername());
    Map<String,Object> map=new HashMap<>();
    User user2=user.get();
    map.put("first_name",user2.getFirst_name());
    map.put("last_name",user2.getLast_name());
    map.put("phone_number",user2.getPhone_number());
    map.put("email",user2.getEmail());
    map.put("id",user2.getId());
    map.put("token",token);
    map.put("role",user2.getRole());
    map.put("message","login successful");
    return  ResponseEntity.status(HttpStatus.OK).body(map);
}
catch (AuthenticationException e) {
    Map<String,Object> map=new HashMap<>();
    map.put("message","Invalid Credentials");
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(map);
}
    }
}

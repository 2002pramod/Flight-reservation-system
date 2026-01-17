package Airline.FlightReservation.Controllers;

import Airline.FlightReservation.Entities.Flight;
import Airline.FlightReservation.Services.FlightService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/flight")
public class FlightController {

   @Autowired
    private FlightService flightService;

   @GetMapping("/flights")
    public ResponseEntity<?> getAllFlights() {
       return ResponseEntity.status(HttpStatus.OK).body(flightService.getAllFLights());
   }

   @GetMapping("/id/{id}")
    public ResponseEntity<?> getFLightById(@PathVariable Long id) {
       Optional<Flight> flight=flightService.getFlightById(id);
       if(flight.isEmpty()) {
           return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Flight not found");
       }

       return ResponseEntity.status(HttpStatus.OK).body(flight.get());
   }

   @GetMapping("/search")
    public ResponseEntity<?> getFlightByOriginAndDestination(@RequestParam String origin,@RequestParam String destination) {

       List<Flight> flight=flightService.getFlightByOriginAndDestination(origin,destination);
       if(flight.isEmpty()) {
           Map<String,Object> map=new HashMap<>();
           map.put("message","Flight is not available for this route");
           return ResponseEntity.status(HttpStatus.NOT_FOUND).body(map);
       }
       return ResponseEntity.status(HttpStatus.OK).body(flight);
   }

   @GetMapping("/price/{price}")
    public ResponseEntity<?> getFlightByPrice(@PathVariable double price) {
       Optional<Flight> flight=flightService.getFLightByPrice(price);
       if(flight.isEmpty()) {
           return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Flight not found for this price");
       }
       return ResponseEntity.status(HttpStatus.OK).body(flight.get());
   }



}

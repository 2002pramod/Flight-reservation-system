package Airline.FlightReservation.Services;

import Airline.FlightReservation.Entities.Flight;
import Airline.FlightReservation.Repositories.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

@Service
public class FlightService {

    @Autowired
    private FlightRepository flightRepository;
    public List<Flight> getAllFLights() {
        return flightRepository.findAll();
    }

    public Optional<Flight> getFlightById(Long id) {
        return flightRepository.findById(id);
    }

    public List<Flight> getFlightByOriginAndDestination(String origin,String destination) {
        return flightRepository.findByOriginAndDestinationIgnoreCase(origin,destination);
    }

    public Optional<Flight> getFLightByPrice(double price) {
        return flightRepository.findByPrice(price);
    }
}

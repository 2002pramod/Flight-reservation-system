package Airline.FlightReservation.Repositories;

import Airline.FlightReservation.Entities.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

@Repository
public interface FlightRepository extends JpaRepository<Flight,Long> {
    @Query("SELECT f FROM Flight f WHERE TRIM(LOWER(f.origin)) = TRIM(LOWER(:origin)) AND TRIM(LOWER(f.destination)) = TRIM(LOWER(:destination))")
    List<Flight> findByOriginAndDestinationIgnoreCase(@Param("origin") String origin, @Param("destination") String destination);


    Optional<Flight> findByFlightNumber(String flightNumber);

    Optional<Flight> findByPrice(double price);

}

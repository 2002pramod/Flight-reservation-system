package Airline.FlightReservation.Repositories;

import Airline.FlightReservation.Entities.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking,Long> {
    List<Booking> findByUserId(Long userId);

    @Query(value = "DELETE FROM Booking b where b.user.id = :userId")
    void deleteAllBookingsByUserId(@Param("userId") Long userId);

    List<Booking> findByFlightId_Id(Long flightId);
}

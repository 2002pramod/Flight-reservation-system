package Airline.FlightReservation.Controllers;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/home")
    public String userHome(HttpServletRequest request) {
        return "index";
    }

    @GetMapping("admindashboard")
    public String adminHome(HttpServletRequest request) {
        return "adminDashboard";
    }
}

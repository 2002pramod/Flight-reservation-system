package Airline.FlightReservation.Services;

import Airline.FlightReservation.Entities.Booking;
import Airline.FlightReservation.Entities.Flight;
import Airline.FlightReservation.Entities.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender javaMailSender;

    public void sendBookingConfirmation(Booking booking) throws RuntimeException {
        String subject="Booking Confirmation";
        String body = "<h1>Booking Confirmation</h1>"
                + "<p>Dear " + booking.getUser().getFirst_name() + " " + booking.getUser().getLast_name() + ",</p>"
                + "<p>Your booking for Flight <b>" + booking.getFlightNumber() + "</b> is <strong><span style='color:green;'>confirmed!</span><strong></p>"
                + "<p>Seat Number: <b>" + booking.getSeatNumber() + "</b></p>"
                + "<p>Amount Paid: <b>$" + booking.getFlight().getPrice() + "</b></p>"
                +"<p>Booking date: <b>"+booking.getBookingDate()+"</p>"
                + "<p>Thank you for booking with us! Have a nice journey.</p>";
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(booking.getUser().getEmail());
            helper.setSubject(subject);
            helper.setText(body, true);
            javaMailSender.send(message); // ← THIS sends the email
            System.out.println("Booking confirmation email sent successfully!");
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    public void sendBookingCancelation(Booking booking) {

        String subject="Booking Cancelation";
        String body = "<h1>Booking Cancellation Confirmation</h1>"
                + "<p>Dear " + booking.getUser().getFirst_name() + " " + booking.getUser().getLast_name() + ",</p>"
                + "<p>Your booking for the flight <strong>" + booking.getFlight().getFlightNumber() + "</strong> has been <span style='color:red;'><strong>successfully cancelled</strong></span> as per your request.</p>"
                + "<p>Here are the details of your cancelled booking:</p>"
                + "<ul>"
                + "<li><strong>Flight Number:</strong> " + booking.getFlightNumber() + "</li>"
                + "<li><strong>Origin:</strong> " + booking.getOrigin() + "</li>"
                + "<li><strong>Destination:</strong> " + booking.getDestination() + "</li>"
                + "<li><strong>Seat Number:</strong> " + booking.getSeatNumber() + "</li>"
                + "<li><strong>Booking Date:</strong> " + booking.getBookingDate() + "</li>"
                + "</ul>"
                + "<p>If this was done by mistake or you wish to rebook, feel free to contact our support team.</p>"
                + "<p>Thank you for using our service.<br>We hope to see you again soon!</p>";

        try {
            MimeMessage message=javaMailSender.createMimeMessage();
            MimeMessageHelper helper=new MimeMessageHelper(message,true);
            helper.setTo(booking.getUser().getEmail());
            helper.setSubject(subject);
            helper.setText(body,true);
            javaMailSender.send(message);
    }
        catch (MessagingException e) {
            throw new RuntimeException("Failed to send email",e);
        }

}

public void sendAccountOpeningEmail(User user) {
    String subject="Account Opening";
    String body = "<h1>Account Opening Confirmation</h1>"
            + "<p>Dear " + user.getFirst_name() + " " + user.getLast_name()+ ",</p>"
            + "<p>You have<span style='color:green;'><strong>successfully opened account </strong></span> in out Flight reservation application  </p>"
            + "<p>Thank you for considoring us</p>";
    try {
        MimeMessage message=javaMailSender.createMimeMessage();
        MimeMessageHelper helper=new MimeMessageHelper(message,true);
        helper.setTo(user.getEmail());
        helper.setSubject(subject);
        helper.setText(body,true);
        javaMailSender.send(message);
    }
    catch (MessagingException e) {
        throw new RuntimeException("Failed to send mail");
    }
    }

    public  void sendAccountDeletingEmail(User user) {
        String subject="Account Closing";
        String body = "<h1>Account Closing Confirmation</h1>"
                + "<p>Dear " + user.getFirst_name() + " " + user.getLast_name()+ ",</p>"
                + "<p>You have<span style='color:red;'><strong>successfully Closed </strong></span> account in out Flight reservation application  </p>"
                + "<p>Exiceted to meet you again!Bye</p>";

        try {
            MimeMessage message=javaMailSender.createMimeMessage();
            MimeMessageHelper helper=new MimeMessageHelper(message,true);
            helper.setTo(user.getEmail());
            helper.setSubject(subject);
            helper.setText(body,true);
            javaMailSender.send(message);
        }
        catch (MessagingException e) {
            throw new RuntimeException("Failed to send mail");
        }
    }
}


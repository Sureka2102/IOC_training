import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        BookingService bookingService = new BookingService();

        Movie movie = new Movie("M1", "The Example", "Adventure", 125);
        bookingService.addMovie(movie);
        Customer customer = new Customer("C1", "Alex", "alex@example.com");
        bookingService.addCustomer(customer);
        bookingService.addCustomer(new Customer("C2", "Jordan", "jordan@example.com"));

        Theatre theatre = new Theatre("T1", "Grand Cinema", "10 Main Street");
        Screen screen = new Screen("SC1", "Screen 1");
        screen.addSeat(new Seat("A1", SeatType.STANDARD));
        screen.addSeat(new Seat("A2", SeatType.PREMIUM));
        screen.addSeat(new Seat("A3", SeatType.STANDARD));
        theatre.addScreen(screen);
        bookingService.addTheatre(theatre);

        Show show = new Show(
                "SH1",
                movie,
                screen,
                LocalDateTime.now().plusDays(1),
                new BigDecimal("12.00"));
        bookingService.addShow(show);

        System.out.println("Movies:");
        for (Movie availableMovie : bookingService.getMovies()) {
            System.out.println(" - " + availableMovie);
        }

        List<Show> availableShows = bookingService.getAvailableShows(movie.getId());
        System.out.println("\nAvailable shows for " + movie.getTitle() + ":");
        for (Show availableShow : availableShows) {
            System.out.println(" - " + availableShow.getId() + " at " + availableShow.getShowTime()
                    + " | " + theatre.getName() + ", " + screen.getName()
                    + " | base ticket price $" + availableShow.getTicketPrice());
        }

        System.out.println("\nAvailable seats: " + bookingService.getAvailableSeats(show.getId()));
        try {
            bookingService.bookTickets(
                    customer.getId(),
                    show.getId(),
                    Arrays.asList("Z99"),
                    new CashPayment(new BigDecimal("12.00")));
        } catch (IllegalArgumentException exception) {
            System.out.println("Expected invalid-seat rejection: " + exception.getMessage());
        }

        BigDecimal total = show.calculateTotalPrice(Arrays.asList(
                screen.getSeat("A1"), screen.getSeat("A2")));
        Payment payment = new CardPayment(total, "4242");
        Booking booking = bookingService.bookTickets(
                customer.getId(), show.getId(), Arrays.asList("A1", "A2"), payment);

        System.out.println("\nBooking confirmed:");
        printBooking(booking);
        System.out.println("Available seats after booking: " + bookingService.getAvailableSeats(show.getId()));

        try {
            bookingService.bookTickets(
                    "C2",
                    show.getId(),
                    Arrays.asList("A1"),
                    new CashPayment(new BigDecimal("12.00")));
        } catch (IllegalStateException exception) {
            System.out.println("\nExpected unavailable-seat rejection: " + exception.getMessage());
        }

        bookingService.cancelBooking(booking.getId());
        System.out.println("\nBooking after cancellation:");
        printBooking(booking);
        System.out.println("Available seats after cancellation: " + bookingService.getAvailableSeats(show.getId()));
    }

    private static void printBooking(Booking booking) {
        System.out.println("Booking ID: " + booking.getId());
        System.out.println("Customer: " + booking.getCustomer().getName());
        System.out.println("Movie: " + booking.getShow().getMovie().getTitle());
        System.out.println("Show time: " + booking.getShow().getShowTime());
        System.out.println("Seats: " + booking.getSeats());
        System.out.println("Total: $" + booking.getTotalPrice());
        System.out.println("Status: " + booking.getStatus());
        System.out.println("Payment: " + booking.getPayment().getMethod()
                + ", $" + booking.getPayment().getAmount()
                + ", " + booking.getPayment().getStatus());
    }
}

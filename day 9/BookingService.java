import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BookingService {
    private final Map<String, Movie> movies = new HashMap<String, Movie>();
    private final Map<String, Theatre> theatres = new HashMap<String, Theatre>();
    private final Map<String, Show> shows = new HashMap<String, Show>();
    private final Map<String, Customer> customers = new HashMap<String, Customer>();
    private final Map<String, Booking> bookings = new HashMap<String, Booking>();

    public void addMovie(Movie movie) {
        if (movie == null || movies.putIfAbsent(movie.getId(), movie) != null) {
            throw new IllegalArgumentException("Movie must be provided and have a unique ID.");
        }
    }

    public void addTheatre(Theatre theatre) {
        if (theatre == null || theatres.putIfAbsent(theatre.getId(), theatre) != null) {
            throw new IllegalArgumentException("Theatre must be provided and have a unique ID.");
        }
    }

    public void addCustomer(Customer customer) {
        if (customer == null || customers.putIfAbsent(customer.getId(), customer) != null) {
            throw new IllegalArgumentException("Customer must be provided and have a unique ID.");
        }
    }

    public void addShow(Show show) {
        if (show == null) {
            throw new IllegalArgumentException("Show is required.");
        }
        if (!movies.containsKey(show.getMovie().getId())) {
            throw new IllegalArgumentException("Add the show's movie to the catalogue first.");
        }
        if (!isScreenRegistered(show.getScreen())) {
            throw new IllegalArgumentException("Add the show's screen to a registered theatre first.");
        }
        if (shows.putIfAbsent(show.getId(), show) != null) {
            throw new IllegalArgumentException("Show must have a unique ID.");
        }
    }

    public List<Movie> getMovies() {
        return Collections.unmodifiableList(new ArrayList<Movie>(movies.values()));
    }

    public List<Show> getAvailableShows(String movieId) {
        if (!movies.containsKey(movieId)) {
            throw new IllegalArgumentException("Unknown movie ID: " + movieId);
        }
        ArrayList<Show> matchingShows = new ArrayList<Show>();
        for (Show show : shows.values()) {
            if (show.getMovie().getId().equals(movieId) && show.getShowTime().isAfter(java.time.LocalDateTime.now())) {
                matchingShows.add(show);
            }
        }
        return Collections.unmodifiableList(matchingShows);
    }

    public List<Seat> getAvailableSeats(String showId) {
        return getShow(showId).getAvailableSeats();
    }

    public Booking bookTickets(String customerId, String showId, List<String> seatNumbers, Payment payment) {
        Customer customer = getCustomer(customerId);
        Show show = getShow(showId);
        if (seatNumbers == null || seatNumbers.isEmpty()) {
            throw new IllegalArgumentException("Select at least one seat.");
        }
        if (payment == null) {
            throw new IllegalArgumentException("Payment is required.");
        }

        ArrayList<Seat> selectedSeats = new ArrayList<Seat>();
        Set<String> uniqueSeatNumbers = new HashSet<String>();
        for (String seatNumber : seatNumbers) {
            if (seatNumber == null || !uniqueSeatNumbers.add(seatNumber)) {
                throw new IllegalArgumentException("Seat selection contains a duplicate or invalid seat.");
            }
            Seat seat = show.getScreen().getSeat(seatNumber);
            if (seat == null) {
                throw new IllegalArgumentException("Seat does not exist: " + seatNumber);
            }
            selectedSeats.add(seat);
        }

        BigDecimal totalPrice = show.calculateTotalPrice(selectedSeats);
        if (payment.getAmount().compareTo(totalPrice) != 0) {
            throw new IllegalArgumentException("Payment amount does not match the ticket total of " + totalPrice + ".");
        }

        synchronized (show) {
            if (!show.reserveSeats(selectedSeats)) {
                throw new IllegalStateException("One or more selected seats are no longer available.");
            }
            if (!payment.processPayment()) {
                show.releaseSeats(selectedSeats);
                throw new IllegalStateException("Payment could not be completed.");
            }
            Booking booking = new Booking(customer, show, selectedSeats, totalPrice, payment);
            bookings.put(booking.getId(), booking);
            return booking;
        }
    }

    public void cancelBooking(String bookingId) {
        Booking booking = getBooking(bookingId);
        synchronized (booking.getShow()) {
            if (booking.getStatus() != BookingStatus.CONFIRMED) {
                throw new IllegalStateException("Booking is already cancelled.");
            }
            if (!booking.getPayment().refund()) {
                throw new IllegalStateException("Payment could not be refunded; booking was not cancelled.");
            }
            booking.getShow().releaseSeats(booking.getSeats());
            booking.markCancelled();
        }
    }

    public Booking getBooking(String bookingId) {
        Booking booking = bookings.get(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Unknown booking ID: " + bookingId);
        }
        return booking;
    }

    private Show getShow(String showId) {
        Show show = shows.get(showId);
        if (show == null) {
            throw new IllegalArgumentException("Unknown show ID: " + showId);
        }
        return show;
    }

    private Customer getCustomer(String customerId) {
        Customer customer = customers.get(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Unknown customer ID: " + customerId);
        }
        return customer;
    }

    private boolean isScreenRegistered(Screen target) {
        for (Theatre theatre : theatres.values()) {
            for (Screen screen : theatre.getScreens()) {
                if (screen == target) {
                    return true;
                }
            }
        }
        return false;
    }
}

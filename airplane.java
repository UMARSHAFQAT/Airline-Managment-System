package airlinemanagmentsystem;

import java.util.*;
import java.io.*;

// ===== airlinemanagmentsystem.User class =====
abstract class User {
    protected String id, name, email, password;

    public User(String id, String name, String email, String password) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public boolean login(String email, String password) {
        return this.email.equals(email) && this.password.equals(password);
    }

    public String getName() {
        return name;
    }

    public abstract void displayMenu();
}

// ===== airlinemanagmentsystem.Passenger class =====
class Passenger extends User {

    public Passenger(String id, String name, String email, String password) {
        super(id, name, email, password);
    }

    @Override
    public void displayMenu() {
        System.out.println("===== airlinemanagmentsystem.Passenger Menu =====");
        System.out.println("1. View Flights");
        System.out.println("2. Book airlinemanagmentsystem.Flight");
        System.out.println("3. Cancel Booking");
        System.out.println("4. View My Bookings");
        System.out.println("5. Logout");
    }
}

// ===== airlinemanagmentsystem.Admin class =====
class Admin extends User {

    public Admin(String id, String name, String email, String password) {
        super(id, name, email, password);
    }

    @Override
    public void displayMenu() {
        System.out.println("===== airlinemanagmentsystem.Admin Menu =====");
        System.out.println("1. Add airlinemanagmentsystem.Flight");
        System.out.println("2. Update airlinemanagmentsystem.Flight (Coming Soon)");
        System.out.println("3. Remove airlinemanagmentsystem.Flight");
        System.out.println("4. View Flights");
        System.out.println("5. View Revenue (Coming Soon)");
        System.out.println("6. Logout");
    }
}

// ===== airlinemanagmentsystem.Flight class =====
class Flight {
    private String flightId, origin, destination, date;
    private int totalSeats, availableSeats;
    private double price;

    public Flight(String flightId, String origin, String destination,
                  String date, int totalSeats, int availableSeats, double price) {
        this.flightId = flightId;
        this.origin = origin;
        this.destination = destination;
        this.date = date;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.price = price;
    }

    public String getFlightId() { return flightId; }
    public int getAvailableSeats() { return availableSeats; }

    public boolean bookSeat() {
        if (availableSeats > 0) {
            availableSeats--;
            return true;
        }
        return false;
    }

    public void cancelSeat() {
        if (availableSeats < totalSeats) availableSeats++;
    }

    public String toFileString() {
        return flightId + "," + origin + "," + destination + "," + date + "," +
                totalSeats + "," + availableSeats + "," + price;
    }

    public void displayFlight() {
        System.out.println(flightId + " | " + origin + " -> " + destination +
                " | Date: " + date + " | Seats: " + availableSeats + "/" + totalSeats +
                " | Price: " + price);
    }
}

// ===== airlinemanagmentsystem.FileManager class =====
class FileManager {
    private static final String FLIGHT_FILE = "flights.txt";

    public static void saveFlights(List<Flight> flights) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FLIGHT_FILE))) {
            for (Flight flight : flights) {
                writer.write(flight.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving flights to file.");
        }
    }

    public static List<Flight> loadFlights() {
        List<Flight> flights = new ArrayList<>();
        File file = new File(FLIGHT_FILE);
        if (!file.exists()) return flights;

        try (BufferedReader reader = new BufferedReader(new FileReader(FLIGHT_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                Flight flight = new Flight(
                        data[0], data[1], data[2], data[3],
                        Integer.parseInt(data[4]),
                        Integer.parseInt(data[5]),
                        Double.parseDouble(data[6])
                );
                flights.add(flight);
            }
        } catch (IOException e) {
            System.out.println("Error loading flights from file.");
        }
        return flights;
    }
}

// ===== airlinemanagmentsystem.AirlineService class =====
class AirlineService {
    private List<Flight> flights;
    private List<User> users;
    private Scanner scanner;

    public AirlineService() {
        flights = FileManager.loadFlights();
        users = new ArrayList<>();
        scanner = new Scanner(System.in);

        // Default admin
        users.add(new Admin("A001", "airlinemanagmentsystem.Admin", "admin@airline.com", "1234"));
    }

    // Login
    public User login(String email, String password) {
        for (User user : users) {
            if (user.login(email, password)) return user;
        }
        return null;
    }

    // Register airlinemanagmentsystem.Passenger
    public void registerPassenger(String id, String name, String email, String password) {
        users.add(new Passenger(id, name, email, password));
        System.out.println("airlinemanagmentsystem.Passenger registered successfully!");
    }

    // Flights
    public void displayFlights() {
        if (flights.isEmpty()) {
            System.out.println("No flights available.");
            return;
        }
        System.out.println("Available Flights:");
        for (Flight f : flights) f.displayFlight();
    }

    public void addFlight(Flight flight) {
        flights.add(flight);
        FileManager.saveFlights(flights);
        System.out.println("airlinemanagmentsystem.Flight added successfully!");
    }

    public void removeFlight(String flightId) {
        flights.removeIf(f -> f.getFlightId().equals(flightId));
        FileManager.saveFlights(flights);
        System.out.println("airlinemanagmentsystem.Flight removed successfully!");
    }

    // Booking for passenger
    public void bookFlight(Passenger passenger) {
        displayFlights();
        if (flights.isEmpty()) return;

        System.out.print("Enter airlinemanagmentsystem.Flight ID to book: ");
        String flightId = scanner.nextLine();

        Flight selectedFlight = null;
        for (Flight f : flights) {
            if (f.getFlightId().equals(flightId)) {
                selectedFlight = f;
                break;
            }
        }

        if (selectedFlight == null) {
            System.out.println("airlinemanagmentsystem.Flight not found!");
            return;
        }

        if (selectedFlight.bookSeat()) {
            FileManager.saveFlights(flights);
            System.out.println("Booking successful for " + passenger.getName() +
                    " on flight " + selectedFlight.getFlightId());
        } else {
            System.out.println("Sorry, no seats available on this flight.");
        }
    }

    public void cancelBooking(Passenger passenger) {
        displayFlights();
        if (flights.isEmpty()) return;

        System.out.print("Enter airlinemanagmentsystem.Flight ID to cancel: ");
        String flightId = scanner.nextLine();

        Flight selectedFlight = null;
        for (Flight f : flights) {
            if (f.getFlightId().equals(flightId)) {
                selectedFlight = f;
                break;
            }
        }

        if (selectedFlight == null) {
            System.out.println("airlinemanagmentsystem.Flight not found!");
            return;
        }

        selectedFlight.cancelSeat();
        FileManager.saveFlights(flights);
        System.out.println("Booking cancelled for " + passenger.getName() +
                " on flight " + selectedFlight.getFlightId());
    }
}

// ===== Main class =====
public class airplane {
    public static void main(String[] args) {
        AirlineService service = new AirlineService();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("===== Airline Management System =====");
            System.out.println("1. Login");
            System.out.println("2. Register as airlinemanagmentsystem.Passenger");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    System.out.print("Enter email: ");
                    String email = scanner.nextLine();
                    System.out.print("Enter password: ");
                    String password = scanner.nextLine();

                    User user = service.login(email, password);

                    if (user == null) {
                        System.out.println("Invalid credentials!");
                        break;
                    }

                    boolean logout = false;
                    while (!logout) {
                        user.displayMenu();
                        System.out.print("Choose option: ");
                        String option = scanner.nextLine();

                        // airlinemanagmentsystem.Passenger
                        if (user instanceof Passenger passenger) {
                            switch (option) {
                                case "1" -> service.displayFlights();
                                case "2" -> service.bookFlight(passenger);
                                case "3" -> service.cancelBooking(passenger);
                                case "4" -> System.out.println("View Bookings feature coming soon!");
                                case "5" -> logout = true;
                                default -> System.out.println("Invalid option!");
                            }
                        }
                        // airlinemanagmentsystem.Admin
                        else {
                            switch (option) {
                                case "1" -> { // Add flight
                                    System.out.print("airlinemanagmentsystem.Flight ID: "); String id = scanner.nextLine();
                                    System.out.print("Origin: "); String origin = scanner.nextLine();
                                    System.out.print("Destination: "); String dest = scanner.nextLine();
                                    System.out.print("Date (YYYY-MM-DD): "); String date = scanner.nextLine();
                                    System.out.print("Total Seats: "); int seats = Integer.parseInt(scanner.nextLine());
                                    System.out.print("Price: "); double price = Double.parseDouble(scanner.nextLine());

                                    service.addFlight(new Flight(id, origin, dest, date, seats, seats, price));
                                }
                                case "2" -> System.out.println("Update airlinemanagmentsystem.Flight feature coming soon!");
                                case "3" -> {
                                    System.out.print("Enter airlinemanagmentsystem.Flight ID to remove: ");
                                    String fid = scanner.nextLine();
                                    service.removeFlight(fid);
                                }
                                case "4" -> service.displayFlights();
                                case "5" -> System.out.println("Revenue feature coming soon!");
                                case "6" -> logout = true;
                                default -> System.out.println("Invalid option!");
                            }
                        }
                    }
                    break;

                case "2": // Register passenger
                    System.out.print("Enter ID: "); String id = scanner.nextLine();
                    System.out.print("Name: "); String name = scanner.nextLine();
                    System.out.print("Email: "); String mail = scanner.nextLine();
                    System.out.print("Password: "); String pass = scanner.nextLine();

                    service.registerPassenger(id, name, mail, pass);
                    break;

                case "3": // Exit
                    System.out.println("Goodbye!");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}

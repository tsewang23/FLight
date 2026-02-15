import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

// Interface for Booking operations
interface BookingOperations {
    void bookFlight() throws IOException;
    void viewBookings() throws IOException;
}

// Base class for Passenger
class Passenger {
    private String name;
    private int age;

    public Passenger(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public String getName() { return name; }
    public int getAge() { return age; }
}

// FlightBooking class extending Passenger
class FlightBooking extends Passenger {
    private static int idCounter = 1000;
    private int bookingID;
    private String flightName;
    private String flightClass;
    private double price;
    private String date;

    // Constructor
    public FlightBooking(String name, int age, String flightName, String flightClass, double price) {
        super(name, age);
        this.bookingID = ++idCounter;
        this.flightName = flightName;
        this.flightClass = flightClass;
        this.price = price;
        this.date = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
    }

    public int getBookingID() { return bookingID; }
    public String getFlightName() { return flightName; }
    public String getFlightClass() { return flightClass; }
    public double getPrice() { return price; }
    public String getDate() { return date; }

    // Method overriding - display booking
    public void displayBooking() {
        System.out.println("Booking ID: " + bookingID);
        System.out.println("Passenger Name: " + getName());
        System.out.println("Age: " + getAge());
        System.out.println("Flight Name: " + flightName);
        System.out.println("Class: " + flightClass);
        System.out.println("Price: $" + price);
        System.out.println("Booking Date: " + date);
        System.out.println("---------------------------");
    }

    // Method overloading - concise display
    public void displayBooking(boolean concise) {
        if (concise) {
            System.out.println("ID:" + bookingID + ", Name:" + getName() +
                    ", Flight:" + flightName + ", Class:" + flightClass + ", Price:$" + price);
        } else {
            displayBooking();
        }
    }
}

// Manager class implementing BookingOperations
class BookingManager implements BookingOperations {
    private List<FlightBooking> bookings = new ArrayList<>();
    private final String FILE_NAME = "bookings.txt";
    private final String[] flights = {"FlightA", "FlightB", "FlightC", "FlightD"};

    private final double ECONOMY_PRICE = 200.0;
    private final double BUSINESS_PRICE = 500.0;

    private Random random = new Random();

    @Override
    public void bookFlight() throws IOException {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter passenger name: ");
        String name = sc.nextLine();

        int age = 0;
        while (true) {
            try {
                System.out.print("Enter passenger age: ");
                age = Integer.parseInt(sc.nextLine());
                if (age <= 0) throw new NumberFormatException();
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid age. Please enter a valid number.");
            }
        }

        // Assign flight name randomly
        String flightName = flights[random.nextInt(flights.length)];

        // Choose class
        String flightClass = "";
        double price = 0.0;
        while (true) {
            System.out.print("Choose class (1. Economy, 2. Business): ");
            String choice = sc.nextLine();
            if (choice.equals("1")) {
                flightClass = "Economy";
                price = ECONOMY_PRICE;
                break;
            } else if (choice.equals("2")) {
                flightClass = "Business";
                price = BUSINESS_PRICE;
                break;
            } else {
                System.out.println("Invalid choice. Enter 1 or 2.");
            }
        }

        FlightBooking booking = new FlightBooking(name, age, flightName, flightClass, price);
        bookings.add(booking);

        // Save to file
        saveBookingToFile(booking);

        System.out.println("Flight booked successfully!");
        booking.displayBooking(true);
    }

    @Override
    public void viewBookings() throws IOException {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            System.out.println("No bookings found.");
            return;
        }

        BufferedReader br = new BufferedReader(new FileReader(FILE_NAME));
        String line;
        System.out.println("\n--- All Bookings ---");
        while ((line = br.readLine()) != null) {
            System.out.println(line);
        }
        System.out.println("-------------------");
        br.close();
    }

    private void saveBookingToFile(FlightBooking booking) throws IOException {
        FileWriter fw = new FileWriter(FILE_NAME, true);
        BufferedWriter bw = new BufferedWriter(fw);
        bw.write(booking.getBookingID() + "," + booking.getName() + "," + booking.getAge() + "," +
                booking.getFlightName() + "," + booking.getFlightClass() + "," + booking.getPrice() + "," + booking.getDate());
        bw.newLine();
        bw.close();
    }
}

// Optional: Multithreading for booking simulation
class BookingThread extends Thread {
    private BookingManager manager;

    public BookingThread(BookingManager manager) {
        this.manager = manager;
    }

    @Override
    public void run() {
        try {
            manager.bookFlight();
        } catch (IOException e) {
            System.out.println("Error in booking thread: " + e.getMessage());
        }
    }
}

// Main class
public class Main {
    public static void main(String[] args) throws IOException {
        BookingManager manager = new BookingManager();
        Scanner sc = new Scanner(System.in);
        int choice;

        while (true) {
            System.out.println("\n=== Flight Booking System ===");
            System.out.println("1. Book Flight");
            System.out.println("2. View Bookings");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    Thread t = new BookingThread(manager); // booking in a separate thread
                    t.start();
                    try { t.join(); } catch (InterruptedException e) { }
                    break;
                case 2:
                    manager.viewBookings();
                    break;
                case 3:
                    System.out.println("Exiting system. Goodbye!");
                    System.exit(0);
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}

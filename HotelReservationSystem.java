import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

class Room implements Serializable {
    private static final long serialVersionUID = 1L;
    int roomNumber;
    String type;
    double price;
    boolean isBooked;

    public Room(int roomNumber, String type, double price) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.price = price;
        this.isBooked = false;
    }

    public void setBooked(boolean booked) {
        this.isBooked = booked;
    }

    public boolean isBooked() {
        return isBooked;
    }

    @Override
    public String toString() {
        return "Room " + roomNumber + " (" + type + ") - ₹" + price + (isBooked ? " [Booked]" : " [Available]");
    }
}

class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;
    String customerName;
    int roomNumber;
    LocalDate checkInDate;
    LocalDate checkOutDate;

    public Reservation(String customerName, int roomNumber, LocalDate checkIn, LocalDate checkOut) {
        this.customerName = customerName;
        this.roomNumber = roomNumber;
        this.checkInDate = checkIn;
        this.checkOutDate = checkOut;
    }

    @Override
    public String toString() {
        return "Customer: " + customerName + " | Room: " + roomNumber +
                " | Check-in: " + checkInDate + " | Check-out: " + checkOutDate;
    }
}

public class HotelReservationSystem {
    private static final String ROOMS_FILE = "rooms.dat";
    private static final String RESERVATIONS_FILE = "reservations.dat";

    private List<Room> rooms = new ArrayList<Room>();
    private List<Reservation> reservations = new ArrayList<Reservation>();
    private Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        HotelReservationSystem system = new HotelReservationSystem();
        system.loadData();
        system.mainMenu();
        system.saveData();
    }

    private void mainMenu() {
        while (true) {
            System.out.println("\n===== HOTEL RESERVATION SYSTEM =====");
            System.out.println("1. View Available Rooms");
            System.out.println("2. Book a Room");
            System.out.println("3. Cancel a Reservation");
            System.out.println("4. Search Booking by Customer Name");
            System.out.println("5. View All Reservations");
            System.out.println("6. Admin Panel");
            System.out.println("7. Exit");
            System.out.print("Choose an option: ");

            int choice = getValidInt();

            switch (choice) {
                case 1:
                    viewAvailableRooms();
                    break;
                case 2:
                    bookRoom();
                    break;
                case 3:
                    cancelReservation();
                    break;
                case 4:
                    searchBooking();
                    break;
                case 5:
                    viewAllReservations();
                    break;
                case 6:
                    adminPanel();
                    break;
                case 7:
                    System.out.println("Exiting... Data saved successfully!");
                    return;
                default:
                    System.out.println("Invalid choice. Please enter 1–7.");
            }
        }
    }

    private void viewAvailableRooms() {
        List<Room> availableRooms = new ArrayList<Room>();
        for (Room r : rooms) {
            if (!r.isBooked()) {
                availableRooms.add(r);
            }
        }

        if (availableRooms.isEmpty()) {
            System.out.println("No available rooms right now.");
            return;
        }

        System.out.println("\nSort rooms by:");
        System.out.println("1. Room Number");
        System.out.println("2. Price");
        System.out.println("3. Room Type");
        System.out.print("Choose an option: ");
        int sortChoice = getValidInt();

        switch (sortChoice) {
            case 2:
                Collections.sort(availableRooms, new Comparator<Room>() {
                    public int compare(Room r1, Room r2) {
                        return Double.compare(r1.price, r2.price);
                    }
                });
                break;
            case 3:
                Collections.sort(availableRooms, new Comparator<Room>() {
                    public int compare(Room r1, Room r2) {
                        return r1.type.compareTo(r2.type);
                    }
                });
                break;
            default:
                Collections.sort(availableRooms, new Comparator<Room>() {
                    public int compare(Room r1, Room r2) {
                        return r1.roomNumber - r2.roomNumber;
                    }
                });
        }

        System.out.println("\n--- Available Rooms ---");
        for (Room r : availableRooms) {
            System.out.println(r);
        }
    }

    private void bookRoom() {
        System.out.print("Enter your name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty!");
            return;
        }

        viewAvailableRooms();
        System.out.print("\nEnter room number to book: ");
        int roomNum = getValidInt();

        Room room = findRoom(roomNum);
        if (room == null || room.isBooked()) {
            System.out.println("Invalid room number or the room is already booked!");
            return;
        }

        LocalDate checkIn = getValidDate("Enter check-in date (YYYY-MM-DD): ");
        LocalDate checkOut = getValidDate("Enter check-out date (YYYY-MM-DD): ");

        if (checkOut.isBefore(checkIn)) {
            System.out.println("Error: Check-out date cannot be before check-in date!");
            return;
        }

        reservations.add(new Reservation(name, roomNum, checkIn, checkOut));
        room.setBooked(true);
        System.out.println("Room booked successfully!");
    }

    private void cancelReservation() {
        System.out.print("Enter customer name to cancel: ");
        String name = sc.nextLine().trim();

        Reservation toCancel = null;
        for (Reservation r : reservations) {
            if (r.customerName.equalsIgnoreCase(name)) {
                toCancel = r;
                break;
            }
        }

        if (toCancel != null) {
            reservations.remove(toCancel);
            Room room = findRoom(toCancel.roomNumber);
            if (room != null)
                room.setBooked(false);
            System.out.println("Reservation cancelled successfully!");
        } else {
            System.out.println("No reservation found for that name.");
        }
    }

    private void searchBooking() {
        System.out.print("Enter customer name to search: ");
        String name = sc.nextLine().trim();

        boolean found = false;
        for (Reservation r : reservations) {
            if (r.customerName.equalsIgnoreCase(name)) {
                System.out.println(r);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No reservations found for that customer.");
        }
    }

    private void viewAllReservations() {
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
            return;
        }
        System.out.println("\n--- All Reservations ---");
        for (Reservation r : reservations) {
            System.out.println(r);
        }
    }

    private void adminPanel() {
        System.out.print("Enter admin password: ");
        String pass = sc.nextLine();
        if (!pass.equals("admin123")) {
            System.out.println("Incorrect password!");
            return;
        }

        while (true) {
            System.out.println("\n--- Admin Panel ---");
            System.out.println("1. Add Room");
            System.out.println("2. Remove Room");
            System.out.println("3. View All Rooms");
            System.out.println("4. Generate Booking Report");
            System.out.println("5. Reset Default Rooms");
            System.out.println("6. Back to Main Menu");
            System.out.print("Choose an option: ");
            int choice = getValidInt();

            switch (choice) {
                case 1:
                    addRoom();
                    break;
                case 2:
                    removeRoom();
                    break;
                case 3:
                    viewAllRooms();
                    break;
                case 4:
                    generateReport();
                    break;
                case 5:
                    resetDefaultRooms();
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Invalid choice! Enter between 1–6.");
            }
        }
    }

    private void addRoom() {
        System.out.print("Enter room number: ");
        int num = getValidInt();
        System.out.print("Enter room type (Single/Double/Suite): ");
        String type = sc.nextLine().trim();
        System.out.print("Enter room price: ");
        double price = getValidDouble();

        rooms.add(new Room(num, type, price));
        System.out.println("Room added successfully!");
    }

    private void removeRoom() {
        System.out.print("Enter room number to remove: ");
        int num = getValidInt();
        boolean removed = false;
        Iterator<Room> it = rooms.iterator();
        while (it.hasNext()) {
            Room r = it.next();
            if (r.roomNumber == num) {
                it.remove();
                removed = true;
                break;
            }
        }
        if (removed)
            System.out.println("Room removed successfully!");
        else
            System.out.println("No room found with that number.");
    }

    private void viewAllRooms() {
        if (rooms.isEmpty()) {
            System.out.println("No rooms available.");
            return;
        }
        for (Room r : rooms) {
            System.out.println(r);
        }
    }

    private void generateReport() {
        int booked = 0;
        for (Room r : rooms) {
            if (r.isBooked())
                booked++;
        }
        System.out.println("\n--- Booking Report ---");
        System.out.println("Total rooms: " + rooms.size());
        System.out.println("Booked rooms: " + booked);
        System.out.println("Available rooms: " + (rooms.size() - booked));
        System.out.println("Total reservations: " + reservations.size());
    }

    private void resetDefaultRooms() {
        loadDefaultRooms();
        System.out.println("Default rooms reset successfully!");
    }

    private Room findRoom(int roomNumber) {
        for (Room r : rooms) {
            if (r.roomNumber == roomNumber)
                return r;
        }
        return null;
    }

    private int getValidInt() {
        while (true) {
            try {
                String input = sc.nextLine();
                return Integer.parseInt(input.trim());
            } catch (Exception e) {
                System.out.print("Invalid number. Try again: ");
            }
        }
    }

    private double getValidDouble() {
        while (true) {
            try {
                String input = sc.nextLine();
                return Double.parseDouble(input.trim());
            } catch (Exception e) {
                System.out.print("Invalid input. Try again: ");
            }
        }
    }

    private LocalDate getValidDate(String message) {
        while (true) {
            System.out.print(message);
            try {
                return LocalDate.parse(sc.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Use YYYY-MM-DD.");
            }
        }
    }

    private void saveData() {
        try {
            ObjectOutputStream oos1 = new ObjectOutputStream(new FileOutputStream(ROOMS_FILE));
            ObjectOutputStream oos2 = new ObjectOutputStream(new FileOutputStream(RESERVATIONS_FILE));
            oos1.writeObject(rooms);
            oos2.writeObject(reservations);
            oos1.close();
            oos2.close();
        } catch (Exception e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private void loadData() {
        try {
            ObjectInputStream ois1 = new ObjectInputStream(new FileInputStream(ROOMS_FILE));
            ObjectInputStream ois2 = new ObjectInputStream(new FileInputStream(RESERVATIONS_FILE));
            rooms = (List<Room>) ois1.readObject();
            reservations = (List<Reservation>) ois2.readObject();
            ois1.close();
            ois2.close();
            if (rooms.isEmpty())
                loadDefaultRooms();
        } catch (Exception e) {
            loadDefaultRooms();
        }
    }

    private void loadDefaultRooms() {
        rooms = new ArrayList<Room>();
        rooms.add(new Room(101, "Single", 1200));
        rooms.add(new Room(102, "Double", 2000));
        rooms.add(new Room(103, "Suite", 3500));
        rooms.add(new Room(104, "Single", 1500));
        rooms.add(new Room(105, "Double", 2200));
        rooms.add(new Room(106, "Suite", 4000));
        System.out.println("Default rooms loaded.");
    }
}


import java.util.Scanner;

public class HotelBooking {

    static Scanner sc = new Scanner(System.in);

    static int[] bookingId = new int[100];
    static String[] customerName = new String[100];
    static String[] roomType = new String[100];
    static int[] days = new int[100];
    static double[] totalCost = new double[100];

    static int count = 0;
    static int nextId = 101;

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== HOTEL BOOKING MANAGEMENT =====");
            System.out.println("1. Add Booking");
            System.out.println("2. View Bookings");
            System.out.println("3. Search Booking");
            System.out.println("4. Cancel Booking");
            System.out.println("5. Calculate Total Cost");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    addBooking();
                    break;
                case 2:
                    viewBookings();
                    break;
                case 3:
                    searchBooking();
                    break;
                case 4:
                    cancelBooking();
                    break;
                case 5:
                    calculateCost();
                    break;
                case 6:
                    System.out.println("Thank you!");
                    break;
                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 6);
    }

    static void addBooking() {

        if (count == 100) {
            System.out.println("Booking limit reached!");
            return;
        }

        bookingId[count] = nextId++;

        System.out.print("Enter Customer Name: ");
        customerName[count] = sc.nextLine();

        System.out.println("1. Single - Rs.1000");
        System.out.println("2. Double - Rs.2000");
        System.out.println("3. Deluxe - Rs.3000");
        System.out.println("4. Suite - Rs.5000");

        System.out.print("Select Room: ");
        int room = sc.nextInt();

        int price;

        switch (room) {
            case 1:
                roomType[count] = "Single";
                price = 1000;
                break;
            case 2:
                roomType[count] = "Double";
                price = 2000;
                break;
            case 3:
                roomType[count] = "Deluxe";
                price = 3000;
                break;
            case 4:
                roomType[count] = "Suite";
                price = 5000;
                break;
            default:
                System.out.println("Invalid room type!");
                return;
        }

        System.out.print("Enter Number of Days: ");
        days[count] = sc.nextInt();

        if (days[count] <= 0) {
            System.out.println("Invalid number of days!");
            return;
        }

        totalCost[count] = price * days[count];

        System.out.println("\nBooking Successful!");
        System.out.println("Booking ID: " + bookingId[count]);
        System.out.println("Total Cost: Rs." + totalCost[count]);

        count++;
    }

    static void viewBookings() {

        if (count == 0) {
            System.out.println("No bookings available!");
            return;
        }

        for (int i = 0; i < count; i++) {
            System.out.println("\nBooking ID: " + bookingId[i]);
            System.out.println("Customer: " + customerName[i]);
            System.out.println("Room: " + roomType[i]);
            System.out.println("Days: " + days[i]);
            System.out.println("Total: Rs." + totalCost[i]);
        }
    }

    static void searchBooking() {

        System.out.print("Enter Booking ID: ");
        int id = sc.nextInt();

        for (int i = 0; i < count; i++) {
            if (bookingId[i] == id) {
                System.out.println("Customer: " + customerName[i]);
                System.out.println("Room: " + roomType[i]);
                System.out.println("Days: " + days[i]);
                System.out.println("Total: Rs." + totalCost[i]);
                return;
            }
        }

        System.out.println("Booking not found!");
    }

    static void cancelBooking() {

        System.out.print("Enter Booking ID to Cancel: ");
        int id = sc.nextInt();

        for (int i = 0; i < count; i++) {
            if (bookingId[i] == id) {

                for (int j = i; j < count - 1; j++) {
                    bookingId[j] = bookingId[j + 1];
                    customerName[j] = customerName[j + 1];
                    roomType[j] = roomType[j + 1];
                    days[j] = days[j + 1];
                    totalCost[j] = totalCost[j + 1];
                }

                count--;
                System.out.println("Booking Cancelled Successfully!");
                return;
            }
        }

        System.out.println("Booking not found!");
    }

    static void calculateCost() {

        System.out.print("Enter Booking ID: ");
        int id = sc.nextInt();

        for (int i = 0; i < count; i++) {
            if (bookingId[i] == id) {
                System.out.println("Total Cost: Rs." + totalCost[i]);
                return;
            }
        }

        System.out.println("Booking not found!");
    }
}

package org.example;

import org.example.entities.Train;
import org.example.entities.User;
import org.example.services.UserBookingService;
import org.example.util.UserServiceUtil;

import java.io.*;
import java.util.*;

public class App {

    private static final BufferedReader reader =
            new BufferedReader(new InputStreamReader(System.in));

    public static void main(String[] args) {

        System.out.println("🚆 Running Train Booking System");

        UserBookingService userBookingService;
        try {
            userBookingService = new UserBookingService();
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        User loggedInUser = null;
        Train selectedTrain = null;

        while (true) {
            printMenu();

            int option = readInt("Enter choice: ");

            switch (option) {

                case 1 -> {
                    String username = readLine("Enter username: ");
                    String password = readLine("Enter password: ");

                    User user = new User(
                            username,
                            password,
                            UserServiceUtil.hashPassword(password),
                            new ArrayList<>(),
                            UUID.randomUUID().toString()
                    );

                    boolean success = userBookingService.signUp(user);
                    System.out.println(success ? "✅ Signup successful" : "❌ User already exists");
                }

                case 2 -> {
                    String username = readLine("Enter username: ");
                    String password = readLine("Enter password: ");

                    loggedInUser = new User(
                            username,
                            password,
                            UserServiceUtil.hashPassword(password),
                            new ArrayList<>(),
                            UUID.randomUUID().toString()
                    );

                    userBookingService.setUser(loggedInUser);

                    if (userBookingService.loginUser()) {
                        System.out.println("✅ Login successful");
                    } else {
                        loggedInUser = null;
                        System.out.println("❌ Invalid credentials");
                    }
                }

                case 3 -> {
                    if (loggedInUser == null) {
                        System.out.println("⚠️ Please login first");
                        break;
                    }
                    userBookingService.fetchBookings();
                }

                case 4 -> {
                    String source = readLine("Enter source station: ");
                    String destination = readLine("Enter destination station: ");

                    List<Train> trains = userBookingService.getTrains(source, destination);
                    if (trains.isEmpty()) {
                        System.out.println("❌ No trains found");
                        break;
                    }

                    for (int i = 0; i < trains.size(); i++) {
                        System.out.println((i + 1) + ". Train ID: " + trains.get(i).getTrainId());
                    }

                    int choice = readInt("Select train number: ");
                    if (choice < 1 || choice > trains.size()) {
                        System.out.println("❌ Invalid selection");
                        break;
                    }

                    selectedTrain = trains.get(choice - 1);
                    System.out.println("✅ Train selected");
                }

                case 5 -> {
                    if (loggedInUser == null || selectedTrain == null) {
                        System.out.println("⚠️ Login and select train first");
                        break;
                    }

                    int row = readInt("Enter row: ");
                    int col = readInt("Enter column: ");

                    boolean booked = userBookingService.bookTrainSeat(selectedTrain, row, col);
                    System.out.println(booked ? "✅ Seat booked" : "❌ Booking failed");
                }

                case 6 -> {
                    if (loggedInUser == null) {
                        System.out.println("⚠️ Login first");
                        break;
                    }

                    String ticketId = readLine("Enter ticket ID: ");
                    boolean cancelled = userBookingService.cancelBooking(ticketId);
                    System.out.println(cancelled ? "✅ Cancelled" : "❌ Ticket not found");
                }

                case 7 -> {
                    System.out.println("👋 Exiting...");
                    return;
                }

                default -> System.out.println("❌ Invalid option");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\nChoose option:");
        System.out.println("1. Sign up");
        System.out.println("2. Login");
        System.out.println("3. Fetch Bookings");
        System.out.println("4. Search Trains");
        System.out.println("5. Book a Seat");
        System.out.println("6. Cancel my Booking");
        System.out.println("7. Exit");
    }

    private static String readLine(String message) {
        try {
            System.out.print(message);
            return reader.readLine();
        } catch (IOException e) {
            throw new RuntimeException("Input error");
        }
    }

    private static int readInt(String message) {
        while (true) {
            try {
                return Integer.parseInt(readLine(message));
            } catch (NumberFormatException e) {
                System.out.println("❌ Please enter a valid number");
            }
        }
    }
}

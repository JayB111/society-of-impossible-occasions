package se.lexicon.view;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import se.lexicon.model.Participant;
import java.util.List;
import se.lexicon.model.Event;
import se.lexicon.model.Invitation;

public class ConsoleView {
    //Reads input from the user
    private final Scanner scanner = new Scanner(System.in);
    //Displays the application's welcome screen
    public void displayWelcome() {
        System.out.println("================================================");
        System.out.println("     THE SOCIETY OF IMPOSSIBLE OCCASIONS");
        System.out.println("================================================");
        System.out.println("     Some things deserve a beautiful ending.");
        System.out.println("================================================");
    }
    //Displays the main navigation menu
    public void displayMainMenu() {
        System.out.println("\n========== MAIN MENU ==========");
        System.out.println("1. Manage participants");
        System.out.println("2. Manage events");
        System.out.println("3. Manage invitations");
        System.out.println("4. View event information");
        System.out.println("0. Exit");
        System.out.println("===============================");
    }
    //Reads text entered by the user
    public String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
    //Reads and validates integer input
    public int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readText(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }
    //Reads and validates date and time input
    public LocalDateTime readDateTime(String prompt) {
        DateTimeFormatter formatter = DateTimeFormatter
                .ofPattern("uuuu-MM-dd HH:mm")
                .withResolverStyle(java.time.format.ResolverStyle.STRICT);
        while (true) {
            try {
                return LocalDateTime.parse(readText(prompt), formatter);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use YYYY-MM-DD HH:MM.");
            }
        }
    }
    //Displays general and success messages
    public void displayMessage(String message) {
        System.out.println("\n" + message);
    }
    //Displays error messages
    public void displayError(String message) {
        System.out.println("\nError: " + message);
    }
    //Displays participant management options
    public void displayParticipantMenu() {
        System.out.println("\n====== PARTICIPANT MANAGEMENT ======");
        System.out.println("1. Register individual participant");
        System.out.println("2. Register organisation representative");
        System.out.println("3. List all participants");
        System.out.println("4. Find participant by ID");
        System.out.println("5. Update participant");
        System.out.println("6. Delete participant");
        System.out.println("0. Return to main menu");
        System.out.println("====================================");
    }
    //Displays event management options
    public void displayEventMenu() {
        System.out.println("\n====== EVENT MANAGEMENT ======");
        System.out.println("1. Create event");
        System.out.println("2. List all events");
        System.out.println("3. Find event by ID");
        System.out.println("4. Update event");
        System.out.println("5. Delete event");
        System.out.println("0. Return to main menu");
        System.out.println("==============================");
    }
    //Displays invitation management options
    public void displayInvitationMenu() {
        System.out.println("\n====== INVITATION MANAGEMENT ======");
        System.out.println("1. Invite participant to an event");
        System.out.println("2. Accept invitation");
        System.out.println("3. Decline invitation");
        System.out.println("4. List all invitations");
        System.out.println("5. Find invitation by ID");
        System.out.println("6. Delete invitation");
        System.out.println("0. Return to main menu");
        System.out.println("===================================");
    }
    //Displays event information and attendance options
    public void displayInformationMenu() {
        System.out.println("\n====== EVENT INFORMATION ======");
        System.out.println("1. View upcoming events");
        System.out.println("2. View invitees by event");
        System.out.println("3. View events by participant");
        System.out.println("4. View confirmed attendees");
        System.out.println("5. View available places");
        System.out.println("0. Return to main menu");
        System.out.println("================================");
    }
    //Displays a list of participants
    public void displayParticipants(List<Participant> participants) {
        if (participants.isEmpty()) {
            displayMessage("No participants found.");
            return;
        }
        participants.forEach(System.out::println);
    }
    //Displays a list of events
    public void displayEvents(List<Event> events) {
        if (events.isEmpty()) {
            displayMessage("No events found.");
            return;
        }
        events.forEach(System.out::println);
    }
    //Displays a list of invitations
    public void displayInvitations(List<Invitation> invitations) {
        if (invitations.isEmpty()) {
            displayMessage("No invitations found.");
            return;
        }
        invitations.forEach(System.out::println);
    }
}
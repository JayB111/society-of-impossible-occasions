package se.lexicon.controller;

import se.lexicon.service.ParticipantService;
import se.lexicon.service.EventService;
import se.lexicon.service.InvitationService;
import se.lexicon.view.ConsoleView;
import se.lexicon.model.Participant;
import se.lexicon.model.OrganisationParticipant;
import se.lexicon.exception.DatabaseException;
import java.time.LocalDateTime;
import se.lexicon.exception.EventCapacityException;
import se.lexicon.model.InvitationStatus;

public class ApplicationController {
    private final ConsoleView view;
    private final ParticipantService participantService;
    private final EventService eventService;
    private final InvitationService invitationService;
    //Receives the view and services through the constructor
    public ApplicationController(
            ConsoleView view,
            ParticipantService participantService,
            EventService eventService,
            InvitationService invitationService) {
        this.view = view;
        this.participantService = participantService;
        this.eventService = eventService;
        this.invitationService = invitationService;
    }
    //Controls the main application menu
    public void start() {
        view.displayWelcome();
        boolean running = true;
        while (running) {
            view.displayMainMenu();
            int choice = view.readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> manageParticipants();
                case 2 -> manageEvents();
                case 3 -> manageInvitations();
                case 4 -> manageInformation();
                case 0 -> {
                    view.displayMessage("Thank you for visiting our society.");
                    running = false;
                }
                default -> view.displayError("Invalid menu choice.");
            }
        }
    }
    //Handles participant management and database errors
    private void manageParticipants() {
        boolean running = true;
        while (running) {
            view.displayParticipantMenu();
            int choice = view.readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 1 -> registerIndividual();
                    case 2 -> registerOrganisation();
                    case 3 -> view.displayParticipants(participantService.findAll());
                    case 4 -> findParticipant();
                    case 5 -> updateParticipant();
                    case 6 -> deleteParticipant();
                    case 0 -> running = false;
                    default -> view.displayError("Invalid menu choice.");
                }
            } catch (DatabaseException e) {
                view.displayError(e.getMessage());
            }
        }
    }
    //Handles event management menu navigation
    private void manageEvents() {
        boolean running = true;
        while (running) {
            view.displayEventMenu();
            int choice = view.readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 2 -> view.displayEvents(eventService.findAll());
                    case 3 -> findEvent();
                    case 1 -> createEvent();
                    case 4 -> updateEvent();
                    case 5 -> deleteEvent();
                    case 0 -> running = false;
                    default -> view.displayError("Invalid menu choice.");
                }
            } catch (DatabaseException | EventCapacityException e) {
                view.displayError(e.getMessage());
            }
        }
    }
    //Handles invitation management menu navigation
    private void manageInvitations() {
        boolean running = true;
        while (running) {
            view.displayInvitationMenu();
            int choice = view.readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 4 -> view.displayInvitations(invitationService.findAll());
                    case 5 -> findInvitation();
                    case 1 -> inviteParticipant();
                    case 2 -> respondToInvitation(InvitationStatus.ACCEPTED);
                    case 3 -> respondToInvitation(InvitationStatus.DECLINED);
                    case 6 -> deleteInvitation();
                    case 0 -> running = false;
                    default -> view.displayError("Invalid menu choice.");
                }
            } catch (DatabaseException | EventCapacityException |
                     IllegalArgumentException e) {
                view.displayError(e.getMessage());
            }
        }
    }
    //Handles event information menu navigation
    private void manageInformation() {
        boolean running = true;
        while (running) {
            view.displayInformationMenu();
            int choice = view.readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 1 -> view.displayEvents(eventService.findUpcomingEvents());
                    case 2 -> viewInviteesByEvent();
                    case 3 -> viewEventsByParticipant();
                    case 4 -> viewConfirmedAttendees();
                    case 5 -> viewAvailablePlaces();
                    case 0 -> running = false;
                    default -> view.displayError("Invalid menu choice.");
                }
            } catch (DatabaseException | IllegalArgumentException e) {
                view.displayError(e.getMessage());
            }
        }
    }
    //Displays all invitees for a selected event
    private void viewInviteesByEvent() {
        int eventId = view.readInt("Enter event ID: ");
        if (eventService.findById(eventId).isEmpty()) {
            view.displayError("Event not found.");
            return;
        }
        view.displayInvitations(
                invitationService.findByEventId(eventId)
        );
    }
    //Displays events associated with a selected participant
    private void viewEventsByParticipant() {
        int participantId = view.readInt("Enter participant ID: ");
        if (participantService.findById(participantId).isEmpty()) {
            view.displayError("Participant not found.");
            return;
        }
        view.displayInvitations(
                invitationService.findByParticipantId(participantId)
        );
    }
    //Displays confirmed attendees for a selected event
    private void viewConfirmedAttendees() {
        int eventId = view.readInt("Enter event ID: ");
        if (eventService.findById(eventId).isEmpty()) {
            view.displayError("Event not found.");
            return;
        }
        view.displayParticipants(
                invitationService.getAttendanceList(eventId)
        );
    }
    //Displays the number of available places for an event
    private void viewAvailablePlaces() {
        int eventId = view.readInt("Enter event ID: ");
        int availablePlaces = invitationService.getAvailablePlaces(eventId);
        view.displayMessage("Available places: " + availablePlaces);
        if (availablePlaces == 0) {
            view.displayMessage("This event is fully booked.");
        }
    }
    //Finds an invitation using its ID
    private void findInvitation() {
        int id = view.readInt("Enter invitation ID: ");
        invitationService.findById(id).ifPresentOrElse(
                invitation -> view.displayMessage(invitation.toString()),
                () -> view.displayError("Invitation not found.")
        );
    }
    //Invites a participant to an event
    private void inviteParticipant() {
        int participantId = view.readInt("Enter participant ID: ");
        int eventId = view.readInt("Enter event ID: ");
        invitationService.inviteParticipant(participantId, eventId);
        view.displayMessage("Invitation created successfully.");
    }
    //Updates the response to an invitation
    private void respondToInvitation(InvitationStatus status) {
        int id = view.readInt("Enter invitation ID: ");
        if (invitationService.respondToInvitation(id, status)) {
            view.displayMessage("Invitation " + status + " successfully.");
        } else {
            view.displayError("Invitation not found.");
        }
    }
    // Deletes an existing invitation
    private void deleteInvitation() {
        int id = view.readInt("Enter invitation ID: ");
        invitationService.findById(id).ifPresentOrElse(invitation -> {
            view.displayMessage(invitation.toString());
            String confirmation = view.readText(
                    "Are you sure you want to delete this invitation? (yes/no): "
            );
            if (confirmation.equalsIgnoreCase("yes")) {
                if (invitationService.deleteInvitation(id)) {
                    view.displayMessage("Invitation deleted successfully.");
                } else {
                    view.displayError("Invitation could not be deleted.");
                }
            } else {
                view.displayMessage("Deletion cancelled.");
            }
        }, () -> view.displayError("Invitation not found."));
    }
    //Finds an event using its ID
    private void findEvent() {
        int id = view.readInt("Enter event ID: ");
        eventService.findById(id).ifPresentOrElse(
                event -> view.displayMessage(event.toString()),
                () -> view.displayError("Event not found.")
        );
    }
    //Creates a new event
    private void createEvent() {
        String title = view.readText("Enter event title: ");
        String description = view.readText("Enter event description: ");
        LocalDateTime startTime = view.readDateTime(
                "Enter start date and time (YYYY-MM-DD HH:MM): "
        );
        LocalDateTime endTime = view.readDateTime(
                "Enter end date and time (YYYY-MM-DD HH:MM): "
        );
        String location = view.readText("Enter event location: ");
        int capacity = view.readInt("Enter event capacity: ");
        try {
            eventService.createEvent(
                    title, description, startTime,
                    endTime, location, capacity
            );
            view.displayMessage("Event created successfully.");
        } catch (IllegalArgumentException e) {
            view.displayError(e.getMessage());
        }
    }
    //Updates an existing event
    private void updateEvent() {
        int id = view.readInt("Enter event ID: ");
        eventService.findById(id).ifPresentOrElse(event -> {
            try {
                view.displayMessage(event.toString());
                event.setTitle(view.readText("Enter new title: "));
                event.setDescription(view.readText("Enter new description: "));
                LocalDateTime startTime = view.readDateTime(
                        "Enter new start date and time: "
                );
                LocalDateTime endTime = view.readDateTime(
                        "Enter new end date and time: "
                );
                event.setEventTimes(startTime, endTime);
                event.setLocation(view.readText("Enter new location: "));
                event.setCapacity(view.readInt("Enter new capacity: "));
                if (eventService.updateEvent(event)) {
                    view.displayMessage("Event updated successfully.");
                } else {
                    view.displayError("Event could not be updated.");
                }
            } catch (IllegalArgumentException e) {
                view.displayError(e.getMessage());
            }
        }, () -> view.displayError("Event not found."));
    }
    //Deletes an existing event
    private void deleteEvent() {
        int id = view.readInt("Enter event ID: ");
        eventService.findById(id).ifPresentOrElse(event -> {
            view.displayMessage(event.toString());
            String confirmation = view.readText(
                    "Are you sure you want to delete this event? (yes/no): "
            );
            if (confirmation.equalsIgnoreCase("yes")) {
                if (eventService.deleteEvent(id)) {
                    view.displayMessage("Event deleted successfully.");
                } else {
                    view.displayError("Event could not be deleted.");
                }
            } else {
                view.displayMessage("Deletion cancelled.");
            }
        }, () -> view.displayError("Event not found."));
    }
    //Finds and displays a participant by ID
    private void findParticipant() {
        int id = view.readInt("Enter participant ID: ");
        participantService.findById(id).ifPresentOrElse(
                participant -> view.displayMessage(participant.toString()),
                () -> view.displayError("Participant not found.")
        );
    }
    //Registers a new individual participant
    private void registerIndividual() {
        String name = view.readText("Enter participant name: ");
        String email = view.readText("Enter email address: ");
        try {
            participantService.registerIndividual(name, email);
            view.displayMessage("Participant registered successfully.");
        } catch (IllegalArgumentException e) {
            view.displayError(e.getMessage());
        }
    }
    //Registers a new organization representative
    private void registerOrganisation() {
        String name = view.readText("Enter representative name: ");
        String email = view.readText("Enter email address: ");
        String organisationName = view.readText("Enter organisation name: ");
        try {
            participantService.registerOrganisation(name, email, organisationName);
            view.displayMessage("Organisation representative registered successfully.");
        } catch (IllegalArgumentException e) {
            view.displayError(e.getMessage());
        }
    }
    //Updates an existing participant
    private void updateParticipant() {
        int id = view.readInt("Enter participant ID: ");
        participantService.findById(id).ifPresentOrElse(participant -> {
            try {
                view.displayMessage(participant.toString());
                participant.setName(view.readText("Enter new name: "));
                participant.setEmail(view.readText("Enter new email: "));
                if (participant instanceof OrganisationParticipant organisation) {
                    organisation.setOrganisationName(
                            view.readText("Enter new organisation name: ")
                    );
                }
                if (participantService.updateParticipant(participant)) {
                    view.displayMessage("Participant updated successfully.");
                } else {
                    view.displayError("Participant could not be updated.");
                }
            } catch (IllegalArgumentException e) {
                view.displayError(e.getMessage());
            }
        }, () -> view.displayError("Participant not found."));
    }
    //Deletes an existing participant
    private void deleteParticipant() {
        int id = view.readInt("Enter participant ID: ");
        participantService.findById(id).ifPresentOrElse(participant -> {
            view.displayMessage(participant.toString());
            String confirmation = view.readText(
                    "Are you sure you want to delete this participant? (yes/no): "
            );
            if (confirmation.equalsIgnoreCase("yes")) {
                if (participantService.deleteParticipant(id)) {
                    view.displayMessage("Participant deleted successfully.");
                } else {
                    view.displayError("Participant could not be deleted.");
                }
            } else {
                view.displayMessage("Deletion cancelled.");
            }
        }, () -> view.displayError("Participant not found."));
    }
}
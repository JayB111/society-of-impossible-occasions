package se.lexicon;

import se.lexicon.controller.ApplicationController;
import se.lexicon.dao.ParticipantDAOImpl;
import se.lexicon.dao.EventDAOImpl;
import se.lexicon.dao.InvitationDAOImpl;
import se.lexicon.service.ParticipantService;
import se.lexicon.service.EventService;
import se.lexicon.service.InvitationService;
import se.lexicon.view.ConsoleView;

public class Main {
    public static void main(String[] args) {
        //Creates the DAO objects
        ParticipantDAOImpl participantDAO = new ParticipantDAOImpl();
        EventDAOImpl eventDAO = new EventDAOImpl();
        InvitationDAOImpl invitationDAO = new InvitationDAOImpl();
        //Creates the service objects
        ParticipantService participantService =
                new ParticipantService(participantDAO);
        EventService eventService =
                new EventService(eventDAO);
        InvitationService invitationService =
                new InvitationService(invitationDAO, participantDAO, eventDAO);
        //Creates the view
        ConsoleView view = new ConsoleView();
        //Creates the application controller
        ApplicationController controller = new ApplicationController(
                view, participantService, eventService, invitationService
        );
        //Starts the application
        controller.start();
    }
}
package se.lexicon.web;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import se.lexicon.dao.ParticipantDAOImpl;
import se.lexicon.dao.EventDAOImpl;
import se.lexicon.dao.InvitationDAOImpl;
import se.lexicon.service.ParticipantService;
import se.lexicon.service.EventService;
import se.lexicon.service.InvitationService;
import se.lexicon.model.Participant;
import se.lexicon.exception.DatabaseException;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.Map;
import se.lexicon.model.Event;
import se.lexicon.exception.EventCapacityException;

public class WebMain {
    private static final Set<String> WEB_FILES = Set.of(
            "/index.html",
            "/events.html",
            "/participants.html",
            "/invitations.html",
            "/style.css",
            "/script.js",
            "/images/dinnertable.jpg",
            "/images/sleepingregrets.jpg",
            "/images/invertation.jpg"
    );
    public static void main(String[] args) throws IOException {
        //Connect the website to the existing backend
        ParticipantDAOImpl participantDAO = new ParticipantDAOImpl();
        EventDAOImpl eventDAO = new EventDAOImpl();
        InvitationDAOImpl invitationDAO = new InvitationDAOImpl();
        ParticipantService participantService =
                new ParticipantService(participantDAO);
        EventService eventService =
                new EventService(eventDAO);
        InvitationService invitationService =
                new InvitationService(
                        invitationDAO,
                        participantDAO,
                        eventDAO
                );
        EventPageHandler eventPageHandler =
                new EventPageHandler(eventService, invitationService);
        ParticipantPageHandler participantPageHandler =
                new ParticipantPageHandler(participantService);
        InvitationPageHandler invitationPageHandler =
                new InvitationPageHandler(
                        invitationService,
                        participantService,
                        eventService
                );
        //Start a local HTTP server
        HttpServer server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 8080), 0
        );
        //Handle membership registration
        server.createContext("/members/register", exchange -> {
            try {
                if (!validatePostRequest(exchange, "/members/register")) {
                    return;
                }
                Map<String, String> formData =
                        FormDataReader.readForm(exchange);
                participantPageHandler.registerMember(formData);
                redirect(
                        exchange,
                        "/participants.html?registered=true#registration-form"
                );
            } catch (IllegalArgumentException e) {
                sendMembersPage(
                        exchange,
                        participantPageHandler,
                        createFeedback(false, e.getMessage()),
                        null,
                        null,
                        400
                );
            } catch (DatabaseException e) {
                System.err.println("Registration error: " + e.getMessage());
                sendErrorPage(
                        exchange,
                        "We were unable to complete your membership registration.",
                        500
                );
            } finally {
                exchange.close();
            }
        });
        //Handle membership updates
        server.createContext("/members/update", exchange -> {
            Participant editingMember = null;
            try {
                if (!validatePostRequest(exchange, "/members/update")) {
                    return;
                }
                Map<String, String> formData =
                        FormDataReader.readForm(exchange);
                editingMember = participantPageHandler
                        .findMember(formData.get("id"))
                        .orElseThrow(() -> new IllegalArgumentException(
                                "The requested membership could not be found."
                        ));
                participantPageHandler.updateMember(formData);
                redirect(
                        exchange,
                        "/participants.html?updated=true#registration-form"
                );
            } catch (IllegalArgumentException e) {
                sendMembersPage(
                        exchange,
                        participantPageHandler,
                        createFeedback(false, e.getMessage()),
                        null,
                        editingMember,
                        400
                );
            } catch (DatabaseException e) {
                System.err.println("Membership update error: " + e.getMessage());
                sendErrorPage(
                        exchange,
                        "We were unable to update your membership.",
                        500
                );
            } finally {
                exchange.close();
            }
        });
        //Handle membership deletion
        server.createContext("/members/delete", exchange -> {
            try {
                if (!validatePostRequest(exchange, "/members/delete")) {
                    return;
                }
                Map<String, String> formData =
                        FormDataReader.readForm(exchange);
                participantPageHandler.deleteMember(formData.get("id"));
                redirect(
                        exchange,
                        "/participants.html?deleted=true#registration-form"
                );
            } catch (IllegalArgumentException e) {
                sendMembersPage(
                        exchange,
                        participantPageHandler,
                        createFeedback(false, e.getMessage()),
                        null,
                        null,
                        400
                );
            } catch (DatabaseException e) {
                System.err.println("Membership deletion error: " + e.getMessage());
                sendMembersPage(
                        exchange,
                        participantPageHandler,
                        createFeedback(
                                false,
                                "This membership could not be concluded. "
                                        + "Please check for associated invitations."
                        ),
                        null,
                        null,
                        409
                );
            } finally {
                exchange.close();
            }
        });
        //Handle occasion creation, updates and cancellation
        for (String operation : Set.of("create", "update", "delete")) {
            String route = "/events/" + operation;
            server.createContext(route, exchange -> {
                Event editingEvent = null;
                try {
                    if (!validatePostRequest(exchange, route)) {
                        return;
                    }
                    Map<String, String> formData = FormDataReader.readForm(exchange);
                    switch (operation) {
                        case "create" -> eventPageHandler.createOccasion(formData);
                        case "update" -> {
                            editingEvent = eventPageHandler.findEvent(formData.get("id"))
                                    .orElseThrow(() -> new IllegalArgumentException(
                                            "The requested occasion could not be found."
                                    ));
                            eventPageHandler.updateOccasion(formData);
                        }
                        case "delete" -> eventPageHandler.deleteOccasion(formData.get("id"));
                    }
                    redirect(exchange,
                            "/events.html?result=" + operation + "#event-form");
                } catch (IllegalArgumentException | EventCapacityException e) {
                    sendEventsPage(exchange, eventPageHandler,
                            createFeedback(false, e.getMessage()),
                            null, editingEvent, false, 400);
                } catch (DatabaseException e) {
                    System.err.println("Occasion error: " + e.getMessage());
                    sendEventsPage(exchange, eventPageHandler,
                            createFeedback(false,
                                    "We could not complete your request. "
                                            + "Please check for associated invitations or database problems."),
                            null, editingEvent, false, 409);
                } finally {
                    exchange.close();
                }
            });
        }
        //Handle invitation creation, responses and withdrawal
        for (String operation : Set.of("create", "respond", "delete")) {
            String route = "/invitations/" + operation;
            server.createContext(route, exchange -> {
                try {
                    if (!validatePostRequest(exchange, route)) {
                        return;
                    }
                    Map<String, String> formData = FormDataReader.readForm(exchange);
                    String result = operation;
                    switch (operation) {
                        case "create" -> invitationPageHandler.createInvitation(formData);
                        case "respond" -> {
                            invitationPageHandler.respondToInvitation(formData);
                            result = formData.get("status");
                        }
                        case "delete" -> invitationPageHandler.deleteInvitation(formData.get("id"));
                    }
                    redirect(exchange,
                            "/invitations.html?result=" + result + "#invitation-form");
                } catch (IllegalArgumentException | EventCapacityException e) {
                    sendInvitationsPage(exchange, invitationPageHandler,
                            createFeedback(false, e.getMessage()), Map.of(), 400);
                } catch (DatabaseException e) {
                    System.err.println("Invitation error: " + e.getMessage());
                    sendInvitationsPage(exchange, invitationPageHandler,
                            createFeedback(false,
                                    "We were unable to complete your correspondence."),
                            Map.of(), 409);
                } finally {
                    exchange.close();
                }
            });
        }
        //Handle website pages and resources
        server.createContext("/", exchange -> {
            try {
                String path = exchange.getRequestURI().getPath();
                if (path.equals("/")) {
                    path = "/index.html";
                }
                if (!exchange.getRequestMethod().equals("GET")) {
                    exchange.getResponseHeaders().set("Allow", "GET");
                    exchange.sendResponseHeaders(405, -1);
                    return;
                }
                if (!WEB_FILES.contains(path)) {
                    exchange.sendResponseHeaders(404, -1);
                    return;
                }
                //Handle membership page
                if (path.equals("/participants.html")) {
                    String feedback = "";
                    Participant editingMember = null;
                    int statusCode = 200;
                    Map<String, String> queryParameters =
                            FormDataReader.parseFormData(
                                    exchange.getRequestURI().getRawQuery()
                            );
                    if ("true".equals(queryParameters.get("registered"))) {
                        feedback = createFeedback(
                                true,
                                "Your membership has been successfully registered."
                        );
                    }
                    if ("true".equals(queryParameters.get("updated"))) {
                        feedback = createUpdateFeedback();
                    }
                    if ("true".equals(queryParameters.get("deleted"))) {
                        feedback = createDeletionFeedback();
                    }
                    String searchId = queryParameters.get("id");
                    String editId = queryParameters.get("edit");
                    //Retrieve the selected member for editing
                    if (editId != null) {
                        try {
                            editingMember = participantPageHandler
                                    .findMember(editId)
                                    .orElseThrow(() ->
                                            new IllegalArgumentException(
                                                    "The requested membership could not be found."
                                            )
                                    );
                        } catch (IllegalArgumentException e) {
                            feedback = createFeedback(false, e.getMessage());
                            statusCode = 400;
                        }
                    }
                    sendMembersPage(
                            exchange,
                            participantPageHandler,
                            feedback,
                            searchId,
                            editingMember,
                            statusCode
                    );
                    return;
                }
                //Handle the occasions page
                if (path.equals("/events.html")) {
                    Map<String, String> queryParameters =
                            FormDataReader.parseFormData(
                                    exchange.getRequestURI().getRawQuery()
                            );
                    String feedback = createEventFeedback(queryParameters.get("result"));
                    String searchId = queryParameters.get("id");
                    String editId = queryParameters.get("edit");
                    boolean showAll = "true".equals(queryParameters.get("all"));
                    Event editingEvent = null;
                    int statusCode = 200;
                    if (editId != null) {
                        try {
                            editingEvent = eventPageHandler.findEvent(editId)
                                    .orElseThrow(() -> new IllegalArgumentException(
                                            "The requested occasion could not be found."
                                    ));
                        } catch (IllegalArgumentException e) {
                            feedback = createFeedback(false, e.getMessage());
                            statusCode = 400;
                        }
                    }
                    sendEventsPage(exchange, eventPageHandler, feedback,
                            searchId, editingEvent, showAll, statusCode);
                    return;
                }
                //Handle the invitations page
                if (path.equals("/invitations.html")) {
                    Map<String, String> queryParameters =
                            FormDataReader.parseFormData(
                                    exchange.getRequestURI().getRawQuery()
                            );
                    String feedback = createInvitationFeedback(
                            queryParameters.get("result")
                    );
                    sendInvitationsPage(exchange, invitationPageHandler,
                            feedback, queryParameters, 200);
                    return;
                }
                //Load HTML, CSS and image resources
                try (InputStream input =
                             WebMain.class.getResourceAsStream("/web" + path)) {
                    if (input == null) {
                        exchange.sendResponseHeaders(404, -1);
                        return;
                    }
                    byte[] response = input.readAllBytes();
                    exchange.getResponseHeaders().set(
                            "Content-Type",
                            getContentType(path)
                    );
                    exchange.sendResponseHeaders(200, response.length);
                    exchange.getResponseBody().write(response);
                }
            } catch (IllegalArgumentException e) {
                sendErrorPage(
                        exchange,
                        "Kindly provide valid search information.",
                        400
                );
            } catch (DatabaseException e) {
                System.err.println("Database error: " + e.getMessage());
                sendErrorPage(
                        exchange,
                        "Unable to retrieve information from the database.",
                        500
                );
            } finally {
                exchange.close();
            }
        });
        server.start();
        System.out.println("The Society is officially open!");
        System.out.println("Visit: http://127.0.0.1:8080");
    }
    //Validate requests that modify database information
    private static boolean validatePostRequest(
            HttpExchange exchange,
            String expectedPath) throws IOException {
        if (!exchange.getRequestURI().getPath().equals(expectedPath)) {
            exchange.sendResponseHeaders(404, -1);
            return false;
        }
        if (!exchange.getRequestMethod().equals("POST")) {
            exchange.getResponseHeaders().set("Allow", "POST");
            exchange.sendResponseHeaders(405, -1);
            return false;
        }
        String origin = exchange.getRequestHeaders().getFirst("Origin");
        if (!"http://127.0.0.1:8080".equals(origin)) {
            exchange.sendResponseHeaders(403, -1);
            return false;
        }
        return true;
    }
    //Redirect after successful form submission
    private static void redirect(
            HttpExchange exchange,
            String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(303, -1);
    }
    //Generate the membership page
    private static void sendMembersPage(
            HttpExchange exchange,
            ParticipantPageHandler participantPageHandler,
            String feedback,
            String searchId,
            Participant editingMember,
            int statusCode) throws IOException {
        try (InputStream input =
                     WebMain.class.getResourceAsStream(
                             "/web/participants.html"
                     )) {
            if (input == null) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            String html = new String(
                    input.readAllBytes(),
                    StandardCharsets.UTF_8
            );
            String memberCards;
            String searchNavigation = "";
            if (searchId == null) {
                memberCards =
                        participantPageHandler.generateMemberCards();
            } else {
                try {
                    memberCards =
                            participantPageHandler.generateSearchResult(searchId);
                } catch (IllegalArgumentException e) {
                    memberCards = createFeedback(false, e.getMessage());
                    statusCode = 400;
                }
                searchNavigation = """
                        <a href="/participants.html#member-list">
                            View All Members
                        </a>
                        """;
            }
            //Populate registration or editing fields
            html = participantPageHandler.populateMembershipForm(
                    html,
                    editingMember
            );
            html = html.replace(
                    "<!-- REGISTRATION_MESSAGE -->",
                    feedback
            );
            html = html.replace(
                    "<!-- SEARCH_NAVIGATION -->",
                    searchNavigation
            );
            html = html.replace(
                    "<!-- MEMBER_CARDS -->",
                    memberCards
            );
            sendHtml(exchange, html, statusCode);
        } catch (DatabaseException e) {
            sendErrorPage(
                    exchange,
                    "Our membership records are temporarily unavailable.",
                    500
            );
        }
    }
    //Generate registration and error messages
    private static String createFeedback(
            boolean success,
            String message) {
        String style = success
                ? "feedback-success"
                : "feedback-error";
        String title = success
                ? "Welcome to the Society"
                : "A Most Unfortunate Error";
        String tagline = success
                ? "You are now officially in questionable company."
                : "Even the finest societies encounter occasional complications.";
        return """
                <div class="feedback-message %s" role="%s">
                    <h3>%s</h3>
                    <p>%s</p>
                    <p class="feedback-tagline">%s</p>
                </div>
                """.formatted(
                style,
                success ? "status" : "alert",
                title,
                escapeHtml(message),
                tagline
        );
    }
    //Generate membership update confirmation
    private static String createUpdateFeedback() {
        return """
                <div class="feedback-message feedback-success" role="status">
                    <h3>A Most Elegant Refinement</h3>
                    <p>
                        Your membership details have been successfully updated.
                    </p>
                    <p class="feedback-tagline">
                        Personal improvement is always in excellent taste.
                    </p>
                </div>
                """;
    }
    //Generate membership deletion confirmation
    private static String createDeletionFeedback() {
        return """
            <div class="feedback-message feedback-success" role="status">
                <h3>Until We Meet Again</h3>
                <p>
                    Your membership has been gracefully concluded.
                </p>
                <p class="feedback-tagline">
                    May your future decisions require fewer funerals.
                </p>
            </div>
            """;
    }
    //Generate the occasions page
    private static void sendEventsPage(
            HttpExchange exchange,
            EventPageHandler eventPageHandler,
            String feedback,
            String searchId,
            Event editingEvent,
            boolean showAll,
            int statusCode) throws IOException {
        try (InputStream input =
                     WebMain.class.getResourceAsStream("/web/events.html")) {
            if (input == null) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            String html = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            String eventCards;
            try {
                if (searchId != null) {
                    eventCards = eventPageHandler.generateSearchResult(searchId);
                } else if (showAll) {
                    eventCards = eventPageHandler.generateAllEventCards();
                } else {
                    eventCards = eventPageHandler.generateEventCards();
                }
            } catch (IllegalArgumentException e) {
                eventCards = createFeedback(false, e.getMessage());
                statusCode = 400;
            }
            html = eventPageHandler.populateEventForm(html, editingEvent);
            html = html.replace("<!-- EVENT_MESSAGE -->", feedback);
            html = html.replace("<!-- EVENT_CARDS -->", eventCards);
            sendHtml(exchange, html, statusCode);
        } catch (DatabaseException e) {
            sendErrorPage(exchange,
                    "Our occasions catalogue is temporarily unavailable.", 500);
        }
    }
    //Generate occasion confirmation messages
    private static String createEventFeedback(String result) {
        if (result == null) {
            return "";
        }
        String title;
        String message;
        String tagline;
        switch (result) {
            case "create" -> {
                title = "An Occasion to Remember";
                message = "Your extraordinary occasion has been successfully arranged.";
                tagline = "Every questionable decision deserves a spectacular farewell.";
            }
            case "update" -> {
                title = "An Elegant Adjustment";
                message = "Your occasion has been successfully refined.";
                tagline = "Perfection occasionally requires a second attempt.";
            }
            case "delete" -> {
                title = "An Occasion Laid to Rest";
                message = "Your occasion has been successfully cancelled.";
                tagline = "Even our farewells occasionally require a farewell.";
            }
            default -> {
                return "";
            }
        }
        return """
            <div class="feedback-message feedback-success" role="status">
                <h3>%s</h3>
                <p>%s</p>
                <p class="feedback-tagline">%s</p>
            </div>
            """.formatted(title, message, tagline);
    }
    //Generate the invitations page
    private static void sendInvitationsPage(
            HttpExchange exchange,
            InvitationPageHandler invitationPageHandler,
            String feedback,
            Map<String, String> queryParameters,
            int statusCode) throws IOException {
        try (InputStream input =
                     WebMain.class.getResourceAsStream("/web/invitations.html")) {
            if (input == null) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            String html = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            String participantOptions =
                    invitationPageHandler.generateParticipantOptions();
            String eventOptions =
                    invitationPageHandler.generateEventOptions(true);
            String attendanceOptions =
                    invitationPageHandler.generateEventOptions(false);
            String invitationCards;
            String attendanceResults = "";
            String calendarResults = "";
            try {
                if (queryParameters.containsKey("id")) {
                    invitationCards = invitationPageHandler.generateSearchResult(
                            queryParameters.get("id")
                    );
                } else {
                    invitationCards = invitationPageHandler.generateInvitationCards(
                            queryParameters.get("status")
                    );
                }
            } catch (IllegalArgumentException e) {
                invitationCards = createFeedback(false, e.getMessage());
                statusCode = 400;
            }
            if (queryParameters.containsKey("eventId")) {
                try {
                    attendanceResults =
                            invitationPageHandler.generateAttendanceResults(
                                    queryParameters.get("eventId")
                            );
                } catch (IllegalArgumentException e) {
                    attendanceResults = createFeedback(false, e.getMessage());
                    statusCode = 400;
                }
            }
            if (queryParameters.containsKey("participantId")) {
                try {
                    calendarResults =
                            invitationPageHandler.generateMemberCalendar(
                                    queryParameters.get("participantId")
                            );
                } catch (IllegalArgumentException e) {
                    calendarResults = createFeedback(false, e.getMessage());
                    statusCode = 400;
                }
            }
            html = html
                    .replace("<!-- INVITATION_MESSAGE -->", feedback)
                    .replace("<!-- PARTICIPANT_OPTIONS -->", participantOptions)
                    .replace("<!-- EVENT_OPTIONS -->", eventOptions)
                    .replace("<!-- INVITATION_CARDS -->", invitationCards)
                    .replace("<!-- ATTENDANCE_EVENT_OPTIONS -->", attendanceOptions)
                    .replace("<!-- CALENDAR_PARTICIPANT_OPTIONS -->", participantOptions)
                    .replace("<!-- ATTENDANCE_RESULTS -->", attendanceResults)
                    .replace("<!-- MEMBER_CALENDAR_RESULTS -->", calendarResults);
            sendHtml(exchange, html, statusCode);
        } catch (DatabaseException e) {
            sendErrorPage(exchange,
                    "Our correspondence is temporarily unavailable.", 500);
        }
    }
    //Generate invitation confirmation messages
    private static String createInvitationFeedback(String result) {
        if (result == null) {
            return "";
        }
        String title;
        String message;
        String tagline;
        switch (result) {
            case "create" -> {
                title = "Sealed with Distinction";
                message = "Your invitation has been successfully extended.";
                tagline = "Questionable occasions are best enjoyed in excellent company.";
            }
            case "ACCEPTED" -> {
                title = "The Pleasure Is Ours";
                message = "Your invitation has been graciously accepted.";
                tagline = "We look forward to your impeccably questionable company.";
            }
            case "DECLINED" -> {
                title = "With Our Most Elegant Regrets";
                message = "Your invitation has been politely declined.";
                tagline = "Even absence can be an expression of excellent taste.";
            }
            case "delete" -> {
                title = "A Letter Laid to Rest";
                message = "Your invitation has been successfully withdrawn.";
                tagline = "Some correspondence is better left unsent.";
            }
            default -> {
                return "";
            }
        }
        return """
            <div class="feedback-message feedback-success" role="status">
                <h3>%s</h3>
                <p>%s</p>
                <p class="feedback-tagline">%s</p>
            </div>
            """.formatted(title, message, tagline);
    }
    //Generate a styled error page
    private static void sendErrorPage(
            HttpExchange exchange,
            String message,
            int statusCode) throws IOException {
        String html = """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport"
                          content="width=device-width, initial-scale=1.0">
                    <title>A Most Unfortunate Error</title>
                    <link rel="stylesheet" href="/style.css">
                </head>
                <body>
                    <main>
                        %s
                        <div class="search-navigation">
                            <a href="/index.html">
                                Return to the Society
                            </a>
                        </div>
                    </main>
                </body>
                </html>
                """.formatted(createFeedback(false, message));
        sendHtml(exchange, html, statusCode);
    }
    //Escape special HTML characters
    private static String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
    //Send generated HTML to the browser
    private static void sendHtml(
            HttpExchange exchange,
            String html,
            int statusCode) throws IOException {
        byte[] response = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set(
                "Content-Type",
                "text/html; charset=UTF-8"
        );
        exchange.getResponseHeaders().set(
                "Cache-Control",
                "no-store"
        );
        exchange.sendResponseHeaders(statusCode, response.length);
        exchange.getResponseBody().write(response);
    }
    //Determine the resource content type
    private static String getContentType(String path) {
        if (path.endsWith(".js")) {
            return "text/javascript; charset=UTF-8";
        }
        if (path.endsWith(".html")) {
            return "text/html; charset=UTF-8";
        }
        if (path.endsWith(".css")) {
            return "text/css; charset=UTF-8";
        }
        if (path.endsWith(".jpg")) {
            return "image/jpeg";
        }
        return "application/octet-stream";
    }
}
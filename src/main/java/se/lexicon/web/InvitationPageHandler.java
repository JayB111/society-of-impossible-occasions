package se.lexicon.web;

import se.lexicon.model.Event;
import se.lexicon.model.Participant;
import se.lexicon.model.Invitation;
import se.lexicon.model.InvitationStatus;
import se.lexicon.service.EventService;
import se.lexicon.service.ParticipantService;
import se.lexicon.service.InvitationService;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class InvitationPageHandler {
    private final InvitationService invitationService;
    private final ParticipantService participantService;
    private final EventService eventService;

    public InvitationPageHandler(InvitationService invitationService,
                                 ParticipantService participantService,
                                 EventService eventService) {
        this.invitationService = invitationService;
        this.participantService = participantService;
        this.eventService = eventService;
    }
    //Create a new invitation
    public Invitation createInvitation(Map<String, String> formData) {
        int participantId = parseId(formData.get("participantId"));
        int eventId = parseId(formData.get("eventId"));
        return invitationService.inviteParticipant(participantId, eventId);
    }
    //Accept or decline an invitation
    public void respondToInvitation(Map<String, String> formData) {
        int id = parseId(formData.get("id"));
        String response = formData.getOrDefault("status", "");
        InvitationStatus status = switch (response) {
            case "ACCEPTED" -> InvitationStatus.ACCEPTED;
            case "DECLINED" -> InvitationStatus.DECLINED;
            default -> throw new IllegalArgumentException(
                    "Kindly provide a valid response."
            );
        };
        if (!invitationService.respondToInvitation(id, status)) {
            throw new IllegalArgumentException(
                    "We were unable to record your response."
            );
        }
    }
    //Withdraw an invitation
    public void deleteInvitation(String idValue) {
        int id = parseId(idValue);
        if (!invitationService.deleteInvitation(id)) {
            throw new IllegalArgumentException(
                    "The requested invitation could not be withdrawn."
            );
        }
    }
    //Validate database IDs
    private int parseId(String value) {
        int id;
        try {
            id = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Kindly provide a valid reference number."
            );
        }
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Reference numbers must be greater than zero."
            );
        }
        return id;
    }
    //Populate registered members in dropdown menus
    public String generateParticipantOptions() {
        StringBuilder html = new StringBuilder();
        for (Participant participant : participantService.findAll()) {
            html.append("""
                    <option value="%d">%s (ID: %d)</option>
                    """.formatted(
                    participant.getId(),
                    escapeHtml(participant.getName()),
                    participant.getId()
            ));
        }
        return html.toString();
    }
    //Populate occasions in dropdown menus
    public String generateEventOptions(boolean upcomingOnly) {
        List<Event> events = upcomingOnly
                ? eventService.findUpcomingEvents()
                : eventService.findAll();
        StringBuilder html = new StringBuilder();
        for (Event event : events) {
            int available = invitationService.getAvailablePlaces(event.getId());
            String availability = available == 0
                    ? "Fully Booked"
                    : available + " places available";
            html.append("""
                    <option value="%d">%s — %s</option>
                    """.formatted(
                    event.getId(),
                    escapeHtml(event.getTitle()),
                    availability
            ));
        }
        return html.toString();
    }
    //Display all invitations or filter by response
    public String generateInvitationCards(String statusValue) {
        List<Invitation> invitations = invitationService.findAll();
        if (statusValue != null) {
            InvitationStatus status;
            try {
                status = InvitationStatus.valueOf(statusValue);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Kindly select a valid invitation status."
                );
            }
            invitations = invitations.stream()
                    .filter(invitation -> invitation.getStatus() == status)
                    .toList();
        }
        return createInvitationCards(invitations);
    }
    //Search for an invitation by ID
    public String generateSearchResult(String idValue) {
        Optional<Invitation> invitation =
                invitationService.findById(parseId(idValue));
        if (invitation.isPresent()) {
            return createInvitationCard(invitation.get());
        }
        return """
                <div class="feedback-message feedback-error" role="status">
                    <h3>A Letter Lost in Transit</h3>
                    <p>No invitation was found with the specified reference.</p>
                    <p class="feedback-tagline">
                        Even the finest correspondence occasionally goes astray.
                    </p>
                </div>
                """;
    }
    //Generate invitation cards
    private String createInvitationCards(List<Invitation> invitations) {
        if (invitations.isEmpty()) {
            return """
                    <p class="catalogue-message">
                        No correspondence found.
                    </p>
                    """;
        }
        StringBuilder html = new StringBuilder();
        for (Invitation invitation : invitations) {
            html.append(createInvitationCard(invitation));
        }
        return html.toString();
    }
    //Convert an invitation into elegant correspondence
    private String createInvitationCard(Invitation invitation) {
        String statusText = getStatusText(invitation.getStatus());
        String statusClass = switch (invitation.getStatus()) {
            case PENDING -> "status-pending";
            case ACCEPTED -> "status-accepted";
            case DECLINED -> "status-declined";
        };
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                "dd MMMM yyyy, HH:mm", Locale.ENGLISH
        );
        return """
                <article class="invitation-card">
                    <p class="invitation-reference">Invitation No. %03d</p>
                    <h3>The Pleasure of Your Company</h3>
                    <p>Kindly extended to</p>
                    <h3>%s</h3>
                    <p>For the extraordinary occasion of</p>
                    <h4>%s</h4>
                    <p>%s</p>
                    <p>%s</p>
                    <span class="invitation-status %s">%s</span>
                    <div class="invitation-actions">
                        <form action="/invitations/respond" method="post">
                            <input type="hidden" name="id" value="%d">
                            <input type="hidden" name="status" value="ACCEPTED">
                            <button type="submit" class="accept-button">
                                Accept with Pleasure
                            </button>
                        </form>
                        <form action="/invitations/respond" method="post">
                            <input type="hidden" name="id" value="%d">
                            <input type="hidden" name="status" value="DECLINED">
                            <button type="submit" class="decline-button">
                                Decline with Regret
                            </button>
                        </form>
                        <form action="/invitations/delete" method="post"
                              data-confirm="Are you sure you wish to withdraw this invitation?"
                              onsubmit="if (!this.dataset.customConfirm) return confirm(this.dataset.confirm);">
                            <input type="hidden" name="id" value="%d">
                            <button type="submit" class="delete-button">
                                Withdraw Invitation
                            </button>
                        </form>
                    </div>
                </article>
                """.formatted(
                invitation.getId(),
                escapeHtml(invitation.getParticipant().getName()),
                escapeHtml(invitation.getEvent().getTitle()),
                invitation.getEvent().getStartTime().format(formatter),
                escapeHtml(invitation.getEvent().getLocation()),
                statusClass,
                statusText,
                invitation.getId(),
                invitation.getId(),
                invitation.getId()
        );
    }
    //Display invitation response in the Society's language
    private String getStatusText(InvitationStatus status) {
        return switch (status) {
            case PENDING -> "Awaiting a Gracious Reply";
            case ACCEPTED -> "Accepted with Pleasure";
            case DECLINED -> "Declined with Regret";
        };
    }
    //Generate guest list and confirmed attendance
    public String generateAttendanceResults(String eventIdValue) {
        int eventId = parseId(eventIdValue);
        Event event = eventService.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "The requested occasion could not be found."
                ));
        List<Invitation> invitations =
                invitationService.findByEventId(eventId);
        List<Participant> confirmedGuests =
                invitationService.getAttendanceList(eventId);
        int available = invitationService.getAvailablePlaces(eventId);

        StringBuilder html = new StringBuilder();
        html.append("""
                <div class="attendance-summary">
                    <h3>%s</h3>
                    <p><strong>Guest Capacity:</strong> %d</p>
                    <p><strong>Invitations Extended:</strong> %d</p>
                    <p><strong>Confirmed Guests:</strong> %d</p>
                    <p><strong>Places Available:</strong> %d</p>
                    <h4>All Invited Guests</h4>
                """.formatted(
                escapeHtml(event.getTitle()),
                event.getCapacity(),
                invitations.size(),
                confirmedGuests.size(),
                available
        ));
        if (invitations.isEmpty()) {
            html.append("<p>No invitations have been extended.</p>");
        } else {
            html.append("<ul>");
            for (Invitation invitation : invitations) {
                html.append("""
                        <li>%s — %s</li>
                        """.formatted(
                        escapeHtml(invitation.getParticipant().getName()),
                        getStatusText(invitation.getStatus())
                ));
            }
            html.append("</ul>");
        }
        html.append("<h4>Confirmed Attendance</h4>");
        if (confirmedGuests.isEmpty()) {
            html.append("<p>No guests have confirmed their attendance.</p>");
        } else {
            html.append("<ul>");
            for (Participant participant : confirmedGuests) {
                html.append("""
                        <li>%s</li>
                        """.formatted(escapeHtml(participant.getName())));
            }
            html.append("</ul>");
        }
        html.append("</div>");
        return html.toString();
    }
    //Display occasions associated with a member
    public String generateMemberCalendar(String participantIdValue) {
        int participantId = parseId(participantIdValue);
        Participant participant = participantService.findById(participantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "The requested membership could not be found."
                ));
        List<Invitation> invitations =
                invitationService.findByParticipantId(participantId);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                "dd MMMM yyyy, HH:mm", Locale.ENGLISH
        );
        StringBuilder html = new StringBuilder();
        html.append("""
                <div class="attendance-summary">
                    <h3>The Engagements of %s</h3>
                    <p><strong>Total Invitations:</strong> %d</p>
                """.formatted(
                escapeHtml(participant.getName()),
                invitations.size()
        ));
        if (invitations.isEmpty()) {
            html.append("""
                    <p>No extraordinary engagements have been arranged.</p>
                    """);
        } else {
            html.append("<ul>");
            for (Invitation invitation : invitations) {
                html.append("""
                        <li>
                            <strong>%s</strong>
                            <p>%s</p>
                            <p>%s</p>
                        </li>
                        """.formatted(
                        escapeHtml(invitation.getEvent().getTitle()),
                        invitation.getEvent().getStartTime().format(formatter),
                        getStatusText(invitation.getStatus())
                ));
            }
            html.append("</ul>");
        }
        html.append("</div>");
        return html.toString();
    }
    //Escape special HTML characters
    private String escapeHtml(String text) {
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
}
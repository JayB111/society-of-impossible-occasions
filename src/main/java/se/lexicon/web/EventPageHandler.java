package se.lexicon.web;

import se.lexicon.service.EventService;
import se.lexicon.service.InvitationService;
import se.lexicon.model.Event;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class EventPageHandler {
    private final EventService eventService;
    private final InvitationService invitationService;
    public EventPageHandler(EventService eventService,
                            InvitationService invitationService) {
        this.eventService = eventService;
        this.invitationService = invitationService;
    }
    //Create a new occasion
    public Event createOccasion(Map<String, String> formData) {
        Event event = createEventFromForm(0, formData);
        return eventService.createEvent(
                event.getTitle(),
                event.getDescription(),
                event.getStartTime(),
                event.getEndTime(),
                event.getLocation(),
                event.getCapacity()
        );
    }
    //Update an existing occasion
    public void updateOccasion(Map<String, String> formData) {
        Event existingEvent = findEvent(formData.get("id"))
                .orElseThrow(() -> new IllegalArgumentException(
                        "The requested occasion could not be found."
                ));
        Event updatedEvent = createEventFromForm(
                existingEvent.getId(), formData
        );
        if (!eventService.updateEvent(updatedEvent)) {
            throw new IllegalArgumentException(
                    "We were unable to refine this occasion."
            );
        }
    }
    //Delete an existing occasion
    public void deleteOccasion(String idValue) {
        Event event = findEvent(idValue)
                .orElseThrow(() -> new IllegalArgumentException(
                        "The requested occasion could not be found."
                ));
        if (!eventService.deleteEvent(event.getId())) {
            throw new IllegalArgumentException(
                    "We were unable to cancel this occasion."
            );
        }
    }
    //Validate occasion information
    private Event createEventFromForm(int id,
                                      Map<String, String> formData) {
        String title = formData.getOrDefault("title", "").trim();
        String description = formData.getOrDefault("description", "").trim();
        String location = formData.getOrDefault("location", "").trim();
        if (title.isBlank() || location.isBlank()) {
            throw new IllegalArgumentException(
                    "Kindly provide an occasion title and venue."
            );
        }
        if (title.length() > 150 || location.length() > 200
                || description.length() > 5000) {
            throw new IllegalArgumentException(
                    "Your occasion details are a little too lengthy."
            );
        }
        LocalDateTime startTime;
        LocalDateTime endTime;
        try {
            startTime = LocalDateTime.parse(
                    formData.getOrDefault("startTime", "")
            );
            endTime = LocalDateTime.parse(
                    formData.getOrDefault("endTime", "")
            );
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Kindly provide valid commencement and conclusion dates."
            );
        }
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "An occasion must begin before it concludes."
            );
        }
        int capacity;
        try {
            capacity = Integer.parseInt(
                    formData.getOrDefault("capacity", "")
            );
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Kindly provide a valid guest capacity."
            );
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Every occasion requires room for at least one guest."
            );
        }
        return new Event(
                id, title, description, startTime,
                endTime, location, capacity
        );
    }
    //Find an occasion by ID
    public Optional<Event> findEvent(String idValue) {
        int id;
        try {
            id = Integer.parseInt(idValue);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Kindly provide a valid occasion ID."
            );
        }
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Occasion IDs must be greater than zero."
            );
        }
        return eventService.findById(id);
    }
    //Populate the creation or editing form
    public String populateEventForm(String html, Event event) {
        boolean editing = event != null;
        String idField = editing
                ? """
                  <input type="hidden" name="id" value="%d">
                  """.formatted(event.getId())
                : "";
        String cancelEditing = editing
                ? """
                  <a href="/events.html#event-form">Cancel Editing</a>
                  """
                : "";
        return html
                .replace("<!-- EVENT_FORM_TITLE -->",
                        editing ? "Refine Your Occasion"
                                : "Arrange an Extraordinary Occasion")
                .replace("<!-- EVENT_FORM_ACTION -->",
                        editing ? "/events/update" : "/events/create")
                .replace("<!-- EVENT_ID_FIELD -->", idField)
                .replace("<!-- EVENT_TITLE -->",
                        editing ? escapeHtml(event.getTitle()) : "")
                .replace("<!-- EVENT_DESCRIPTION -->",
                        editing ? escapeHtml(event.getDescription()) : "")
                .replace("<!-- EVENT_START -->",
                        editing ? event.getStartTime().toString() : "")
                .replace("<!-- EVENT_END -->",
                        editing ? event.getEndTime().toString() : "")
                .replace("<!-- EVENT_LOCATION -->",
                        editing ? escapeHtml(event.getLocation()) : "")
                .replace("<!-- EVENT_CAPACITY -->",
                        editing ? String.valueOf(event.getCapacity()) : "")
                .replace("<!-- EVENT_FORM_BUTTON -->",
                        editing ? "Save Your Changes" : "Arrange the Occasion")
                .replace("<!-- CANCEL_EVENT_EDITING -->", cancelEditing);
    }
    //Display upcoming occasions
    public String generateEventCards() {
        return createEventCards(eventService.findUpcomingEvents());
    }
    //Display all occasions
    public String generateAllEventCards() {
        return createEventCards(eventService.findAll());
    }
    //Display an occasion search result
    public String generateSearchResult(String idValue) {
        Optional<Event> event = findEvent(idValue);
        if (event.isPresent()) {
            return createEventCard(
                    event.get(),
                    invitationService.getAvailablePlaces(event.get().getId())
            );
        }
        return """
                <div class="feedback-message feedback-error" role="status">
                    <h3>An Occasion Lost to History</h3>
                    <p>No occasion was found with the specified ID.</p>
                    <p class="feedback-tagline">
                        Perhaps some occasions were never meant to be.
                    </p>
                </div>
                """;
    }
    //Generate a collection of occasion cards
    private String createEventCards(List<Event> events) {
        StringBuilder html = new StringBuilder();
        if (events.isEmpty()) {
            return "<p class=\"catalogue-message\">No occasions found.</p>";
        }
        for (Event event : events) {
            html.append(createEventCard(
                    event,
                    invitationService.getAvailablePlaces(event.getId())
            ));
        }
        return html.toString();
    }
    //Convert an event into an HTML occasion card
    private String createEventCard(Event event, int availablePlaces) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                "dd MMMM yyyy, HH:mm", Locale.ENGLISH
        );
        String availabilityClass = availablePlaces == 0
                ? "availability fully-booked" : "availability";
        String availabilityText = availablePlaces == 0
                ? "Fully Booked" : availablePlaces + " Places Available";
        return """
                <article class="event-card">
                    <div class="event-card-content">
                        <p class="eyebrow">An extraordinary occasion</p>
                        <h3>%s</h3>
                        <p class="event-description">%s</p>
                        <div class="event-details">
                            <p><strong>Occasion ID:</strong> %d</p>
                            <p><strong>Starts:</strong> %s</p>
                            <p><strong>Ends:</strong> %s</p>
                            <p><strong>Location:</strong> %s</p>
                            <p><strong>Capacity:</strong> %d guests</p>
                        </div>
                        <span class="%s">%s</span>
                        <div class="member-actions">
                            <a href="/events.html?edit=%d#event-form">
                                Edit Occasion
                            </a>
                            <form action="/events/delete" method="post"
                                  data-confirm="Are you sure you wish to cancel this occasion?"
                                  onsubmit="if (!this.dataset.customConfirm) return confirm(this.dataset.confirm);">
                                <input type="hidden" name="id" value="%d">
                                <button type="submit" class="delete-button">
                                    Cancel Occasion
                                </button>
                            </form>
                        </div>
                    </div>
                </article>
                """.formatted(
                escapeHtml(event.getTitle()),
                escapeHtml(event.getDescription()),
                event.getId(),
                event.getStartTime().format(formatter),
                event.getEndTime().format(formatter),
                escapeHtml(event.getLocation()),
                event.getCapacity(),
                availabilityClass,
                availabilityText,
                event.getId(),
                event.getId()
        );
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
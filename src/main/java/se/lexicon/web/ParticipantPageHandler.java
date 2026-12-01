package se.lexicon.web;

import se.lexicon.model.Participant;
import se.lexicon.model.IndividualParticipant;
import se.lexicon.model.OrganisationParticipant;
import se.lexicon.service.ParticipantService;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ParticipantPageHandler {
    private final ParticipantService participantService;
    //Receive the existing participant service
    public ParticipantPageHandler(ParticipantService participantService) {
        this.participantService = participantService;
    }
    //Register a new member
    public Participant registerMember(Map<String, String> formData) {
        Participant participant = createParticipant(0, formData);
        if (participant instanceof OrganisationParticipant organisation) {
            return participantService.registerOrganisation(
                    organisation.getName(),
                    organisation.getEmail(),
                    organisation.getOrganisationName()
            );
        }
        return participantService.registerIndividual(
                participant.getName(),
                participant.getEmail()
        );
    }
    //Update an existing membership
    public void updateMember(Map<String, String> formData) {
        Participant existingMember = findMember(formData.get("id"))
                .orElseThrow(() -> new IllegalArgumentException(
                        "The requested membership could not be found."
                ));

        Participant updatedMember = createParticipant(
                existingMember.getId(), formData
        );
        if (!participantService.updateParticipant(updatedMember)) {
            throw new IllegalArgumentException(
                    "We were unable to refine your membership."
            );
        }
    }
    //Delete an existing membership
    public void deleteMember(String idValue) {
        Participant participant = findMember(idValue)
                .orElseThrow(() -> new IllegalArgumentException(
                        "The requested membership could not be found."
                ));
        if (!participantService.deleteParticipant(participant.getId())) {
            throw new IllegalArgumentException(
                    "We were unable to conclude this membership."
            );
        }
    }
    //Validate form information and create a participant
    private Participant createParticipant(
            int id, Map<String, String> formData) {
        String name = formData.getOrDefault("name", "").trim();
        String email = formData.getOrDefault("email", "").trim();
        String participantType =
                formData.getOrDefault("participantType", "");
        String organisationName =
                formData.getOrDefault("organisationName", "").trim();
        if (name.isBlank() || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Kindly provide your name and email address."
            );
        }
        if (name.length() > 100 || email.length() > 255) {
            throw new IllegalArgumentException(
                    "Your membership details are too long."
            );
        }
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException(
                    "Kindly provide a valid email address."
            );
        }
        return switch (participantType) {
            case "INDIVIDUAL" ->
                    new IndividualParticipant(id, name, email);
            case "ORGANISATION" -> {
                if (organisationName.isBlank()) {
                    throw new IllegalArgumentException(
                            "Kindly provide your organisation name."
                    );
                }
                if (organisationName.length() > 150) {
                    throw new IllegalArgumentException(
                            "Your organisation name is too long."
                    );
                }
                yield new OrganisationParticipant(
                        id, name, email, organisationName
                );
            }
            default -> throw new IllegalArgumentException(
                    "Kindly select a valid membership type."
            );
        };
    }
    //Search for a member using their membership ID
    public Optional<Participant> findMember(String idValue) {
        int id;
        try {
            id = Integer.parseInt(idValue);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Kindly provide a valid membership ID."
            );
        }
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Membership IDs must be greater than zero."
            );
        }
        return participantService.findById(id);
    }
    //Generate the registration or editing form
    public String populateMembershipForm(
            String html, Participant participant) {
        boolean editing = participant != null;
        String name = editing ? participant.getName() : "";
        String email = editing ? participant.getEmail() : "";
        boolean organisation =
                participant instanceof OrganisationParticipant;
        String organisationName = "";
        if (participant instanceof OrganisationParticipant member) {
            organisationName = member.getOrganisationName();
        }
        String memberIdField = editing
                ? """
                  <input type="hidden" name="id" value="%d">
                  """.formatted(participant.getId())
                : "";
        String individualOption = """
                <option value="INDIVIDUAL"%s>
                    Individual Member
                </option>
                """.formatted(organisation ? "" : " selected");
        String organisationOption = """
                <option value="ORGANISATION"%s>
                    Organisation Representative
                </option>
                """.formatted(organisation ? " selected" : "");
        String cancelEditing = editing
                ? """
                  <a href="/participants.html#registration-form">
                      Cancel Editing
                  </a>
                  """
                : "";
        return html
                .replace("<!-- FORM_TITLE -->",
                        editing ? "Refine Your Membership"
                                : "Membership Registration")
                .replace("<!-- FORM_ACTION -->",
                        editing ? "/members/update"
                                : "/members/register")
                .replace("<!-- MEMBER_ID_FIELD -->", memberIdField)
                .replace("<!-- MEMBER_NAME -->", escapeHtml(name))
                .replace("<!-- MEMBER_EMAIL -->", escapeHtml(email))
                .replace("<!-- INDIVIDUAL_OPTION -->", individualOption)
                .replace("<!-- ORGANISATION_OPTION -->", organisationOption)
                .replace("<!-- ORGANISATION_NAME -->",
                        escapeHtml(organisationName))
                .replace("<!-- FORM_BUTTON -->",
                        editing ? "Save Your Changes"
                                : "Join the Society")
                .replace("<!-- CANCEL_EDITING -->", cancelEditing);
    }
    //Generate the search result
    public String generateSearchResult(String idValue) {
        Optional<Participant> participant = findMember(idValue);
        if (participant.isPresent()) {
            return createMemberCard(participant.get());
        }
        return """
                <div class="feedback-message feedback-error" role="status">
                    <h3>A Mysterious Absence</h3>
                    <p>No member was found with the specified membership ID.</p>
                    <p class="feedback-tagline">
                        Some disappearances are more mysterious than others.
                    </p>
                </div>
                """;
    }
    //Retrieve all registered members
    public String generateMemberCards() {
        List<Participant> participants = participantService.findAll();
        StringBuilder html = new StringBuilder();

        if (participants.isEmpty()) {
            return "<p class=\"catalogue-message\">No registered members.</p>";
        }
        for (Participant participant : participants) {
            html.append(createMemberCard(participant));
        }
        return html.toString();
    }
    //Convert a participant into an HTML membership card
    private String createMemberCard(Participant participant) {
        String memberType = participant instanceof OrganisationParticipant
                ? "Organisation Representative"
                : "Individual Member";
        String organisationDetails = "";
        if (participant instanceof OrganisationParticipant organisation) {
            organisationDetails = """
                    <p><strong>Organisation:</strong> %s</p>
                    """.formatted(
                    escapeHtml(organisation.getOrganisationName())
            );
        }
        return """
                <article class="member-card">
                    <span class="member-type">%s</span>
                    <h3>%s</h3>
                    <p><strong>Membership ID:</strong> %d</p>
                    <p><strong>Email:</strong> %s</p>
                    %s
                 <div class="member-actions">                
                     <a href="/participants.html?edit=%d#registration-form">
                         Edit Membership
                     </a>                
                     <form action="/members/delete" method="post"
                           data-confirm="Are you sure you wish to conclude this membership?"
                            onsubmit="if (!this.dataset.customConfirm) return confirm(this.dataset.confirm);">                
                         <input type="hidden" name="id" value="%d">                
                         <button type="submit" class="delete-button">
                             End Membership
                         </button>                
                     </form>                
                 </div>
                </article>
                """.formatted(
                memberType,
                escapeHtml(participant.getName()),
                participant.getId(),
                escapeHtml(participant.getEmail()),
                organisationDetails,
                participant.getId(),
                participant.getId()
        );
    }
    //Escape special characters before displaying database content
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
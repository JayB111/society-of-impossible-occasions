
# Project Requirements

## The Society of Impossible Occasions

*Some things deserve a beautiful ending.*

## 1. Functional Requirements

- [x] Register individual participants.
- [x] Register organisation representatives.
- [x] Create and manage events.
- [x] Include event title, description, schedule, location and capacity.
- [x] Invite participants.
- [x] Manage PENDING, ACCEPTED and DECLINED responses.
- [x] Reject repeated invitations.
- [x] Enforce attendance limits.
- [x] Show future events.
- [x] Show invitees by event.
- [x] Show events by participant.
- [x] Show confirmed attendees.
- [x] Provide console navigation.
- [x] Persist application data.

## 2. Validation and Error Handling

- [x] Validate event time ranges.
- [x] Require positive capacity.
- [x] Handle incorrect user input.
- [x] Handle database failures.
- [x] Apply appropriate exceptions.

## 3. Object-Oriented Programming

- [x] Encapsulation.
- [x] Abstraction.
- [x] Inheritance and interfaces.
- [x] Polymorphism.
- [x] Appropriate object relationships.

## 4. Collections and Functional Programming

- [x] Use Java collections.
- [x] Use streams and lambda expressions.
- [x] Filter future events.
- [x] Find invitations by response.
- [x] Order events chronologically.
- [x] Calculate available places.

Java collections and streams are used alongside SQL filtering,
sorting and database queries.

## 5. Database and JDBC

- [x] Design the relational database.
- [x] Create participants table.
- [x] Create events table.
- [x] Create invitations table.
- [x] Define table relationships.
- [x] Establish JDBC connectivity.
- [x] Implement INSERT operations.
- [x] Implement SELECT operations.
- [x] Implement UPDATE operations.
- [x] Implement DELETE operations.
- [x] Use prepared statements.
- [x] Use transactions for capacity protection.
- [x] Exclude database credentials from Git.

## 6. Code Quality

- [x] Follow Java naming conventions.
- [x] Separate class responsibilities.
- [x] Maintain readable code.
- [x] Document important logic.
- [ ] Complete final review for unnecessary code.

## 7. Testing — Recommended

### Automated Testing

- [x] Configure JUnit.
- [x] Test participant creation and validation.
- [x] Test event creation and validation.
- [x] Test invitation creation and validation.

### Manual Testing

- [x] Test DAO database operations.
- [x] Test service-layer operations.
- [x] Test duplicate invitation prevention.
- [x] Test capacity restrictions.
- [x] Test invitation status changes.
- [x] Test available places calculation.
- [x] Test concurrent invitation acceptance.
- [x] Test console application operations.
- [x] Test web application operations.

### Testing Results

- 17 automated JUnit model tests passed during development.
- 20 DAO methods manually tested.
- 30 service-layer manual tests passed.
- All 22 console menu operations manually tested.
- Concurrent invitation acceptance tested.
- Duplicate invitation prevention verified.
- Event capacity restrictions verified.
- Participant creation, updates and deletion verified.
- Event creation, updates and deletion verified.
- Invitation creation, acceptance, decline and deletion verified.
- Deletion confirmation and cancellation verified.
- Invalid input handling verified.
- Searches for nonexistent records tested.
- Foreign key protection verified.
- Confirmed attendance filtering verified.
- Available places calculation verified.
- Console exception handling verified.
- Web interface CRUD operations manually tested.
- Web confirmation and feedback dialogs tested.

### Original Sample Database

- 6 participants.
- 5 events.
- 9 invitations.

The database contents may change during application testing.

### Final Verification

- [x] Run all JUnit tests after frontend integration.
- [x] Verify the console application still works.
- [x] Verify database contents before presentation.
- [x] Verify installation instructions and documentation links.

## 8. Git and GitHub

- [x] Create a local repository.
- [x] Create a GitHub repository.
- [x] Connect local and remote repositories.
- [x] Push initial project setup.
- [x] Commit regularly in small increments.
- [x] Write descriptive commit messages.
- [x] Create feature branches.
- [x] Merge completed feature branches into main.
- [x] Maintain a separate GitHub Pages branch.
- [ ] Merge final documentation into main.

## 9. Documentation

- [x] Create initial README.
- [x] Create preliminary UML diagram.
- [x] Create preliminary flowchart.
- [x] Create requirements checklist.
- [x] Finalise UML diagram.
- [x] Finalise application flowchart.
- [x] Document database structure.
- [x] Include installation and setup instructions.
- [x] Document application usage.
- [x] Include website preview link.
- [x] Acknowledge fictional content and AI-generated images.

## 10. Personal Enhancements

- [x] Establish fictional society concept.
- [x] Establish visual theme.
- [x] Create themed sample events.
- [x] Design HTML/CSS interface.
- [x] Apply consistent black, dusty rose and ivory styling.
- [x] Create an elegant event catalogue.
- [x] Display event availability.
- [x] Design participant invitation views.
- [x] Integrate the frontend with Java.
- [x] Create an independent web application entry point.
- [x] Share backend logic between console and web interfaces.
- [x] Implement custom confirmation and feedback dialogs.
- [x] Publish static website preview using GitHub Pages.

The website is an optional extension to the Java SE project.
The static preview contains fictional sample data and does not
connect to the database.

## 11. Submission

- [ ] Complete final verification.
- [ ] Confirm GitHub repository is up to date.
- [ ] Provide repository access to the instructor.
- [ ] Submit the project.

## Assignment Sources

- [Event Management App](https://github.com/Elnaz-Azizi/project-test-1/blob/main/ProjectTest_EventManagementApp.md)
- [Project Test and Evaluation Guide](https://github.com/Elnaz-Azizi/project-test-1/blob/main/README.md)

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

## 6. Code Quality

- [x] Follow Java naming conventions.
- [x] Separate class responsibilities.
- [x] Maintain readable code.
- [x] Document important logic.
- [ ] Remove unnecessary code.

## 7. Testing — Recommended

- [x] Configure JUnit.
- [x] Test participant validation.
- [x] Test event validation.
- [x] Test duplicate invitation prevention.
- [x] Test capacity restrictions.
- [x] Test invitation status changes.
- [x] Test available places calculation.
- [x] Perform manual application testing.

### Current Testing Results

- 17 automated JUnit model tests passed.
- 20 DAO methods manually tested.
- 30 service-layer manual tests passed.
- Concurrent invitation acceptance tested.
- Duplicate invitation prevention verified.
- Event capacity restrictions verified.
- All 22 console menu operations manually tested.
- Individual and organisation participant updates verified.
- Event creation, updates and deletion verified.
- Invitation creation, acceptance, decline and deletion verified.
- Deletion confirmation and cancellation verified.
- Invalid menu input, email addresses and date formats tested.
- Searches for nonexistent records tested.
- Foreign key protection verified.
- Overbooking protection verified.
- Confirmed attendance filtering verified.
- Available places calculation verified.
- Console exception handling verified.
- No unfinished console menu placeholders remain.
- All 17 JUnit tests passed after console implementation.
- Original database record counts restored after testing.

### Final Sample Database State

- 6 participants.
- 5 events.
- 9 invitations.

The console interface is fully implemented and manually tested.
Further regression testing will be performed after frontend
development and final code review.

## 8. Git and GitHub

- [x] Create a local repository.
- [x] Create a GitHub repository.
- [x] Connect local and remote repositories.
- [x] Push initial project setup.
- [x] Commit regularly in small increments.
- [x] Write descriptive commit messages.
- [x] Create a feature branch.
- [x] Merge the completed feature branch into main.

## 9. Documentation

- [x] Create initial README.
- [x] Create preliminary UML diagram.
- [x] Create preliminary flowchart.
- [x] Create requirements checklist.
- [ ] Finalise UML diagram.
- [ ] Finalize application flowchart.
- [x] Document database structure.
- [ ] Include installation and setup instructions.
- [ ] Document application usage.

## 10. Personal Enhancements

- [x] Establish fictional society concept.
- [x] Establish visual theme.
- [x] Create themed sample events.
- [ ] Design HTML/CSS interface.
- [ ] Apply consistent black, dusty rose and ivory styling.
- [ ] Create an elegant event catalogue.
- [ ] Display event availability.
- [ ] Design participant invitation views.
- [ ] Explore frontend integration with Java.

## 11. Examination Preparation

- [ ] Prepare project introduction.
- [ ] Explain UML and architecture.
- [ ] Demonstrate working functionality.
- [ ] Demonstrate exception handling.
- [ ] Demonstrate database persistence.
- [ ] Prepare code walkthrough.
- [ ] Discuss challenges and improvements.
- [ ] Practise the 10–15 minute presentation.

## Assignment Sources

- [Event Management App](https://github.com/Elnaz-Azizi/project-test-1/blob/main/ProjectTest_EventManagementApp.md)
- [Project Test and Evaluation Guide](https://github.com/Elnaz-Azizi/project-test-1/blob/main/README.md)

# UML Class Diagram

## The Society of Impossible Occasions

### 1. Domain Model

```mermaid
classDiagram
    class Participant {
        <<abstract>>
        -int id
        -String name
        -String email
        +getId() int
        +getName() String
        +getEmail() String
        +setName(String name)
        +setEmail(String email)
        +getParticipantType() String
    }

    class IndividualParticipant {
        +getParticipantType() String
    }

    class OrganisationParticipant {
        -String organisationName
        +getOrganisationName() String
        +setOrganisationName(String name)
        +getParticipantType() String
    }

    class Event {
        -int id
        -String title
        -String description
        -LocalDateTime startTime
        -LocalDateTime endTime
        -String location
        -int capacity
    }

    class Invitation {
        -int id
        -Event event
        -Participant participant
        -InvitationStatus status
        +getId() int
        +getEvent() Event
        +getParticipant() Participant
        +getStatus() InvitationStatus
        +setStatus(InvitationStatus status)
    }

    class InvitationStatus {
        <<enumeration>>
        PENDING
        ACCEPTED
        DECLINED
    }

    Participant <|-- IndividualParticipant
    Participant <|-- OrganisationParticipant
    Event "1" -- "0..*" Invitation
    Participant "1" -- "0..*" Invitation
    Invitation --> InvitationStatus
```

### Domain Model Explanation

- Participant is an abstract class containing shared participant information.
- IndividualParticipant and OrganisationParticipant inherit from Participant.
- OrganisationParticipant contains additional organisation information.
- An event can have zero or many invitations.
- A participant can receive zero or many invitations.
- Each invitation belongs to one participant and one event.
- InvitationStatus defines the three possible invitation responses.

### 2. Application Architecture

```mermaid
classDiagram
    class Main
    class ApplicationController
    class ConsoleView
    class WebMain
    class ParticipantPageHandler
    class EventPageHandler
    class InvitationPageHandler
    class ParticipantService
    class EventService
    class InvitationService

    class ParticipantDAO {
        <<interface>>
    }

    class EventDAO {
        <<interface>>
    }

    class InvitationDAO {
        <<interface>>
    }

    class ParticipantDAOImpl
    class EventDAOImpl
    class InvitationDAOImpl
    class DatabaseConnection

    Main --> ApplicationController
    ApplicationController --> ConsoleView
    ApplicationController --> ParticipantService
    ApplicationController --> EventService
    ApplicationController --> InvitationService

    WebMain --> ParticipantPageHandler
    WebMain --> EventPageHandler
    WebMain --> InvitationPageHandler

    ParticipantPageHandler --> ParticipantService
    EventPageHandler --> EventService
    EventPageHandler --> InvitationService
    InvitationPageHandler --> InvitationService
    InvitationPageHandler --> ParticipantService
    InvitationPageHandler --> EventService

    ParticipantService --> ParticipantDAO
    EventService --> EventDAO
    InvitationService --> InvitationDAO
    InvitationService --> ParticipantDAO
    InvitationService --> EventDAO

    ParticipantDAO <|.. ParticipantDAOImpl
    EventDAO <|.. EventDAOImpl
    InvitationDAO <|.. InvitationDAOImpl

    ParticipantDAOImpl --> DatabaseConnection
    EventDAOImpl --> DatabaseConnection
    InvitationDAOImpl --> DatabaseConnection
```

### Architecture Explanation

The application is divided into separate layers:

| Layer | Responsibility |
|---|---|
| Model | Represents the application objects |
| View | Handles console input and output |
| Controller | Controls the console application flow |
| Web | Handles HTTP requests and website pages |
| Service | Handles business logic |
| DAO | Handles database operations |
| Config | Provides the database connection |

Both the console and web interfaces use the same service and DAO layers.

This separation allows the user interface to change without duplicating the business logic or database operations.

### Object-Oriented Principles

- Encapsulation: Private fields with controlled access through methods.
- Inheritance: Participant subclasses inherit shared properties and behaviour.
- Abstraction: Abstract classes and DAO interfaces define common behaviour.
- Polymorphism: Different participant types can be handled through the Participant class.

The diagrams focus on the main classes and relationships rather than listing every method and implementation detail.

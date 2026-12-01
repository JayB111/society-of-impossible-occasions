
# The Society of Impossible Occasions

*Some things deserve a beautiful ending.*

## Project Overview

A Java SE Event Management Application developed as an individual project for the Lexicon Java course.

The application is based on a fictional society that organises unusual and humorous events, including:

- A Funeral for Your Bad Decisions
- Funeral for Terrible Haircuts
- Burial of Questionable Romances
- Memorial for Impulse Purchases
- Grand Burial of Common Sense

The application provides a console interface and an optional web interface. Both interfaces use the same business logic and MySQL database.

## Website Preview

[Visit The Society of Impossible Occasions](https://jayb111.github.io/society-of-impossible-occasions/)

The GitHub Pages website is a static preview containing fictional sample data. Database operations and form submissions are only available when running the actual Java application.

## Application Features

### Event Management
- Create, view, search, update and delete events.
- Display upcoming events.
- Validate event dates and guest capacity.
- Display available places.

### Participant Management
- Register individual participants and organisations.
- View and search registered participants.
- Update and delete participant details.

### Invitation Management
- Invite participants to events.
- Accept or decline invitations.
- Search and delete invitations.
- Prevent duplicate invitations.
- Prevent event overbooking.

### Additional Information
- Display invitations for a specific event.
- Display events associated with a participant.
- Display confirmed attendance.
- Calculate remaining event capacity.

## Technologies

- Java 21
- Maven
- MySQL
- JDBC
- JUnit 5
- Java HTTP Server
- HTML, CSS and JavaScript
- Git and GitHub

## Object-Oriented Programming

The application uses:

- Encapsulation through private fields, getters and setters.
- Inheritance through the Participant subclasses.
- Abstraction through abstract classes and DAO interfaces.
- Polymorphism through individual and organisation participants.
- Separation of responsibilities between the application layers.

## Project Structure

| Package | Responsibility |
|---|---|
| config | Database connection |
| controller | Console application flow |
| dao | Database operations |
| exception | Custom exceptions |
| model | Domain classes |
| service | Business logic |
| view | Console interface |
| web | Web server and page handlers |

## Database

The application uses a MySQL relational database named `society_events`.

The database contains three tables:

- participants
- events
- invitations

Primary keys, foreign keys and database constraints maintain data integrity.

Prepared statements are used for database operations. Transactions are used to protect event capacity when accepting invitations or updating event capacity.

## Installation and Setup

### 1. Prerequisites

- Java JDK 21
- Maven
- MySQL Server
- IntelliJ IDEA or another Java IDE
- MySQL Workbench or another MySQL client

### 2. Clone the Repository

```bash
git clone https://github.com/JayB111/society-of-impossible-occasions.git
cd society-of-impossible-occasions
```

Access to the private repository is required.

### 3. Set Up the Database

Open MySQL Workbench and connect to your MySQL server.

Execute the following SQL files in order:

1. `src/main/resources/schema.sql`
2. `src/main/resources/data.sql`

The schema creates the database and tables.

The data script inserts fictional participants, events and invitations. Run it once on a newly created database to avoid duplicate sample data.

### 4. Configure the Database Connection

Copy:

`src/main/resources/db.properties.example`

Save the copy as:

`src/main/resources/db.properties`

Update the configuration with your local MySQL connection details and credentials.

The actual database credentials are excluded from Git using `.gitignore`.

### 5. Run the Console Application

Open the project in IntelliJ IDEA as a Maven project.

Make sure MySQL is running.

Locate and run:

`se.lexicon.Main`

Use the numbered menu options to manage participants, events, invitations and additional information.

### 6. Run the Optional Web Application

Locate and run:

`se.lexicon.web.WebMain`

Open the following address in your browser:

http://127.0.0.1:8080

The web application uses the same database and service layer as the console application.

The console application and web application can be started independently.

## Testing

The project includes 17 JUnit tests covering:

- Participant creation and validation.
- Event creation and validation.
- Invitation creation and validation.

Additional manual testing was performed on the database, DAO layer, service layer, console application and web interface.

Manual testing included:

- CRUD operations.
- Invalid input handling.
- Duplicate invitation prevention.
- Event capacity restrictions.
- Database relationships.
- Invitation status changes.
- Attendance and availability calculations.

## Documentation

- [Application Flowchart](docs/FLOWCHART.md)
- [UML Class Diagram](docs/UML.md)
- [Database Documentation](docs/DATABASE.md)
- [Requirements Checklist](docs/REQUIREMENTS.md)

## Version Control

Git and GitHub were used throughout development.

Separate feature branches were created for:

- Model classes
- JDBC connection
- DAO layer
- Service layer
- Console interface
- Web interface
- Final documentation

The static website preview is maintained separately on the `gh-pages` branch.

## Project Status

Application development is complete.

The console application is the primary application for the Java SE examination. The web interface is an optional extension demonstrating how the same backend can support different user interfaces.

## Acknowledgements

Developed as part of the Lexicon Java course.

The society, its members and its extraordinary occasions are fictional.

The website images were created using AI image generation.

---

*Life is short. Make your farewells fabulous.*

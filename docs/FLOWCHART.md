
# Application Flowchart

## The Society of Impossible Occasions

### 1. Console Application

```mermaid
flowchart TD
    A([Start Main]) --> B[Initialise DAOs, services and controller]
    B --> C[Display main menu]
    C --> D{Select option}

    D -->|1| E[Manage participants]
    D -->|2| F[Manage events]
    D -->|3| G[Manage invitations]
    D -->|4| H[Display information]
    D -->|0| I([Exit application])
    D -->|Invalid option| C

    E --> J[Select operation]
    F --> J
    G --> J
    H --> J

    J --> K[Read and validate input]
    K --> L{Valid input?}

    L -->|No| M[Display error message]
    L -->|Yes| N[Call service layer]

    N --> O[DAO layer]
    O --> P[Connect to MySQL using JDBC]
    P --> Q[Execute database operation]

    Q --> R{Successful?}
    R -->|Yes| S[Display result]
    R -->|No| M

    N -->|Business rule violation| M

    S --> T[Return to submenu]
    M --> T
    T --> J
    J -->|Back| C
```

### 2. Optional Web Application

```mermaid
flowchart TD
    A([Start WebMain]) --> B[Initialise DAOs and services]
    B --> C[Start Java HTTP server]
    C --> D[Open website in browser]
    D --> E{HTTP request}

    E -->|Static resource| F[Load HTML, CSS, JavaScript or image]
    E -->|Dynamic page or form| G[Web page handler]

    G --> H[Validate input when required]
    H --> I[Service layer]
    I --> J[DAO layer]
    J --> K[MySQL database]

    K --> L[Generate HTML response or redirect]
    H -->|Invalid input| M[Display error message]
    I -->|Business rule violation| M
    J -->|Database error| M

    F --> N[Display page in browser]
    L --> N
    M --> N

    N --> E
```

### 3. Invitation Acceptance and Capacity Control

```mermaid
flowchart TD
    A([Accept invitation]) --> B[Begin database transaction]
    B --> C[Lock associated event]
    C --> D[Count other accepted invitations]
    D --> E{Available capacity?}

    E -->|Yes| F[Update invitation status to ACCEPTED]
    F --> G[Commit transaction]
    G --> H([Invitation accepted])

    E -->|No| I[Rollback transaction]
    I --> J([Display capacity error])
```

## Explanation

The console application and optional web application have separate entry points but share the same service layer, DAO layer and MySQL database.

Input validation and business rules help prevent invalid information from entering the database.

Database transactions protect event capacity and prevent overbooking when invitations are accepted.

The GitHub Pages preview is independent of the Java application and does not connect to the database.

The flowcharts represent the main application processes and are simplified for readability.

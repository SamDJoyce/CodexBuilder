# Codex Builder

**A JavaFX desktop application for creating and managing Warhammer 40,000 4th Edition codex data.**

Codex Builder provides a graphical interface for creating, organizing, and maintaining the data used to represent Warhammer 40,000 4th Edition armies. It is designed to simplify the process of digitizing codex information by storing game data in a structured relational database rather than manually maintaining JSON files or spreadsheets.

## Features

Codex Builder provides CRUD (Create, Read, Update, Delete) functionality for the following data categories:

- **Wargear** – Create and manage weapons and equipment.
- **StatLines** – Define characteristics for Infantry, Vehicles, and Walkers.
- **Models** – Create and manage individual model descriptions.
- **Units** – Define units and their associated models.
- **Option Groups** – Organize available selections and restrictions.
- **Options** – Define selectable options and their associated requirements and effects.
- **Requirements** – Define restrictions and conditions associated with options.
- **Effects** – Define changes to models, units, and wargear resulting from selections.

The application maintains relationships between these entities through a relational database, helping ensure data consistency and referential integrity.

## Screenshots

Screenshots of the application can be added here.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Primary programming language |
| JavaFX 21 | Desktop graphical user interface |
| FXML | Interface layout definitions |
| CSS | Interface styling |
| Hibernate ORM 6.6 | Object-relational mapping and persistence |
| Jakarta Persistence (JPA) | Entity mapping and database annotations |
| H2 Database 2.4 | Embedded relational database |
| Maven | Dependency and build management |
| JUnit 5 | Automated testing |
| Mockito 5 | Mocking and isolated testing |

**Development environment:** Eclipse IDE and Scene Builder.

## Architecture

Codex Builder follows a Model-View-ViewModel (MVVM) architectural pattern.

The application separates responsibilities into several layers:

- **Model:** Domain entities representing the application's data and relationships.
- **View:** JavaFX and FXML components defining the graphical interface.
- **ViewModel:** Manages application state, JavaFX properties, validation, and operations.
- **Controller:** Connects the FXML views to their corresponding ViewModels and handles user interactions.
- **Repository:** Provides database access and persistence operations.
- **DAO:** Handles lower-level database access through Hibernate.

This separation improves maintainability and allows individual components to be tested independently.

## Installation

### Windows

Codex Builder is distributed as a standalone Windows installer.

1. Navigate to the [Releases](../../releases) page.
2. Download the latest `Codex Builder` Windows installer.
3. Run the installer and follow the installation instructions.
4. Launch Codex Builder from the Windows Start Menu or desktop shortcut.

The application includes its own Java runtime. A separate Java installation is not required.

### Database Storage

Codex Builder uses an embedded H2 database.

The application stores its database in the user's Windows application-data directory:

```text
%LOCALAPPDATA%\CodexBuilder\
```

Database files are maintained separately from the application installation, allowing user data to persist independently of application updates and uninstallation.

**Note:** Back up your database files before reinstalling or making significant changes to the application.

## Building from Source

### Prerequisites

To build and run the application from source, you will need:

- JDK 21
- Apache Maven
- Git
- An IDE such as Eclipse (optional)

### Clone the repository

```bash
git clone https://github.com/SamDJoyce/CodexBuilder.git
```

Navigate into the project directory:

```bash
cd CodexBuilder
```

### Build the application

```bash
mvn clean package
```

### Run the application

```bash
mvn javafx:run
```

Maven will download the required dependencies automatically.

## Testing

The project includes more than 700 automated test methods using JUnit 5 and Mockito.

Testing covers:

- **Model tests:** Entity construction, validation, inheritance, and domain behaviour.
- **ViewModel tests:** Application state, CRUD operations, input validation, and associated collections.
- **Repository tests:** Hibernate persistence, database operations, entity relationships, and transaction handling.
- **Controller and interface tests:** FXML loading, JavaFX bindings, user interactions, validation, and error handling.

Run the complete test suite using:

```bash
mvn test
```

## Deployment

Codex Builder is packaged as a standalone Windows desktop application using **JPackage**.

The deployment process:

1. Builds the application using Maven.
2. Collects the required runtime dependencies.
3. Creates a standalone application image with a bundled Java runtime.
4. Generates a Windows installer using JPackage and WiX Toolset.

The resulting installer provides Start Menu and desktop shortcuts and allows the application to be installed without requiring a separate Java runtime.

## Project Status

**Current release: v1.0.0**

The initial release provides the core functionality for creating and managing Codex data, including database persistence and standalone Windows deployment.

Future development may include:

- Exporting codex data to JSON for integration with the Army Builder application.
- Additional interface refinements.
- Further accessibility improvements.

## Acknowledgements

Developed by Sam Joyce as part of CST8412 – User Interface Design in Application Development at Algonquin College.

This project is an independent fan-made application and is not affiliated with or endorsed by Games Workshop.
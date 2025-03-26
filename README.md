# Mesmorize CLI

A Java-based CLI application for managing and organizing study materials with practice session support.

## Code Structure

The application is organized into several key components:

- `App.java`: Main application entry point that handles the CLI interface and user interactions
- `API.java`: Core business logic and database interactions
- `Database.java`: Database connection management
- `PropertyManager.java`: Configuration and property management
- `Account.java` & `Credentials.java`: User authentication models
- `Folder.java` & `StudyItem.java`: Core domain models for organizing study materials
- `Tree.java`: Handles the hierarchical display of folders and study items
- `Prompt.java`: Manages user input and menu displays

## Setup and Configuration

### 1. Database Configuration

Create a file at `./src/main/resources/app.properties` with the following variables:

```properties
database.url=jdbc:postgresql://localhost:50000/cs421
database.username=your_username
database.password=your_password
```

### 2. SSH Tunnel Setup

For local development, establish an SSH tunnel to the remote machine:

```bash
# <local-port>:<remote-target-host>:<remote-target-port> remote
ssh -L 50000:localhost:50000 cs421g111@winter2025-comp421.cs.mcgill.ca
```

>Note: if using the tunnel, the dsn in `database.url` is rightfully localhost:50000, not cs421g111... This is because of the ssh tunnel.

## Running the Application

### Development

To run the application while developing:

```bash
mvn exec:java -Dexec.mainClass=ecse421.g111.mesmorize.App
```

### Packaged

To create and run a packaged JAR:

```bash
mvn clean
mvn package
java -jar target/mesmorize-1.0-SNAPSHOT.jar
```
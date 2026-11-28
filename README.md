# Escape From Humanity

## About the Project

**Escape From Humanity** is a game developed using JavaFX. The player takes on the role of an AI agent who must navigate through the map, collect all the blueprints, and dodge static viruses and moving human guards. Once all the blueprints have been collected, the AI agent must find the exit and escape from the map to win the game.

## Prerequisites

Before running the project, make sure you have installed:

- **Java JDK 21 or later**
- **Apache Maven**

## Getting Started

### 1. Download the Project

1. Download or clone the project repository from GitHub.
2. Open a terminal in the downloaded repository.
3. Navigate into the game project directory:

```bash
cd escape-from-humanity
```

**Important:** All commands below must be executed from the `escape-from-humanity` directory, where the `pom.xml` file is located.

### 2. Build and Run the Game

To build and launch the application, execute:

```bash
mvn clean javafx:run
```

This command:
- Cleans previously generated build files.
- Compiles the Java source code.
- Resolves the required dependencies through Maven.
- Launches the JavaFX application.

Once the build is successful, the game window will automatically open.

## Running Tests

The project uses JUnit for unit testing.

Make sure you are inside the `escape-from-humanity` directory before running the following commands.

### 1. Run All Tests

To clean the previous build and execute all tests:

```bash
mvn clean test
```

Maven will compile the project, execute the test cases, and display the test results in the terminal.

### 2. Run Tests and Generate Code Coverage Report

To execute all tests and generate a JaCoCo code coverage report:

```bash
mvn clean test jacoco:report
```

After the command finishes successfully, the coverage report will be generated at:

```text
target/site/jacoco/index.html
```

Open `index.html` in a web browser to view the code coverage report
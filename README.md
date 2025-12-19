# Banking Kata

A simple banking application demonstrating basic deposit, withdrawal, and statement functionality.

## Prerequisites

- **Java Development Kit (JDK)**: Ensure you have Java installed (Java 8 or higher recommended).
- **Windows OS**: The provided scripts are `.bat` files for Windows.

## Installation

No specific installation is required beyond having Java installed. The project includes scripts to compile the source code.

## Running the Application

### 1. Start the Server

To compile the code and start the HTTP server, run:

```cmd
run_server.bat
```

The server will start on **port 8080**.

### 2. API Endpoints

Once the server is running, you can interact with it using `curl`, Postman, or a browser.

*   **Deposit**: `POST /deposit?amount={value}`
    *   Example: `curl -X POST "http://localhost:8080/deposit?amount=1000"`
*   **Withdraw**: `POST /withdraw?amount={value}`
    *   Example: `curl -X POST "http://localhost:8080/withdraw?amount=500"`
*   **Statement**: `GET /statement`
    *   Example: `curl "http://localhost:8080/statement"`

### 3. Run Demo App

To run a simple command-line demo that performs a sequence of transactions:

```cmd
run_tests.bat
```

*Note: This script will run unit tests, acceptance tests, and then the manual demo app.*

## Testing

To run the automated test suite (Unit and Acceptance tests):

```cmd
run_tests.bat
```

## Project Structure

*   `src/main/java`: Application source code
    *   `com.bank.BankServer`: Entry point for the HTTP server
    *   `com.bank.App`: Entry point for the command-line demo
*   `src/test/java`: Test code
*   `run_server.bat`: Script to compile and run the server
*   `run_tests.bat`: Script to compile and run tests

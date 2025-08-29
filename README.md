# Spring Boot OMS API

### A Mini Order Management System

This project is a complete, production-grade Mini Order Management System (OMS) REST API built with Java and the Spring Boot framework. It features a robust, multi-role security system to manage interactions between Buyers, Suppliers, and Admins in a containerized environment.

-----

## Core Features

  * **Backend:** Java 21 & Spring Boot 3
  * **Database:** PostgreSQL with schema migrations managed by **Flyway**.
  * **Security:** Role-based authorization (`BUYER`, `SUPPLIER`, `ADMIN`) using **Spring Security** and stateless **JWT** authentication.
  * **Supplier Functionality:**
      * Create and manage products.
      * Update stock/inventory levels.
      * View incoming orders for their products.
  * **Buyer Functionality:**
      * Browse all available products with pagination.
      * Place transactional orders with real-time stock checks to prevent overselling.
      * View their personal order history.
  * **Admin Functionality:**
      * Manage the full order lifecycle (e.g., approve, fulfill, cancel).
      * Trigger cascading stock deductions upon order approval.
      * View system-wide analytics.
  * **Real-time Updates:** Pushes order status updates to clients via **WebSockets**.
  * **Containerization:** The entire application stack (API + Database) is containerized with **Docker** and orchestrated by **Docker Compose** for easy, one-command setup.
  * **Robust Testing:** Includes a full suite of:
      * **Unit Tests** (JUnit 5 & Mockito).
      * **Integration Tests** against a real PostgreSQL database using **Testcontainers**.
  * **API Documentation:** Test-driven API documentation generated with **Spring REST Docs**.
  * **Logging:** Configured with SLF4J & Logback for structured, file-based logging.


## API Documentation

The API documentation is automatically generated from the tests to ensure it's always accurate.

1.  **Generate the documentation:**
    ```bash
    ./gradlew clean build
    ```
2.  **View the documentation:**
      * After the build is successful, open the following file in your browser:
        `build/docs/asciidoc/index.html`


## Getting Started

### Prerequisites

To build and run this project, you will need the following software installed:

  * **Java Development Kit (JDK) 21** or newer.
  * **Docker** and **Docker Compose**.

### Running the Application

This project is designed to be run easily with Docker. A single script handles building the application and starting all required services.

1.  **Clone the repository:**

    ```bash
    git clone <your-repo-url>
    cd spring-boot-oms-api
    ```

2.  **Make the scripts executable:**

    ```bash
    chmod +x run_project.sh test_endpoints.sh
    ```

3.  **Run the project:**

    ```bash
    ./run_project.sh
    ```

    This script will build the application JAR and then start the API and PostgreSQL containers in the background. The API will be available at `http://localhost:8080`.


## Usage and Testing

An interactive test script is provided to demonstrate all the major features of the API.

1.  **Start the application** using the `./run_project.sh` script as described above.
2.  **Run the interactive test script:**
    ```bash
    ./test_endpoints.sh
    ```
3.  Follow the on-screen prompts, pressing **Enter** to proceed through each step of the API demonstration, from user registration to placing and approving an order.


## Stopping the Application

To stop the application and remove the Docker containers, run:

```bash
docker compose down
```

To also delete the database data for a completely clean start next time, add the `-v` flag:

```bash
docker compose down -v
```
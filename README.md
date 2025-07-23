# QueryTrack Backend

![Java](https://img.shields.io/badge/Java-17-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-5.x-blue)
![Maven](https://img.shields.io/badge/Maven-3.x-red)
![Docker](https://img.shields.io/badge/Docker-20.x-blue)
![License](https://img.shields.io/badge/License-MIT-green)

A robust backend application for tracking and managing queries, built with Spring Boot. This service provides a RESTful API for user authentication, query creation, management, and retrieval, supporting different user roles and query statuses.

## ✨ Features

*   **User Authentication & Authorization:** Secure registration, login, and token refresh using JWT. Supports different user roles (e.g., USER, ADMIN).
*   **Query Management:** Create, retrieve, update, and delete queries.
*   **Query Status Tracking:** Queries can transition through various statuses (e.g., OPEN, IN_PROGRESS, RESOLVED).
*   **Categorization & Prioritization:** Assign categories and priorities to queries for better organization.
*   **Role-Based Access Control:** Ensures users can only access and modify queries according to their assigned roles.
*   **Database Migration:** Uses Flyway for reliable database schema evolution.
*   **Containerization:** Docker support for easy deployment and environment consistency.

## 🚀 Technologies Used

*   **Java 17:** The core programming language.
*   **Spring Boot 3.x:** Framework for building robust, production-ready applications.
*   **Spring Data JPA:** For simplified data access and persistence.
*   **Spring Security:** For authentication and authorization.
*   **PostgreSQL:** The relational database.
*   **Flyway:** Database migration tool.
*   **Lombok:** Reduces boilerplate code.
*   **JJWT:** Java JWT library for token handling.
*   **Maven:** Build automation tool.
*   **Docker & Docker Compose:** For containerization and local environment setup.
*   **JUnit 5 & Mockito:** For comprehensive unit testing.

## 🏁 Getting Started

Follow these steps to set up and run the project locally.

### Prerequisites

Before you begin, ensure you have the following installed:

*   Java Development Kit (JDK) 17 or higher
*   Apache Maven 3.6.0 or higher
*   Docker Desktop (includes Docker Engine and Docker Compose)

### 📦 Installation

1.  **Clone the repository:**
    ```bash
    git clone https://github.com/your-username/queryTrack-backend.git
    cd queryTrack-backend
    ```

2.  **Set up Environment Variables:**
    Create a `.env` file in the root directory of the project (`queryTrack-backend/`) and add the following environment variables. Replace the placeholder values with your actual database credentials and JWT secrets.

    ```
    DB_URL=jdbc:postgresql://localhost:5432/querytrackdb
    DB_USERNAME=queryuser
    DB_PASSWORD=querypassword
    SECRET_KEY=your_super_secret_jwt_key_at_least_32_chars_long
    ISSUER=your-app-issuer
    ```
    *Note: For `SECRET_KEY`, ensure it's a strong, random string at least 32 characters long.*

3.  **Start the Database (using Docker Compose):**
    This project uses Docker Compose to set up a PostgreSQL database.

    ```bash
    docker-compose up -d
    ```
    This command will start a PostgreSQL container in the background. Flyway will automatically apply database migrations when the Spring Boot application starts.

4.  **Build the Project:**
    ```bash
    mvn clean install
    ```
    This command compiles the project, runs tests, and packages the application into a JAR file.

5.  **Run the Application:**
    ```bash
    mvn spring-boot:run
    ```
    The application will start on `http://localhost:8080` by default.

## 🧪 Running Tests

To run all unit and integration tests:

```bash
mvn test
```
*Note: Tests are configured to use an in-memory H2 database for speed and isolation. You do not need a running PostgreSQL instance to run the tests.*

## 🤝 Contributing

Contributions are welcome! If you'd like to contribute, please follow these guidelines:

1.  **Fork the repository.**
2.  **Create a new branch** for your feature or bug fix: `git checkout -b feature/your-feature-name` or `bugfix/your-bugfix-name`.
3.  **Implement your changes**, adhering to the existing code style and architectural patterns (e.g., using interfaces for services, proper error handling).
4.  **Write unit tests** for your new features or bug fixes to ensure high code coverage and prevent regressions.
5.  **Run all tests** (`mvn test`) to ensure everything passes.
6.  **Commit your changes** with a clear and concise message.
7.  **Push your branch** to your forked repository.
8.  **Open a Pull Request** to the `main` branch of the original repository, describing your changes and their benefits.

### Code Standards

*   **Layered Architecture:** Maintain clear separation between controller, service, and repository layers.
*   **Interface-Driven Design:** Services should expose interfaces, and consumers should depend on these interfaces, not concrete implementations. This promotes loose coupling and testability.
*   **Error Handling:** Implement robust error handling using custom exceptions and global exception handlers.
*   **Logging:** Use SLF4J for logging important application events and errors.
*   **Test Coverage:** Strive for high unit test coverage, especially for business logic in services.
*   **Immutability:** Prefer immutable objects where appropriate (e.g., DTOs).

## 📄 License

This project is licensed under the MIT License

## 📧 Contact

For any questions or inquiries, please contact [gkvishal7@gmail.com].

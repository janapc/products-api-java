# Products API

This is a RESTful API for managing products and categories, built with Spring Boot.

## Technologies Used

*   Java 17
*   Spring Boot 3
*   Maven
*   PostgreSQL
*   Docker
*   Flyway
*   Lombok
*   Springdoc OpenAPI (for Swagger UI)

## Setup and Installation

### Prerequisites

*   Java 17
*   Maven
*   Docker
*   Docker Compose

### Running the Application

1.  **Clone the repository:**

    ```bash
    git clone https://github.com/janapc/products-api-java.git
    cd products-api
    ```

2.  **Create a `.env` file:**

    Create a `.env` file in the root of the project with the following content:

    ```
    POSTGRES_USERNAME=your-username
    POSTGRES_PASSWORD=your-password
    POSTGRES_DB=products
    POSTGRES_HOST=database
    POSTGRES_PORT=5432
    ```

3.  **Build and run the application with Docker Compose:**

    ```bash
    docker-compose up --build
    ```

    The application will be available at `http://localhost:8080`.

## API Documentation

The API documentation is available through Swagger UI at `http://localhost:8080/swagger-ui.html`.
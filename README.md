Of course, here is the `README.md` file in English.

-----

# PDF Generation Service 📄

This project is a **Spring Boot** microservice designed to dynamically generate PDF documents from HTML templates (processed with Thymeleaf) and JSON data.

The service's architecture is inspired by **Hexagonal Architecture (Ports and Adapters)** principles, aiming for a clean separation between the business logic (the "core") and infrastructural details like the REST API, template management, and the PDF generation library.

## Core Features ✨

* **REST API for PDF Generation**: A single endpoint to request the creation of a PDF.
* **Thymeleaf Template Engine**: Leverages the power of Thymeleaf to inject dynamic data into standard HTML templates.
* **Centralized Error Handling**: A `GlobalExceptionHandler` (`@RestControllerAdvice`) provides consistent and meaningful JSON error responses.
* **Input Validation**: API input is validated to ensure that required data (like `templateName`) is present.
* **Flexibility**: Designed to be easily extensible. Changing the PDF generation library or the template source (e.g., from files to a database) requires minimal, isolated changes.

-----

## Technology Stack 🛠️

* **Java (17+)**
* **Spring Boot 3.x**
* **Apache Maven**
* **Spring Web**: For creating the REST API.
* **Thymeleaf**: As the template engine.
* **OpenPDF & Flying Saucer**: For converting HTML to PDF.
* **(Optional) Spring Data MongoDB**: The reference links suggest the possibility of managing templates or data via a MongoDB database.

-----

## Prerequisites 📋

Before you begin, ensure you have the following installed:

* **JDK 17** or higher.
* **Apache Maven**.
* An API client like [curl](https://curl.se/) or [Postman](https://www.postman.com/) for testing the endpoint.

-----

## Installation and Startup 🚀

1.  **Clone the repository:**

    ```bash
    git clone <YOUR_REPOSITORY_URL>
    cd <PROJECT_FOLDER_NAME>
    ```

2.  **Build the project with Maven:**
    This command will download all dependencies and compile the source code.

    ```bash
    mvn clean install
    ```

3.  **Run the application:**

    ```bash
    mvn spring-boot:run
    ```

The service will now be running and listening on port **8080** by default.

-----

## How to Test the API 🧪

The application exposes a single endpoint for PDF generation.

#### Endpoint: `POST /api/pdf/generate`

This endpoint accepts a JSON request body containing the name of the template to use and a map of data to inject.

**Example `curl` Request:**

Make sure you have a template named `invoice_template.html` in the `src/main/resources/templates/` directory.

```bash
curl -X POST http://localhost:8080/api/pdf/generate \
-H "Content-Type: application/json" \
-d '{
      "templateName": "invoice_template.html",
      "outputFileName": "invoice-october-2025.pdf",
      "data": {
        "cliente": "ACME Corporation",
        "ordine": {
          "id": "ORD-2025-10-09",
          "data": "2025-10-09",
          "totale": 1250.75
        }
      }
    }' \
--output generated_invoice.pdf
```

**Payload Explanation:**

* `templateName`: (Required) The name of the HTML template file to use.
* `outputFileName`: (Optional) The name the file will have when downloaded. If omitted, "generated.pdf" will be used.
* `data`: A JSON object containing the key-value pairs that Thymeleaf will use to populate the template. The structure of this object must match the placeholders (`${...}`) in the template.

**Expected Outcome:**

* **On Success:** The request will return an **HTTP 200 OK** status. The response body will be the binary PDF file, which the `curl` command will save as `generated_invoice.pdf` thanks to the `--output` option.
* **On Error:**
    * If `templateName` is missing, you will receive a **400 Bad Request** status with a validation error message.
    * If the specified template does not exist, you will receive a **404 Not Found** status.
    * For any other errors, you will receive a **500 Internal Server Error** status.

-----

## Project Structure 📂

The code is organized to follow the principles of separation of concerns:

* `controller/`: Contains the `@RestController`s (the API input adapter). It is responsible for translating HTTP requests into service calls.
* `service/`: Contains the core business logic. It is independent of Spring Web.
* `exception/`: Contains custom exceptions (`TemplateNotFoundException`) and the global exception handler (`GlobalExceptionHandler`).

-----

## Reference Documentation

For further reference, please consider the following sections:

* [Official Apache Maven documentation](https://maven.apache.org/guides/index.html)
* [Spring Boot Maven Plugin Reference Guide](https://docs.spring.io/spring-boot/docs/current/maven-plugin/reference/html/)
* [Spring Web](https://docs.spring.io/spring-boot/docs/current/reference/html/web.html)
* [Thymeleaf with Spring](https://docs.spring.io/spring-boot/docs/current/reference/html/web.html#web.servlet.view-technologies.thymeleaf)
* [Accessing Data with MongoDB](https://spring.io/guides/gs/accessing-data-mongodb/)
* [Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/)

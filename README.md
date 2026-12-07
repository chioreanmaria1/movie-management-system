# Movie Management System

Spring Boot Application, that handles the screenings of movies, the customers and the staff of cinemas.

- Java: Version 17
- Build Tool: Maven

## Project Structure and Architecture

The project has a Model-Repository-Service-Controller structure.

```
src/main/java/com/example/moviemanagement/
|
|-- model/        # UML Entities (Theatre, Hall, Seat, Movie, Screening, Customer, Ticket, Staff, etc.)
|-- repository/   
|-- service/      # Business logic (CinemaService, CustomerService, StaffService, BookingService)
|-- controller/   # Web controllers for handling requests
|--exception/ #BusinessException, ErrorLogic

src/main/resources/
|
|-- templates/    # Thymeleaf pages, one folder per entity 
|-- data/         # JSON flat-file storage (one file per entity)
|-- application.properties
```

The interface `BaseRepository` defines the four operations common to all repositories: `findAll`, `findById`, `save`, and `delete`. Instead of separate repository classes per entity for every backend, repository beans are wired through profile-based configuration classes in `repository.config`:

- **`InMemoryRepository`** (`repository/memory/`, profile `memory`): stores entities in memory for fast, non-persistent runs.
- **`InFileRepository`** (`repository/file/`, profile `file`): persists entities as JSON arrays using Jackson's `ObjectMapper`, reading/writing files configured via `@Value` properties (`repository.*.file`) and generating UUIDs when saving new entities without an `id`.
- **`InDataBaseRepository`** (`repository/database/`, profile `mysql`): uses JPA's `EntityManager` inside `@Transactional` methods to persist, merge, query via JPQL, find, and remove entities in a relational database (such as MySQL).

When objects are saved, the internal lists inside entities (for example the list of halls inside a theatre) stay empty. This avoids data redundancy and keeps the repositories as the single source of truth, while still matching the UML structure. Relations are therefore resolved through ids and repository lookups, not through these lists.

### Services

| Service | Responsibility |
|---|---|
| CinemaService | Theatres, halls, seats, movies and screenings |
| CustomerService | Customers and their tickets |
| BookingService | Ticket creation, lookup and deletion |
| StaffService | Staff and staff assignments |

Services validate business rules and foreign keys before persisting or updating records. For example, a hall can only be saved if its theatreId refers to an existing theatre.

## Domain Model

```
Theatre ──< Hall ──< Seat
              │
              └──< Screening >── Movie
                       │
                       ├──< Ticket >── Customer
                       └──< StaffAssignment >── SupportStaff / TechnicalOperator
```

Seats use a grid of rows **A–T** and columns **1–20** (max hall capacity: 400 seats).

## Business Rules

### Availability

Theatres, halls and seats have an `available` flag that can be changed with `setTheatreAvailability`, `setHallAvailability` and `setSeatAvailability`.
- Marking a theatre as unavailable cascades `unavailable` down to its halls and seats; making a parent available does not automatically re-enable children so halls and seats can be managed individually.
- An unavailable theatre cannot receive new halls.
- An unavailable hall cannot receive new seats or new screenings.
- An unavailable seat cannot be booked.

### Screenings

- A screening can only be created in a hall that exists and is available.
- The movie of a screening must exist.
- Two screenings in the same hall cannot overlap in time. The end of a screening is its start plus the movie duration. A screening can start exactly when another one ends.

### Customers

- A customer must have a name.

### Staff

- A staff member must have a name.
- Support staff must have a role, and technical operators must have a specialization.
- A staff member must be either `SupportStaff` or `TechnicalOperator`.
- The id of a staff member must be unique across both types.
- A staff assignment requires an existing staff member and an existing screening.

## Booking

When a ticket is saved, the checks run in this order. The first failing check throws a `BusinessException`.

1. The customer must exist.
2. The screening must exist.
3. The seat must exist and be available.
4. The customer must be old enough to watch the movie being screened.
5. The seat must not already be booked for the same screening.
6. The seat must belong to the hall of the screening.

All lookups are validated before any of their values are used, so missing entities produce clear errors rather than `NullPointerException`s.

## Web Interface

The application has a simple server-rendered web interface built with Spring MVC and Thymeleaf. Each entity has its own controller and its own folder under `src/main/resources/templates/`, containing:
- **`index.html`:** a list of all records, with a delete button for each. The controller puts the list of entities in the model (for movies, under the name `movies`). The template goes through it with `th:each` and builds one table row per record. Each row has a small form with a Delete button that posts to `/movies/{id}/delete`.
- **`form.html`:** a form for adding a new record. The controller puts an empty object in the model (`movie`). The `<form>` is bound to it with `th:object`, and each input is bound to a field with `th:field="*{fieldName}"`. When the form is submitted, Spring fills the object with the entered values and passes it to the controller, which calls the service to save it.
- **`details.html`**: displays entity attributes in a definition list (`<dl>`) along with tables of related records (such as halls in a theatre, screenings for a movie, assignments and tickets for a screening, or tickets for a customer) using links to related details pages, with null-safe Thymeleaf checks.
- **`edit.html`:** a pre-filled form for updating an existing record. The id is shown as plain text (not editable). All other fields work the same way as in `form.html`. On submit, the controller calls the service to overwrite the record and redirects back to the index.

Special field types:

- **Enum fields:** shown as a `<select>`. The controller puts all the enum values in the model (for example `Genre.values()` under the name `genres`), and the template creates one `<option>` for each value.
- **Boolean fields:** shown as a checkbox (for example `ageRestricted`).

### Error Handling

- **`BusinessException` & `ErrorLogic`**: Domain/business errors are created via `BusinessException.getException(field, message)` or `BusinessException.getException(message)`. Controllers catch `BusinessException` and pass it to `ErrorLogic.addError(bindingResult, exception)`, which attaches field errors via `BindingResult.rejectValue(...)` when a target field is present or global errors via `BindingResult.reject(...)` otherwise.
- **Thymeleaf Form Errors (`th:errors`)**: Forms display field-level errors next to inputs using `#fields.hasErrors('fieldName')` and `th:errors="*{fieldName}"`, as well as global errors using `#fields.globalErrors()`.
- **`GlobalExceptionHandler`**: A `@ControllerAdvice` catches uncaught exceptions and renders `error.html` with an error title, message, and a link back to the previous page.

## Deletion Rules

The system uses three kinds of deletion, depending on how much the entity matters to the rest of the data. In every case, trying to delete an entity that does not exist throws a `BusinessException`.

1. **Hard delete with cascade:**
   The record is removed permanently, together with the dependent records that would otherwise point at nothing.
    - Entities: Theatre, Hall, Staff

2. **Hard delete with restriction:**
   The record is removed permanently, but only if nothing depends on it. Otherwise, the deletion is rejected with a `BusinessException`.
    - Entities: Movie, Customer, Screening

3. **Simple hard delete:**
   The record is removed with no side effects.
    - Entities: Seat, Ticket, StaffAssignment

### Known limitations
- Deleting a theatre or a hall does not check for screenings, so screenings may remain that refer to a hall that no longer exists.
- Deleting a seat does not check for tickets, so tickets may remain that refer to a seat that no longer exists.
- Making a hall or a seat available again does not check whether its parent (theatre or hall) is available.

## Data Storage
The application supports three storage backends selected via Spring profiles:

1. **JSON File Storage (`file`)**: All data is persisted as JSON files under `src/main/resources/data/`. Paths are configured in `application.properties`. No database setup is required — the app reads and writes these files directly on startup and on each save.

| File | Entity |
|---|---|
| `theatre.json` | Theatre |
| `hall.json` | Hall |
| `seat.json` | Seat |
| `movie.json` | Movie |
| `screening.json` | Screening |
| `ticket.json` | Ticket |
| `customer.json` | Customer |
| `support-staff.json` | SupportStaff |
| `technical-operator.json` | TechnicalOperator |
| `staff-assignment.json` | StaffAssignment |

2. **Database Storage (`mysql`)**: Persists data in a relational database via JPA (`EntityManager` and `InDataBaseRepository`), configured in `application.properties` and IDE data sources.
3. **Memory Storage (`memory`)**: Keeps data in memory via `InMemoryRepository` for the lifetime of the running process without persisting to disk.

On startup, `DataInitializer` seeds each empty entity repository with 10 valid sample records through the existing services. The `memory` profile is populated on every application run because its repositories are new each time. The `file` and `mysql` profiles seed only empty repositories/tables; existing data is not overwritten, so UI edits and deletions are preserved. The `file` and `memory` profiles exclude database auto-configuration and do not require a running MySQL server.

## Running the Application

```bash
mvn spring-boot:run
```

The application starts on http://localhost:8080 by default.


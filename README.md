# Theatre Ticket Booking Management System

Full-stack mini-project built with Spring Boot REST API, Spring Data JPA, a relational database, Bootstrap 5 and Vanilla JavaScript. API base path: `/api/v1/theatre-bookings`.

## Features
- Create, list, view, update and cancel ticket bookings.
- Reports by show date, movie name and customer name.
- Validates required names, show date, 24-hour show time, seats (> 0) and unit price (> 0).
- Calculates `totalAmount = seatsBooked * unitPrice` on the server. **Do not send `totalAmount` in POST/PUT JSON**; it is calculated automatically.
- Responsive UI with edit/cancel actions, report filters and summary totals.
- Seeds three demo bookings on first startup so you can see the output immediately. The demo rows are added only if the database is empty.

## Technology
- Java 17 or newer
- Spring Boot 3.3.5, Spring Web, Spring Data JPA, Jakarta Validation
- H2 file database by default (no MySQL setup/password needed)
- Optional MySQL profile
- HTML5, Bootstrap 5, Vanilla JavaScript (`fetch()`)

## Run in Eclipse (recommended)
1. Extract this ZIP to a normal folder (do not run it from inside the ZIP).
2. Open Eclipse → **File → Import → Maven → Existing Maven Projects**.
3. Select the extracted `theatre-ticket-booking-management-system` folder and click **Finish**.
4. Wait until Maven finishes downloading dependencies.
5. In Package Explorer, open `src/main/java` → `com.example.theatrebooking` → `TheatreBookingApplication.java`.
6. Right-click the file → **Run As → Java Application**.
7. Wait for the console message `Started TheatreBookingApplication`.
8. Open **http://localhost:8080/**. You should see the Theatre Ticket Booking dashboard and three sample records.

If port 8080 is already in use, stop the other application using that port or change `server.port` in `application.properties`.

## Database (default: H2 file database)
The project uses a local H2 file database by default. You do not need MySQL installed and you do not need to enter a root password. Data is stored in `theatrebookingdb` files in the project working directory and remains after restarting the app.

H2 console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:./theatrebookingdb`
- User Name: `sa`
- Password: leave blank
- Driver Class: `org.h2.Driver`

## Optional: use MySQL instead
The supplied project specification describes a MySQL table. To use MySQL, create a database (or let the URL create it) and run with the `mysql` profile. Set your own credentials; do not leave the example password if your MySQL account uses one.

Windows Command Prompt example:
```bat
set DB_URL=jdbc:mysql://localhost:3306/theatre_booking_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
set DB_USERNAME=root
set DB_PASSWORD=YOUR_MYSQL_PASSWORD
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

Alternatively, in Eclipse Run Configurations → Arguments → Program arguments, enter `--spring.profiles.active=mysql`, and set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` as environment variables.

## API endpoints
| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/theatre-bookings` | Create booking (201 Created) |
| GET | `/api/v1/theatre-bookings` | List bookings |
| GET | `/api/v1/theatre-bookings/{id}` | Fetch one booking |
| PUT | `/api/v1/theatre-bookings/{id}` | Update booking |
| DELETE | `/api/v1/theatre-bookings/{id}` | Cancel booking (204 No Content) |
| GET | `/api/v1/theatre-bookings/reports/date?showDate=2026-12-20` | Report by show date |
| GET | `/api/v1/theatre-bookings/reports/movie?movieName=Avatar` | Report by movie |
| GET | `/api/v1/theatre-bookings/reports/customer?customerName=Ananya` | Report by customer |

## Sample POST JSON
```json
{
  "customerName": "Anu Sharma",
  "movieName": "Avatar",
  "showDate": "2026-12-20",
  "showTime": "18:30",
  "seatsBooked": 2,
  "unitPrice": 180.00
}
```
Expected calculated amount: `360.00`.

## Project structure
```text
src/main/java/com/example/theatrebooking/
  TheatreBookingApplication.java
  controller/TheatreController.java
  entity/TheatreBooking.java
  exception/GlobalExceptionHandler.java
  repository/TheatreRepository.java
  service/TheatreService.java
src/main/resources/
  application.properties
  application-mysql.properties
  static/index.html
  static/css/style.css
  static/js/app.js
```

## Important troubleshooting
- If the console still says `Access denied for user 'root'@'localhost'`, you are running with the MySQL profile or an older project/configuration. For the default no-MySQL run, make sure `application.properties` is the one inside this extracted project and do not activate the `mysql` profile.
- If the browser says it cannot connect, first confirm the console prints `Started TheatreBookingApplication` and then open `http://localhost:8080/`.
- If the dashboard loads but API calls fail, open `http://localhost:8080/api/v1/theatre-bookings` and share the exact error/console screenshot.

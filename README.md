# Bus Reservation System

## Project Overview

The Bus Reservation System is a Java-based web application designed to facilitate the booking and management of bus tickets. It provides users with an intuitive interface to search for available buses, make reservations, and manage their bookings efficiently. The system is built with scalability and maintainability in mind, leveraging modern Java technologies and deployed on Apache Tomcat.

## Features

- Bidirectional route support (A–B–C–D and D–C–B–A)
- Intelligent seat overlap handling
- Real-time availability check via `/api/check`
- Seat reservation via `/api/reserve`
- Route reset and inspection via `/api/reset` and `/api/state`
- Simple HTML playground for API testing

## Architecture

The application follows a layered architecture pattern:

- **Presentation Layer:** JSP/Servlets handle user interactions and display views.
- **Service Layer:** Business logic and validation are implemented here.
- **Data Access Layer:** Interacts with the database using JDBC or JPA.
- **Database:** Stores user data, bus schedules, reservations, and more.

The application is packaged as a WAR file and deployed on Apache Tomcat 10.

## Setup & Build

### Prerequisites

- Java JDK 11 or higher
- Apache Maven 3.6 or higher
- Apache Tomcat 10.x

### Configuration

1. Clone the repository:
   ```bash
   git clone https://github.com/yourusername/bus-reservation.git
   cd bus-reservation
   ```

2. Configure the database connection in `src/main/resources/application.properties` or relevant config files.

3. Build the project using Maven:
   ```bash
   mvn clean package
   ```

## API Reference

### Search Buses

- **Endpoint:** `/api/buses/search`
- **Method:** `GET`
- **Parameters:**
  - `source` (string) — Source location
  - `destination` (string) — Destination location
  - `date` (string, format YYYY-MM-DD) — Travel date

- **Response Example:**
  ```json
  [
    {
      "busId": 101,
      "busName": "Express Line",
      "departureTime": "08:00",
      "arrivalTime": "12:00",
      "availableSeats": 15
    },
    {
      "busId": 102,
      "busName": "City Connect",
      "departureTime": "09:30",
      "arrivalTime": "13:30",
      "availableSeats": 8
    }
  ]
  ```

### Book Ticket

- **Endpoint:** `/api/bookings`
- **Method:** `POST`
- **Request Body Example:**
  ```json
  {
    "userId": 123,
    "busId": 101,
    "seats": 2,
    "travelDate": "2024-07-15"
  }
  ```

- **Response:**
  - Success: Booking confirmation details
  - Failure: Error message

## Testing

All data in the current implementation is stored in memory (RAM) only. **No database is used at this stage.** This means that any bookings, routes, or changes made through the application will be lost when the application is restarted. **This is a temporary, non-persistent setup and should not be used for production or long-term data storage.**

To run the available unit tests, execute:

```bash
mvn test
```

Tests cover:

- Service layer business logic
- API endpoint validations

No database setup or configuration is required for testing at this stage.

## Future Improvements

- Implement user authentication and profile management
- Develop an admin panel for managing buses, routes, and schedules
- Add email notifications for booking confirmations and cancellations
- Integrate MySQL or any compatible relational database
- Implement seat selection UI for users
- Add support for multiple payment gateways
- Enhance security with OAuth2 authentication
- Integrate real-time bus tracking
- Provide multilingual support
- Add mobile application support

## Deployment

### Build

```bash
mvn -q -e clean package
```

### Remove existing bus-reservation wars

```bash
rm -rf $(brew --prefix tomcat@10)/libexec/webapps/bus-reservation*
```

### Copy target/bus-reservation.war to TOMCAT_HOME/webapps/

```bash
cp target/bus-reservation.war $(brew --prefix tomcat@10)/libexec/webapps/
```

### (Optional) Start Tomcat

```bash
$(brew --prefix tomcat@10)/bin/catalina run
```

### (Optional) Find and kill existing instances

```bash
ps aux | grep tomcat
kill -9 <PID>
```
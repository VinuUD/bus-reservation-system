<div align="center">

# 🚍 Bus Reservation System

**Enactor Developer Assignment Submission**

<p>
  <img src="https://img.shields.io/badge/Java-17-blue.svg" alt="Java 17" />
  <img src="https://img.shields.io/badge/Maven-3.6%2B-brightgreen.svg" alt="Maven" />
  <img src="https://img.shields.io/badge/Tomcat-10.1-yellow.svg" alt="Tomcat 10.1" />
  <img src="https://img.shields.io/badge/JUnit-5-red.svg" alt="JUnit 5" />
  <img src="https://img.shields.io/badge/Mockito-Used-green.svg" alt="Mockito" />
</p>

</div>

---

## Overview

This repository contains the submission for the **Enactor Developer Assignment**, implementing a Bus Reservation System using Java Servlets **without any frameworks**. All logic and data are managed fully in-memory, providing RESTful APIs for seat availability, reservations, and system state. No database or persistence layer is used.

### Folder Structure
```text
bus-reservation/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── webapp/
│   └── test/
│       └── java/
├── pom.xml
├── README.md
└── ...
```

### Deployment Quick Start
```bash
# Clone the repository
git clone https://github.com/yourusername/bus-reservation.git
cd bus-reservation

# Build the project
mvn clean package

# Deploy the generated WAR to your Tomcat 10.1 server
cp target/bus-reservation.war <TOMCAT_HOME>/webapps/
```


# Bus Reservation System

## Project Overview

The Bus Reservation System is a Java Servlet-based web application designed to facilitate bus ticket booking and management entirely in memory. It provides a RESTful API to check seat availability, make reservations, reset the system state, and inspect the current reservation status. The system is implemented without any database or persistent storage, focusing on fulfilling the official Enactor Developer Assignment requirements.

## Features

- Bidirectional route support (A–B–C–D and D–C–B–A)
- Prevention of seat overlap across segments
- Price handling per seat reservation
- Unique reservation ID generation for each booking
- RESTful APIs for seat availability, reservation, system reset, state inspection, and health check

## API Endpoints

- **`GET /api/check`**  
  Checks seat availability for a specified route segment.

- **`POST /api/reserve`**  
  Reserves seats for a specified route segment and returns a unique reservation ID.

- **`POST /api/reset`**  
  Resets the entire system state, clearing all reservations.

- **`GET /api/state`**  
  Returns the current state of all reservations and seat allocations.

- **`GET /api/health`**  
  Provides a simple health check endpoint for system status.

## Architecture

The application is implemented as Java Servlets running on Apache Tomcat, maintaining all data in memory without any external database or persistence layer. This design simplifies deployment and aligns with the assignment's requirements for an in-memory reservation system.

## Setup & Build

### Prerequisites

- Java JDK 11 or higher
- Apache Maven 3.6 or higher
- Apache Tomcat 10.x

### Build Instructions

1. Clone the repository:
   ```bash
   git clone https://github.com/yourusername/bus-reservation.git
   cd bus-reservation
   ```

2. Build the project using Maven:
   ```bash
   mvn clean package
   ```

3. Deploy the generated WAR file (`target/bus-reservation.war`) to your Apache Tomcat server.

## Testing

The project includes unit tests written with JUnit 5 and Mockito to cover the core business logic and API validation. These tests ensure that seat overlap prevention, bidirectional routing, reservation ID generation, and price handling behave as expected.

To run the tests, execute:

```bash
mvn test
```

**Note:** Since the application is in-memory only, all reservation data is lost upon server restart.

## Limitations

- **In-Memory Data Storage:** All data is stored in RAM; no database or persistent storage is used. This means all reservations and state information will be reset when the application or server restarts.
- **No User Authentication:** The current implementation does not include user authentication or authorization.
- **Minimal UI:** The application primarily exposes RESTful APIs without a comprehensive user interface.

## Future Improvements

- Implement persistent storage (e.g., relational database) to retain reservation data across restarts.
- Add user authentication and profile management.
- Develop a user-friendly web UI for booking and managing reservations.
- Enhance API security and validation.
- Integrate payment gateway support.
- Expand testing coverage and include integration tests.
- Introduce a calendar and travel date selection to allow users to book seats for specific days, and extend APIs to handle date-based seat availability.

## Compliance with Assignment Requirements

This Bus Reservation System fully aligns with the official Enactor Developer Assignment by:

- Implementing an **in-memory Java Servlet-based** architecture without any database dependencies.
- Supporting **bidirectional routes** (A–B–C–D and D–C–B–A) with precise seat availability tracking.
- Preventing **seat overlap** across route segments to ensure accurate reservations.
- Handling **price calculations** per seat reservation.
- Generating **unique reservation IDs** for each booking.
- Providing the required **RESTful API endpoints**: `/api/check`, `/api/reserve`, `/api/reset`, `/api/state`, and `/api/health`.
- Including **unit tests** using JUnit 5 and Mockito to validate business logic and API functionality.
- Warning about the **in-memory limitation**, clarifying that data resets on application restart.
- Offering a clear path for **future enhancements** such as persistence, authentication, and UI improvements.

This implementation meets all core requirements specified in the assignment while maintaining simplicity and clarity in design.
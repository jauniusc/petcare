# PetCare

A pet care booking system with three clients on one MySQL database: a **Spring Boot REST API** with an **Android app** for pet owners and caregivers, and a **JavaFX desktop app** for pet care companies and administrators.

Pet owners find a service (vet visit, grooming, walking, pet sitting), pick a free time slot and book it. Caregivers set their working hours, confirm and carry out bookings, and log what they did. Companies manage their services, staff and bookings from the desktop app.

Built as an individual course project for *Programming Technologies* (Software Engineering, VILNIUS TECH, 2026).

## Screenshots

**Android: pet owner** books a free slot and chats with the caregiver. **Android: caregiver** logs a visit and sets working hours.

| Free slots for a service | Chat about a booking | Caregiver during a visit | Caregiver's working hours |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/android-free-slots.png" width="200" alt="Free time slots for a dog walking service"> | <img src="docs/screenshots/android-chat.png" width="200" alt="Messages between owner, caregiver and company"> | <img src="docs/screenshots/android-caregiver-visit.png" width="200" alt="Caregiver starts, finishes and logs a visit"> | <img src="docs/screenshots/android-caregiver-schedule.png" width="200" alt="Weekly schedule with breaks"> |

**Desktop: company or admin** manages bookings and services.

![Bookings tab with free slots for rescheduling](docs/screenshots/desktop-reservations.png)

![Services tab with assigned caregivers and booking history](docs/screenshots/desktop-services.png)

The interface is in Lithuanian; all names in the screenshots are made up.

## Architecture

![Architecture](docs/diagrams/06-architecture.png)

## Features

**Pet owners (Android)**
- Register, sign in and manage their pets
- Search services by type, city, price, species, pet size, duration, location, rating and free time; sort by price, rating or popularity
- See free slots per caregiver for a chosen day, book one, cancel it
- Chat with the caregiver about a booking, leave reviews, comment on companies (threaded replies)

**Caregivers (Android)**
- Set a weekly schedule with breaks, a limit on pets at once, and vacations
- Confirm, start and finish bookings; record actions, distance walked, feeding, photos and incidents

**Companies and admins (JavaFX desktop)**
- Manage users, pets, services and which caregivers provide them
- Calendar of bookings, reschedule or reassign a booking to another caregiver
- Moderate messages, reviews and comments

### Free slot calculation

The core of booking is `CalendarUtils.getFreeSlots` (`api/.../utils/CalendarUtils.java`). For a service and a day it walks the caregiver's working hours in steps of the service duration and drops a slot when it:

- is in the past or would end after the working day,
- overlaps a break or an unavailable period (caregiver vacation or a period when the service is not offered),
- would exceed the caregiver's limit of pets at the same time, counting existing bookings that are not cancelled.

The API checks the slot again when a booking is created, so a slot that has just been taken cannot be booked twice. Activity diagram: [`docs/diagrams/08-free-slot-activity.png`](docs/diagrams/08-free-slot-activity.png).

## Tech stack

| Part | Technologies |
|---|---|
| API (`api/`) | Java 21, Spring Boot 4, Spring Data JPA / Hibernate, MySQL, BCrypt password hashing, token authentication |
| Desktop (`desktop/`) | Java 21, JavaFX 21 (FXML), Hibernate 6 / JPA |
| Android (`android/`) | Java, Android SDK (min 30), Gson, `HttpURLConnection` |
| Database (`db/`) | MySQL 8, schema generated from the JPA entities, demo data |
| Tests | JUnit, Mockito, MockMvc, H2 (MySQL mode), GitHub Actions |

## Running it

You need Docker, JDK 21, and Android Studio for the mobile app.

**1. Database**

```bash
docker compose up -d
```

This starts MySQL 8.4 on `localhost:3306` and loads `db/01-schema.sql` and `db/02-seed.sql`. To start over with fresh demo data: `docker compose down -v && docker compose up -d`.

Without Docker, run the two SQL files in order on a local MySQL server.

**2. API**

```bash
cd api
./mvnw spring-boot:run
```

The API listens on `http://localhost:8080`. The database connection can be changed with `DB_URL`, `DB_USER` and `DB_PASSWORD`.

**3. Android app**

Open `android/` in Android Studio and run it on an emulator. The app calls the API at `http://10.0.2.2:8080`, which is the host machine as seen from the emulator.

**4. Desktop app**

```bash
cd desktop
./mvnw javafx:run
```

The desktop app connects straight to the database (`desktop/src/main/resources/META-INF/persistence.xml`).

### Demo accounts

Every password is `demo123`.

| Username | Role | Signs in on |
|---|---|---|
| `admin` | Administrator | Desktop |
| `laimingos` | Company "Laimingos letenos", Vilnius | Desktop |
| `pukuotas` | Company "Pūkuotas draugas", Kaunas | Desktop |
| `jonas`, `ruta`, `petras` | Caregivers | Android |
| `ona`, `tomas` | Pet owners | Android |

The demo data has upcoming bookings for next week, a finished walk with an incident and a review, a chat, and a comment thread. The interface is in Lithuanian.

## Tests

```bash
cd api
./mvnw test
```

- `CalendarUtilsTest`: free slot rules (working hours, breaks, capacity, vacations, past slots)
- `UserControllerTest`: sign-in through MockMvc, including that the password hash never leaves the API and that blocked users and companies cannot sign in on mobile
- `ServiceRepoTest`: the service search query run against H2 in MySQL mode

They also run on every push in GitHub Actions.

## API overview

| Area | Endpoints |
|---|---|
| Accounts | `POST /api/validateUser`, `POST /api/clients`, `GET /api/users/{id}/rating` |
| Pets | `GET /api/pets/my`, `POST /api/pets`, `PUT/DELETE /api/pets/{id}` |
| Services | `GET /api/services/search`, `GET /api/services/{id}`, `GET /api/services/{id}/free-slots?date=` |
| Bookings | `POST /api/reservations`, `GET /api/reservations/my`, `GET /api/reservations/{id}`, `PUT .../{cancel,confirm,start,finish,work}`, photos and incidents |
| Schedule | `GET/PUT /api/schedule/my` |
| Messages, reviews, comments | `/api/reservations/{id}/messages`, `/api/messages`, `/api/reviews`, `/api/companies/{id}/comments`, `/api/comments` |

Authenticated endpoints read the token from the `Authorization` header.

## Project structure

```
api/       Spring Boot REST API: controllers, JPA entities, repositories, slot calculation
desktop/   JavaFX app for companies and admins (Hibernate, FXML)
android/   Android app for pet owners and caregivers
db/        MySQL schema and demo data
docs/      UML and ER diagrams from the design (labels in Lithuanian)
```

## Design documents

Diagrams made in Visual Paradigm during the design phase: [context](docs/diagrams/01-context.png), [use cases](docs/diagrams/02-use-cases.png), [ER model](docs/diagrams/03-er-diagram.png), class diagrams ([1](docs/diagrams/04-classes-users-services-schedule.png), [2](docs/diagrams/05-classes-reservations-messages-reviews.png)), [Android sign-in sequence](docs/diagrams/07-android-login-sequence.png), [booking states](docs/diagrams/09-reservation-states.png).

## Known limitations

- Sign-in tokens are kept in memory, so they are lost when the API restarts.
- The Android app talks to the API over plain HTTP for local development only.
- The desktop app connects to the database directly instead of through the API.

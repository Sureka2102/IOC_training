# Haven Hotel Property Management

A beginner-friendly hotel management app with a React dashboard, Spring Boot REST API, and MySQL database.

## High-level design

```text
React UI (frontend/src)
        | JSON REST + session cookie
        v
Spring Boot API (backend/src/main/java/com/example/hotel)
  Authentication | Rooms | Guests | Bookings & billing
  Housekeeping   | Reports | Validation & error responses
        |
        v
MySQL (rooms, guests, bookings)
```

The backend is organized into controllers (REST endpoints), a small service for booking rules, repositories (database access), entities, and security/error-handling configuration. The UI is a single-page dashboard with separate screens for the same modules.

## Requirements

- Java 17+
- Maven 3.6+
- Node.js 18+
- MySQL 8+

## Start the database

Create a MySQL account that can create/use the `hotel_management` database. The application creates the database and tables automatically on first startup.

Set credentials in the terminal before starting Spring Boot:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-mysql-password"
```

Optionally set a different database URL with `DB_URL`. The default is `jdbc:mysql://localhost:3306/hotel_management`.

## Run the application

Start the backend from the `backend` folder:

```powershell
cd backend
mvn spring-boot:run
```

In another terminal, start the frontend from the `frontend` folder:

```powershell
cd frontend
npm install
npm run dev
```

Open [http://localhost:5173](http://localhost:5173).

## Demo sign-ins

| Role | Username | Password |
| --- | --- | --- |
| Admin | `admin` | `admin123` |
| Staff | `staff` | `staff123` |

These are development defaults. Override them with `HOTEL_ADMIN_PASSWORD` and `HOTEL_STAFF_PASSWORD` before starting the backend. Accounts are held in memory for this starter project; room, guest, and booking records are stored in MySQL.

## REST API

All endpoints are under `/api`. Sign in first; the API keeps the authenticated session in an HTTP-only session cookie.

| Module | Endpoints |
| --- | --- |
| Authentication | `POST /auth/login`, `GET /auth/me`, `POST /auth/logout` |
| Rooms | `GET /rooms`, `GET /rooms/availability?checkIn=YYYY-MM-DD&checkOut=YYYY-MM-DD`, `POST /rooms`, `PUT /rooms/{id}`, `DELETE /rooms/{id}`, `PUT /rooms/{id}/cleaning` |
| Guests | `GET /guests`, `POST /guests`, `PUT /guests/{id}`, `DELETE /guests/{id}` |
| Bookings | `GET /bookings`, `POST /bookings`, `PUT /bookings/{id}/cancel`, `PUT /bookings/{id}/check-in`, `PUT /bookings/{id}/check-out` |
| Payments & billing | `GET /payments/{bookingId}/bill` |
| Reports | `GET /reports/summary` |

Rooms can only be created, updated, or deleted by admins. Booking dates, guest details, rates, room capacity, duplicate values, and booking overlaps are checked by the API. Errors return a useful message in an `error` field.

## Notes

- Currency is shown in USD in the starter UI; change the `money` formatter in `frontend/src/App.jsx` to use your property's currency.
- For a production deployment, store staff accounts in the database, use HTTPS, configure secure cookie settings, and replace the demo passwords.

# MedBrief

MedBrief is a healthcare SaaS platform that helps families manage medical records, medications, appointments, and health measurements in one place.

## Key Features

- **Authentication**: User registration, login, JWT-based sessions, and password reset (forgot/reset via email)
- **Family Profiles**: Create families, add members with relations (Self, Spouse, Child, Parent, Other), and manage member details
- **Reports & PDF Auto-Extraction**: Upload medical reports (PDF/images), auto-extract lab measurements from PDF text using Apache PDFBox, review and save parsed values, view visit summaries
- **Medicines & Reminders**: Track prescriptions with dosage and reminder times, mark doses as taken, view today's reminders, and receive rule-based alerts (missed dose, course ended, starting soon)
- **Measurement Comparison**: Compare lab results over time with HIGH/LOW/NORMAL status badges and trend grouping
- **Follow-Ups**: Track pending and completed follow-up actions (Lab Review, Specialist, Dental, Refill, Checkup, Other)
- **Doctor Visit Summaries**: Record visit date, doctor name, purpose, findings, recommendations, and next visit date per report

## Tech Stack

- **Backend**: Spring Boot 3.2.0, Java 17, MySQL 8.0, Hibernate/JPA, Apache PDFBox 3.0.2, Spring Mail (Gmail SMTP), BCrypt password hashing
- **Frontend**: React 18, Vite, React Router, Axios, CSS variables design system (deep teal theme)
- **Build**: Maven Wrapper (`./mwv.cmd`), npm

## Project Structure

```
MedBrief/
├── backend/
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/com/medbrief/
│           │   ├── controller/       # REST controllers (Family, Medicine, Report, Auth, etc.)
│           │   ├── dto/              # Request/Response DTOs
│           │   ├── entity/           # JPA entities (User, Family, Medicine, Report, etc.)
│           │   ├── exception/        # Global exception handling
│           │   ├── repository/       # Spring Data JPA repositories
│           │   ├── security/         # JWT auth filter, CurrentUserAccessor
│           │   └── service/          # Business logic (FamilyService, MedicineService, PdfMeasurementExtractorService, etc.)
│           └── resources/
│               ├── application.yml   # Spring config (DB, mail, JWT)
│               └── ...
├── frontend/
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── App.jsx
│       ├── index.css                 # Design system (CSS variables, components)
│       ├── components/
│       │   ├── Sidebar.jsx
│       │   └── ProtectedRoute.jsx
│       ├── context/
│       │   └── AuthContext.jsx
│       ├── pages/
│       │   ├── DashboardPage.jsx
│       │   ├── FamilyProfiles.jsx
│       │   ├── ReportsPage.jsx
│       │   ├── MedicinePage.jsx
│       │   ├── ComparisonPage.jsx
│       │   ├── FollowUpsPage.jsx
│       │   ├── LoginPage.jsx
│       │   ├── RegisterPage.jsx
│       │   ├── ForgotPasswordPage.jsx
│       │   └── ResetPasswordPage.jsx
│       └── services/
│           └── api.js                # Axios instance with JWT interceptor
├── uploads/reports/                  # Uploaded report files (created at runtime)
└── README.md
```

## Local Setup

### Prerequisites

- Java 17 (Eclipse Adoptium or OpenJDK)
- Maven (or use the included Maven Wrapper `./mwv.cmd`)
- Node.js 18+ and npm
- MySQL 8.0 running on localhost:3306
- Gmail account with 2FA and an App Password (for password reset emails)

### Backend (port 8081)

1. Create the MySQL database:
   ```sql
   CREATE DATABASE medbrief CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. Navigate to the backend directory:
   ```powershell
   cd C:\Users\saipa\desktop\MedBrief\backend
   ```

3. Set environment variables (PowerShell):
   ```powershell
   $env:DB_USERNAME="root"
   $env:DB_PASSWORD="siva@999"
   $env:JWT_SECRET="change-me-in-production-min-32-chars-secret"
   $env:MAIL_USERNAME="your-gmail@gmail.com"
   $env:MAIL_PASSWORD="your-16-char-gmail-app-password"
   ```

   To persist env vars across sessions:
   ```powershell
   [System.Environment]::SetEnvironmentVariable("DB_USERNAME", "root", "User")
   [System.Environment]::SetEnvironmentVariable("DB_PASSWORD", "siva@999", "User")
   [System.Environment]::SetEnvironmentVariable("JWT_SECRET", "change-me-in-production-min-32-chars-secret", "User")
   [System.Environment]::SetEnvironmentVariable("MAIL_USERNAME", "your-gmail@gmail.com", "User")
   [System.Environment]::SetEnvironmentVariable("MAIL_PASSWORD", "your-16-char-app-password", "User")
   ```

4. Start the backend:
   ```powershell
   ./mwv.cmd spring-boot:run
   ```

   The backend will be available at `http://localhost:8081`.

### Frontend (port 5173)

1. Navigate to the frontend directory:
   ```powershell
   cd C:\Users\saipa\desktop\MedBrief\frontend
   ```

2. Install dependencies (first time only):
   ```powershell
   npm install
   ```

3. Start the development server:
   ```powershell
   npm run dev
   ```

   The frontend will be available at `http://localhost:5173` and proxies `/api` requests to `http://localhost:8081`.

4. Build for production:
   ```powershell
   npm run build
   ```

### Gmail App Password Setup

1. Enable 2-Step Verification on your Google Account
2. Go to Google Account → Security → 2-Step Verification → App passwords
3. Generate a password for "Mail"
4. Use that 16-character password as `MAIL_PASSWORD`

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login and receive JWT |
| POST | `/api/auth/forgot-password` | Request password reset link |
| POST | `/api/auth/reset-password` | Reset password with token |
| GET | `/api/families` | List user's families |
| POST | `/api/families` | Create a family |
| DELETE | `/api/families/{id}` | Delete a family (head only) |
| GET | `/api/families/{id}/members` | List family members |
| POST | `/api/families/{id}/members` | Add a family member |
| DELETE | `/api/families/{id}/members/{memberUserId}` | Remove a family member |
| GET | `/api/medicines` | List medicines |
| POST | `/api/medicines` | Create a medicine |
| GET | `/api/reminders/today` | Today's medication reminders |
| GET | `/api/alerts` | Rule-based medication alerts |
| POST | `/api/reports/upload` | Upload a medical report |
| GET | `/api/reports` | List reports |
| POST | `/api/reports/{id}/extract-measurements` | Auto-extract measurements from PDF |
| POST | `/api/reports/{id}/measurements` | Add a measurement |
| POST | `/api/reports/{id}/measurements/bulk` | Bulk save measurements |
| DELETE | `/api/reports/{id}` | Delete a report |
| GET | `/api/followups` | List follow-ups |
| POST | `/api/followups` | Create a follow-up |

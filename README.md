
# Placement Deadline Tracker

A Java-based console application that helps students manage placement and internship applications, track deadlines, and monitor application progress in one place.

## Problem Statement

Students often receive internship and placement opportunities through emails, WhatsApp groups, college notices, and job portals. Managing multiple deadlines and application statuses can become difficult.

The Placement Deadline Tracker provides a simple way to organize applications, monitor upcoming deadlines, and maintain application records.

## Features

- **Add Applications:** Store company name, job role, deadline, and application status.
- **View Applications:** Display all applications sorted by deadline.
- **Upcoming Deadlines:** Filter applications due within the next 7 days.
- **Deadline Alerts:** Automatically identify overdue and upcoming applications.
- **Search Applications:** Search using company name or job role.
- **Update Status:** Update application progress.
- **Delete Applications:** Remove unwanted application records.
- **Input Validation:** Prevent empty fields, invalid dates, past deadlines, and invalid statuses.
- **CSV Data Storage:** Automatically save and load application records.
- **CSV Escaping:** Support commas and double quotes in company names and job roles.

## Technology Stack

- **Language:** Java
- **Date Handling:** Java Date and Time API (`LocalDate`, `ChronoUnit`)
- **Data Storage:** CSV file
- **File Handling:** Java NIO (`Files`, `Path`)
- **Collections:** ArrayList, List, Iterator
- **Version Control:** Git and GitHub

## Application Menu

1. Add Application
2. List All Applications
3. Applications Due in 7 Days
4. Search Application
5. Update Application Status
6. Delete Application
7. Exit

## How to Run

### Prerequisites

- Java JDK 11 or later
- Terminal or VS Code

### Steps

Clone the repository:

```bash
git clone https://github.com/Harshada-Chavan22/placement-deadline-tracker.git
```

Navigate to the project directory:

```bash
cd placement-deadline-tracker
```

Compile the Java program:

```bash
javac Main.java
```

Run the application:

```bash
java Main
```

## Data Storage

Application records are stored locally in `applications.csv`.

Each record contains:

- Company name
- Job role
- Application deadline
- Application status

The application loads saved records when it starts and updates the CSV file whenever records are added, updated, or deleted.

## Application Status Options

- Not Applied
- Applied
- OA
- Interview
- Offer
- Rejected

## Testing

The following scenarios are intended for manual verification:

- Adding valid application details
- Rejecting empty company and role fields
- Rejecting invalid and past deadlines
- Rejecting invalid application statuses
- Saving and loading application records
- Handling commas and double quotes in CSV fields
- Searching by company name and role
- Updating application status
- Deleting application records
- Filtering applications due within seven days

## Limitations

- Console-based interface; no web or mobile interface.
- Local CSV storage; no cloud synchronization.
- No automated email or notification reminders.
- Single-user application.
- CSV fields support single-line values only.
- Updating and deleting records currently use company name, so duplicate company names may need additional identification.

## Future Improvements

- Build a React-based web interface.
- Add email and deadline notifications.
- Introduce database integration using MySQL or MongoDB.
- Add user authentication.
- Provide application analytics and progress reports.
- Add automated unit and integration tests.

## Author

**Harshada Shivaji Chavan**

Final Year B.Tech Computer Engineering  
R. C. Patel Institute of Technology, Shirpur

- GitHub: https://github.com/Harshada-Chavan22
- Portfolio: https://harshadas-portfolio.vercel.app/

---

Built as an engineering project to simplify placement and internship application tracking.

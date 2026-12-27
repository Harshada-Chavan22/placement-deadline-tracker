# Placement Deadline Tracker

A Java console application for final-year students to track placement
and internship applications in one place, instead of scattered
WhatsApp messages, emails and college notices.

## Features
- Add a company, role, application deadline and status
- List all applications sorted by deadline
- View only applications due in the next 7 days
- Automatic [DUE SOON] and [OVERDUE] flags
- Data is saved to applications.csv and loaded on restart

## How to run
javac Main.java
java Main

## Tech
Java, file handling with CSV, java.time for deadline calculation

## Limitations
- Console only, no notifications yet
- One user, local file only
- Company names cannot contain commas

## Author
Harshada Shivaji Chavan, Final Year BTech Computer Engineering,
R. C. Patel Institute of Technology
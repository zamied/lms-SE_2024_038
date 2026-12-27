# Library Management System (LMS)

Desktop Library Management System built with Java Swing, SQLite (JDBC), and multithreading for **SENG 12233 – Object-Oriented Programming**.

**Author:** S.A. Zahmi  
**Index Number:** SE/2024/038

## Features
- Add Books, DVDs, and Magazines with input validation
- Live search across library items
- Borrow and return items with custom exception handling
- SQLite persistence (`lms.db`) via DAO pattern
- Loan report and loan history (`JOIN` query)
- Non-blocking background import (`SwingWorker`) with progress bar
- Daemon thread (`overdue-checker`) periodically checking overdue loans
- Thread-safe (`synchronized`) access to shared library state

## Architecture (MVC & Packages)
- `lms` — entry points (`GuiMain`, `Main`, `RaceDemo`, `DaoDemo`)
- `lms.model` — domain entities (`LibraryItem`, `Book`, `DVD`, `Magazine`, `Member`, `Student`, `Staff`, `Loanable`, `Reservable`)
- `lms.service` — business logic & workers (`Library`, `LibraryController`, `Repository`, `OverdueChecker`, `ImportWorker`)
- `lms.dao` — SQLite persistence (`Database`, `ItemDAO`, `MemberDAO`, `LoanDAO`)
- `lms.ui` — Swing GUI (`MainFrame`)
- `lms.exception` — custom exceptions (`ItemNotAvailableException`, `MemberNotFoundException`, `DataAccessException`)

## How to Run
From IntelliJ: run `lms.GuiMain`.  
From the built JAR:
```bash
java -cp "lms.jar;lib/*" lms.GuiMain
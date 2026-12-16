# Library Management System (SENG 12233)

A desktop Library Management System written in Java 21 with Swing and SQLite.

![Library Management System](docs/week11-restart.png)

## Features
- Catalogue of Books, DVDs, and Magazines (inheritance, abstract class, interfaces)
- Members: Students (3 items) and Staff (10 items)
- Borrow and return workflows with custom exceptions and clear error dialogs
- Search and loan report (generics and streams)
- Persistent SQLite storage in `lms.db` (JDBC, DAO pattern, foreign keys)
- Background sample book import with progress bar (`SwingWorker`) and daemon overdue checker thread

## Run
**With Maven**
```bash
mvn package
java -jar target/lms-1.0-shaded.jar
```

**With demo overdue period (0 days)**
```bash
java -Dlms.loan.days=0 -jar target/lms-1.0-shaded.jar
```

## Architecture
```text
lms.model     - Book, DVD, Magazine, Member, Student, Staff, Loanable, Reservable (MODEL)
lms.ui        - MainFrame, ImportWorker                                           (VIEW)
lms.service   - LibraryController, Library, Repository, OverdueChecker            (CONTROLLER + business rules)
lms.dao       - Database, ItemDAO, MemberDAO, LoanDAO                             (DATA ACCESS)
lms.exception - ItemNotAvailableException, MemberNotFoundException, DataAccessException
```

## Author
Prabodha Dilsara - SE/2024/026
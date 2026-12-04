# Campus Equipment Loan System

COMP 371 – Object Oriented Modeling and Design, Fall 2026 (team project, 2 members)

A console application for lending shared campus equipment (laptops, projectors, cameras, kits).
Borrowers request equipment, an equipment manager approves or rejects requests, hands the item over and
receives it back. Rules include eligibility checks, borrower-type limits and loan periods, mandatory rejection
reasons, a strict loan lifecycle (State pattern) and borrower-type-specific late fees (Strategy pattern).
Data is stored in MongoDB behind a Repository abstraction.

| Item | Value |
|---|---|
| Team members | Anshparteek Singh/ student ID: 300216419; Yashmeet Saini / student ID: 300217325 |
| Git repository URL | https://github.com/Anshparteek-Singh/Vibe_Coders |
| Technical demonstration video URL |https://youtu.be/4skFnD797Yk|
| Exact JDK version | OpenJDK 21.0.13 (JDK 21). TODO: run `java -version` on your machine and update this line if different |
| Build tool | Maven 3.8+ (`pom.xml` included) |
| Database | MongoDB (Atlas recommended, local MongoDB also works) |


## 1. Prerequisites

* JDK 21 (`java -version` and `javac -version` must report 21)
* Maven 3.8 or newer (`mvn -version`)
* A MongoDB database (MongoDB Atlas free cluster, or a local `mongod`)

## 2. Build and dependencies

Dependencies (MongoDB Java driver `mongodb-driver-sync` 5.2.1, JUnit Jupiter 5.10.2) are declared in `pom.xml`
and downloaded automatically by Maven.

```
mvn clean compile
```

## 3. MongoDB configuration (no credentials are stored in the project)

The application reads its configuration from environment variables:

| Variable | Required | Meaning |
|---|---|---|
| `MONGODB_URI` | yes | MongoDB connection string |
| `MONGODB_DATABASE` | no | Database name (default `campus_equipment_loans`) |

**Atlas:** create a free cluster, create a database user, allow your IP address under *Network Access*, then copy the
connection string from *Connect → Drivers* (it looks like `mongodb+srv://<user>:<password>@<cluster>/...`).

**Local MongoDB:** start `mongod` and use `mongodb://localhost:27017`.

Set the variables in the same terminal you run the application from:

```
# Windows PowerShell
$env:MONGODB_URI = "mongodb+srv://<user>:<password>@<cluster>.mongodb.net/"
# Windows cmd
set MONGODB_URI=mongodb://localhost:27017
# macOS / Linux
export MONGODB_URI="mongodb://localhost:27017"
```

Collections (`equipment`, `borrowers`, `loans`) are created automatically on first save.
Never commit the connection string; `.gitignore` excludes `.env` files.

## 4. Run the application

```
mvn compile exec:java
```

(If Maven prints a lot of logging, add `-q`.)  The console menu appears. Data is saved in MongoDB and is still
there the next time you start the application.

A throw-away mode without a database is available **for development only**:

```
mvn compile exec:java -Dexec.args="--memory"
```

### Quick demo walk-through

1. Menu **12** – load sample data (equipment `EQ-001`…`EQ-005`; borrowers `BR-S1` student, `BR-F1` faculty, `BR-T1` staff).
2. **3** – search available equipment (try `camera`).
3. **4** – request a loan: borrower `BR-S1`, equipment `EQ-001`. Note the loan id (`LN-…`).
4. **11** – list pending requests. **5** – approve the loan id. **7** – check it out (shows the due date: 7 days for a student).
5. **4** with `BR-F1` and `EQ-001` – refused, equipment is not available.
6. **13** – advance the system date by 9 days (demo only), **10** – the loan is now overdue; **4** for `BR-S1` is refused because of the overdue loan.
7. **8** – return the loan (not damaged): late fee for 2 days late = $2.00.
8. **6** on a new request with a blank reason is refused; **5** on a rejected/returned loan is refused (invalid state transition).
9. Exit, start again, **9** with `BR-S1` – the history is still there (MongoDB persistence).

## 5. Run the automated tests

```
mvn test
```

runs the unit and UI integration tests (30 tests, no database needed – they use in-memory repositories).

MongoDB round-trip tests (skipped unless `MONGODB_URI` is set; they use a separate scratch database
`campus_equipment_loans_test` that they drop afterwards):

```
mvn test -Dtest=MongoRepositoryIT
```

## 6. Project structure

```
src/main/java/com/campus/loan
  Main.java                    composition root (chooses Mongo or in-memory repositories)
  ui/ConsoleApp.java           console interface (no business rules)
  service/                     LoanService, EquipmentService, BorrowerService, EquipmentAvailability, SampleData, AdjustableClock
  policy/                      BorrowingPolicy (Strategy) + Student/Faculty/Staff policies + registry
  domain/                      Equipment, Borrower, Loan, LoanState classes (State), enums, exceptions
  repository/                  repository interfaces
  repository/mongo/            MongoDB implementations + MongoConnection
  repository/memory/           in-memory implementations (tests, --memory)
src/test/java/com/campus/loan  JUnit 5 tests
docs/diagrams/                 PlantUML sources (.puml) and rendered PNGs of every UML diagram
documentation.pdf              requirements, use cases, UML, architecture, patterns, decisions, traceability
```

## 7. Design summary

* **Repository** (required): services depend on `*Repository` interfaces; `repository.mongo` implements them with MongoDB.
* **Strategy** (`BorrowingPolicy`): loan limit, loan period and late-fee algorithm vary by borrower type.
* **State** (`LoanState`): REQUESTED → APPROVED → CHECKED_OUT → RETURNED, or REQUESTED → REJECTED.

See `documentation.pdf` for diagrams, the design decision record and the feature traceability table.

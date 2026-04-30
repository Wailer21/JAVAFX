# Vehicle Identification System

JavaFX MVC desktop application for managing administrator access, vehicle registration, service history, customer queries, insurance tracking, and police records.

## Features

- JavaFX `MenuBar` with refresh, export, lookup, and exit actions
- Resizable Windows desktop window with the operating system minimize, maximize, and close controls
- Login page with role-based portal access for Admin, Workshop, Customer, Insurance, and Police users
- Central user search by vehicle ID or registration number
- Role-aware `form.fxml` for adding and editing people from the Admin module
- `TableView` screens for Admin, Workshop, Customer, Insurance, and Police modules
- Owner contact lookup by vehicle registration for police verification and second-hand buyer checks
- `Pagination` for vehicle browsing and a `ScrollPane` activity feed with 20 vertically arranged records
- `ProgressBar` and `ProgressIndicator` for compliance tracking
- `DropShadow` and `FadeTransition` visual effects
- PostgreSQL integration using JDBC
- Exception handling for database and file errors
- Inheritance and polymorphism via `AccessProfile` subclasses and `User` subclasses (`AdminUser`, `PoliceUser`, `WorkshopUser`, `InsuranceUser`, `CustomerUser`)
- File handling through report export to `vehicle-system-report.txt`
- String manipulation and repetition through user-ID normalization and generated account IDs
- SQL `VIEW`s and `PROCEDURE`s included in `src/main/resources/db/schema.sql`

## Rubric Coverage

- `MVC pattern`: separate model, service, controller, and FXML view layers
- `Admin module`: access register, generated user IDs, and a role-adjusting person form
- `Workshop module`: vehicle registration, vehicle editing, and service record tables
- `Customer module`: customer records and owner queries
- `Insurance module`: policy tracking plus a table populated from SQL view data
- `Police module`: owner identification, contact details, reports, and violations loaded through JDBC
- `Procedures and views`: SQL views, constraints, validation rules, and stored procedures are defined in `src/main/resources/db/schema.sql` and used from the JDBC service layer
- `Exception handling`: JDBC and file operations protected with `try-catch`
- `File handling`: report export writes a text report to the project folder
- `Inheritance and polymorphism`: `AccessProfile` base class with multiple module-specific subclasses
- `Visible JavaFX controls`: the main workspace displays a `MenuBar`, `TableView` module pages, `Pagination`, `ScrollPane` with 20 activity rows, `ProgressBar`, `ProgressIndicator`, `DropShadow`, and `FadeTransition`
- `Database changes`: Admin, Workshop, Customer, Insurance, and Police actions write to PostgreSQL through JDBC

## Self Mark Estimate

| Criteria | Marks | Expected score |
| --- | ---: | ---: |
| Menu Bar, Pagination, ScrollPane, Progress Indicators | 10 | 10 |
| Model View Controller Pattern | 11 | 10 |
| Visual Effects (Fade & DropShadow) | 7 | 7 |
| PostgreSQL Integration via JDBC | 10 | 9 |
| GitHub Project Hosting | 7 | 0 until pushed |
| Inheritance and Polymorphism | 15 | 15 |
| Creativity and User Interface Design | 15 | 13 |
| Exception Handling | 5 | 5 |
| Documentation and Code Quality | 5 | 5 |
| Originality of Student Work | 15 | 13 |
| **Total before GitHub push** | **100** | **87** |
| **Total after GitHub push and repository link** | **100** | **94** |

## Database

- Database: `kholekhotha`
- Host: `dpg-d7nmmlrbc2fs738tgh50-a.oregon-postgres.render.com`
- Username: `root`
- JDBC URL used by the app:
  `jdbc:postgresql://dpg-d7nmmlrbc2fs738tgh50-a.oregon-postgres.render.com:5432/kholekhotha?sslmode=require`

Run the SQL script before using the live database:

```sql
\i src/main/resources/db/schema.sql
```

Then load your project records for customers, users, vehicles, service records, queries, insurance, police reports, and violations.

## Database Views And Procedures

Views:

- `vehicle_owner_overview`
- `vehicle_violation_summary`
- `insurance_tracking_overview`
- `police_vehicle_case_overview`
- `full_vehicle_details`

Procedures:

- `grant_user_access`
- `update_user_access`
- `delete_user_access`
- `add_vehicle`
- `update_vehicle`
- `create_customer_with_vehicle`
- `log_service_record`
- `add_customer_query`
- `add_insurance_record`
- `update_insurance_record`
- `add_police_report`
- `register_violation`
- `update_violation_status`
- `respond_customer_query`
- `get_full_vehicle_details`

## Admin Login

The system administrator credentials are hardcoded in `MainController`:

- Username: `wailer13`
- Password: `P@ssword10`

Other users log in with accounts created in the Admin module and stored in PostgreSQL.

## Run

```bash
mvn clean javafx:run
```

If Maven reports that `JAVA_HOME` is missing, set `JAVA_HOME` to your JDK installation first.

Build verification completed with:

```powershell
$env:JAVA_HOME='C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2\jbr'
$env:MAVEN_USER_HOME='C:\Users\Wailer\Downloads\groupassignment2\.m2'
$env:MAVEN_OPTS='-Dmaven.repo.local=C:\Users\Wailer\Downloads\groupassignment2\.m2\repository'
.\mvnw.cmd -q -DskipTests package
```

## GitHub

Create a Git repository locally, commit the project, then push it to your GitHub account and place the repository link here:

- GitHub repository: https://github.com/Wailer21/JAVAFX.git

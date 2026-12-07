# Use Case 8.7: Placement History, Implementation Plan

> **Use case text (from the Academic ERP PDF):**
> Allow the employee of outreach department to login and view the history of all placed/unplaced students. Give an interface to filter the details according to organisation, year, domain etc. On selection of a certain organisation show all placement history along with Alumni presently working there.

> **Stack (same as the 2.5 project):** **Spring Boot 4.2 (Java 21) + Spring Data JPA + MySQL 8** backend, **React 19 (Vite)** frontend using **only `useState` / `useEffect`**, **no router**, **`fetch`** (no axios), **Google OAuth2** through Spring Security.
> **Note:** neither PDF names a stack. The deliverables only say *"backend software as per design covered in class"*, *"database script as per best practices (create_xxx.sql, alter_xxx.sql, insert_xxx.sql)"* and *"Google OAuth with RBAC"*. Most of the 2.5 skeleton (security, exception handler, `client.js`, `reset_db.ps1`) can be reused as is.

---

## 0. What you must submit (from the Deliverables PDF)

| # | Deliverable | Weight | What it means for 8.7 |
|---|---|---|---|
| 1 | Software | 40% | React UI + Spring Boot backend for placement history with filters and an organisation view, **Google OAuth with RBAC (Admin + Normal User)**, **separate Gmail accounts** for each role, validation, and no 500s on expected errors |
| 2 | Database design (single PDF) | 20% | Class diagram of the relevant classes only, OR mapping, and SQL scripts `create_xxx.sql`, `alter_xxx.sql`, `insert_xxx.sql` |
| 3 | Individual demo / viva | 40% | Normal flow, exception flow, OAuth login with both roles, and knowing *where in the code* to change things |

---

## 1. Breaking the use case down

There are three functional pieces:

1. **History of all students, placed and unplaced.** One row per student: roll number, name, domain, graduation year, status (`PLACED` / `UNPLACED`), and for placed students the organisation, profile and date.
2. **Filters** on that list:
   - **status:** All / Placed / Unplaced
   - **organisation** (dropdown from `organisations`)
   - **year** (graduation year of the batch)
   - **domain** (dropdown from `domains`, e.g. `M.Tech CSE 2023`)
   - a summary strip that updates with the filters: total, placed, unplaced, placement %
3. **Select an organisation** to open its page:
   - its **offers** (`placement` rows) with intake, minimum grade, applied count and selected count
   - its **full placement history**: every application to its offers (`placement_student`) with status `APPLIED` / `SELECTED` / `REJECTED`
   - the **alumni presently working there** (`alumni_organisation` with `leaving_date IS NULL` or in the future)

The use case only **reads** data, so there are no create or update forms. RBAC, validation and the exception flows are where you earn marks.

### Two definitions to fix up front (be ready to justify them in the viva)

| Question | Decision | Why |
|---|---|---|
| What makes a student "placed"? | `students.placement_id IS NOT NULL` (the final offer they took). `placement_student` is the **application log**: one row per application with its `acceptance` status | The UML has both. Using `students.placement_id` gives a single, cheap source of truth for placed/unplaced, and `placement_student` keeps the full history (including rejections) for the organisation page |
| What does "year" mean? | `students.graduation_year` (the batch) | It exists for **both** placed and unplaced students. A placement date only exists for placed students, so filtering unplaced students by it is impossible |

Consistency rule (enforced by use case 8.6, which writes this data): if `students.placement_id = X` then there is a `placement_student` row for (X, that student) with `acceptance = 'SELECTED'`.

### Roles (RBAC)

The use case's actor is the **outreach employee**. The deliverables also require a Normal User role:

| Role | Who (looked up by Google email) | Can do |
|---|---|---|
| `ROLE_ADMIN` | Employee in the **Outreach** department (`employees` ⨝ `departments`) | Full history of all students, every filter, organisation page with applications and alumni (with contact details) |
| `ROLE_USER` | A **student** (`students.email`) | Only **their own** placement status and applications, plus the list of organisations and the **alumni presently working** at one (names, positions and batch, **no contact details**). Gets **403** on the full history and on the organisation's application history (other students' data) |
| (no access) | Email not in either table, **or an employee of another department** | Login is rejected and the page shows "You are not registered in the ERP" |

This split gives you exception flows to demo: a USER calls the history API (403), a USER opens an organisation's application history (403), and an Accounts employee tries to log in (rejected).

---

## 2. Tables needed (subset of the given UML)

From `ESD_Project_UML.jpg`, only these are relevant to 8.7:

| Table | Why it's needed | Key columns (from UML) |
|---|---|---|
| `departments` | Decides who is Outreach (admin) | `department_id`, `name`, `capacity` |
| `employees` | Admin login | `employee_id`, `first_name`, `last_name`, `email`, `title`, `photograph_path`, `department` FK |
| `domains` | Domain filter + shown per student | `domain_id`, `program`, `batch`, `capacity`, `qualification` |
| `students` | The history list + student login | `student_id`, `roll_number`, `first_name`, `last_name`, `email`, `cgpa`, `graduation_year`, `domain` FK, **`placement_id` FK** |
| `organisations` | Organisation filter + organisation page | `id`, `name`, `address` |
| `placement` | An offer by an organisation | `id`, `organisation` FK, `profile`, `description`, `intake`, `minimum_grade` |
| `placement_student` | Application log (history on the organisation page) | `id`, `placement_id` FK, `student_id` FK, `cv_application`, `about`, `acceptance`, `comments`, `date` |
| `alumni` | Alumni record of a former student | `id`, `email`, `contact_number`, `student_id` FK |
| `alumni_organisation` | Where alumni worked / work now | `id`, `organisation` FK, `alumni_id` FK, `position`, `joining_date`, `leaving_date` |

**Leave out** tables not used by 8.7: `placement_filter` (eligibility rules for 8.4/8.5), `organisation_hr` (8.1), `alumni_education` (8.2), specialisation, courses, grades, bills, hostel, etc. The deliverable asks for the relevant classes only. Where a kept table has an FK to a dropped table (`students.specialisation`), either drop the column or keep it nullable with no FK. Pick one and be ready to explain why.

> **"Presently working":** `alumni_organisation.leaving_date IS NULL OR leaving_date > CURRENT_DATE`. An alumnus who left keeps the row (it is history) but is not shown under "presently working".

> **Column name `date` in `placement_student`:** allowed in MySQL (non-reserved keyword). In Java call the field `appliedOn` with `@Column(name = "date")` so JPQL never has to say `ps.date`.

> **`cv_application`** stores a **file path** to the CV, never the file itself (same "do not save as blob" rule the PDF uses for photographs).

---

## 3. Database scripts (Deliverable #2c)

Follow the "best practice" split: **tables in `create`, constraints and FKs in `alter`, data in `insert`**.

Put the three files in `src/main/resources/db/` and rebuild the DB with the same `reset_db.ps1` as in 2.5 (drop database → create → alter → insert). Keep `spring.sql.init.mode=never` and `ddl-auto=validate`.

### `create_tables.sql`
```sql
CREATE TABLE departments (
  department_id INT AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(50) NOT NULL,
  capacity      INT         NOT NULL
);

CREATE TABLE employees (
  employee_id     INT AUTO_INCREMENT PRIMARY KEY,
  first_name      VARCHAR(50)  NOT NULL,
  last_name       VARCHAR(50),
  email           VARCHAR(100) NOT NULL,
  title           VARCHAR(50),
  photograph_path VARCHAR(255),
  department      INT
);

CREATE TABLE domains (
  domain_id     INT AUTO_INCREMENT PRIMARY KEY,
  program       VARCHAR(50) NOT NULL,
  batch         VARCHAR(10) NOT NULL,
  capacity      INT         NOT NULL,
  qualification VARCHAR(100)
);

CREATE TABLE organisations (
  id      INT AUTO_INCREMENT PRIMARY KEY,
  name    VARCHAR(100) NOT NULL,
  address VARCHAR(255)
);

CREATE TABLE placement (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  organisation  INT          NOT NULL,
  profile       VARCHAR(100) NOT NULL,
  description   VARCHAR(500),
  intake        INT,
  minimum_grade DECIMAL(4,2)
);

CREATE TABLE students (
  student_id      INT AUTO_INCREMENT PRIMARY KEY,
  roll_number     VARCHAR(20)  NOT NULL,
  first_name      VARCHAR(50)  NOT NULL,
  last_name       VARCHAR(50),
  email           VARCHAR(100) NOT NULL,
  photograph_path VARCHAR(255),
  cgpa            DECIMAL(4,2),
  total_credits   INT,
  graduation_year INT          NOT NULL,
  domain          INT,
  placement_id    INT
);

CREATE TABLE placement_student (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  placement_id   INT         NOT NULL,
  student_id     INT         NOT NULL,
  cv_application VARCHAR(255),
  about          VARCHAR(500),
  acceptance     VARCHAR(20) NOT NULL DEFAULT 'APPLIED',
  comments       VARCHAR(500),
  date           DATE        NOT NULL
);

CREATE TABLE alumni (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  student_id     INT          NOT NULL,
  email          VARCHAR(100) NOT NULL,
  contact_number VARCHAR(15)
);

CREATE TABLE alumni_organisation (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  organisation INT          NOT NULL,
  alumni_id    INT          NOT NULL,
  position     VARCHAR(100) NOT NULL,
  joining_date DATE         NOT NULL,
  leaving_date DATE
);
```

### `alter_tables.sql`
```sql
ALTER TABLE departments   ADD CONSTRAINT uq_dept_name   UNIQUE (name);
ALTER TABLE employees     ADD CONSTRAINT uq_emp_email   UNIQUE (email);
ALTER TABLE domains       ADD CONSTRAINT uq_domain      UNIQUE (program, batch);
ALTER TABLE students      ADD CONSTRAINT uq_stu_email   UNIQUE (email);
ALTER TABLE students      ADD CONSTRAINT uq_stu_roll    UNIQUE (roll_number);
ALTER TABLE organisations ADD CONSTRAINT uq_org_name    UNIQUE (name);
ALTER TABLE alumni        ADD CONSTRAINT uq_alumni_stu  UNIQUE (student_id);
ALTER TABLE alumni        ADD CONSTRAINT uq_alumni_mail UNIQUE (email);
ALTER TABLE placement_student ADD CONSTRAINT uq_ps UNIQUE (placement_id, student_id);

ALTER TABLE placement ADD CONSTRAINT chk_intake    CHECK (intake IS NULL OR intake > 0);
ALTER TABLE placement ADD CONSTRAINT chk_min_grade CHECK (minimum_grade IS NULL OR minimum_grade BETWEEN 0 AND 10);
ALTER TABLE students  ADD CONSTRAINT chk_cgpa      CHECK (cgpa IS NULL OR cgpa BETWEEN 0 AND 10);
ALTER TABLE placement_student ADD CONSTRAINT chk_acceptance
  CHECK (acceptance IN ('APPLIED','SELECTED','REJECTED'));
ALTER TABLE alumni_organisation ADD CONSTRAINT chk_ao_dates
  CHECK (leaving_date IS NULL OR leaving_date >= joining_date);

ALTER TABLE employees ADD CONSTRAINT fk_emp_dept
  FOREIGN KEY (department) REFERENCES departments(department_id) ON DELETE SET NULL;
ALTER TABLE students ADD CONSTRAINT fk_stu_domain
  FOREIGN KEY (domain) REFERENCES domains(domain_id) ON DELETE SET NULL;
ALTER TABLE students ADD CONSTRAINT fk_stu_placement
  FOREIGN KEY (placement_id) REFERENCES placement(id) ON DELETE SET NULL;
ALTER TABLE placement ADD CONSTRAINT fk_pl_org
  FOREIGN KEY (organisation) REFERENCES organisations(id) ON DELETE RESTRICT;
ALTER TABLE placement_student ADD CONSTRAINT fk_ps_placement
  FOREIGN KEY (placement_id) REFERENCES placement(id) ON DELETE CASCADE;
ALTER TABLE placement_student ADD CONSTRAINT fk_ps_student
  FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE;
ALTER TABLE alumni ADD CONSTRAINT fk_alumni_student
  FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE;
ALTER TABLE alumni_organisation ADD CONSTRAINT fk_ao_org
  FOREIGN KEY (organisation) REFERENCES organisations(id) ON DELETE RESTRICT;
ALTER TABLE alumni_organisation ADD CONSTRAINT fk_ao_alumni
  FOREIGN KEY (alumni_id) REFERENCES alumni(id) ON DELETE CASCADE;

CREATE INDEX idx_stu_grad_year ON students(graduation_year);
CREATE INDEX idx_ao_org_leave  ON alumni_organisation(organisation, leaving_date);
```

> **Why `RESTRICT` on organisation FKs:** this use case *is* history. Deleting an organisation must not silently wipe its offers and alumni records. MySQL refuses the delete until the history is dealt with on purpose.
> **Why no extra FK indexes:** InnoDB creates an index on every FK column automatically. Only the filter column (`graduation_year`) and the "presently working" lookup need their own.
> **CHECK constraints** are enforced from MySQL **8.0.16** onwards. A CHECK cannot use `CURRENT_DATE` (non-deterministic), so "presently working" stays in the query.

### `insert_data.sql` (enough data for a good demo)

Insert order matters because the FKs already exist: organisations and placements before students.

```sql
INSERT INTO departments (name, capacity) VALUES
 ('Admin', 10), ('Faculty', 50), ('Accounts', 10), ('Outreach', 10);

INSERT INTO employees (first_name, last_name, email, title, department) VALUES
 ('Outreach', 'Officer', 'your.outreach.account@gmail.com', 'Placement Head',    4),
 ('Neha',     'Kapoor',  'neha.kapoor@example.com',         'Placement Officer', 4),
 ('Ravi',     'Iyer',    'ravi.iyer@example.com',           'Accountant',        3);

INSERT INTO domains (program, batch, capacity, qualification) VALUES
 ('M.Tech CSE',  '2021', 120, 'B.Tech'),
 ('M.Tech CSE',  '2023', 120, 'B.Tech'),
 ('iM.Tech ECE', '2020',  60, '12th'),
 ('M.Tech CSE',  '2024', 120, 'B.Tech'),
 ('M.Sc DT',     '2023',  40, 'B.Sc');

INSERT INTO organisations (name, address) VALUES
 ('Acme Systems',     'Bengaluru'),
 ('Nimbus Analytics', 'Hyderabad'),
 ('Quanta Chips',     'Bengaluru'),
 ('Orbit Fintech',    'Pune'),
 ('Zenith Labs',      'Chennai');

INSERT INTO placement (organisation, profile, description, intake, minimum_grade) VALUES
 (1, 'Software Engineer', 'Campus hiring 2022-23', 3, 7.00),
 (2, 'Data Analyst',      'Campus hiring 2022-23', 2, NULL),
 (1, 'Software Engineer', 'Campus hiring 2024-25', 4, 7.50),
 (3, 'VLSI Engineer',     'Campus hiring 2024-25', 2, 7.50),
 (4, 'Backend Engineer',  'Campus hiring 2024-25', 2, 8.00),
 (2, 'ML Engineer',       'Campus hiring 2025-26', 2, 8.00);

INSERT INTO students (roll_number, first_name, last_name, email, cgpa, graduation_year, domain, placement_id) VALUES
 ('MT2021001',  'Karan',  'Mehta',  'karan.mehta@example.com',         8.40, 2023, 1, 1),
 ('MT2021002',  'Sneha',  'Pillai', 'sneha.pillai@example.com',        8.10, 2023, 1, 2),
 ('MT2021003',  'Vikram', 'Joshi',  'vikram.joshi@example.com',        7.20, 2023, 1, NULL),
 ('MT2023001',  'Ananya', 'Rao',    'ananya.rao@example.com',          8.60, 2025, 2, 5),
 ('MT2023002',  'Rohit',  'Verma',  'rohit.verma@example.com',         7.80, 2025, 2, 3),
 ('MT2023003',  'Divya',  'Menon',  'divya.menon@example.com',         6.90, 2025, 2, NULL),
 ('IMT2020001', 'Arjun',  'Das',    'arjun.das@example.com',           7.90, 2025, 3, 4),
 ('IMT2020002', 'Kavya',  'Reddy',  'kavya.reddy@example.com',         7.10, 2025, 3, NULL),
 ('MS2023001',  'Farhan', 'Ali',    'farhan.ali@example.com',          7.50, 2025, 5, NULL),
 ('MS2023002',  'Isha',   'Gupta',  'isha.gupta@example.com',          8.20, 2025, 5, NULL),
 ('MT2024001',  'Your',   'Name',   'your.student.account@gmail.com',  8.30, 2026, 4, NULL),
 ('MT2024002',  'Rahul',  'Sharma', 'rahul@example.com',               8.70, 2026, 4, 6),
 ('MT2024003',  'Priya',  'Nair',   'priya@example.com',               7.40, 2026, 4, NULL);

INSERT INTO placement_student (placement_id, student_id, cv_application, acceptance, date) VALUES
 (1,  1, 'cv/MT2021001.pdf',  'SELECTED', '2022-12-05'),
 (1,  3, 'cv/MT2021003.pdf',  'REJECTED', '2022-12-05'),
 (2,  2, 'cv/MT2021002.pdf',  'SELECTED', '2022-12-12'),
 (3,  5, 'cv/MT2023002.pdf',  'SELECTED', '2024-11-20'),
 (3,  6, 'cv/MT2023003.pdf',  'REJECTED', '2024-11-20'),
 (4,  7, 'cv/IMT2020001.pdf', 'SELECTED', '2024-10-15'),
 (4,  8, 'cv/IMT2020002.pdf', 'REJECTED', '2024-10-15'),
 (5,  4, 'cv/MT2023001.pdf',  'SELECTED', '2024-09-30'),
 (5,  5, 'cv/MT2023002.pdf',  'REJECTED', '2024-09-30'),
 (6, 12, 'cv/MT2024002.pdf',  'SELECTED', '2025-11-10'),
 (6, 11, 'cv/MT2024001.pdf',  'APPLIED',  '2025-11-10'),
 (6, 13, 'cv/MT2024003.pdf',  'REJECTED', '2025-11-10');

INSERT INTO alumni (student_id, email, contact_number) VALUES
 (1, 'karan.m@example.org',  '9876500001'),
 (2, 'sneha.p@example.org',  '9876500002'),
 (3, 'vikram.j@example.org', '9876500003'),
 (4, 'ananya.r@example.org', '9876500004'),
 (5, 'rohit.v@example.org',  '9876500005'),
 (7, 'arjun.d@example.org',  '9876500006');

INSERT INTO alumni_organisation (organisation, alumni_id, position, joining_date, leaving_date) VALUES
 (1, 1, 'Software Engineer', '2023-07-01', '2025-06-30'),
 (4, 1, 'Senior Engineer',   '2025-07-15', NULL),
 (2, 2, 'Data Analyst',      '2023-07-10', NULL),
 (4, 3, 'Backend Developer', '2023-08-01', NULL),
 (4, 4, 'Backend Engineer',  '2025-07-01', NULL),
 (1, 5, 'Software Engineer', '2025-07-01', NULL),
 (3, 6, 'VLSI Engineer',     '2025-07-01', NULL);
```

**What this data lets you demo** (write these numbers down before the viva):

| Filter / view | Expected result |
|---|---|
| No filter | 13 students: **6 placed, 7 unplaced** |
| Year 2025 | 7 students: 3 placed (Ananya, Rohit, Arjun), 4 unplaced |
| Domain M.Sc DT 2023 | 2 students, **both unplaced** (they never applied) |
| Organisation Acme Systems | 2 placed: Karan (2023), Rohit (2025) |
| Acme Systems page | 2 offers, 4 applications (2 selected, 2 rejected), alumni presently working: **Rohit only** (Karan *left* in 2025, so he must not appear) |
| Orbit Fintech page | Alumni presently working: Karan, Vikram, Ananya. Vikram was **unplaced on campus** but joined later: shows why alumni ≠ placements |
| Zenith Labs page | No offers, no alumni: empty state, not an error |
| Rohit | Rejected by Orbit, selected by Acme: both rows appear in the history |

> **Use two different real Gmail accounts** for `your.outreach.account@gmail.com` (Admin) and `your.student.account@gmail.com` (Normal User). If both rows use the same email, the role check finds the employee first and you can never log in as the student.

---

## 4. Database design PDF (Deliverable #2a, #2b)

### 4a. Conceptual design: class diagram (relevant classes only)
Draw it in draw.io/StarUML. The Mermaid version below shows what to draw:

```mermaid
classDiagram
  class Department { departmentId; name; capacity }
  class Employee { employeeId; firstName; lastName; email; title }
  class Domain { domainId; program; batch; capacity; qualification }
  class Student { studentId; rollNumber; firstName; lastName; email; cgpa; graduationYear }
  class Organisation { id; name; address }
  class Placement { id; profile; description; intake; minimumGrade }
  class PlacementStudent { id; cvApplication; about; acceptance; comments; date }
  class Alumni { id; email; contactNumber }
  class AlumniOrganisation { id; position; joiningDate; leavingDate }

  Department "1" --> "*" Employee : employs
  Domain "1" --> "*" Student : has
  Organisation "1" --> "*" Placement : offers
  Placement "0..1" <-- "*" Student : placed in
  Placement "1" --> "*" PlacementStudent : receives
  Student "1" --> "*" PlacementStudent : applies
  Student "1" -- "0..1" Alumni : becomes
  Alumni "1" --> "*" AlumniOrganisation : works at
  Organisation "1" --> "*" AlumniOrganisation : employs
```

### 4b. Logical design: OR mapping
Write a table like this in the PDF:

| Class / Association | Mapped to | Mapping rule |
|---|---|---|
| Department, Employee, Domain, Student, Organisation, Placement, Alumni | One table each | Class → table, attribute → column, surrogate PK |
| Department 1–* Employee | `employees.department` FK | 1:N → FK on the "many" side |
| Domain 1–* Student | `students.domain` FK | 1:N → FK on the "many" side |
| Organisation 1–* Placement | `placement.organisation` FK | 1:N → FK on the "many" side |
| Student *–0..1 Placement (final offer) | `students.placement_id` FK (nullable) | N:1 optional → nullable FK; `NULL` = unplaced |
| Student *–* Placement (applications) | `placement_student` | M:N **with attributes** (acceptance, date, CV) → association class becomes its own table with two FKs |
| Student 1–0..1 Alumni | `alumni.student_id` FK + UNIQUE | 1:1 → FK + unique constraint on the dependent side |
| Alumni *–* Organisation (employment) | `alumni_organisation` | M:N with attributes (position, dates) → association table |

### 4c. Paste the three SQL scripts from section 3.

---

## 5. Backend (Spring Boot)

### 5.1 Project setup
Same as 2.5: **Spring Web, Spring Data JPA, MySQL Driver, Validation, Spring Security, OAuth2 Client, Lombok**.

`application.properties`, the only real difference from 2.5 is the admin department:
```properties
spring.config.import=optional:file:.env[.properties]
spring.datasource.url=jdbc:mysql://localhost:3306/academic_erp
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
spring.sql.init.mode=never
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.open-in-view=false

spring.security.oauth2.client.registration.google.client-id=${GOOGLE_CLIENT_ID}
spring.security.oauth2.client.registration.google.client-secret=${GOOGLE_CLIENT_SECRET}
spring.security.oauth2.client.registration.google.scope=openid,profile,email

app.frontend-url=http://localhost:5173
app.admin-department=Outreach
```

### 5.2 Package structure
```
com.iiitb.erp
├── config/        SecurityConfig
├── security/      ErpOidcUserService, UserRoleResolver, CurrentUserService, JsonSecurityHandlers, Roles
├── entity/        Department, Employee, Domain, Student, Organisation, Placement,
│                  PlacementStudent, Alumni, AlumniOrganisation, Acceptance (enum)
├── repository/    StudentRepository, OrganisationRepository, PlacementRepository,
│                  PlacementStudentRepository, AlumniOrganisationRepository, DomainRepository, EmployeeRepository
├── dto/           PlacementStatus (enum), FilterOptionsDto, PlacementHistoryRowDto, PlacementHistoryDto,
│                  OrganisationDto, OfferDto, ApplicationDto, AlumniDto, OrganisationHistoryDto,
│                  MyPlacementDto, MeDto, ErrorResponse
├── mapper/        PlacementMapper (entity → DTO)
├── service/       PlacementHistoryService
├── controller/    AuthController, PlacementHistoryController, OrganisationController
└── exception/     ResourceNotFoundException, BadRequestException, GlobalExceptionHandler
```

### 5.3 Entities (key ones)
```java
public enum Acceptance { APPLIED, SELECTED, REJECTED }

@Entity @Table(name = "placement") @Getter @Setter
public class Placement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "organisation") private Organisation organisation;
    private String profile;
    private String description;
    private Integer intake;
    @Column(name = "minimum_grade") private BigDecimal minimumGrade;

    @OneToMany(mappedBy = "placement")
    private Set<PlacementStudent> applications = new HashSet<>();
}

@Entity @Table(name = "placement_student") @Getter @Setter
public class PlacementStudent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "placement_id") private Placement placement;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "student_id")   private Student student;
    @Column(name = "cv_application") private String cvApplication;
    private String about;
    @Enumerated(EnumType.STRING) private Acceptance acceptance;
    private String comments;
    @Column(name = "date") private LocalDate appliedOn;
}

@Entity @Table(name = "students") @Getter @Setter
public class Student {
    // ... same fields as 2.5 ...
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "placement_id") private Placement placement;
}

@Entity @Table(name = "alumni") @Getter @Setter
public class Alumni {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    @OneToOne(fetch = FetchType.LAZY) @JoinColumn(name = "student_id") private Student student;
    private String email;
    @Column(name = "contact_number") private String contactNumber;
}

@Entity @Table(name = "alumni_organisation") @Getter @Setter
public class AlumniOrganisation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "organisation") private Organisation organisation;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "alumni_id")    private Alumni alumni;
    private String position;
    @Column(name = "joining_date") private LocalDate joiningDate;
    @Column(name = "leaving_date") private LocalDate leavingDate;
}
```
(`Organisation`, `Domain`, `Department`, `Employee` are plain entities.)

### 5.4 Repositories (the actual queries)

**History list with all filters in one query.** It is a flat report, so it uses a **constructor projection** straight into the DTO: one SQL query, no entities, no N+1.
```java
public interface StudentRepository extends JpaRepository<Student, Integer> {
    @Query("""
        select new com.iiitb.erp.dto.PlacementHistoryRowDto(
            s.id, s.rollNumber, s.firstName, s.lastName, s.graduationYear,
            d.id, d.program, d.batch,
            case when p.id is null then 'UNPLACED' else 'PLACED' end,
            o.id, o.name, p.profile, ps.appliedOn)
        from Student s
        left join s.domain d
        left join s.placement p
        left join p.organisation o
        left join PlacementStudent ps on ps.student = s and ps.placement = p
        where (:status = 'ALL'
               or (:status = 'PLACED'   and p.id is not null)
               or (:status = 'UNPLACED' and p.id is null))
          and (:orgId    is null or o.id = :orgId)
          and (:year     is null or s.graduationYear = :year)
          and (:domainId is null or d.id = :domainId)
        order by s.graduationYear desc, s.rollNumber
        """)
    List<PlacementHistoryRowDto> findHistory(@Param("status") String status,
                                             @Param("orgId") Integer orgId,
                                             @Param("year") Integer year,
                                             @Param("domainId") Integer domainId);

    @Query("select distinct s.graduationYear from Student s order by s.graduationYear desc")
    List<Integer> findGraduationYears();

    Optional<Student> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}
```

**Organisation page: offers with their applications** (`Set` + fetch join, same reason as 2.5):
```java
public interface PlacementRepository extends JpaRepository<Placement, Integer> {
    @Query("""
        select distinct p from Placement p
        left join fetch p.applications a
        left join fetch a.student s
        left join fetch s.domain
        where p.organisation.id = :orgId
        """)
    List<Placement> findWithApplicationsByOrganisation(@Param("orgId") Integer orgId);
}
```

**Alumni presently working at an organisation:**
```java
public interface AlumniOrganisationRepository extends JpaRepository<AlumniOrganisation, Integer> {
    @Query("""
        select ao from AlumniOrganisation ao
        join fetch ao.alumni a
        join fetch a.student s
        left join fetch s.domain
        where ao.organisation.id = :orgId
          and (ao.leavingDate is null or ao.leavingDate > current_date)
        order by ao.joiningDate
        """)
    List<AlumniOrganisation> findCurrentByOrganisation(@Param("orgId") Integer orgId);
}
```

Equivalent SQL (useful in the viva):
```sql
SELECT s.roll_number, s.first_name, s.graduation_year,
       CONCAT(d.program,' ',d.batch) AS domain,
       IF(s.placement_id IS NULL,'UNPLACED','PLACED') AS status,
       o.name AS organisation, p.profile, ps.date
FROM students s
LEFT JOIN domains d           ON d.domain_id = s.domain
LEFT JOIN placement p         ON p.id = s.placement_id
LEFT JOIN organisations o     ON o.id = p.organisation
LEFT JOIN placement_student ps ON ps.student_id = s.student_id AND ps.placement_id = p.id
WHERE (? IS NULL OR o.id = ?) AND (? IS NULL OR s.graduation_year = ?) AND (? IS NULL OR d.domain_id = ?)
ORDER BY s.graduation_year DESC, s.roll_number;

SELECT st.first_name, st.last_name, ao.position, ao.joining_date
FROM alumni_organisation ao
JOIN alumni a    ON a.id = ao.alumni_id
JOIN students st ON st.student_id = a.student_id
WHERE ao.organisation = ? AND (ao.leaving_date IS NULL OR ao.leaving_date > CURRENT_DATE);
```

### 5.5 DTOs (never return entities directly)
```java
public enum PlacementStatus { ALL, PLACED, UNPLACED }

public record PlacementHistoryRowDto(Integer studentId, String rollNumber, String firstName, String lastName,
                                     Integer graduationYear, Integer domainId, String program, String batch,
                                     String status, Integer organisationId, String organisationName,
                                     String profile, LocalDate placedOn) {}
public record PlacementHistoryDto(int total, int placed, int unplaced, double placementPercent,
                                  List<PlacementHistoryRowDto> rows) {}
public record FilterOptionsDto(List<OrganisationDto> organisations, List<DomainDto> domains, List<Integer> years) {}

public record OrganisationDto(Integer id, String name, String address) {}
public record OfferDto(Integer id, String profile, String description, Integer intake,
                       BigDecimal minimumGrade, int applied, int selected) {}
public record ApplicationDto(Integer studentId, String rollNumber, String name, String domain,
                             Integer graduationYear, String profile, String acceptance, LocalDate date) {}
public record AlumniDto(Integer alumniId, String name, String rollNumber, Integer graduationYear, String domain,
                        String position, LocalDate joiningDate, String email, String contactNumber) {}
public record OrganisationHistoryDto(OrganisationDto organisation, List<OfferDto> offers,
                                     List<ApplicationDto> applications, List<AlumniDto> currentAlumni) {}

public record MyPlacementDto(String status, String organisation, String profile, List<ApplicationDto> applications) {}
public record ErrorResponse(int status, String error, String message, String path, Instant timestamp) {}
```
`AlumniDto.email` / `contactNumber` are filled only for ADMIN. For USER the mapper sets them to `null` (privacy).

### 5.6 Service
```java
@Service @RequiredArgsConstructor @Transactional(readOnly = true)
public class PlacementHistoryService {
    private final StudentRepository studentRepo;
    private final OrganisationRepository orgRepo;
    private final DomainRepository domainRepo;
    private final PlacementRepository placementRepo;
    private final AlumniOrganisationRepository aoRepo;
    private final PlacementMapper mapper;

    public PlacementHistoryDto getHistory(PlacementStatus status, Integer orgId, Integer year, Integer domainId) {
        if (status == PlacementStatus.UNPLACED && orgId != null)
            throw new BadRequestException("Organisation filter cannot be combined with status UNPLACED");
        if (orgId != null && !orgRepo.existsById(orgId))
            throw new ResourceNotFoundException("Organisation " + orgId + " not found");
        if (domainId != null && !domainRepo.existsById(domainId))
            throw new ResourceNotFoundException("Domain " + domainId + " not found");

        List<PlacementHistoryRowDto> rows = studentRepo.findHistory(status.name(), orgId, year, domainId);
        int placed = (int) rows.stream().filter(r -> "PLACED".equals(r.status())).count();
        double pct = rows.isEmpty() ? 0 : Math.round(placed * 1000.0 / rows.size()) / 10.0;
        return new PlacementHistoryDto(rows.size(), placed, rows.size() - placed, pct, rows);
    }

    public OrganisationHistoryDto getOrganisationHistory(Integer orgId, boolean includeContacts) {
        Organisation org = orgRepo.findById(orgId)
            .orElseThrow(() -> new ResourceNotFoundException("Organisation " + orgId + " not found"));
        List<Placement> offers = placementRepo.findWithApplicationsByOrganisation(orgId);
        List<AlumniOrganisation> alumni = aoRepo.findCurrentByOrganisation(orgId);
        return mapper.toOrganisationHistory(org, offers, alumni, includeContacts);
    }

    public List<AlumniDto> getCurrentAlumni(Integer orgId, boolean includeContacts) { ... }
    public FilterOptionsDto getFilterOptions() { ... }
    public MyPlacementDto getMyPlacement(String email) { ... }
}
```
Empty results (a domain where nobody is placed, an organisation with no alumni) are **200 with an empty list**, never an error.

### 5.7 REST API

| Method | Endpoint | Role | Returns |
|---|---|---|---|
| GET | `/api/me` | any logged-in | `{ email, name, role }` |
| GET | `/api/placement-history/filters` | ADMIN | `FilterOptionsDto` (organisations, domains, years for the dropdowns) |
| GET | `/api/placement-history?status=&organisationId=&year=&domainId=` | ADMIN | `PlacementHistoryDto` (all params optional, `status` defaults to `ALL`) |
| GET | `/api/organisations` | ADMIN, USER | `List<OrganisationDto>` |
| GET | `/api/organisations/{id}/history` | ADMIN | `OrganisationHistoryDto` (offers + applications + current alumni) |
| GET | `/api/organisations/{id}/alumni` | ADMIN, USER | `List<AlumniDto>` (contacts only for ADMIN) |
| GET | `/api/me/placement` | USER | `MyPlacementDto` (own status + own applications) |

```java
@RestController @RequestMapping("/api") @Validated @RequiredArgsConstructor
public class PlacementHistoryController {
    private final PlacementHistoryService service;

    @GetMapping("/placement-history")
    @PreAuthorize("hasRole('ADMIN')")
    public PlacementHistoryDto history(
            @RequestParam(defaultValue = "ALL") PlacementStatus status,
            @RequestParam(required = false) @Positive Integer organisationId,
            @RequestParam(required = false) @Min(2000) @Max(2100) Integer year,
            @RequestParam(required = false) @Positive Integer domainId) {
        return service.getHistory(status, organisationId, year, domainId);
    }

    @GetMapping("/organisations/{id}/history")
    @PreAuthorize("hasRole('ADMIN')")
    public OrganisationHistoryDto organisationHistory(@PathVariable @Positive Integer id) {
        return service.getOrganisationHistory(id, true);
    }
}
```
A wrong enum value (`?status=HIRED`) fails conversion and becomes a `MethodArgumentTypeMismatchException`, so 400 comes for free.

### 5.8 Global exception handling ("expected errors must not be 500")
Reuse the 2.5 `GlobalExceptionHandler` and add one handler:
```java
@ExceptionHandler(ResourceNotFoundException.class)             → 404  // organisation/domain 999
@ExceptionHandler(BadRequestException.class)                   → 400  // UNPLACED + organisationId
@ExceptionHandler(MethodArgumentTypeMismatchException.class)   → 400  // ?year=abc, ?status=HIRED
@ExceptionHandler(HandlerMethodValidationException.class)      → 400  // ?year=1800, ?domainId=-1
@ExceptionHandler(AccessDeniedException.class)                 → 403  // USER calling history
@ExceptionHandler(DataAccessException.class)                   → 503  "Database error, try later"
@ExceptionHandler(Exception.class)                             → 500  generic message, log the stack trace
```
Every handler returns the same `ErrorResponse` JSON, so the frontend just shows `message`.

---

## 6. Google OAuth + RBAC

### 6.1 Google Cloud Console (one-time)
Same client as 2.5 works. If you make a new one:
1. **OAuth consent screen**, External, add **both** Gmail accounts (outreach + student) as **Test users**.
2. **Credentials → OAuth Client ID → Web application**
   - Authorized JavaScript origin: `http://localhost:5173`
   - Authorized redirect URI: `http://localhost:8080/login/oauth2/code/google`
3. Put the ID and secret in `backend/.env` (git-ignored).

### 6.2 Map Google email → role
Same `ErpOidcUserService` as 2.5. Only the department name changes, and it comes from `app.admin-department`:
```java
@Component @RequiredArgsConstructor
public class UserRoleResolver {
    private final EmployeeRepository empRepo;
    private final StudentRepository stuRepo;
    @Value("${app.admin-department}") private String adminDepartment;

    public Optional<String> resolveRole(String email) {
        if (empRepo.existsByEmailIgnoreCaseAndDepartment_NameIgnoreCase(email, adminDepartment)) return Optional.of(Roles.ROLE_ADMIN);
        if (stuRepo.existsByEmailIgnoreCase(email)) return Optional.of(Roles.ROLE_USER);
        return Optional.empty();
    }
}
```
`ErpOidcUserService.loadUser` calls `resolveRole`, throws `OAuth2AuthenticationException(new OAuth2Error("unregistered"))` when empty, else returns `DefaultOidcUser` with that one authority. An Accounts employee (Ravi) therefore gets **"unregistered"**, which is correct: only Outreach may use 8.7.

### 6.3 SecurityConfig (URL rules)
```java
.authorizeHttpRequests(a -> a
    .requestMatchers("/oauth2/**", "/login/**", "/error").permitAll()
    .requestMatchers("/api/placement-history/**", "/api/placement-history").hasRole("ADMIN")
    .requestMatchers("/api/organisations/*/history").hasRole("ADMIN")
    .requestMatchers("/api/me/placement").hasRole("USER")
    .requestMatchers("/api/**").hasAnyRole("ADMIN", "USER")
    .anyRequest().authenticated())
.oauth2Login(o -> o
    .userInfoEndpoint(u -> u.oidcUserService(oidc))
    .defaultSuccessUrl(frontend + "/", true)
    .failureHandler((req, res, ex) -> res.sendRedirect(frontend + "/login?error=" + code(ex))))
.logout(l -> l.logoutUrl("/api/logout").logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler()))
.exceptionHandling(e -> e
    .defaultAuthenticationEntryPointFor(JsonSecurityHandlers.unauthorized(),
                                        PathPatternRequestMatcher.withDefaults().matcher("/api/**"))
    .accessDeniedHandler(JsonSecurityHandlers.forbidden()));
```
URL rules **and** `@PreAuthorize` on the controller is defence in depth. In the viva, show that removing one still leaves the other.

**Session flow:** identical to 2.5. Spring keeps the login in the server-side `HttpSession`, the browser holds the `JSESSIONID` cookie, and the Vite proxy forwards `/api` to `:8080`, so there is no CORS setup.

---

## 7. Frontend (React + Vite, only `useState` / `useEffect`, no router, `fetch`)

`vite.config.js` is the same as 2.5 (`/api` proxied to `http://localhost:8080`).

### Pages / components
```
src/
├── api/client.js                  fetch wrapper (credentials: 'include'), ApiError, 401 → /login?error=session_expired  (copy from 2.5)
├── api/placementApi.js            fetchMe, fetchFilterOptions, fetchHistory(filters), fetchOrganisations,
│                                  fetchOrganisationHistory(id), fetchOrganisationAlumni(id), fetchMyPlacement, logout
├── App.jsx                        user state; useEffect → fetchMe; renders LoginPage / PlacementHistoryPage (ADMIN) / MyPlacementPage (USER)
├── pages/LoginPage.jsx            "Sign in with Google" link to /oauth2/authorization/google, error banner from ?error=
├── pages/PlacementHistoryPage.jsx
│   ├── FilterBar.jsx              status | organisation | year | domain dropdowns + Reset
│   ├── SummaryCards.jsx           total | placed | unplaced | placement %
│   ├── HistoryTable.jsx           roll | name | domain | year | status badge | organisation (clickable) | profile | date
│   └── OrganisationPanel.jsx      opens on organisation click: offers, application history, alumni presently working
├── pages/MyPlacementPage.jsx      own status + applications; organisation list → alumni working there
├── components/Navbar.jsx, StatusMessage.jsx (Loading, EmptyState, ErrorBanner)
└── utils/filters.js               filters ⇄ URL query (?status=PLACED&year=2025&domainId=2)
```

### History page state (only `useState` + `useEffect`)
```js
const [filters, setFilters] = useState(() => readFiltersFromUrl());
const [history, setHistory] = useState(null);
const [loading, setLoading] = useState(false);
const [error, setError] = useState(null);
const [selectedOrgId, setSelectedOrgId] = useState(null);

useEffect(() => {
  let cancelled = false;
  setLoading(true);
  setError(null);
  fetchHistory(filters)
    .then((data) => { if (!cancelled) setHistory(data); })
    .catch((err) => { if (!cancelled) setError(toApiError(err)); })
    .finally(() => { if (!cancelled) setLoading(false); });
  return () => { cancelled = true; };
}, [filters]);

const changeFilter = (key, value) => {
  const next = { ...filters, [key]: value || null };
  if (key === 'status' && value === 'UNPLACED') next.organisationId = null;
  setFilters(next);
  window.history.replaceState(null, '', '?' + toQuery(next));
};
```
`fetchHistory` builds `URLSearchParams` and skips empty values, so "All" sends no parameter at all.

The organisation dropdown is **disabled when status = Unplaced**. The backend still returns 400 for that combination, because the UI is not a security boundary.

### UI states to handle (each one is something you can demo)
- Loading spinner while fetching
- "No students match these filters" (empty state, e.g. M.Sc DT + Placed)
- Status badges: green PLACED, grey UNPLACED; in the organisation panel blue APPLIED, green SELECTED, red REJECTED
- Organisation with no offers or alumni (Zenith Labs): two empty states inside the panel
- Error banner showing the backend's `ErrorResponse.message`
- For a USER: no history page at all, only "My placement" + organisation alumni, without contact details

---

## 8. Normal and exception flows (Demo #3a, #3b)

### Normal flow
1. Outreach employee logs in with Google, gets `ROLE_ADMIN`, sees the history: **13 students, 6 placed, 7 unplaced (46.2%)**
2. Filters **Year = 2025** → 7 rows, 3 placed. Adds **Domain = M.Tech CSE 2023** → 3 rows (Ananya, Rohit placed; Divya unplaced)
3. Clicks **Acme Systems** → panel shows 2 offers, 4 applications, and **Rohit** as the only alumnus presently working (Karan left in 2025)
4. Opens **Orbit Fintech** → alumni Karan, Vikram and Ananya (Vikram was unplaced on campus)
5. Logout. The student logs in, gets `ROLE_USER`, and sees "My placement: Unplaced, applied to Nimbus Analytics (ML Engineer): APPLIED"

### Exception flows (have each one ready to show)

| Scenario | How to trigger | Expected result |
|---|---|---|
| Unregistered Google account | Log in with a third Gmail | Back to login page with "not registered in ERP" |
| Employee of another department | Put your third Gmail in place of Ravi (Accounts) and log in | Same "not registered" (only Outreach is admin) |
| Not logged in | Open `/api/placement-history` in an incognito window | **401** JSON, and the frontend redirects to login |
| USER views full history | As student: `GET /api/placement-history` | **403** |
| USER views organisation history | As student: `GET /api/organisations/1/history` | **403** |
| USER views alumni | As student: `GET /api/organisations/4/alumni` | **200**, but `email` and `contactNumber` are `null` |
| Organisation doesn't exist | `GET /api/organisations/999/history` | **404** "Organisation 999 not found" |
| Domain filter doesn't exist | `GET /api/placement-history?domainId=999` | **404** "Domain 999 not found" |
| Bad year | `?year=abc` / `?year=1800` | **400** |
| Bad status | `?status=HIRED` | **400** |
| Contradictory filters | `?status=UNPLACED&organisationId=1` | **400** "Organisation filter cannot be combined with status UNPLACED" |
| Filters match nobody | Domain M.Sc DT 2023 + status Placed | 200 + empty state, not an error |
| Organisation with no history | Click **Zenith Labs** | 200 + "No offers yet" / "No alumni working here" |
| Database down | Stop the MySQL80 service and reload | **503** "Database error, try later" + Retry button |

Test these with Postman or the browser devtools Network tab, so the examiner can see the status codes.

---

## 9. Viva prep: "where do I change X?" (Demo #3d)

| If they ask to… | Places to change |
|---|---|
| Add a **specialisation** filter | Add `specialisation` table + `students.specialisation` FK in `alter` → `Student` entity `@ManyToOne` → `findHistory` (`and (:specId is null or s.specialisation.id = :specId)`) → service + controller `@RequestParam` → `FilterOptionsDto` → new dropdown in `FilterBar.jsx` |
| Filter by **placement year** instead of graduation year | `findHistory`: `year(ps.appliedOn) = :year` (unplaced students then drop out, explain why) + label in `FilterBar.jsx` |
| Show the **salary/CTC** of each offer | `alter_tables.sql` (`ALTER TABLE placement ADD ctc DECIMAL(10,2)`) → `Placement` entity → `OfferDto` / `PlacementHistoryRowDto` + projection → mapper → `HistoryTable.jsx` |
| Let **another department** use the page | `app.admin-department` in `application.properties` (one line, no code change) |
| Let faculty see history read-only | `UserRoleResolver` (add `ROLE_FACULTY`) → `SecurityConfig` matchers / `@PreAuthorize("hasAnyRole('ADMIN','FACULTY')")` → `App.jsx` role check |
| Change what "presently working" means (e.g. include people leaving this month) | Only the `where` clause of `AlumniOrganisationRepository.findCurrentByOrganisation` |
| Export the filtered history as CSV | New endpoint returning `text/csv` using the same `findHistory` → button in `PlacementHistoryPage.jsx` |
| Add pagination | `findHistory(..., Pageable)` returning `Page<...>` (needs a `countQuery`) → controller `page`/`size` params → Prev/Next in `HistoryTable.jsx` |
| Change the error message format | `ErrorResponse` + `GlobalExceptionHandler` only |
| Add a new endpoint | Repository (query) → Service (logic) → Controller (mapping) → SecurityConfig (who can access) → `placementApi.js` + component |

Also be ready to explain:
- **placed = `students.placement_id`**, while `placement_student` is the application log
- **why year = graduation year** (unplaced students have no placement date)
- **why `RESTRICT` on organisation FKs** (history must survive)
- **why a constructor projection** for the history list (flat report, one query, no lazy loading) but **entities + mapper** for the organisation page (nested data)
- **why `Set` with fetch join** (N+1 and `MultipleBagFetchException`)
- **why "presently working" is a query condition and not a CHECK** (CHECK can't use `CURRENT_DATE`)
- **why contact details are hidden from USER** (privacy; done in the mapper, not the UI)
- the **OAuth flow** (redirect → Google → code → Spring exchanges it for tokens → `OidcUserService` → session cookie)

---

## 10. Build order checklist

- [ ] Copy the 2.5 skeleton (pom, security, exception handler, `client.js`, `reset_db.ps1`) and set `app.admin-department=Outreach`
- [ ] Write `create_tables.sql`, `alter_tables.sql`, `insert_data.sql` (with your 2 real Gmail IDs) and run `reset_db.ps1`
- [ ] Check the data in MySQL Workbench / CLI: 13 students, 6 with `placement_id`, 7 `alumni_organisation` rows
- [ ] Entities + repositories; run `findHistory` with each filter and compare with the table in §3
- [ ] DTOs + mapper + service + controllers, test with Postman
- [ ] `BadRequestException` + validation, then run every row of the exception table in §8
- [ ] OAuth role mapping for Outreach, test both accounts + an Accounts employee
- [ ] React: login → history page (filters ⇄ URL) → summary → table → organisation panel → student page
- [ ] UI empty and error states
- [ ] Database design PDF: class diagram + OR mapping table + 3 SQL scripts
- [ ] Rehearse the demo: normal flow → exception flows → both role logins → "where to change" answers
- [ ] Make sure `.gitignore` excludes `.env` and `node_modules`

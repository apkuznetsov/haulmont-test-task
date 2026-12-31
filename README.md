# haulmont-test-task

[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue)](LICENSE)
[![CI](https://github.com/apkuznetsov/haulmont-test-task/actions/workflows/ci.yml/badge.svg)](https://github.com/apkuznetsov/haulmont-test-task/actions/workflows/ci.yml)
![Java 17](https://img.shields.io/badge/Java-17-orange)
![Vaadin 24.8](https://img.shields.io/badge/Vaadin-24.8-green)
![HSQLDB 2.7](https://img.shields.io/badge/HSQLDB-2.7-red)
![Jetty 12](https://img.shields.io/badge/Jetty-12-blue)

🌐 **English** · [Русский](README-ru.md)

A polyclinic prescription desk as a web application: patients, doctors, specializations and
medical prescriptions, with all data access isolated in a DAO layer over an embedded HSQLDB.
This is an implementation of the Haulmont test assignment — the original 2020 text is kept
verbatim in [README-ru.md](README-ru.md) — modernized onto a current stack:
**Java 17, Vaadin Flow 24.8, Jakarta Servlet 6, HSQLDB 2.7, Jetty 12 (ee10)**.

<table>
  <tr>
    <td><img src="docs/screenshots/patients.png" alt="Patients screen: CRUD grid with surname search" width="420"/></td>
    <td><img src="docs/screenshots/prescriptions.png" alt="Prescriptions screen: filters by description, patient and priority" width="420"/></td>
  </tr>
  <tr>
    <td><em>Patients — grid, live search, add / edit / delete</em></td>
    <td><em>Prescriptions — filter bar: description, patient, priority</em></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/statistics.png" alt="Statistics screen: prescriptions per doctor, zeros included" width="420"/></td>
    <td><img src="docs/screenshots/patients-ru.png" alt="Patients screen after switching to Russian via the navbar control" width="420"/></td>
  </tr>
  <tr>
    <td><em>Statistics — prescriptions per doctor, doctors with zero included</em></td>
    <td><em>The same patients screen after one click of the language switch — the UI ships full Russian labels</em></td>
  </tr>
</table>

Screenshots taken from this build running against the bundled fictional seed data.

## What is this

| Route | Screen | Required rights |
|-------|--------|-----------------|
| `/` | Index: what the app holds and where to go | none |
| `/patients` | Patient list, CRUD, live search by surname | none |
| `/doctors` | Doctor list, CRUD, live search by surname, link to statistics | none |
| `/specializations` | Doctor specialization dictionary, CRUD | none |
| `/prescriptions` | Prescription list with live filters: description, patient, priority | none |
| `/statistics` | Prescriptions per doctor, doctors with zero included | none |

There is **no authentication and no roles in this repository at all**: every route is open.
The application is a local demo — run it on `localhost`, do not expose it to a network.

Note: Vaadin is a client-rendered SPA — an unregistered path also answers HTTP 200 with the
app shell. The set of real routes is defined by the `@Route` annotations and is asserted against
`MainLayout` by `scripts/smoke.sh`, not by status codes.

Domain model, enforced entirely by the database schema (`create-tables.sql`):

```mermaid
erDiagram
    DOCTOR_SPECIALIZATION ||--o{ DOCTOR : "specialization_id"
    DOCTOR ||--o{ MEDICAL_PRESCRIPTION : "doctor_id"
    PATIENT ||--o{ MEDICAL_PRESCRIPTION : "patient_id"
    PATIENT {
        long id PK
        string forename
        string surname
        string patronymic
        string phone "CHAR(11), trigger-checked digits"
    }
    DOCTOR {
        long id PK
        string forename
        string surname
        string patronymic
        long specialization_id FK
    }
    MEDICAL_PRESCRIPTION {
        long id PK
        string description
        long patient_id FK
        long doctor_id FK
        timestamp creation_date
        timestamp validity_date
        byte priority "1..3 CHECK: Normal, Cito, Statim"
    }
    DOCTOR_SPECIALIZATION {
        long id PK
        string name
    }
```

Priority is stored as the number 1..3 — the values allowed by the check constraint. The
assignment names them Normal, Cito (urgent) and Statim (immediate); the mapping between number
and label is fixed in `PrescriptionPriority` and shown in the UI (new prescriptions default to
Normal). Deletion protection — a requirement of the assignment — lives in the database: triggers
refuse to delete a patient or a doctor that still has prescriptions, and a specialization that
still has doctors.

### Architecture

```mermaid
flowchart LR
    B[Browser] -->|HTTP + UI stream| J[Jetty 12 ee10, port 8080]
    subgraph WAR [test-task]
        J --> V[ui: 6 Flow views, dialogs, MainLayout]
        V --> R[PharmacyRepository]
        R --> D[pharmacydb.hsqldb: 4 DAOs, PreparedStatements]
        D --> H[(HSQLDB 2.7 in-process, testdb files)]
    end
```

`PharmacyRepository` resolves the JDBC URL from the system property `haulmont.db.url`
(default `jdbc:hsqldb:file:testdb`), and a `ServletContextListener` issues `SHUTDOWN` on
undeploy, so the file database is flushed and leaves no lock behind.

## Why this exists

Two reasons to keep it public:

1. **The assignment itself**: UI separated from data access, long primary keys, modal editors
   with validation, DB-level integrity — the checklist from the task text, now actually
   satisfied.
2. **A refactoring round**: the `refactoring` branch (squashed into one commit) moves a 2020
   Vaadin 8 / Java 8 codebase forward. What changed:
   - **Vaadin 8 → Vaadin Flow 24** on Jakarta EE 10: `Navigator` views became `@Route` views,
     `Window` editors became `Dialog` + `Binder`; every label went through `I18NProvider`
     property bundles, so the UI ships English by default with a one-click Russian switch.
   - **Injection-proof data layer**: the original DAOs concatenated user input into SQL
     (an apostrophe in a surname broke the app; a crafted value updated other rows). Everything
     now runs through `PreparedStatement`, with `try-with-resources` around every connection.
   - **Tests where there were none**: 23 JUnit 6 tests against an in-memory HSQLDB — the schema,
     CRUD of all 4 DAOs, FK/trigger protections, apostrophes and injection attempts, the
     statistics query, and message-bundle parity. A green build with zero executed tests is
     treated as a failure
     (`scripts/check-tests.sh` gates the count).
   - **Fixed statistics**: the per-doctor join counted `doctor.id = medical_prescription.id`
     instead of `medical_prescription.doctor_id`; the corrected query and its regression test
     live together.
   - **Reproducible toolchain**: Maven wrapper, JDK 17/21 matrix in
     [`.github/workflows/ci.yml`](.github/workflows/ci.yml), `scripts/smoke.sh` as an
     end-to-end gate. GitHub Actions runs build, tests, the test-count and style gates, the smoke
     matrix and a `-Pproduction` package (the WAR must carry the compiled frontend bundle) on
     every PR — the status badge above reflects those runs.
   - **Deliberate pin**: Vaadin is fixed at **24.8.17**. In 24.9/24.10 `VaadinServlet.init`
     requires a commercial license and the app answers 503 without a key; 24.8 is the latest
     24.x line that runs unlicensed (verified by running both).

## Quickstart

You need JDK 17 (the CI matrix also verifies 21). No Maven install — the wrapper is in the repo.
No Node.js for the dev-mode run — Vaadin 24.8 uses a precompiled dev bundle.

```bash
git clone https://github.com/apkuznetsov/haulmont-test-task
cd haulmont-test-task
git checkout refactoring        # until the merge: GitHub's default branch is still Vaadin 8
./mvnw -B -ntp clean verify     # build + 23 tests
./mvnw -B -ntp jetty:run        # then open http://localhost:8080/
```

## Example run

```
$ ./mvnw -B -ntp jetty:run
[INFO] jetty-12.1.16; ...; jvm 17.0.21.1+2
[INFO] Started oejs.ServerConnector@75a6cdb{HTTP/1.1, (http/1.1)}{0.0.0.0:8080}
...
$ curl -s -o /dev/null -w '%{http_code}\n' http://localhost:8080/patients
200
```

Add a prescription: open `/prescriptions` → **Add** → pick patient and doctor from the combo
boxes, set the validity date and a priority (Normal / Cito / Statim) → **OK** writes through the
DAO and the grid refreshes. Invalid input never reaches the database.

```mermaid
sequenceDiagram
    actor U as User
    participant V as MedicalPrescriptionView
    participant D as PrescriptionDialog
    participant A as HsqldbMedicalPrescriptionDao
    participant B as HSQLDB
    U->>V: Add
    V->>D: open, patients and doctors preloaded
    U->>D: fill form, OK
    D->>D: Binder validation (required fields, priority 1..3)
    D->>A: insertMedicalPrescription
    A->>B: INSERT ... VALUES (?, ?, ?, ?, ?, ?)
    B-->>A: FK and triggers verify patient_id, doctor_id
    A-->>V: row written
    V-->>U: grid refresh, new row visible
```

The bundled database (`testdb.script`, `testdb.properties` — fictional data, committed per the
assignment requirements) is rewritten when you edit data. Restore it any time:

```bash
git checkout -- testdb.script testdb.properties
```

Run against a scratch copy instead, so the tracked files stay untouched:

```bash
cp testdb.* /tmp/haulmont-db/
./mvnw -B -ntp jetty:run -Dhaulmont.db.url=jdbc:hsqldb:file:/tmp/haulmont-db/testdb
```

Rebuild a database from scratch from the SQL scripts — this is exactly how the tracked
`testdb.*` was produced (13 schema statements, then 21 patients, 10 doctors, 90 specializations,
10 prescriptions):

```bash
java -cp ~/.m2/repository/org/hsqldb/hsqldb/2.7.4/hsqldb-2.7.4.jar scripts/LoadSql.java \
    jdbc:hsqldb:file:/tmp/newdb/testdb \
    src/main/resources/com/haulmont/testtask/sql-scripts/create-tables.sql \
    src/main/resources/com/haulmont/testtask/sql-scripts/insert-doctor-specializations.sql \
    src/main/resources/com/haulmont/testtask/sql-scripts/insert-patients.sql \
    src/main/resources/com/haulmont/testtask/sql-scripts/insert-doctors.sql \
    src/main/resources/com/haulmont/testtask/sql-scripts/insert-medical-prescriptions.sql
```

Full end-to-end verification — build, start, probe every registered route, check data and
statistics through JDBC, stop, restore the tracked database files:

```bash
bash scripts/smoke.sh
```

## Project structure

```
src/main/java/com/haulmont/testtask/
├── AppShell.java                  Vaadin bootstrap shell (theme lives here)
├── dao/                           JDBC plumbing: connections, prepared statements
├── pharmacydb/
│   ├── PharmacyRepository.java    DAO facade holder; haulmont.db.url; SHUTDOWN on stop
│   ├── dao/                       interfaces: Patient, Doctor, Specialization, Prescription
│   ├── dto/                       entities + PrescriptionPriority (1..3 ↔ labels)
│   └── hsqldb/                    HSQLDB implementations (all SQL parameterized)
├── ui/                            6 @Route views, MainLayout, list/dialog base classes
│   └── dialog/                    modal editors with Binder validation
src/main/resources/com/haulmont/testtask/sql-scripts/
                                   DDL, seed data, reference queries (documentation-grade)
src/main/resources/translations/ ui_en.properties, ui_ru.properties (every UI label)
src/main/webapp/WEB-INF/web.xml    Jakarta EE 10 descriptor; registers the SHUTDOWN listener
src/test/java/…                  23 JUnit 6 tests on in-memory HSQLDB (+ bundle parity)
scripts/                           smoke.sh, check-tests.sh, check-style.sh, CheckDb, LoadSql
.github/workflows/ci.yml           JDK 17 + 21 matrix, test-count and style gates, smoke job
testdb.script, testdb.properties   the in-process HSQLDB database (fictional data)
```

## License

Apache-2.0 — see [LICENSE](LICENSE).

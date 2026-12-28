# Monad · Patient and Staff Management

[![Maven tests](https://github.com/EralpAL/monad-project/actions/workflows/test.yml/badge.svg)](https://github.com/EralpAL/monad-project/actions/workflows/test.yml)

Monad is a Turkish-language web application built with Java 21, Spring Boot, and Vaadin. You can search and edit patient and staff records, manage assignments, and create tasks with optional due dates.

Each patient can have one staff member at a time. A staff member can care for multiple patients. Removing an assignment keeps both records intact.

## Run the demo

You need JDK 21 and an internet connection for the first run. The project includes the Maven Wrapper and an in-memory H2 database.

```sh
git clone https://github.com/EralpAL/monad-project.git
cd monad-project
```

**Windows PowerShell**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux and macOS**

```sh
sh ./mvnw spring-boot:run
```

Open [Monad](http://127.0.0.1:8080) and select a demo account, or sign in with username `user` and password `123`.

The default `demo` profile listens only on your computer. Each restart resets the database to the [fictional sample records](src/main/resources/demo.sql).

### Try reassigning a patient

1. Open **Atamalar** (Assignments). In the **Personel** (Staff) tab, select **Atamaları gör** (View assignments) next to Ada Demo. You should see İpek Örnek.
2. Close the dialog. Select Can Örnek and İpek Örnek, then click **Hasta ata** (Assign patient). Monad keeps the existing assignment and asks you to remove it first.
3. Reopen Ada Demo’s assignments, click **Kaldır** (Remove) next to İpek Örnek, and confirm.
4. Assign İpek Örnek to Can Örnek again. Open Can’s assignments to verify the change.

## Run the tests

[GitHub Actions](.github/workflows/test.yml) runs the architecture checks and H2 assignment tests on every push and pull request. The separate PostgreSQL integration tests require Docker.

| Test suite | Windows PowerShell | Linux and macOS |
| --- | --- | --- |
| Architecture and assignments | `.\mvnw.cmd test` | `sh ./mvnw test` |
| Full build with integration tests | `.\mvnw.cmd -Pintegration-test verify` | `sh ./mvnw -Pintegration-test verify` |

## Use Oracle for local development

The `oracle` profile connects to an existing schema and leaves schema creation to you. Use a development database with fictional data. Set these environment variables in the shell or IDE that starts Monad.

| Variable | Value |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | `oracle` |
| `ORACLE_URL` | JDBC URL, for example `jdbc:oracle:thin:@//localhost:1521/FREEPDB1` |
| `ORACLE_USER` | Oracle schema username |
| `ORACLE_PASSWORD` | Oracle database password |
| `MONAD_ADMIN_PASSWORD` | A separate password for the local `admin` account |

Run the same startup command as above and sign in as `admin`. The Oracle profile disables demo accounts. Keep credentials out of source files and version control.

### Schema requirements

| Feature | Required database objects |
| --- | --- |
| Patients | `HASTA_DCA` with quoted lowercase columns `"id"`, `"name"`, `"surname"`, and `"tc"` |
| Staff | `PERSONAL` |
| Assignments | `HASTAPERSONELERALP` and the `HASTAPERSONELERALP_SEQ` sequence |
| Tasks | `TASK` and the sequence Hibernate uses to generate task IDs |

A unique constraint on `HASTAPERSONELERALP.HASTA_ID` helps enforce the one-staff-member-per-patient rule at the database level.

## Privacy and deployment

**Use fictional data only.** Monad masks national ID numbers in lists, but signed-in users can see full numbers in the editor and modify records.

This version is intended for local development and demonstrations. Before handling real patient data, implement role-based and record-level access controls, audit logging, and production authentication. Vaadin production mode disables the development login screen.

## License

This project is released into the public domain under [The Unlicense](LICENSE.md).

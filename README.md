# eBankDB — Centralized Banking System

A centralized banking management system built with Java, Jakarta Servlets, JSP, JDBC and MySQL. eBankDB provides separate customer, employee and manager workspaces through a responsive browser-based interface, backed by a relational database and transactional banking logic.

Developed as an academic DBMS project. This is a locally hosted **web application**, not a native desktop application or a real banking service. All funds and seeded identities are simulated.

## Contents

- [Features and user roles](#features-and-user-roles)
- [Technology stack](#technology-stack)
- [Project structure](#project-structure)
- [Getting started](#getting-started)
- [One-command Windows launcher](#one-command-windows-launcher)
- [Demo accounts and usage](#demo-accounts-and-usage)
- [Database design](#database-design)
- [Validation and security](#validation-and-security)
- [Reset and migration](#reset-and-migration)
- [Troubleshooting](#troubleshooting)
- [Contributor](#contributor)

## Features and user roles

| Feature | Customer | Employee | Manager |
| --- | --- | --- | --- |
| Sign in, sign out and edit own profile | Yes | Yes | Yes |
| Public registration | Yes | No | No |
| View own accounts and transaction history | Yes | — | — |
| Open own savings/current account | Yes | — | — |
| Add simulated funds and transfer money | Yes | — | — |
| Add/delete beneficiaries | Yes | — | — |
| Create/view/break fixed deposits | Yes | — | — |
| View customer records | — | Yes | Yes |
| Open accounts for customers | — | Yes | — |
| Freeze and activate accounts | — | Yes | Yes |
| View staff records and audit logs | — | — | Yes |
| View transaction history and summaries | — | Yes | Yes |
| Close eligible accounts and review closed-account history | — | — | Yes |

Staff access is bank-wide within the permissions of their role. Public signup creates customers only; staff logins are provisioned separately by a trusted administrator.

## Technology stack

| Layer | Technology |
| --- | --- |
| Language | Java (Maven target: Java 17) |
| Backend | Jakarta Servlet API 6.0, JDBC, DAO pattern |
| Frontend | JSP, JSTL 3, HTML, CSS, JavaScript |
| Database | MySQL, InnoDB, SQL constraints, triggers and views |
| JDBC driver | MySQL Connector/J 8.0.33 (managed by Maven) |
| Server | Apache Tomcat 10.1.x |
| Build | Apache Maven, WAR packaging |
| Authentication | Salted PBKDF2-HMAC-SHA256 password hashing, HTTP sessions |

No Node.js, npm, external frontend framework or separate frontend build is required.

## Project structure

```text
<repository-root>/                     # named Project on the developer's machine
├── README.md
├── TOMCAT.md
├── run-ebankdb.ps1                    # Windows launcher for bundled Tomcat
├── .gitignore
├── apache-tomcat-10.1.52/             # optional bundled Apache distribution
│   ├── bin/
│   ├── conf/
│   ├── lib/
│   ├── LICENSE
│   ├── NOTICE
│   └── ...                            # original distribution notices/docs
└── eBankDB-Web/                       # Maven application root
    ├── pom.xml
    ├── database/
    │   ├── 01_schema.sql
    │   ├── 02_triggers.sql
    │   ├── 03_views.sql
    │   ├── 04_seed_data.sql
    │   ├── reset.sql
    │   ├── existing_database_upgrade.sql
    │   └── demo_password_migration.sql
    ├── integration/                   # configuration examples
    ├── validation/                    # optional developer smoke checks
    ├── BACKEND_INTEGRATION.md
    ├── UI_CONTRACT.md
    ├── VALIDATION.md
    └── src/main/
        ├── java/com/ebankdb/
        │   ├── config/                # JDBC configuration
        │   ├── dao/                   # SQL operations and transaction helpers
        │   ├── model/                 # domain objects / JavaBeans
        │   ├── servlet/               # controllers and access filter
        │   └── util/                  # JDBC check and staff provisioning
        └── webapp/
            ├── login.jsp
            ├── signup.jsp
            ├── customer/
            ├── employee/
            ├── manager/
            ├── css/style.css
            ├── js/script.js
            └── WEB-INF/               # deployment descriptor and JSP fragments
```

The outer repository is not itself a Maven module. Build and database commands run inside `eBankDB-Web/`; the Tomcat guide explicitly indicates commands run from the outer root. The repository's folder name can be anything. Runtime directories, deployed applications and IDE settings are created locally and are not required from Git.

The core request flow is `Browser → Servlet / AccessFilter → DAO → MySQL → JSP → Browser`. Generated build files belong in `target/`, not source control.

## Getting started

### 1. Install prerequisites

| Requirement | Recommended setup |
| --- | --- |
| JDK | 17 or a compatible newer JDK |
| Maven | 3.9.x, or IntelliJ IDEA's bundled Maven |
| MySQL Server | 8.0.16+; MySQL 8.4 LTS is a suitable choice |
| MySQL client | MySQL CLI or MySQL Workbench |
| Tomcat | Bundled 10.1.52 for historical local reproduction, or your own patched 10.1.x |
| IDE | IntelliJ IDEA with Smart Tomcat, optional |
| Browser | A modern browser |
| Git | Optional if downloading the source ZIP |

The local development setup used Windows, JDK 24.0.1, MySQL 9.5.0 and Tomcat 10.1.52. The project targets Java 17. Other combinations have not been exhaustively tested. Use a supported, patched release of each prerequisite. Tomcat selection, installation and launch are covered in **[TOMCAT.md](TOMCAT.md)**. The bundled version is a historical local-test baseline, not a current security recommendation; check the [Tomcat security advisories](https://tomcat.apache.org/security-10.html) and prefer a patched version.

Verify `java -version`, `javac -version` and `mysql --version`. If Maven is installed on your PATH, run `mvn -version`; otherwise use the IDE Maven tool window. On Windows, `Get-Service *mysql*` checks the service status.

### 2. Obtain the source and prepare your development environment

Clone the repository or download it using GitHub's **Code > Download ZIP** menu:

```sh
git clone https://github.com/satyajeet-byte/eBankDB-Centralized-Banking-System.git
cd eBankDB-Centralized-Banking-System
```

This is the outer repository root. For IDE use, open this outer folder in IntelliJ IDEA. Alternatively, open the nested `eBankDB-Web` directly if you prefer an application-only IDE workspace.

#### IntelliJ IDEA setup (optional)

1. Install IntelliJ IDEA and a JDK 17 or compatible newer JDK. In **File > Project Structure > Project**, select the installed JDK as the SDK. The Maven project compiles with release 17.
2. Open the outer repository folder via **File > Open**. If IntelliJ has not imported the nested application automatically, open the Maven tool window and use **Add Maven Project** to select `eBankDB-Web/pom.xml` (or right-click that POM and choose **Add as Maven Project**). Reload Maven projects. There is no POM in the outer folder.
3. Under **Settings > Build, Execution, Deployment > Build Tools > Maven**, choose **Bundled Maven** (or your own Maven). Select a compatible JDK for the Maven importer/runner where applicable. Allow Maven to download dependencies. No separate Maven installation is needed for IDE lifecycle runs.
4. If you intend to run from the IDE, install **Smart Tomcat** via **Settings > Plugins > Marketplace** and restart if prompted. Actual server registration and run configuration are performed after the build, in [TOMCAT.md](TOMCAT.md#4-method-b--intellij-idea--smart-tomcat).
5. Open the integrated terminal. If it opens at the outer root, enter the application folder:

   ```sh
   cd eBankDB-Web
   ```

IntelliJ creates `.idea/`, module settings and run configurations locally; do not copy another user's IDE folder. An empty `.mvn/` directory is not a Maven wrapper; this project uses installed or bundled Maven. If you choose not to use IntelliJ, install Maven separately and use your regular terminal.

**Working directory for steps 3–7:** `eBankDB-Web/` (contains `pom.xml` and `database/`). If you already opened that directory directly, do not run `cd eBankDB-Web` again.

### 3. Initialize MySQL

Start your local MySQL server (default port `3306`). From the application directory `eBankDB-Web/`, log in using an administrator account:

```sh
mysql -u root -p
```

Enter your own MySQL password when prompted. At the `mysql>` prompt, run these scripts in order:

```sql
SOURCE database/01_schema.sql;
SOURCE database/02_triggers.sql;
SOURCE database/03_views.sql;
SOURCE database/04_seed_data.sql;
```

Alternatively, in MySQL Workbench, open each SQL file and execute the entire script in the same order (including `DELIMITER` statements). If a script reports an error, stop and resolve it before running the next one.

| Script | Purpose |
| --- | --- |
| `01_schema.sql` | Creates `eBankDB`, ten tables, keys, constraints and indexes |
| `02_triggers.sql` | Installs seven triggers for validation and auditing |
| `03_views.sql` | Creates three manager reporting views |
| `04_seed_data.sql` | Inserts six demo users and related records |

These scripts are intended for a fresh database. Do not rerun the schema or seed script over a populated installation. See [Reset and migration](#reset-and-migration) if necessary.

Verify the installation:

```sql
USE eBankDB;
SHOW TABLES;
SHOW TRIGGERS;
SHOW FULL TABLES WHERE Table_type = 'VIEW';
SELECT user_id, username, role FROM User;
SELECT account_id, customer_id, balance, status FROM Account;
```

Expect ten base tables, seven triggers, three views, six users and three initial bank accounts. Windows MySQL may display table/database names in lowercase.

### 4. Create an application database user (recommended)

While logged in as the MySQL administrator, create a dedicated local account. Replace the placeholder with a unique strong password; do not commit it to GitHub.

```sql
CREATE USER 'ebank_app'@'localhost' IDENTIFIED BY 'REPLACE_WITH_A_STRONG_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE ON eBankDB.* TO 'ebank_app'@'localhost';
EXIT;
```

Use the administrator only for schema installation and maintenance. An existing local MySQL account with equivalent permissions can also be used; the original local test used `root`, but routine application access should use the dedicated account. Keep the SQL view/trigger definer account valid.

### 5. Configure database environment variables

> Windows users using the [one-command launcher](#one-command-windows-launcher) can skip this manual configuration and the manual JDBC check (step 7). The launcher prompts for credentials and checks the connection itself. It also builds automatically when Maven is on PATH; IntelliJ-only users must complete step 6 first.

| Variable | Example / description |
| --- | --- |
| `EBANK_DB_URL` | `jdbc:mysql://localhost:3306/eBankDB` |
| `EBANK_DB_USER` | `ebank_app` (or your chosen local DB user) |
| `EBANK_DB_PASSWORD` | Your actual database user's password |

Windows PowerShell:

```powershell
$env:EBANK_DB_URL = 'jdbc:mysql://localhost:3306/eBankDB'
$env:EBANK_DB_USER = 'ebank_app'
$securePassword = Read-Host 'MySQL application password' -AsSecureString
$env:EBANK_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $securePassword).Password
Remove-Variable securePassword
```

Bash (Linux/macOS):

```bash
export EBANK_DB_URL='jdbc:mysql://localhost:3306/eBankDB'
export EBANK_DB_USER='ebank_app'
read -r -s -p 'MySQL application password: ' EBANK_DB_PASSWORD
printf '\n'
export EBANK_DB_PASSWORD
```

These settings are session-local. Set them again in a new terminal, and configure them separately in the IDE's Smart Tomcat run configuration if using that deployment method. No password belongs in Java source, `pom.xml`, committed IDE settings or terminal screenshots.

### 6. Build the application

From `eBankDB-Web/` (the application root):

```sh
mvn clean verify
```

If using IntelliJ's bundled Maven, open the Maven tool window, reload the project, expand **Lifecycle**, run `clean` and then `verify`. A separate Maven installation is not necessary in that case.

Expected output: `BUILD SUCCESS`, with the deployable file at `eBankDB-Web/target/ebankdb.war` relative to the outer repository root. Maven downloads the required JDBC and JSTL libraries automatically.

### 7. Check JDBC connectivity

After building, run the included utility in the terminal where the database variables were set.

PowerShell:

```powershell
java -cp 'target\classes;target\ebankdb\WEB-INF\lib\*' com.ebankdb.util.TestConnection
```

Linux/macOS:

```bash
java -cp 'target/classes:target/ebankdb/WEB-INF/lib/*' com.ebankdb.util.TestConnection
```

The classpath above uses Maven's standard exploded WAR output. Alternatively, run `TestConnection` in your IDE with the module dependencies and database environment variables, or include the Connector/J JAR from your local Maven repository.

Expected result: `Database connected successfully!`

### 8. Deploy and open eBankDB

Return to the outer repository root (`cd ..` if you are still in `eBankDB-Web/`). Choose the Windows launcher below, or follow **[TOMCAT.md — Complete Tomcat setup and deployment guide](TOMCAT.md)** for manual deployment with the bundled server or your own patched Tomcat 10.1.x, including IntelliJ Smart Tomcat and Linux/macOS instructions.

## One-command Windows launcher

`run-ebankdb.ps1` automates the local standalone deployment using the bundled Tomcat 10.1.52. It does not require Smart Tomcat or a separate Tomcat download. This bundled version is for historical local reproduction only; use a patched release through [TOMCAT.md](TOMCAT.md) for other deployment scenarios.

**First-time setup:** install a JDK 17+, start MySQL, clone/extract the complete repository, and complete steps 3 and 4 above (initialize the database and prepare the application database account). The launcher never creates, resets or modifies the database schema or seed data. Stop any other Tomcat instance before starting it.

From the **outer repository root** (the directory containing this README, `run-ebankdb.ps1` and both project folders), open Windows PowerShell and run:

```powershell
.\run-ebankdb.ps1
```

This builds the WAR with Maven on PATH, prompts for the JDBC URL, database username and password, tests JDBC using the packaged WAR, and starts the bundled Tomcat. Press Enter to accept the default URL and username (`ebank_app`), or enter your own values. The password is entered without echo and is not saved to a configuration file or passed as a command argument.

**Using IntelliJ's bundled Maven instead?** Import the nested POM as described in step 2. Run **Maven > Lifecycle > clean**, then **verify**. From the outer root, launch the existing WAR:

```powershell
.\run-ebankdb.ps1 -SkipBuild
```

Rebuild the WAR after changing Java, JSP or other source files before using `-SkipBuild`. Alternatively, pass the full path of your Maven `bin/mvn.cmd` to `-MavenPath` if you want the launcher to build with Maven that is not on PATH.

If PowerShell blocks the script, review the downloaded script first, then run it in a separate PowerShell process with a process-only policy:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\run-ebankdb.ps1
```

Append `-SkipBuild` to that command if you already built using IntelliJ. Do not change your machine-wide execution policy just for this project.

After the console reports successful Tomcat startup, open **<http://127.0.0.1:8080/ebankdb/>**. Sign in with a demo account below. Press **Ctrl+C** in the launcher terminal to stop the server; do not start Smart Tomcat on the same port simultaneously.

The script automatically resolves paths relative to its own location and uses the bundled server as `CATALINA_HOME`. Each launch creates a separate `CATALINA_BASE` under `.smarttomcat/standalone/`, copies the bundled configuration into it, and binds its server/connectors to loopback. It does not alter the original Tomcat distribution. Local logs remain in the printed runtime directory for troubleshooting; after stopping the server, old launcher-created directories under `.smarttomcat/standalone/` can be deleted. These files must remain ignored by Git. The launcher is intended for local academic use, not public hosting.

For manual Smart Tomcat or WAR deployment, see [TOMCAT.md](TOMCAT.md). The manual context may be `/ebankdb` or `/ebankdb-web`, depending on your configuration.

## Demo accounts and usage

The fresh seed script creates the following **public demo credentials for local testing only**. They are application logins, not MySQL credentials.

| Username | Password | Role | Demo profile |
| --- | --- | --- | --- |
| `cust1` | `pass111` | Customer | Rahul Mehta |
| `cust2` | `pass222` | Customer | Aman Gupta |
| `cust3` | `pass333` | Customer | Neha Singh |
| `emp1` | `pass444` | Employee | Ravi Kumar |
| `mgr1` | `pass555` | Manager | Ankit Sharma |
| `mgr2` | `pass666` | Manager | Pooja Mehta |

Initial accounts:

| Customer login | Account ID | Type | Balance (INR) | Saved beneficiary account |
| --- | ---: | --- | ---: | ---: |
| `cust1` | 1 | Savings | 50,000.00 | 2 |
| `cust2` | 2 | Savings | 30,000.00 | 3 |
| `cust3` | 3 | Current | 75,000.00 | 1 |

### Customer workflow

1. Sign in using a demo customer, or select **Create an account** on the login page to register a new customer and complete the profile.
2. Open **My accounts** to view balances, open accounts, add simulated funds or view history.
3. Open **Beneficiaries** to register or remove internal recipients. Use the recipient's internal account ID.
4. Open **Transfer money** to transfer to an eligible owned account or saved beneficiary.
5. Open **Fixed deposits** to view deposits; create one from an eligible account or break an active deposit.
6. Use **My profile** to edit personal details and **Sign out** when finished.

### Employee workflow

Sign in as `emp1`. Review customer records, create accounts for customers through the account creation workflow, search/manage accounts, freeze or activate eligible accounts, and inspect transaction history and summaries. Employees cannot close accounts.

### Manager workflow

Sign in as `mgr1` or `mgr2`. Review customer and employee records, manage account statuses, inspect transaction histories (including closed accounts), view summaries and audit logs. Closing an account requires a zero balance and no active fixed deposits. Closed accounts cannot be reopened.

### Provision additional staff (optional)

Staff cannot register through public signup. A trusted local administrator can provision staff credentials after a successful build, using an interactive terminal in `eBankDB-Web/` with the database environment variables configured above:

```powershell
java -cp 'target\classes;target\ebankdb\WEB-INF\lib\*' com.ebankdb.util.ProvisionStaff newemployee Employee
java -cp 'target\classes;target\ebankdb\WEB-INF\lib\*' com.ebankdb.util.ProvisionStaff newmanager Manager
```

On Linux/macOS, use `target/classes:target/ebankdb/WEB-INF/lib/*` as the classpath. The utility prompts for a password (8–128 characters) without placing it in command arguments. Newly provisioned staff complete the appropriate profile on first login. Use a real interactive console if the IDE terminal cannot provide one.

## Database design

The ten core tables are `User`, `Branch`, `Customer`, `Employee`, `Manager`, `Account`, `Transactions`, `Beneficiary`, `Fixed_Deposit` and `Audit_Log`.

- `User` stores authentication information and role; customers and staff have separate profiles. Managers also have an employee record.
- `Branch` links accounts and employees to their assigned branch; customers can own multiple accounts.
- `Transactions` records account ledger activity; `Beneficiary` stores internal recipients and `Fixed_Deposit` links deposits to owned accounts.
- `Audit_Log` records staff-associated actions. Customer financial activity is recorded in the ledger.

The reporting views are `Manager_Customer_Details`, `Manager_Employee_Details` and `Manager_Audit_Log_View`.

The seed includes two branches, three customers, three employee records (including two managers), two manager records, three accounts, nine transaction rows, three beneficiaries, three FDs and three audit entries. A pending demo transfer has no balance effect; transaction summaries aggregate recorded rows and are not settled-balance statements.

## Validation and security

- Role-based access control, customer account ownership checks, session renewal and a 20-minute inactivity timeout.
- Passwords hashed with salted PBKDF2-HMAC-SHA256 (600,000 iterations); no plaintext password fallback. New passwords must be 8–128 characters.
- Monetary values use decimal arithmetic, with a maximum of two decimal places; transaction amounts must be positive, opening balances may be zero, and insufficient balances are rejected.
- Transfers and fixed-deposit creation/redemption use database transactions with rollback on failure; duplicate beneficiaries and repeated redemption are rejected.
- Frozen/closed accounts cannot perform financial transactions; closure requires zero balance and no active FDs. Historical records are retained.
- Sensitive changes use POST; same-origin Origin/Referer validation provides a browser-oriented CSRF safeguard.
- Fixed deposits require at least INR 1,000 and a future maturity date. The original approximate 30-day-month rate tiers are 5%, 6%, 7%, 7.5% and 8% (up to 6, 12, 24, 36 and above 36 months respectively, based on truncated approximate months). Displayed maturity estimates use simple annual interest; breaking an FD returns principal only. Automatic maturity settlement is not implemented.

This project is an academic demonstration, not production banking software. Do not expose the demo publicly or use real financial/customer data. Production-grade authentication, HTTPS, operational security, regulatory compliance and dependency review are outside its scope.

## Reset and migration

> [!WARNING]
> `reset.sql` permanently drops the entire eBankDB database, including all users, accounts and transaction history. Use only on disposable local demo data. Back up important data first and stop Tomcat.

To return to the initial demo state, log into MySQL as an administrator from `eBankDB-Web/` and execute:

```sql
SOURCE database/reset.sql;
SOURCE database/01_schema.sql;
SOURCE database/02_triggers.sql;
SOURCE database/03_views.sql;
SOURCE database/04_seed_data.sql;
```

If a dedicated DB account already exists, reuse it and verify its grants rather than creating it again. Restart Tomcat and sign in using the demo credentials.

For an older installation that must retain data, back up the database and use `database/existing_database_upgrade.sql` as an administrator instead of resetting. Review its prerequisites and existing records before running it. `database/demo_password_migration.sql` is only for the original six plaintext demo passwords; other legacy passwords require a safe reset. Neither migration is necessary for a fresh installation.

## Troubleshooting

| Symptom | Action |
| --- | --- |
| `mysql` not recognized | Add the MySQL `bin` directory to PATH, use its full executable path, or use Workbench |
| `mvn` not recognized | Use IntelliJ bundled Maven, then `run-ebankdb.ps1 -SkipBuild`, or configure Maven PATH |
| Launcher reports port already in use | Stop the other Tomcat instance; check ports 8080 and 8005 |
| Launcher reports missing WAR | Run Maven `clean verify` or omit `-SkipBuild` when Maven is on PATH |
| JDBC connection fails | Check MySQL service, port, database name, credentials and variables in the current process |
| Maven dependency/compilation error | Reload Maven; verify JDK and configured dependencies |
| Tomcat Bootstrap class not found | Correct Tomcat installation path; see [TOMCAT.md](TOMCAT.md#troubleshooting) |
| HTTP 404 | Verify deployment, port and context path |
| Login fails | Verify seed data and Tomcat's database environment variables |
| Garbled currency or punctuation | Save JSPs/fragments in UTF-8 and ensure UTF-8 page directives; rebuild/redeploy. ASCII `INR`/`Rs.` and `-` are alternatives |

A successful build and JDBC check do not alone guarantee every workflow works. For a fresh deployment, smoke-test all three logins, logout and protected URLs, deposits, transfers, FD creation/breaking, account status changes and audit records. Compare balances in MySQL and verify invalid operations leave them unchanged. Use only demo data. The original developer reported successful local functional testing; this is not a formal test certification.

## Third-party server and repository hygiene

The optional `apache-tomcat-10.1.52/` directory is a separate third-party Apache Tomcat distribution, not eBankDB source. It is provided only for local historical reproduction. Its [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0), `LICENSE`, `NOTICE` and other upstream license/attribution files remain applicable. This does not assign a license to the banking project's own source code. See [the official archive](https://archive.apache.org/dist/tomcat/tomcat-10/v10.1.52/bin/) for the original distribution and checksums, and [TOMCAT.md](TOMCAT.md) for downloading a patched alternative.

Do not commit local IDE settings, Maven output, Tomcat logs/caches, deployed WARs, generated server configuration, database dumps containing real data, or secrets. Tomcat's `bin/` and `lib/` are intentionally retained when bundling the server; Maven dependencies are resolved separately. Only clean upstream Tomcat configuration should be tracked. The bundled directory omits runtime files and stock web applications; the deployment guide creates any missing working directories. Keep any local configuration changes out of commits. Rotate previously exposed database passwords and use a dedicated local database account.

## Contributor

- **Satyajeet Singh** — [@satyajeet-byte](https://github.com/satyajeet-byte)
- **Parv Jain** - [@parvj9650](https://github.com/parvj9650)
- **Rishi Sharma** - [@Rishi24466](https://github.com/Rishi-258)

This documentation describes the revised eBankDB-Web implementation and local deployment workflow.

# Apache Tomcat setup and deployment

This guide accompanies [README.md](README.md). eBankDB-Web is a Java web application packaged as `eBankDB-Web/target/ebankdb.war` relative to the outer repository root. It uses Jakarta Servlet 6 and JSTL 3, so use **Apache Tomcat 10.1.x**, not Tomcat 9 (which uses the older `javax.servlet` namespace).

Two deployment methods are supported here: standalone WAR deployment (no IDE required) and IntelliJ IDEA with Smart Tomcat. Choose one at a time to avoid port conflicts.

## 1. Select and verify Tomcat

Complete steps 1–7 in [README.md](README.md#getting-started) first. All commands in this guide assume the **outer repository root**, containing `README.md`, `TOMCAT.md` and `eBankDB-Web/`, unless noted. The local developer named that outer folder `Project`; a clone normally has the GitHub repository name instead.

```text
<repository-root>/
├── README.md
├── TOMCAT.md
├── apache-tomcat-10.1.52/      # Option A: bundled server, if present
│   ├── bin/
│   ├── conf/
│   ├── lib/
│   ├── LICENSE
│   └── NOTICE
└── eBankDB-Web/
    ├── pom.xml
    ├── database/
    ├── src/main/webapp/
    └── target/ebankdb.war     # generated after Maven build
```

### Option A — Use the bundled Tomcat 10.1.52

No separate Tomcat download is needed if the bundled directory is present and complete. From the outer repository root, select it:

Windows PowerShell:

```powershell
$repo = (Get-Location).Path
$tomcat = Join-Path $repo 'apache-tomcat-10.1.52'
```

Linux/macOS (Bash):

```bash
repo="$PWD"
tomcat="$repo/apache-tomcat-10.1.52"
```

The version is retained for reproducing the historical local environment only. Apache has published security fixes in later releases; prefer Option B for normal use and consult the [security advisories](https://tomcat.apache.org/security-10.html). Do not expose this demonstration to public networks. The bundled server may omit stock web applications and generated runtime directories, which are not needed to run eBankDB.

### Option B — Download your own Tomcat (recommended for security)

1. Visit the [official Apache Tomcat 10 download page](https://tomcat.apache.org/download-10). Choose a supported, patched **10.1.x Core binary** ZIP (Windows) or tar.gz (Linux/macOS). Verify the release checksum against Apache's published SHA-512 (and signature where possible).
2. Extract it either next to `eBankDB-Web/` in your repository's parent/outer workspace, or in another local directory of your choice. Do not overwrite the bundled directory. If extracting another version inside the repository, keep it untracked.
3. Set `$tomcat` to the actual extracted server root instead of the Option A path:

   ```powershell
   $repo = (Get-Location).Path
   $tomcat = 'C:\tools\apache-tomcat-10.1.xx' # replace with actual folder
   ```

   On Linux/macOS:

   ```bash
   repo="$PWD"
   tomcat="$HOME/tools/apache-tomcat-10.1.xx" # replace with actual folder
   ```

   The [official archive for 10.1.52](https://archive.apache.org/dist/tomcat/tomcat-10/v10.1.52/bin/) is available if an exact historical version is needed.

### Verify whichever server you selected

Windows PowerShell:

```powershell
$env:CATALINA_HOME = $tomcat
$env:CATALINA_BASE = $tomcat
Test-Path "$tomcat\bin\bootstrap.jar"
Test-Path "$tomcat\bin\tomcat-juli.jar"
Test-Path "$tomcat\lib\catalina.jar"
Test-Path "$tomcat\conf\server.xml"
Test-Path "$tomcat\bin\catalina.bat"
# Git does not preserve empty directories; create them if necessary.
foreach ($dir in @('logs','temp','work','webapps')) {
    New-Item -ItemType Directory -Path (Join-Path $tomcat $dir) -Force | Out-Null
}
& "$tomcat\bin\version.bat"
```

All five checks should be `True`. The command should report Tomcat 10.1.x and the intended JVM. Stop if any check fails; select the folder containing `bin`, `lib` and `conf`. If Java is not found, set `JAVA_HOME` to the actual JDK root (not `bin`); check for stale `JRE_HOME`.

Linux/macOS:

```bash
export CATALINA_HOME="$tomcat"
export CATALINA_BASE="$tomcat"
mkdir -p "$tomcat"/{logs,temp,work,webapps}
chmod +x "$tomcat"/bin/*.sh
"$tomcat/bin/version.sh"
```

| Path | Standalone | Smart Tomcat |
| --- | --- | --- |
| `CATALINA_HOME` | Selected Tomcat root | Same selected Tomcat root |
| `CATALINA_BASE` | Same as `CATALINA_HOME` | Separate generated runtime directory (keep plugin default) |
| Application | `eBankDB-Web/target/ebankdb.war` | `eBankDB-Web/src/main/webapp` |

Changing the server location does not require changing the application or database. The Catalina base concept and deployment method are unchanged for either server choice. PowerShell environment settings do not automatically update IntelliJ's registered server.

## 2. Prepare eBankDB

Confirm database setup, environment variable configuration, Maven build and JDBC verification are complete as described in [README.md](README.md#getting-started). If you are still in the nested application folder, return to the outer root with `cd ..`.

Ensure MySQL is running, the fresh seed data is installed and the JDBC connection utility succeeds. Keep database credentials private. On Windows, check the default ports with:

```powershell
Test-NetConnection localhost -Port 3306
Get-NetTCPConnection -LocalPort 8080,8005 -State Listen -ErrorAction SilentlyContinue
```

MySQL should be reachable. No listener on 8080/8005 is expected before starting a default standalone server; if another service uses them, stop that service only if appropriate or choose unused ports. Do not run Smart Tomcat and standalone Tomcat on the same ports simultaneously.

## 3. Method A — Standalone WAR deployment (recommended)

This method tests the same packaged application a new repository user would deploy and requires no Smart Tomcat plugin.

### Windows PowerShell

From the outer repository root, with Tomcat stopped and the `$tomcat` (or `tomcat` in Bash) selected in section 1:

```powershell
$env:CATALINA_HOME = $tomcat
$env:CATALINA_BASE = $tomcat
$env:EBANK_DB_URL = 'jdbc:mysql://localhost:3306/eBankDB'
$env:EBANK_DB_USER = 'ebank_app' # replace if using a different account
$securePassword = Read-Host 'MySQL application password' -AsSecureString
$env:EBANK_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $securePassword).Password
Remove-Variable securePassword

Get-Item .\eBankDB-Web\target\ebankdb.war
Copy-Item .\eBankDB-Web\target\ebankdb.war "$tomcat\webapps\ebankdb.war" -Force
& "$tomcat\bin\catalina.bat" run
```

### Linux/macOS

From the outer repository root, with Tomcat stopped and the `$tomcat` (or `tomcat` in Bash) selected in section 1:

```bash
export CATALINA_HOME="$tomcat"
export CATALINA_BASE="$CATALINA_HOME"
export EBANK_DB_URL='jdbc:mysql://localhost:3306/eBankDB'
export EBANK_DB_USER='ebank_app'
read -r -s -p 'MySQL application password: ' EBANK_DB_PASSWORD
printf '\n'
export EBANK_DB_PASSWORD

ls -l eBankDB-Web/target/ebankdb.war
cp eBankDB-Web/target/ebankdb.war "$CATALINA_BASE/webapps/ebankdb.war"
"$CATALINA_HOME/bin/catalina.sh" run
```

Keep the terminal open. Look for successful deployment of `ebankdb.war`, the HTTP connector starting on port 8080 and `Server startup in ... milliseconds`. Inspect errors even if Tomcat itself starts: a server may start while an individual app fails deployment.

Open <http://localhost:8080/ebankdb/> or <http://localhost:8080/ebankdb/login.jsp>. The context normally derives from the WAR filename. Stop the foreground server with `Ctrl+C`.

### Rebuild and redeploy after edits

Stop Tomcat, run `mvn clean verify` **inside `eBankDB-Web/`** (or IntelliJ's `clean` then `verify`), return to the outer root, and replace the deployed WAR using the commands above. If stale pages persist, remove or move aside **only** the old Tomcat-generated `webapps/ebankdb/` exploded directory and corresponding `work/Catalina/localhost/ebankdb/` cache while stopped, then deploy the new WAR. Do not remove the project's `src/main/webapp` or database. Restart in the terminal with the database variables set.

## 4. Method B — IntelliJ IDEA / Smart Tomcat

### Install the plugin and import Maven

Follow the ordered [IntelliJ setup in README.md](README.md#2-obtain-the-source-and-prepare-your-development-environment): open the outer root, import `eBankDB-Web/pom.xml`, select a JDK, choose bundled or installed Maven, reload dependencies and install Smart Tomcat. The nested `ebankdb-web` Maven module must be visible before configuring the server. No shared `.idea` directory is needed.

### Register the server

Open **Settings → Tomcat Server** (or the **Configure...** button next to Tomcat Server in the run configuration). Add the root of the extracted Tomcat installation, not its `bin`, `lib` or `webapps` directory. For Option A select the absolute path to `<repository-root>/apache-tomcat-10.1.52`; for Option B select the absolute path you verified in section 1. Confirm its detected version and location. If you moved Tomcat, remove or update the old registration and explicitly reselect it in the run configuration.

### Create a run configuration

Open **Run → Edit Configurations → + → Smart Tomcat**. Configure:

| Field | Value |
| --- | --- |
| Name | `eBankDB` |
| Tomcat server | Registered Tomcat 10.1.x |
| Catalina base | Keep Smart Tomcat's generated directory; on Windows this may be under `%USERPROFILE%\.SmartTomcat\<IDE-project-name>\ebankdb-web` |
| Deployment directory | `<repository-root>/eBankDB-Web/src/main/webapp` (absolute path) |
| Use classpath of module | `ebankdb-web` (the Maven module) |
| Context path | `/ebankdb` (or `/ebankdb-web` if chosen) |
| Server port | `8080` |
| Admin port | `8005` |
| SSL port | Leave empty for this local demo |
| VM options / Extra JVM classpath | Leave empty unless needed |
| Before launch | Build |
| Store as project file | Unchecked if storing credentials |

Under **Environment variables**, add:

| Name | Value |
| --- | --- |
| `EBANK_DB_URL` | `jdbc:mysql://localhost:3306/eBankDB` |
| `EBANK_DB_USER` | `ebank_app` (or your local account) |
| `EBANK_DB_PASSWORD` | Your actual MySQL application password |

Variables entered in an existing terminal do not automatically propagate into an already-running IntelliJ process. Add them to this run configuration separately. Do not share or commit the configuration containing credentials.

Click **Apply → OK**, select the new run configuration and click **Run**. Inspect the startup logs and open the URL matching your chosen context. For `/ebankdb` use <http://localhost:8080/ebankdb/>; for `/ebankdb-web` use <http://localhost:8080/ebankdb-web/>. Stop using IntelliJ's Stop button.

## 5. Verify the deployment

Once the login page opens, try the demo credentials from [README.md](README.md#demo-accounts-and-usage). Sign in as a customer, employee and manager, signing out between attempts. Confirm each dashboard and test a wrong password. Then verify account balances, operations and role restrictions using the demo database.

Tomcat startup, page rendering and successful authentication are separate checkpoints. A successful startup alone does not verify the application logic.

## Troubleshooting

### `Could not find or load main class org.apache.catalina.startup.Bootstrap`

This generally means the launch classpath cannot locate `bootstrap.jar`. Related `org.apache.juli.ClassLoaderLogManager` errors indicate Tomcat's logging library is also unavailable. Check the first line of the Java launch command for the actual `-Dcatalina.home` and classpath. Both must refer to the real Tomcat installation, not an old directory.

In Smart Tomcat, correct the server registration, reselect the server in the run configuration and retry. If the launch command still references the old path, stop Tomcat, delete and recreate only the Smart Tomcat run configuration, and restart the IDE. If needed, back up/rename its generated Catalina base (not the project or server installation) while stopped. Re-enter the database variables. Alternatively, bypass Smart Tomcat with Method A.

### `CATALINA_HOME environment variable is not defined correctly`

Set `CATALINA_HOME` to the verified Tomcat root and for standalone deployment set `CATALINA_BASE` to the same directory. Check `bin/bootstrap.jar`, `bin/tomcat-juli.jar` and `conf/server.xml`. Setting these in PowerShell does not repair a stale IntelliJ server registration.

### Port already in use

On Windows, use `Get-NetTCPConnection -LocalPort 8080,8005 -State Listen` to identify listeners. Stop the appropriate existing server or configure unused ports. For standalone Tomcat, adjust the HTTP Connector port and, if enabled, shutdown port in `$CATALINA_BASE/conf/server.xml` while stopped. Update the browser URL accordingly. For Smart Tomcat, change the ports in the run configuration.

### HTTP 404 / 500 or login failure

- Confirm the application context and WAR deployment in the logs. A 404 may be caused by the wrong context path.
- For a 500, inspect the first relevant exception in Tomcat's console or `logs/`. Verify Servlet/JSTL compatibility, Maven dependencies and JSP configuration.
- Check that MySQL is running and the Tomcat process receives all three `EBANK_DB_*` variables. Run `TestConnection` as explained in the README. Never print the password when troubleshooting.
- Keep browser requests on the same origin; the application checks Origin/Referer for POST requests. Do not disable both headers.

### Garbled currency symbols or punctuation

Ensure JSP and JSP fragment files are saved as UTF-8 and translated using UTF-8 page encoding; ensure the HTTP response and HTML meta charset are UTF-8. If using ASCII replacements such as `INR` or `Rs.` and a hyphen, replace the source symbols rather than the corrupted browser output. Rebuild and redeploy after edits.

## Local deployment and source control

The optional bundled Tomcat is a clean third-party distribution, not a working server snapshot. Retain its upstream `LICENSE`, `NOTICE` and all other license/attribution notices; see [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0). Do not publish modified configuration containing passwords, local paths or deployed applications. The root `.gitignore` excludes runtime directories and IDE/build outputs; use a separate external installation for customized server configurations. For local-only testing, restrict the HTTP connector to loopback in local runtime configuration (e.g. `address="127.0.0.1"`), or ensure your firewall blocks external access; do not commit personalized server settings. No Tomcat Manager login is required for the local file-copy deployment described here. Rotate previously exposed passwords.

This is an academic local demonstration. Do not expose default demo credentials or the application to public networks. Production TLS, access controls and server hardening are beyond this guide.

Return to [README.md](README.md).

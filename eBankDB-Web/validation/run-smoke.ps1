$ErrorActionPreference = 'Stop'
# Run from the project root, with Maven and Java available.
mvn clean verify
if ($LASTEXITCODE -ne 0) { throw 'Maven build failed' }
mvn -q org.apache.maven.plugins:maven-dependency-plugin:3.6.1:build-classpath '-Dmdep.outputFile=target/smoke-classpath.txt'
if ($LASTEXITCODE -ne 0) { throw 'Dependency classpath resolution failed' }
$deps = (Get-Content -Raw 'target/smoke-classpath.txt').Trim()
$cp = "target/classes;$deps"
New-Item -ItemType Directory -Force 'target/smoke-classes' | Out-Null
javac --release 17 -cp $cp -d 'target/smoke-classes' validation/ModelSmoke.java validation/BackendSmoke.java validation/PasswordSmoke.java
if ($LASTEXITCODE -ne 0) { throw 'Smoke compilation failed' }
$runCp = "target/smoke-classes;$cp"
java -cp $runCp ModelSmoke
if ($LASTEXITCODE -ne 0) { throw 'ModelSmoke failed' }
java -cp $runCp com.ebankdb.servlet.BackendSmoke
if ($LASTEXITCODE -ne 0) { throw 'BackendSmoke failed' }
java -cp $runCp com.ebankdb.dao.PasswordSmoke database/demo_password_migration.sql
if ($LASTEXITCODE -ne 0) { throw 'PasswordSmoke failed' }

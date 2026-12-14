# eBankDB local launcher. Windows PowerShell 5.1 / PowerShell 7 on Windows.
# Run after the database has been initialized according to README.md.
[CmdletBinding()]
param(
    [switch]$SkipBuild,
    [string]$MavenPath
)

$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$app = Join-Path $root 'eBankDB-Web'
$tomcat = Join-Path $root 'apache-tomcat-10.1.52'
$war = Join-Path $app 'target\ebankdb.war'
$envNames = @('JAVA_HOME','JRE_HOME','CATALINA_HOME','CATALINA_BASE','EBANK_DB_URL','EBANK_DB_USER','EBANK_DB_PASSWORD')
$originalEnv = @{}
foreach ($name in $envNames) {
    $originalEnv[$name] = [Environment]::GetEnvironmentVariable($name, 'Process')
}

function Read-Default([string]$Prompt, [string]$Default) {
    $answer = Read-Host "$Prompt [$Default]"
    if ([string]::IsNullOrWhiteSpace($answer)) { return $Default }
    return $answer.Trim()
}

try {
    Write-Host "`n=== eBankDB | local demonstration ===" -ForegroundColor Cyan
    foreach ($relative in @('eBankDB-Web\pom.xml', 'apache-tomcat-10.1.52\bin\catalina.bat', 'apache-tomcat-10.1.52\bin\bootstrap.jar', 'apache-tomcat-10.1.52\bin\tomcat-juli.jar', 'apache-tomcat-10.1.52\lib\catalina.jar', 'apache-tomcat-10.1.52\conf\server.xml')) {
        if (-not (Test-Path -LiteralPath (Join-Path $root $relative) -PathType Leaf)) {
            throw "Missing $relative. Keep this script in the complete repository root."
        }
    }

    # Resolve the actual Java home, including installations reached via PATH shims.
    $java = $null
    if ($env:JAVA_HOME) {
        $candidate = Join-Path $env:JAVA_HOME 'bin\java.exe'
        if (Test-Path -LiteralPath $candidate -PathType Leaf) { $java = $candidate }
    }
    if (-not $java) {
        $javaCommand = Get-Command java.exe -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1
        if (-not $javaCommand) { throw 'Install JDK 17 or newer and configure JAVA_HOME or PATH.' }
        $java = $javaCommand.Source
    }
    $oldPreference = $ErrorActionPreference
    try {
        $ErrorActionPreference = 'Continue'
        $javaInfo = @(& $java -XshowSettings:properties -version 2>&1 | ForEach-Object { $_.ToString() })
        $javaStatus = $LASTEXITCODE
    } finally { $ErrorActionPreference = $oldPreference }
    if ($javaStatus -ne 0) { throw 'Java could not start. Check the JDK installation.' }
    $homeMatch = [regex]::Match(($javaInfo -join "`n"), '(?m)^\s*java\.home\s*=\s*(.+)$')
    $versionMatch = [regex]::Match(($javaInfo -join "`n"), '(?m)^\s*java\.specification\.version\s*=\s*(\d+)(?:\.\d+)?\s*$')
    if (-not $homeMatch.Success -or -not $versionMatch.Success -or [int]$versionMatch.Groups[1].Value -lt 17) {
        throw 'A JDK version of 17 or newer is required.'
    }
    $env:JAVA_HOME = $homeMatch.Groups[1].Value.Trim()
    $env:JRE_HOME = $env:JAVA_HOME
    $java = Join-Path $env:JAVA_HOME 'bin\java.exe'
    if (-not (Test-Path -LiteralPath (Join-Path $env:JAVA_HOME 'bin\javac.exe') -PathType Leaf)) {
        throw 'A full JDK is required, not only a Java runtime.'
    }
    Write-Host "JDK: $env:JAVA_HOME"

    # Build with installed Maven, or use the WAR built by IntelliJ.
    if (-not $SkipBuild) {
        $maven = $null
        if ($MavenPath) {
            $maven = (Resolve-Path -LiteralPath $MavenPath).Path
            if (-not (Test-Path -LiteralPath $maven -PathType Leaf)) { throw 'MavenPath must point to mvn.cmd.' }
        } else {
            $mavenCommand = Get-Command mvn.cmd -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1
            if ($mavenCommand) { $maven = $mavenCommand.Source }
        }
        if ($maven) {
            Write-Host 'Building the Maven application...'
            & $maven -f (Join-Path $app 'pom.xml') clean verify
            if ($LASTEXITCODE -ne 0) { throw 'Maven build failed. Review the output above.' }
        } else {
            throw 'Maven is not on PATH. In IntelliJ run Maven Lifecycle clean, then verify, and rerun this script with -SkipBuild. Alternatively pass -MavenPath to mvn.cmd.'
        }
    }
    if (-not (Test-Path -LiteralPath $war -PathType Leaf)) {
        throw 'WAR missing. Run Maven clean verify in eBankDB-Web first.'
    }

    # Use a unique isolated Catalina base; never overwrite the bundled server.
    # The existing root .gitignore excludes .smarttomcat/.
    $runtimeRoot = Join-Path $root '.smarttomcat\standalone'
    $base = Join-Path $runtimeRoot ([Guid]::NewGuid().ToString('N'))
    New-Item -ItemType Directory -Path $base -Force | Out-Null
    Copy-Item -LiteralPath (Join-Path $tomcat 'conf') -Destination $base -Recurse
    foreach ($dir in @('logs','temp','work','webapps')) {
        New-Item -ItemType Directory -Path (Join-Path $base $dir) -Force | Out-Null
    }
    $serverXml = Join-Path $base 'conf\server.xml'
    $config = New-Object System.Xml.XmlDocument
    $config.PreserveWhitespace = $true
    $config.Load($serverXml)
    $server = $config.SelectSingleNode('/Server')
    $server.SetAttribute('address', '127.0.0.1')
    $connectors = @($config.SelectNodes('/Server/Service/Connector'))
    $http = @($connectors | Where-Object { $_.GetAttribute('port') -eq '8080' -and $_.GetAttribute('protocol') -notlike '*AJP*' -and $_.GetAttribute('SSLEnabled') -ne 'true' })
    if ($http.Count -ne 1) { throw 'Expected the bundled Tomcat HTTP connector on port 8080. Use clean upstream configuration.' }
    foreach ($connector in $connectors) { $connector.SetAttribute('address', '127.0.0.1') }
    $config.Save($serverXml)
    $ports = @($server.GetAttribute('port')) + @($connectors | ForEach-Object { $_.GetAttribute('port') })
    $listeners = @(Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue)
    foreach ($portText in $ports) {
        $port = 0
        if ([int]::TryParse($portText, [ref]$port) -and $port -gt 0) {
            if ($listeners | Where-Object { $_.LocalPort -eq $port }) {
                throw "Port $port is already in use. Stop Smart Tomcat or the other server first."
            }
        }
    }

    # Prompt after the build; do not pass the password as a command argument.
    $env:EBANK_DB_URL = Read-Default 'JDBC URL' 'jdbc:mysql://localhost:3306/eBankDB'
    $env:EBANK_DB_USER = Read-Default 'MySQL application user' 'ebank_app'
    $secret = Read-Host 'MySQL password' -AsSecureString
    try {
        $env:EBANK_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password
    } finally { $secret.Dispose() }
    if ([string]::IsNullOrEmpty($env:EBANK_DB_PASSWORD)) { throw 'A database password is required.' }

    # Check the exact packaged application, including its JDBC driver.
    # Extract only into this launch's private runtime directory.
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $checkDir = Join-Path $base 'jdbc-check'
    [System.IO.Compression.ZipFile]::ExtractToDirectory($war, $checkDir)
    $classes = Join-Path $checkDir 'WEB-INF\classes'
    $libs = Join-Path $checkDir 'WEB-INF\lib\*'
    Write-Host 'Checking JDBC connectivity...'
    & $java -cp "$classes;$libs" com.ebankdb.util.TestConnection
    if ($LASTEXITCODE -ne 0) { throw 'JDBC check failed. Start MySQL, initialize the database, and verify your credentials.' }
    Remove-Item -LiteralPath $checkDir -Recurse -Force

    Copy-Item -LiteralPath $war -Destination (Join-Path $base 'webapps\ebankdb.war')
    $env:CATALINA_HOME = $tomcat
    $env:CATALINA_BASE = $base
    Write-Host "`nStarting bundled Tomcat (local loopback only)." -ForegroundColor Green
    Write-Host 'Open http://127.0.0.1:8080/ebankdb/ after the startup message.'
    Write-Host 'Press Ctrl+C in this terminal to stop the server.'
    Write-Host "Local logs: $(Join-Path $base 'logs')"
    & (Join-Path $tomcat 'bin\catalina.bat') run
    if ($LASTEXITCODE -ne 0) { throw 'Tomcat exited with an error. Inspect the console and local logs.' }
} catch {
    Write-Host "`nERROR: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
} finally {
    foreach ($name in $envNames) {
        [Environment]::SetEnvironmentVariable($name, $originalEnv[$name], 'Process')
    }
}

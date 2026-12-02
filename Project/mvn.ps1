# PowerShell helper to run Maven using system Maven or IntelliJ bundled Maven
if (Get-Command mvn -ErrorAction SilentlyContinue) {
    & mvn $args
} elseif (Test-Path "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd") {
    & "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" $args
} else {
    Write-Error "Maven not found in PATH or IntelliJ installation. Please install Apache Maven or use IntelliJ IDEA."
}

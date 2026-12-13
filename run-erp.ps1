[CmdletBinding()]
param(
    [switch]$CheckOnly,
    [string]$Maven = 'mvn.cmd'
)

$ErrorActionPreference = 'Stop'
$previousUser = $env:ERP_DB_USER
$previousPassword = $env:ERP_DB_PASSWORD
Push-Location $PSScriptRoot
try {
    $mvn = (Get-Command $Maven -CommandType Application).Source
    $java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/java.exe' } else { 'java.exe' }
    if ([string]::IsNullOrWhiteSpace($env:ERP_DB_USER) -or !$env:ERP_DB_PASSWORD) {
        $credential = Get-Credential -Message 'Enter the MySQL account used to connect in Workbench'
        if (!$credential) { throw 'Credential prompt cancelled.' }
        $env:ERP_DB_USER = $credential.UserName
        $env:ERP_DB_PASSWORD = $credential.GetNetworkCredential().Password
    }

    & $mvn clean compile org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath '-Dmdep.outputFile=target/runtime-classpath.txt' '-DincludeScope=runtime'
    if ($LASTEXITCODE -ne 0) { throw 'Maven build failed. See the first Maven error above.' }

    $dependencies = (Get-Content 'target/runtime-classpath.txt' -Raw).Trim()
    $classpath = "target/classes;$dependencies"
    & $java -cp $classpath edu.univ.erp.TestConnection
    if ($LASTEXITCODE -ne 0) { throw 'Database connection check failed. See the JDBC error above.' }
    if (!$CheckOnly) {
        & $java -cp $classpath edu.univ.erp.Main
        if ($LASTEXITCODE -ne 0) { throw 'UniversityERP exited with an error.' }
    }
} finally {
    $env:ERP_DB_USER = $previousUser
    $env:ERP_DB_PASSWORD = $previousPassword
    Pop-Location
}

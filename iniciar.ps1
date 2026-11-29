# Levanta PostgreSQL (si no esta corriendo) y el Asistente Virtual UTD con Spring Boot (Tomcat embebido).
# Uso:  & .\iniciar.ps1     (deje esta ventana abierta; Ctrl+C detiene la aplicacion)
$scoop  = Join-Path $env:USERPROFILE 'scoop'
$pgCtl  = Join-Path $scoop 'apps\postgresql\current\bin\pg_ctl.exe'
$pgData = Join-Path $scoop 'persist\postgresql\data'
if (Test-Path $pgCtl) {
    & $pgCtl -D $pgData status *> $null
    if ($LASTEXITCODE -ne 0) {
        Write-Host 'Iniciando PostgreSQL...'
        & $pgCtl -D $pgData -l (Join-Path $pgData '..\postgres.log') start
    }
}

Write-Host 'Iniciando Spring Boot -> http://localhost:8080/asistente-virtual/'
& (Join-Path $PSScriptRoot 'mvnw.cmd') spring-boot:run

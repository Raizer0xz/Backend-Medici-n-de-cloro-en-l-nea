[CmdletBinding()]
param([Parameter(Mandatory=$true)][string]$Contenedor)
$ErrorActionPreference = 'Stop'
if ($Contenedor -notmatch '^cloro-conciliacion-\d{8}-\d{6}$') {
    throw 'Solo se admite un contenedor cloro-conciliacion de QA.'
}
$network = & docker inspect --format '{{.HostConfig.NetworkMode}}' $Contenedor
if ($LASTEXITCODE -ne 0 -or $network -ne 'none') { throw 'El contenedor no esta aislado de la red.' }
$qa = @(& docker ps --filter 'label=cloro.qa=conciliacion' --format '{{.Names}}')
if ($LASTEXITCODE -ne 0 -or $Contenedor -notin $qa) { throw 'Falta la etiqueta de conciliacion QA.' }
# MySQL puede tener un volumen anonimo propio; rechazar cualquier montaje ajeno.
$rawMounts = & docker inspect --format '{{json .Mounts}}' $Contenedor
if ($LASTEXITCODE -ne 0) { throw 'No fue posible verificar los montajes.' }
$mounts = @($rawMounts | ConvertFrom-Json)
foreach ($mount in $mounts) {
    if ($mount -and ($mount.Type -ne 'volume' -or $mount.Name -notmatch '^[0-9a-f]{64}$' -or $mount.Destination -ne '/var/lib/mysql')) {
        throw 'Contenedor con un montaje no permitido: detener.'
    }
}
$sql = Get-Content (Join-Path $PSScriptRoot 'ensayo-conciliacion-mysql.sql') -Raw
$sql | & docker exec -i $Contenedor sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot --table destino_qa'
if ($LASTEXITCODE -ne 0) { throw 'Ensayo MySQL fallido; revisar antes de repetir.' }
Write-Host 'ENSAYO MYSQL TERMINADO CON ROLLBACK. Validar conteos; no se importaron datos en produccion.' -ForegroundColor Green

param([string]$Surum)
# Bir sürüm klasörünü derler; hataları "dosya:satır | ileti | kaynak satırı" olarak özetler (tekrarsız).
$java = "$env:APPDATA\LosLagos\runtime\java-runtime-epsilon"  # launcher'ın Java 25'i; yoksa sistemdeki JAVA_HOME
if (Test-Path $java) { $env:JAVA_HOME = $java }
$kok = Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
$log = "$env:TEMP\loslagos-derle-$Surum.log"
Push-Location $kok
cmd /c "gradlew.bat -p surumler\$Surum build --console=plain -q > `"$log`" 2>&1"
$kod = $LASTEXITCODE
Pop-Location
"CIKIS: $kod"
$c = Get-Content $log -Encoding UTF8
$gorulen = @{}
for ($i = 0; $i -lt $c.Count; $i++) {
    if ($c[$i] -match '\\client\\(.+?\.java:\d+): error: (.*)') {
        $a = "{0} | {1} | {2}" -f $matches[1], $matches[2], $c[$i + 1].Trim()
        if (-not $gorulen.ContainsKey($a)) { $gorulen[$a] = 1; $a }
    }
}
$c | Select-String '^\d+ errors?$|BUILD FAILED|What went wrong' | ForEach-Object { $_.Line }

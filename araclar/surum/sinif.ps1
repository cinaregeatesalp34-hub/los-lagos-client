param([string]$Surum, [string[]]$Siniflar)
# Bir MC sürümünün Mojang adlı jar'larında sınıf imzalarını gösterir (javap).
$kok = "$env:USERPROFILE\.gradle\caches\fabric-loom\minecraftMaven\net\minecraft"
$jarlar = Get-ChildItem $kok -Recurse -Filter "*.jar" | Where-Object { $_.FullName -match "\\minecraft-(clientonly|common|merged)\\$([regex]::Escape($Surum))-" -and $_.Name -notmatch 'sources' }
$cp = ($jarlar.FullName) -join ';'
$javap = "$env:APPDATA\LosLagos\runtime\java-runtime-epsilon\bin\javap.exe"
foreach ($s in $Siniflar) { & $javap -cp $cp $s 2>&1 | Out-String }

# Los Lagos Client menü simgelerini üretir (beyaz, kenar yumuşatmalı PNG).
# Çalıştır: powershell -ExecutionPolicy Bypass -File araclar\ikonlar.ps1
Add-Type -AssemblyName System.Drawing
$kok = Split-Path $PSScriptRoot -Parent
$hedef = Join-Path $kok 'src\client\resources\assets\loslagos\textures\gui\ikon'
New-Item -ItemType Directory -Force $hedef | Out-Null
$SS = 8  # süper örnekleme

function Yeni-Ikon([string]$ad, [int]$boyut, [scriptblock]$ciz, [float]$kalinlik = 2.0) {
    $b = $boyut * $script:SS
    $bmp = New-Object System.Drawing.Bitmap $b, $b
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.SmoothingMode = 'AntiAlias'
    $g.Clear([System.Drawing.Color]::Transparent)
    $g.ScaleTransform($script:SS, $script:SS)
    $kalem = New-Object System.Drawing.Pen ([System.Drawing.Color]::White), $kalinlik
    $kalem.StartCap = 'Round'; $kalem.EndCap = 'Round'; $kalem.LineJoin = 'Round'
    $firca = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::White)
    & $ciz $g $kalem $firca $boyut
    $g.Dispose()
    $kucuk = New-Object System.Drawing.Bitmap $boyut, $boyut
    $g2 = [System.Drawing.Graphics]::FromImage($kucuk)
    $g2.InterpolationMode = 'HighQualityBicubic'
    $g2.PixelOffsetMode = 'HighQuality'
    $g2.CompositingQuality = 'HighQuality'
    $g2.DrawImage($bmp, 0, 0, $boyut, $boyut)
    $g2.Dispose(); $bmp.Dispose()
    $kucuk.Save((Join-Path $hedef "$ad.png"), [System.Drawing.Imaging.ImageFormat]::Png)
    $kucuk.Dispose()
}

function P([float]$x, [float]$y) { New-Object System.Drawing.PointF $x, $y }

# --- üst çubuk (24 px) ---
Yeni-Ikon 'sohbet' 24 { param($g,$k,$f,$s)
    $g.DrawArc($k, 3, 4, 18, 13, 180, 180); $g.DrawLine($k, 3, 10.5, 3, 12); $g.DrawLine($k, 21, 10.5, 21, 12)
    $g.DrawArc($k, 3, 6, 18, 11, 0, 180)
    $g.FillEllipse($f, 8, 9.5, 2.6, 2.6); $g.FillEllipse($f, 13.4, 9.5, 2.6, 2.6)
    $g.DrawLine($k, 7, 16, 5.5, 19.5); $g.DrawLine($k, 17, 16, 18.5, 19.5) }
Yeni-Ikon 'zil' 24 { param($g,$k,$f,$s)
    $yol = New-Object System.Drawing.Drawing2D.GraphicsPath
    $yol.AddArc(6, 3.5, 12, 12, 180, 180); $yol.AddLine(18, 9.5, 18, 14); $yol.AddLine(18, 14, 20, 17); $yol.AddLine(20, 17, 4, 17)
    $yol.AddLine(4, 17, 6, 14); $yol.CloseFigure(); $g.DrawPath($k, $yol)
    $g.DrawArc($k, 9.5, 17.5, 5, 4, 0, 180) }
Yeni-Ikon 'liste' 24 { param($g,$k,$f,$s)
    foreach ($y in 4.5, 9.5, 14.5, 19.5) { $g.DrawLine($k, 3.5, $y, 20.5, $y) } } 2.4
Yeni-Ikon 'kaydirici' 24 { param($g,$k,$f,$s)
    $g.DrawLine($k, 3, 8, 21, 8); $g.DrawLine($k, 3, 16, 21, 16)
    $g.FillEllipse((New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::Black)), 13, 5, 6, 6); $g.DrawEllipse($k, 13, 5, 6, 6)
    $g.FillEllipse((New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::Black)), 5, 13, 6, 6); $g.DrawEllipse($k, 5, 13, 6, 6) }
Yeni-Ikon 'disli' 24 { param($g,$k,$f,$s)
    $noktalar = @()
    for ($i = 0; $i -lt 16; $i++) {
        $a = [math]::PI * 2 * $i / 16 - [math]::PI / 16
        $r = if ([math]::Floor($i / 2) % 2 -eq 0) { 9.5 } else { 7.2 }
        $noktalar += P (12 + $r * [math]::Cos($a)) (12 + $r * [math]::Sin($a))
    }
    $g.DrawPolygon($k, [System.Drawing.PointF[]]$noktalar); $g.DrawEllipse($k, 9, 9, 6, 6) } 1.8
Yeni-Ikon 'nokta3' 24 { param($g,$k,$f,$s)
    foreach ($y in 5, 12, 19) { $g.FillEllipse($f, 10.6, $y - 1.4, 2.8, 2.8) } }
Yeni-Ikon 'tamekran' 24 { param($g,$k,$f,$s)
    $g.DrawLines($k, [System.Drawing.PointF[]]@((P 4 9), (P 4 4), (P 9 4)))
    $g.DrawLines($k, [System.Drawing.PointF[]]@((P 15 4), (P 20 4), (P 20 9)))
    $g.DrawLines($k, [System.Drawing.PointF[]]@((P 20 15), (P 20 20), (P 15 20)))
    $g.DrawLines($k, [System.Drawing.PointF[]]@((P 9 20), (P 4 20), (P 4 15))) }
Yeni-Ikon 'kapat' 24 { param($g,$k,$f,$s) $g.DrawLine($k, 6, 6, 18, 18); $g.DrawLine($k, 18, 6, 6, 18) }

# --- paneller ---
Yeni-Ikon 'dunya' 46 { param($g,$k,$f,$s)
    $g.DrawEllipse($k, 3, 3, 40, 40); $g.DrawEllipse($k, 13, 3, 20, 40)
    $g.DrawLine($k, 23, 3, 23, 43); $g.DrawLine($k, 4.5, 17, 41.5, 17); $g.DrawLine($k, 4.5, 29, 41.5, 29) } 3.2
Yeni-Ikon 'kup' 46 { param($g,$k,$f,$s)
    $g.DrawPolygon($k, [System.Drawing.PointF[]]@((P 23 4), (P 40 13), (P 40 33), (P 23 42), (P 6 33), (P 6 13)))
    $g.DrawLines($k, [System.Drawing.PointF[]]@((P 6 13), (P 23 22), (P 40 13))); $g.DrawLine($k, 23, 22, 23, 42) } 3.2
Yeni-Ikon 'arti' 18 { param($g,$k,$f,$s) $g.DrawLine($k, 9, 3, 9, 15); $g.DrawLine($k, 3, 9, 15, 9) } 1.8
Yeni-Ikon 'ok' 18 { param($g,$k,$f,$s)
    $g.DrawLine($k, 3, 9, 15, 9); $g.DrawLines($k, [System.Drawing.PointF[]]@((P 10 4), (P 15 9), (P 10 14))) } 1.8
Yeni-Ikon 'mesaj' 20 { param($g,$k,$f,$s)
    $g.DrawLines($k, [System.Drawing.PointF[]]@((P 3 16.5), (P 3 4), (P 17 4), (P 17 13.5), (P 6 13.5), (P 3 16.5)))
    $g.DrawLine($k, 6.5, 7.5, 13.5, 7.5); $g.DrawLine($k, 6.5, 10.5, 11, 10.5) } 1.6
Yeni-Ikon 'arkadas' 22 { param($g,$k,$f,$s)
    $g.DrawEllipse($k, 5, 3, 7.5, 7.5); $g.DrawArc($k, 2, 13, 13.5, 12, 180, 180)
    $g.DrawLine($k, 18, 7, 18, 14); $g.DrawLine($k, 14.5, 10.5, 21.5, 10.5) } 1.6
Yeni-Ikon 'hediye' 26 { param($g,$k,$f,$s)
    $g.DrawRectangle($k, 4, 10, 18, 13); $g.DrawRectangle($k, 3, 7, 20, 4); $g.DrawLine($k, 13, 7, 13, 23)
    $g.DrawBezier($k, 13, 7, 9, 1, 5, 5, 13, 7); $g.DrawBezier($k, 13, 7, 17, 1, 21, 5, 13, 7) } 1.8
Yeni-Ikon 'resim' 22 { param($g,$k,$f,$s)
    $g.DrawRectangle($k, 3, 3, 16, 16); $g.DrawEllipse($k, 6.5, 6.5, 3, 3)
    $g.DrawLines($k, [System.Drawing.PointF[]]@((P 3.5 16), (P 9 11), (P 13 14.5), (P 15.5 12.5), (P 18.5 15.5))) } 1.6
Yeni-Ikon 'ses' 22 { param($g,$k,$f,$s)
    $g.DrawPolygon($k, [System.Drawing.PointF[]]@((P 3 8.5), (P 7 8.5), (P 11.5 4.5), (P 11.5 17.5), (P 7 13.5), (P 3 13.5)))
    $g.DrawArc($k, 9, 7, 6, 8, -60, 120); $g.DrawArc($k, 9, 4, 10, 14, -60, 120) } 1.6
Yeni-Ikon 'oynat' 18 { param($g,$k,$f,$s)
    $g.FillPolygon($f, [System.Drawing.PointF[]]@((P 5 3), (P 15 9), (P 5 15))) }
Yeni-Ikon 'durdur' 18 { param($g,$k,$f,$s) $g.FillRectangle($f, 4, 3, 3.5, 12); $g.FillRectangle($f, 10.5, 3, 3.5, 12) }
Yeni-Ikon 'onceki' 14 { param($g,$k,$f,$s)
    $g.FillRectangle($f, 2.5, 3, 1.8, 8); $g.FillPolygon($f, [System.Drawing.PointF[]]@((P 11.5 3), (P 5 7), (P 11.5 11))) }
Yeni-Ikon 'sonraki' 14 { param($g,$k,$f,$s)
    $g.FillRectangle($f, 9.7, 3, 1.8, 8); $g.FillPolygon($f, [System.Drawing.PointF[]]@((P 2.5 3), (P 9 7), (P 2.5 11))) }
Yeni-Ikon 'muzik' 46 { param($g,$k,$f,$s)
    $g.DrawLine($k, 18, 32, 18, 10); $g.DrawLine($k, 18, 10, 34, 7); $g.DrawLine($k, 34, 7, 34, 29)
    $g.FillEllipse($f, 10, 28, 9, 7); $g.FillEllipse($f, 26, 25, 9, 7) } 3

# --- tanıtım (20-26 px) ---
Yeni-Ikon 'dunya20' 20 { param($g,$k,$f,$s)
    $g.DrawEllipse($k, 2, 2, 16, 16); $g.DrawEllipse($k, 6, 2, 8, 16); $g.DrawLine($k, 2.5, 10, 17.5, 10) } 1.5
Yeni-Ikon 'duraklat20' 20 { param($g,$k,$f,$s)
    $g.DrawEllipse($k, 2, 2, 16, 16); $g.DrawLine($k, 8, 7, 8, 13); $g.DrawLine($k, 12, 7, 12, 13) } 1.5
Yeni-Ikon 'kulaklik20' 20 { param($g,$k,$f,$s)
    $g.DrawArc($k, 3, 3, 14, 14, 180, 180); $g.DrawRectangle($k, 2.5, 10, 3.5, 6); $g.DrawRectangle($k, 14, 10, 3.5, 6) } 1.5
Yeni-Ikon 'disli20' 20 { param($g,$k,$f,$s)
    $noktalar = @()
    for ($i = 0; $i -lt 16; $i++) {
        $a = [math]::PI * 2 * $i / 16 - [math]::PI / 16
        $r = if ([math]::Floor($i / 2) % 2 -eq 0) { 8 } else { 6 }
        $noktalar += P (10 + $r * [math]::Cos($a)) (10 + $r * [math]::Sin($a))
    }
    $g.DrawPolygon($k, [System.Drawing.PointF[]]$noktalar); $g.DrawEllipse($k, 7.5, 7.5, 5, 5) } 1.5
Yeni-Ikon 'kapat20' 20 { param($g,$k,$f,$s) $g.DrawLine($k, 5, 5, 15, 15); $g.DrawLine($k, 15, 5, 5, 15) } 1.8
Yeni-Ikon 'ileri20' 20 { param($g,$k,$f,$s)
    $g.DrawLine($k, 3, 10, 17, 10); $g.DrawLines($k, [System.Drawing.PointF[]]@((P 11.5 4.5), (P 17 10), (P 11.5 15.5))) } 1.8
Yeni-Ikon 'geri20' 20 { param($g,$k,$f,$s)
    $g.DrawLine($k, 3, 10, 17, 10); $g.DrawLines($k, [System.Drawing.PointF[]]@((P 8.5 4.5), (P 3 10), (P 8.5 15.5))) } 1.8
Yeni-Ikon 'simsek22' 22 { param($g,$k,$f,$s)
    $g.DrawPolygon($k, [System.Drawing.PointF[]]@((P 12.5 2), (P 4.5 13), (P 10.5 13), (P 9.5 20), (P 17.5 9), (P 11.5 9))) } 1.6
Yeni-Ikon 'yildiz22' 22 { param($g,$k,$f,$s)
    $g.DrawPolygon($k, [System.Drawing.PointF[]]@((P 9 3), (P 10.8 8.2), (P 16 10), (P 10.8 11.8), (P 9 17), (P 7.2 11.8), (P 2 10), (P 7.2 8.2)))
    $g.DrawLine($k, 17, 2.5, 17, 6.5); $g.DrawLine($k, 15, 4.5, 19, 4.5) } 1.5
Yeni-Ikon 'kapat22' 22 { param($g,$k,$f,$s) $g.DrawLine($k, 5, 5, 17, 17); $g.DrawLine($k, 17, 5, 5, 17) } 1.8
Yeni-Ikon 'kisi26' 26 { param($g,$k,$f,$s) $g.DrawEllipse($k, 8, 3, 10, 10); $g.DrawArc($k, 3.5, 15, 19, 16, 180, 180) } 1.8
Yeni-Ikon 'resim26' 26 { param($g,$k,$f,$s)
    $g.DrawRectangle($k, 3, 3, 20, 20); $g.DrawEllipse($k, 7, 7, 4, 4)
    $g.DrawLines($k, [System.Drawing.PointF[]]@((P 3.5 20), (P 10 13.5), (P 15 18), (P 18 15), (P 22.5 19.5))) } 1.8
Yeni-Ikon 'ay26' 26 { param($g,$k,$f,$s)
    $g.DrawArc($k, 3, 4, 19, 19, 60, 290); $g.DrawArc($k, 9, 2, 13, 13, 100, 160)
    $g.DrawLine($k, 20, 2, 20, 7); $g.DrawLine($k, 17.5, 4.5, 22.5, 4.5) } 1.8
Yeni-Ikon 'buyutec26' 26 { param($g,$k,$f,$s) $g.DrawEllipse($k, 3, 3, 14, 14); $g.DrawLine($k, 15, 15, 22, 22) } 2
Yeni-Ikon 'klavye26' 26 { param($g,$k,$f,$s)
    $g.DrawRectangle($k, 2, 6, 22, 14); foreach ($x in 6, 10, 14, 18) { $g.FillRectangle($f, $x - 1, 9.5, 2, 2) }; $g.DrawLine($k, 8, 16, 18, 16) } 1.6
Yeni-Ikon 'asagi14' 14 { param($g,$k,$f,$s) $g.DrawLines($k, [System.Drawing.PointF[]]@((P 3 5), (P 7 9), (P 11 5))) } 1.6
Yeni-Ikon 'sol14' 14 { param($g,$k,$f,$s) $g.DrawLines($k, [System.Drawing.PointF[]]@((P 9 3), (P 5 7), (P 9 11))) } 1.4
Yeni-Ikon 'sag14' 14 { param($g,$k,$f,$s) $g.DrawLines($k, [System.Drawing.PointF[]]@((P 5 3), (P 9 7), (P 5 11))) } 1.4
Yeni-Ikon 'arama20' 20 { param($g,$k,$f,$s) $g.DrawEllipse($k, 3, 3, 11, 11); $g.DrawLine($k, 12.5, 12.5, 17, 17) } 1.6
Yeni-Ikon 'gecmis20' 20 { param($g,$k,$f,$s) $g.DrawArc($k, 2.5, 2.5, 15, 15, -60, 300); $g.DrawLine($k, 10, 6, 10, 10); $g.DrawLine($k, 10, 10, 13, 12) } 1.5
Yeni-Ikon 'yenile20' 20 { param($g,$k,$f,$s) $g.DrawArc($k, 3, 3, 14, 14, -40, 300); $g.DrawLines($k, [System.Drawing.PointF[]]@((P 14 2.5), (P 15.6 6), (P 12 6.5))) } 1.5
Yeni-Ikon 'filtre20' 20 { param($g,$k,$f,$s) foreach ($x in 5, 10, 15) { $g.DrawLine($k, $x, 3, $x, 17) }; $g.DrawLine($k, 3, 7, 7, 7); $g.DrawLine($k, 8, 13, 12, 13); $g.DrawLine($k, 13, 6, 17, 6) } 1.4
Yeni-Ikon 'kozmetik20' 20 { param($g,$k,$f,$s) $g.DrawEllipse($k, 6, 2, 8, 8); $g.DrawEllipse($k, 2, 10, 8, 8); $g.DrawEllipse($k, 10, 10, 8, 8) } 1.5
Yeni-Ikon 'kiyafet20' 20 { param($g,$k,$f,$s) $g.DrawEllipse($k, 6, 2, 8, 8); $g.DrawArc($k, 2.5, 12, 15, 12, 180, 180) } 1.5
Yeni-Ikon 'firca20' 20 { param($g,$k,$f,$s) $g.DrawLine($k, 4, 16, 15, 5); $g.DrawLine($k, 13, 3, 17, 7); $g.DrawLine($k, 3, 17, 6, 17) } 1.6
Yeni-Ikon 'tik18' 18 { param($g,$k,$f,$s) $g.DrawLines($k, [System.Drawing.PointF[]]@((P 3 9.5), (P 7.5 14), (P 15 4.5))) } 1.8

# --- logo (launcher logosundan, yüksek kalite küçültme) ---
$logo = Join-Path (Split-Path $kok -Parent) 'los-lagos\src\logo.png'
if (Test-Path $logo) {
    $kaynak = [System.Drawing.Image]::FromFile($logo)
    foreach ($boy in @(@('logo', 34), @('logo-kucuk', 18), @('logo-buyuk', 96))) {
        $bm = New-Object System.Drawing.Bitmap $boy[1], $boy[1]
        $gg = [System.Drawing.Graphics]::FromImage($bm)
        $gg.InterpolationMode = 'HighQualityBicubic'; $gg.PixelOffsetMode = 'HighQuality'; $gg.CompositingQuality = 'HighQuality'
        $gg.DrawImage($kaynak, 0, 0, $boy[1], $boy[1]); $gg.Dispose()
        $bm.Save((Join-Path (Split-Path $hedef -Parent) "$($boy[0]).png"), [System.Drawing.Imaging.ImageFormat]::Png); $bm.Dispose()
    }
    $kaynak.Dispose()
}
Write-Output "Simgeler: $hedef"

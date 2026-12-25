param([string]$Kaynak, [string]$Hedef, [string]$Cikti)
# Iki klasordeki ayni adli foto-*.png dosyalarini karsilastirir; fark goruntusu (kirmizi = farkli) uretir.
Add-Type -AssemblyName System.Drawing
Add-Type -ReferencedAssemblies System.Drawing -TypeDefinition @"
using System; using System.Drawing; using System.Drawing.Imaging; using System.Runtime.InteropServices;
public static class Karsilastir {
  public static string Calis(string p1, string p2, string cikti) {
    using (var x = new Bitmap(p1)) using (var y = new Bitmap(p2)) {
      int w = Math.Min(x.Width, y.Width), h = Math.Min(x.Height, y.Height); var r = new Rectangle(0,0,w,h);
      string not = (x.Width != y.Width || x.Height != y.Height) ? " (boyut " + y.Width + "x" + y.Height + ", ortak alan)" : "";
      var dx = x.LockBits(new Rectangle(0,0,x.Width,x.Height), ImageLockMode.ReadOnly, PixelFormat.Format32bppArgb);
      var dy = y.LockBits(new Rectangle(0,0,y.Width,y.Height), ImageLockMode.ReadOnly, PixelFormat.Format32bppArgb);
      var bx = new byte[dx.Stride * x.Height]; var by = new byte[dy.Stride * y.Height];
      Marshal.Copy(dx.Scan0, bx, 0, bx.Length); Marshal.Copy(dy.Scan0, by, 0, by.Length);
      int sx = dx.Stride, sy = dy.Stride; x.UnlockBits(dx); y.UnlockBits(dy);
      int n = w * h * 4; var bf = new byte[n]; long top = 0; long farkli = 0;
      for (int j = 0; j < h; j++) for (int i2 = 0; i2 < w; i2++) {
        int a = j * sx + i2 * 4, b = j * sy + i2 * 4, i = (j * w + i2) * 4;
        int d = Math.Abs(bx[a]-by[b]) + Math.Abs(bx[a+1]-by[b+1]) + Math.Abs(bx[a+2]-by[b+2]);
        top += d;
        if (d > 30) { farkli++; bf[i+2] = 255; bf[i+3] = 255; }
        else { byte g = (byte)((bx[a]+bx[a+1]+bx[a+2]) / 9); bf[i]=g; bf[i+1]=g; bf[i+2]=g; bf[i+3]=255; }
      }
      using (var f = new Bitmap(w, h, PixelFormat.Format32bppArgb)) {
        var df = f.LockBits(r, ImageLockMode.WriteOnly, PixelFormat.Format32bppArgb);
        for (int j = 0; j < h; j++) Marshal.Copy(bf, j * w * 4, df.Scan0 + j * df.Stride, w * 4);
        f.UnlockBits(df); f.Save(cikti, ImageFormat.Png);
      }
      long px = (long) w * h;
      return string.Format("ortalama fark %{0:F2}, farkli piksel %{1:F2}", 100.0*top/(px*765.0), 100.0*farkli/px) + not;
    }
  }
}
"@
New-Item -ItemType Directory -Force $Cikti | Out-Null
foreach ($f in Get-ChildItem $Kaynak -Filter 'foto-*.png') {
    $diger = Join-Path $Hedef $f.Name
    if (-not (Test-Path $diger)) { "{0}: hedefte yok" -f $f.Name; continue }
    "{0}: {1}" -f $f.Name, [Karsilastir]::Calis($f.FullName, $diger, (Join-Path $Cikti ("fark-" + $f.Name)))
}

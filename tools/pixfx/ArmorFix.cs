// 提亮偏暗的物品图标（护甲类）：保留原色相，亮度重映射为 3 档 + 外描边
// 用法: ArmorFix.exe <sheet> <idx> [idx...]
using System;
using System.Drawing;
using System.Drawing.Imaging;

static class ArmorFix {

	static double Lum(Color c) { return (0.299 * c.R + 0.587 * c.G + 0.114 * c.B) / 255.0; }

	static void Rgb2Hsl(Color c, out double h, out double s, out double l) {
		double r = c.R / 255.0, g = c.G / 255.0, b = c.B / 255.0;
		double max = Math.Max(r, Math.Max(g, b)), min = Math.Min(r, Math.Min(g, b));
		l = (max + min) / 2.0;
		double d = max - min;
		if (d < 1e-6) { h = 0; s = 0; return; }
		s = l > 0.5 ? d / (2.0 - max - min) : d / (max + min);
		if (max == r) h = (g - b) / d + (g < b ? 6 : 0);
		else if (max == g) h = (b - r) / d + 2;
		else h = (r - g) / d + 4;
		h /= 6.0;
	}

	static Color Hsl2Rgb(double h, double s, double l) {
		if (s <= 0) { int v = (int)Math.Round(l * 255); return Color.FromArgb(255, v, v, v); }
		double q = l < 0.5 ? l * (1 + s) : l + s - l * s;
		double p = 2 * l - q;
		return Color.FromArgb(255,
			(int)Math.Round(255 * Hue2(p, q, h + 1.0 / 3)),
			(int)Math.Round(255 * Hue2(p, q, h)),
			(int)Math.Round(255 * Hue2(p, q, h - 1.0 / 3)));
	}

	static double Hue2(double p, double q, double t) {
		if (t < 0) t += 1;
		if (t > 1) t -= 1;
		if (t < 1.0 / 6) return p + (q - p) * 6 * t;
		if (t < 1.0 / 2) return q;
		if (t < 2.0 / 3) return p + (q - p) * (2.0 / 3 - t) * 6;
		return p;
	}

	static void Main(string[] args) {
		try {
			string sheet = args[0];
			Bitmap bmp;
			using (Bitmap disk = new Bitmap(sheet)) { bmp = new Bitmap(disk); }
			int cells = bmp.Width / 16;
			for (int a = 1; a < args.Length; a++) {
				int idx = int.Parse(args[a]);
				int ox = (idx % cells) * 16, oy = (idx / cells) * 16;

				Color[,] src = new Color[16, 16];
				double lo = 1, hi = 0;
				for (int y = 0; y < 16; y++)
					for (int x = 0; x < 16; x++) {
						src[y, x] = bmp.GetPixel(ox + x, oy + y);
						if (src[y, x].A == 0) continue;
						double l0 = Lum(src[y, x]);
						if (l0 < lo) lo = l0;
						if (l0 > hi) hi = l0;
					}
				if (hi - lo < 0.05) hi = lo + 0.05;

				Color[,] dst = new Color[16, 16];
				for (int y = 0; y < 16; y++)
					for (int x = 0; x < 16; x++) {
						Color c = src[y, x];
						if (c.A == 0) { dst[y, x] = Color.Transparent; continue; }
						double h, s, l;
						Rgb2Hsl(c, out h, out s, out l);
						double t = (Lum(c) - lo) / (hi - lo);
						//只提亮、不改变原有的明暗层次与色相
						double nl = l + 0.30 * (1.0 - l);
						dst[y, x] = Hsl2Rgb(h, Math.Min(1.0, s * 1.08), nl);
					}

				// 外描边
				Color[,] oc = new Color[16, 16];
				Array.Copy(dst, oc, dst.Length);
				Color dark = Color.FromArgb(255, 12, 10, 16);
				for (int y = 0; y < 16; y++)
					for (int x = 0; x < 16; x++) {
						if (dst[y, x].A != 0) continue;
						bool near = false;
						if (x > 0 && dst[y, x - 1].A != 0) near = true;
						if (x < 15 && dst[y, x + 1].A != 0) near = true;
						if (y > 0 && dst[y - 1, x].A != 0) near = true;
						if (y < 15 && dst[y + 1, x].A != 0) near = true;
						if (near) oc[y, x] = dark;
					}

				for (int y = 0; y < 16; y++)
					for (int x = 0; x < 16; x++) bmp.SetPixel(ox + x, oy + y, oc[y, x]);
			}
			bmp.Save(sheet, ImageFormat.Png);
			bmp.Dispose();
			Console.WriteLine("ok");
		} catch (Exception ex) {
			Console.WriteLine(ex.GetType().FullName);
			Console.WriteLine(ex.Message);
			Environment.ExitCode = 1;
		}
	}
}

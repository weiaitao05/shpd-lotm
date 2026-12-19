// 清晰版调色：金属按途径色压成 4 档纯色，木柄/皮革保留棕色 3 档，宝石保留本色 3 档，最后加 1px 描边
// 用法: Tint4.exe <sheet> <srcIndex> <dstIndex> <styleIndex> <preview> <zoom>
using System;
using System.Drawing;
using System.Drawing.Imaging;

static class Tint4 {

	static int[][] PAL = new int[][] {
		new int[] { 0, 0x082A47, 0x3FC8F0, 0x9FE6FB, 0xEAFBFF, 0xB6F0FF, 0x6B4A2A, 0x7CE8C0 },
		new int[] { 0, 0x1E0C38, 0xA96BFF, 0xD9B8FF, 0xFFF3C8, 0x7FD8FF, 0x6B4A2A, 0x9BFF9B },
		new int[] { 0, 0x120618, 0x8B3BE0, 0xC9A0F5, 0xEAD8FF, 0xFF3B6B, 0x5A3320, 0x9BFF9B },
		new int[] { 0, 0x0A2622, 0x5FE0C0, 0x9BF0DA, 0xF2FFFB, 0x9BFF9B, 0x6B4A2A, 0x7CE8C0 },
		new int[] { 0, 0x18202F, 0xD9C27A, 0xF0E3B0, 0xFFFDF0, 0xFF4D5E, 0x6B4A2A, 0x9BFF9B },
		new int[] { 0, 0x3D1A00, 0xFFB347, 0xFFD79B, 0xFFF6DE, 0xFF7FB0, 0x6B4A2A, 0x9BFF9B },
		new int[] { 0, 0x1B1B22, 0x8A93A8, 0xC6CEDC, 0xFFFFFF, 0xD08A3C, 0x6B4A2A, 0x9BFF9B }
	};

	static int[] WOOD = new int[] { 0x3E2415, 0x6B4A2A, 0x9A6B3C };

	static Color C(int rgb) {
		return Color.FromArgb(255, (rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF);
	}

	static Color Mix(Color a, Color b, double t) {
		return Color.FromArgb(255,
			(int)Math.Round(a.R + (b.R - a.R) * t),
			(int)Math.Round(a.G + (b.G - a.G) * t),
			(int)Math.Round(a.B + (b.B - a.B) * t));
	}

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
		try { Run(args); }
		catch (Exception ex) {
			Console.WriteLine(ex.GetType().FullName);
			Console.WriteLine(ex.Message);
			Environment.ExitCode = 1;
		}
	}

	static void Run(string[] args) {
		string sheet = args[0];
		int src = int.Parse(args[1]);
		int dst = int.Parse(args[2]);
		int style = int.Parse(args[3]);
		string preview = args[4];
		int zoom = args.Length > 5 ? int.Parse(args[5]) : 10;

		Bitmap bmp;
		using (Bitmap disk = new Bitmap(sheet)) { bmp = new Bitmap(disk); }
		int cells = bmp.Width / 16;
		int[] pal = PAL[style];

		Color[] metal = new Color[] {
			Mix(C(pal[2]), C(pal[1]), 0.55),
			C(pal[2]),
			C(pal[3]),
			C(pal[4])
		};
		Color[] wood = new Color[] { C(WOOD[0]), C(WOOD[1]), C(WOOD[2]) };

		int sx = (src % cells) * 16, sy = (src / cells) * 16;
		int dx = (dst % cells) * 16, dy = (dst / cells) * 16;

		Color[,] s = new Color[16, 16];
		double[] lum = new double[256];
		int n = 0;
		for (int y = 0; y < 16; y++)
			for (int x = 0; x < 16; x++) {
				s[y, x] = bmp.GetPixel(sx + x, sy + y);
				if (s[y, x].A != 0) lum[n++] = Lum(s[y, x]);
			}
		double[] sorted = new double[n];
		Array.Copy(lum, sorted, n);
		Array.Sort(sorted);
		double lo = n > 0 ? sorted[0] : 0;
		double hi = n > 0 ? sorted[n - 1] : 1;
		if (hi - lo < 0.02) hi = lo + 0.02;

		Color[,] d = new Color[16, 16];
		for (int y = 0; y < 16; y++)
			for (int x = 0; x < 16; x++) {
				Color c = s[y, x];
				if (c.A == 0) { d[y, x] = Color.Transparent; continue; }

				double h, sa, l;
				Rgb2Hsl(c, out h, out sa, out l);
				double t = (Lum(c) - lo) / (hi - lo);

				bool isWood = sa > 0.35 && h > 0.015 && h < 0.115 && l < 0.62;
				if (isWood) {
					int k = t < 0.34 ? 0 : t < 0.68 ? 1 : 2;
					d[y, x] = wood[k];
				} else if (sa < 0.30) {
					int k = t < 0.25 ? 0 : t < 0.50 ? 1 : t < 0.78 ? 2 : 3;
					d[y, x] = metal[k];
				} else {
					double l2 = 0.28 + t * 0.5;
					d[y, x] = Hsl2Rgb(h, Math.Min(1.0, sa * 1.1), l2);
				}
			}

		// 1 像素外描边
		Color dark = Mix(C(pal[2]), C(pal[1]), 0.75);
		Color[,] oc = new Color[16, 16];
		Array.Copy(d, oc, d.Length);
		for (int y = 0; y < 16; y++)
			for (int x = 0; x < 16; x++) {
				if (d[y, x].A != 0) continue;
				bool near = false;
				if (x > 0 && d[y, x - 1].A != 0) near = true;
				if (x < 15 && d[y, x + 1].A != 0) near = true;
				if (y > 0 && d[y - 1, x].A != 0) near = true;
				if (y < 15 && d[y + 1, x].A != 0) near = true;
				if (near) oc[y, x] = dark;
			}

		for (int y = 0; y < 16; y++)
			for (int x = 0; x < 16; x++)
				bmp.SetPixel(dx + x, dy + y, oc[y, x]);
		bmp.Save(sheet, ImageFormat.Png);

		using (Bitmap pv = new Bitmap(16 * zoom * 3 + 16, 16 * zoom, PixelFormat.Format32bppArgb)) {
			using (Graphics g = Graphics.FromImage(pv)) g.Clear(Color.FromArgb(255, 18, 18, 22));
			for (int y = 0; y < 16; y++)
				for (int x = 0; x < 16; x++) {
					for (int k = 0; k < 2; k++) {
						Color c = k == 0 ? s[y, x] : oc[y, x];
						if (c.A == 0) continue;
						for (int j = 0; j < zoom; j++)
							for (int i = 0; i < zoom; i++)
								pv.SetPixel(k * (16 * zoom + 8) + x * zoom + i, y * zoom + j, c);
					}
				}
			pv.Save(preview, ImageFormat.Png);
		}
		bmp.Dispose();
		Console.WriteLine("ok " + preview);
	}
}

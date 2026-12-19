// 保色相调色：保留原画的明暗与材质差异，只把金属部分染成途径色
// 用法: Recolor2.exe <sheet> <srcIndex> <dstIndex> <styleIndex> <preview> <zoom>
using System;
using System.Drawing;
using System.Drawing.Imaging;

static class Recolor2 {

	static int[][] PAL = new int[][] {
		new int[] { 0, 0x082A47, 0x3FC8F0, 0x9FE6FB, 0xEAFBFF, 0xB6F0FF, 0x6B4A2A, 0x7CE8C0 },
		new int[] { 0, 0x1E0C38, 0xA96BFF, 0xD9B8FF, 0xFFF3C8, 0x7FD8FF, 0x6B4A2A, 0x9BFF9B },
		new int[] { 0, 0x120618, 0x8B3BE0, 0xC9A0F5, 0xEAD8FF, 0xFF3B6B, 0x5A3320, 0x9BFF9B },
		new int[] { 0, 0x0A2622, 0x5FE0C0, 0x9BF0DA, 0xF2FFFB, 0x9BFF9B, 0x6B4A2A, 0x7CE8C0 },
		new int[] { 0, 0x18202F, 0xD9C27A, 0xF0E3B0, 0xFFFDF0, 0xFF4D5E, 0x6B4A2A, 0x9BFF9B },
		new int[] { 0, 0x3D1A00, 0xFFB347, 0xFFD79B, 0xFFF6DE, 0xFF7FB0, 0x6B4A2A, 0x9BFF9B },
		new int[] { 0, 0x1B1B22, 0x8A93A8, 0xC6CEDC, 0xFFFFFF, 0xD08A3C, 0x6B4A2A, 0x9BFF9B }
	};

	static Color C(int rgb) {
		return Color.FromArgb(255, (rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF);
	}

	static double Lum(Color c) {
		return (0.299 * c.R + 0.587 * c.G + 0.114 * c.B) / 255.0;
	}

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
			(int)Math.Round(255 * Hue2Rgb(p, q, h + 1.0 / 3)),
			(int)Math.Round(255 * Hue2Rgb(p, q, h)),
			(int)Math.Round(255 * Hue2Rgb(p, q, h - 1.0 / 3)));
	}

	static double Hue2Rgb(double p, double q, double t) {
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

		double ph, ps, pl;
		Rgb2Hsl(C(PAL[style][3]), out ph, out ps, out pl);

		int sx = (src % cells) * 16, sy = (src / cells) * 16;
		int dx = (dst % cells) * 16, dy = (dst / cells) * 16;

		Color[,] s = new Color[16, 16];
		for (int y = 0; y < 16; y++)
			for (int x = 0; x < 16; x++) s[y, x] = bmp.GetPixel(sx + x, sy + y);

		Color[,] d = new Color[16, 16];
		for (int y = 0; y < 16; y++)
			for (int x = 0; x < 16; x++) {
				Color c = s[y, x];
				if (c.A < 16) { d[y, x] = Color.Transparent; bmp.SetPixel(dx + x, dy + y, Color.Transparent); continue; }

				double h, sa, l;
				Rgb2Hsl(c, out h, out sa, out l);

				// 明暗拉开一点，保证小尺寸下轮廓更清楚
				double l2 = Math.Max(0, Math.Min(1, (l - 0.5) * 1.22 + 0.5));

				double h2, s2;
				if (sa < 0.28) {
					// 金属/灰白：整体染成途径色，饱和度压低，保留明暗
					h2 = ph;
					s2 = Math.Min(0.62, sa + 0.34);
				} else {
					// 木柄、皮革、宝石等彩色部分：保持原色相，只轻微提饱和
					h2 = h;
					s2 = Math.Min(1.0, sa * 1.08);
				}

				d[y, x] = Hsl2Rgb(h2, s2, l2);
				bmp.SetPixel(dx + x, dy + y, d[y, x]);
			}
		// 外描边：让细长的枪/杖在深色格子里也能立起来
		bool outline = args.Length > 6 && args[6] == "1";
		if (outline) {
			Color dark = C(PAL[style][1]);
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
					if (near) { oc[y, x] = dark; bmp.SetPixel(dx + x, dy + y, dark); }
				}
			d = oc;
		}

		bmp.Save(sheet, ImageFormat.Png);

		using (Bitmap pv = new Bitmap(16 * zoom * 3 + 16, 16 * zoom, PixelFormat.Format32bppArgb)) {
			using (Graphics g = Graphics.FromImage(pv)) g.Clear(Color.FromArgb(255, 18, 18, 22));
			for (int y = 0; y < 16; y++)
				for (int x = 0; x < 16; x++)
					for (int k = 0; k < 2; k++) {
						Color c = k == 0 ? s[y, x] : d[y, x];
						if (c.A == 0) continue;
						for (int j = 0; j < zoom; j++)
							for (int i = 0; i < zoom; i++)
								pv.SetPixel(k * (16 * zoom + 8) + x * zoom + i, y * zoom + j, c);
					}
			pv.Save(preview, ImageFormat.Png);
		}
		bmp.Dispose();
		Console.WriteLine("ok " + preview);
	}
}

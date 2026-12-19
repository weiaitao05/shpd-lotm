// 用图集里现成的手绘武器图标做底，按亮度重映射成某途径的配色
// 用法: Recolor.exe <sheet> <srcIndex> <dstIndex> <styleIndex> <preview> <zoom>
using System;
using System.Drawing;
using System.Drawing.Imaging;

static class Recolor {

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
		return 0.299 * c.R + 0.587 * c.G + 0.114 * c.B;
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
		int zoom = args.Length > 5 ? int.Parse(args[5]) : 12;

		Bitmap bmp;
		using (Bitmap disk = new Bitmap(sheet)) { bmp = new Bitmap(disk); }
		int cells = bmp.Width / 16;
		int[] pal = PAL[style];
		Color[] ramp = new Color[] { C(pal[1]), C(pal[2]), C(pal[3]), C(pal[4]) };

		int sx = (src % cells) * 16, sy = (src / cells) * 16;
		int dx = (dst % cells) * 16, dy = (dst / cells) * 16;

		Color[,] s = new Color[16, 16];
		double lo = 999, hi = -1;
		for (int y = 0; y < 16; y++)
			for (int x = 0; x < 16; x++) {
				s[y, x] = bmp.GetPixel(sx + x, sy + y);
				if (s[y, x].A < 16) continue;
				double l = Lum(s[y, x]);
				if (l < lo) lo = l;
				if (l > hi) hi = l;
			}
		if (hi <= lo) hi = lo + 1;

		Color[,] d = new Color[16, 16];
		for (int y = 0; y < 16; y++)
			for (int x = 0; x < 16; x++) {
				if (s[y, x].A < 16) { d[y, x] = Color.Transparent; continue; }
				double t = (Lum(s[y, x]) - lo) / (hi - lo);
				int step = t < 0.26 ? 0 : t < 0.52 ? 1 : t < 0.80 ? 2 : 3;
				d[y, x] = ramp[step];
				bmp.SetPixel(dx + x, dy + y, d[y, x]);
			}
		bmp.Save(sheet, ImageFormat.Png);

		using (Bitmap pv = new Bitmap(16 * zoom * 2 + 8, 16 * zoom, PixelFormat.Format32bppArgb)) {
			using (Graphics g = Graphics.FromImage(pv)) {
				g.Clear(Color.FromArgb(255, 18, 18, 22));
			}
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

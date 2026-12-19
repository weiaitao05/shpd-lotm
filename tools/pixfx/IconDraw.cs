// 用几何形状直接画 16x16 图标：宝珠手杖 / 镰刀 / 棱晶法杖
// 用法: IconDraw.exe <sheet> <styleIndex>
using System;
using System.Drawing;
using System.Drawing.Imaging;

static class IconDraw {

	static int[][] PAL = new int[][] {
		new int[] { 0, 0x082A47, 0x3FC8F0, 0x9FE6FB, 0xEAFBFF, 0xB6F0FF, 0x6B4A2A, 0x7CE8C0 },
		new int[] { 0, 0x1E0C38, 0xA96BFF, 0xD9B8FF, 0xFFF3C8, 0x7FD8FF, 0x6B4A2A, 0x9BFF9B },
		new int[] { 0, 0x120618, 0x8B3BE0, 0xC9A0F5, 0xEAD8FF, 0xFF3B6B, 0x5A3320, 0x9BFF9B },
		new int[] { 0, 0x0A2622, 0x5FE0C0, 0x9BF0DA, 0xF2FFFB, 0x9BFF9B, 0x6B4A2A, 0x7CE8C0 },
		new int[] { 0, 0x18202F, 0xD9C27A, 0xF0E3B0, 0xFFFDF0, 0xFF4D5E, 0x6B4A2A, 0x9BFF9B },
		new int[] { 0, 0x3D1A00, 0xFFB347, 0xFFD79B, 0xFFF6DE, 0xFF7FB0, 0x6B4A2A, 0x9BFF9B },
		new int[] { 0, 0x1B1B22, 0x8A93A8, 0xC6CEDC, 0xFFFFFF, 0xD08A3C, 0x6B4A2A, 0x9BFF9B }
	};

	static Color[] C = new Color[8];
	static char[,] g = new char[16, 16];

	static void Main(string[] args) {
		try {
			string sheet = args[0];
			int style = int.Parse(args[1]);
			for (int i = 0; i < 8; i++) {
				int v = PAL[style][i];
				C[i] = Color.FromArgb(255, (v >> 16) & 0xFF, (v >> 8) & 0xFF, v & 0xFF);
			}

			Bitmap bmp;
			using (Bitmap disk = new Bitmap(sheet)) { bmp = new Bitmap(disk); }
			int cells = bmp.Width / 16;
			foreach (int idx in new int[] { 515, 516, 517 }) {
				Render(idx);
				int dx = (idx % cells) * 16, dy = (idx / cells) * 16;
				for (int y = 0; y < 16; y++)
					for (int x = 0; x < 16; x++) {
						char ch = g[y, x];
						bmp.SetPixel(dx + x, dy + y, ch == '.' ? Color.Transparent : C[ch - '0']);
					}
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

	static void Clear() {
		for (int y = 0; y < 16; y++)
			for (int x = 0; x < 16; x++) g[y, x] = '.';
	}

	static void Px(int x, int y, char c) {
		if (x >= 0 && y >= 0 && x < 16 && y < 16) g[y, x] = c;
	}

	static void Line(int x0, int y0, int x1, int y1, char c, int w) {
		int dx = Math.Abs(x1 - x0), dy = Math.Abs(y1 - y0);
		int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1;
		int err = dx - dy;
		while (true) {
			for (int oy = 0; oy < w; oy++)
				for (int ox = 0; ox < w; ox++)
					Px(x0 + ox, y0 + oy, c);
			if (x0 == x1 && y0 == y1) break;
			int e2 = 2 * err;
			if (e2 > -dy) { err -= dy; x0 += sx; }
			if (e2 < dx) { err += dx; y0 += sy; }
		}
	}

	static void Circle(double cx, double cy, double r, char c) {
		for (int y = 0; y < 16; y++)
			for (int x = 0; x < 16; x++) {
				double d = Math.Sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy));
				if (d <= r) g[y, x] = c;
			}
	}

	// 环形扇段：半径 ri..ro、角度 a0..a1（度，数学坐标，y 向上）
	static void Arc(double cx, double cy, double ro, double ri, double a0, double a1, char c) {
		for (int y = 0; y < 16; y++)
			for (int x = 0; x < 16; x++) {
				double dx = x - cx, dy = cy - y;
				double d = Math.Sqrt(dx * dx + dy * dy);
				if (d < ri || d > ro) continue;
				double a = Math.Atan2(dy, dx) * 180.0 / Math.PI;
				if (a < 0) a += 360;
				if (a < a0 || a > a1) continue;
				g[y, x] = c;
			}
	}

	static void Poly(int[] xs, int[] ys, char c) {		int minY = 99, maxY = -1;
		for (int i = 0; i < ys.Length; i++) { if (ys[i] < minY) minY = ys[i]; if (ys[i] > maxY) maxY = ys[i]; }
		for (int y = minY; y <= maxY; y++) {
			double xl = 99, xr = -99;
			for (int i = 0; i < xs.Length; i++) {
				int j = (i + 1) % xs.Length;
				int y1 = ys[i], y2 = ys[j];
				if (y1 == y2) continue;
				if (y < Math.Min(y1, y2) || y > Math.Max(y1, y2)) continue;
				double t = (double)(y - y1) / (y2 - y1);
				double xx = xs[i] + (xs[j] - xs[i]) * t;
				if (xx < xl) xl = xx;
				if (xx > xr) xr = xx;
			}
			if (xr < xl) continue;
			for (int x = (int)Math.Ceiling(xl); x <= (int)Math.Floor(xr); x++) Px(x, y, c);
		}
	}

	// 外描边：透明像素若与不透明像素相邻，填描边色
	static void Outline() {
		char[,] oc = (char[,])g.Clone();
		for (int y = 0; y < 16; y++)
			for (int x = 0; x < 16; x++) {
				if (g[y, x] != '.') continue;
				bool near = false;
				if (x > 0 && g[y, x - 1] != '.' && g[y, x - 1] != '1') near = true;
				if (x < 15 && g[y, x + 1] != '.' && g[y, x + 1] != '1') near = true;
				if (y > 0 && g[y - 1, x] != '.' && g[y - 1, x] != '1') near = true;
				if (y < 15 && g[y + 1, x] != '.' && g[y + 1, x] != '1') near = true;
				if (near) oc[y, x] = '1';
			}
		g = oc;
	}

	static void Render(int idx) {
		Clear();
		if (idx == 515) {
			// 木杆（10 行），顶端托座 + 5 像素宝珠
			Line(7, 6, 7, 15, '6', 2);
			Line(5, 5, 10, 5, '4', 1);
			Circle(7.5, 2.4, 2.7, '3');
			Circle(8.5, 3.4, 2.1, '2');
			Circle(7.0, 2.2, 1.6, '3');
			Px(6, 1, '4'); Px(7, 1, '4'); Px(6, 2, '4');
		} else if (idx == 516) {
			// 斜长杆 + 圆弧弯刃
			Line(8, 3, 11, 15, '6', 2);
			Arc(8.5, 9.5, 8.0, 6.4, 95, 178, '3');
			Arc(8.5, 9.5, 8.0, 7.4, 100, 175, '4');
			Arc(8.5, 9.5, 7.0, 6.4, 95, 178, '2');
		} else {
			// 木杆 + 菱形棱晶
			Line(7, 6, 7, 15, '6', 2);
			Line(5, 5, 10, 5, '4', 1);
			Poly(new int[] { 7, 10, 7, 4 }, new int[] { 0, 3, 5, 3 }, '2');
			Poly(new int[] { 7, 10, 7, 6 }, new int[] { 1, 3, 4, 3 }, '3');
			Poly(new int[] { 7, 7, 5 }, new int[] { 1, 4, 3 }, '4');
		}
		Outline();
	}
}

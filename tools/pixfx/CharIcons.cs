// 八途径特性结晶图标：按文案描述的形状与颜色逐个绘制
// 用法: CharIcons.exe <sheet>
using System;
using System.Drawing;
using System.Drawing.Imaging;

static class CharIcons {

	// 1=描边 2=暗部 3=主体 4=亮部 5=点缀
	static Color[][] PAL = new Color[][] {
		new Color[] { Color.Empty, Color.FromArgb(0x24,0x1C,0x30), Color.FromArgb(0x5A,0x4A,0x74), Color.FromArgb(0x8E,0x7C,0xAE), Color.FromArgb(0xC8,0xB8,0xE4), Color.FromArgb(0xEF,0xE6,0xFF) },
		new Color[] { Color.Empty, Color.FromArgb(0x0A,0x1C,0x2E), Color.FromArgb(0x22,0x5A,0x86), Color.FromArgb(0x3E,0x8C,0xC4), Color.FromArgb(0x8E,0xD2,0xF0), Color.FromArgb(0xE4,0xF8,0xFF) },
		new Color[] { Color.Empty, Color.FromArgb(0x30,0x06,0x0C), Color.FromArgb(0x8E,0x16,0x24), Color.FromArgb(0xC4,0x2A,0x3A), Color.FromArgb(0xEC,0x6A,0x76), Color.FromArgb(0xFF,0xD8,0xDC) },
		new Color[] { Color.Empty, Color.FromArgb(0x22,0x22,0x28), Color.FromArgb(0x6E,0x6E,0x7A), Color.FromArgb(0x9E,0x9E,0xAC), Color.FromArgb(0xD2,0xD2,0xDC), Color.FromArgb(0xFF,0xFF,0xFF) },
		new Color[] { Color.Empty, Color.FromArgb(0x10,0x0C,0x1A), Color.FromArgb(0x2E,0x26,0x44), Color.FromArgb(0x50,0x44,0x70), Color.FromArgb(0x8A,0x78,0xB4), Color.FromArgb(0xCF,0xC2,0xEE) },
		new Color[] { Color.Empty, Color.FromArgb(0x2E,0x28,0x1C), Color.FromArgb(0x7A,0x6E,0x56), Color.FromArgb(0xA8,0x9A,0x7C), Color.FromArgb(0xD8,0xCE,0xB0), Color.FromArgb(0xF6,0xEF,0xDA) },
		new Color[] { Color.Empty, Color.FromArgb(0x0A,0x0A,0x0E), Color.FromArgb(0x6E,0x6E,0x78), Color.FromArgb(0xE8,0xE8,0xEE), Color.FromArgb(0xFF,0xFF,0xFF), Color.FromArgb(0xB0,0x1E,0x1E) },
		new Color[] { Color.Empty, Color.FromArgb(0x3A,0x20,0x00), Color.FromArgb(0xA8,0x70,0x14), Color.FromArgb(0xE0,0xA8,0x2E), Color.FromArgb(0xF8,0xD8,0x6E), Color.FromArgb(0xFF,0xFA,0xDC) }
	};

	static char[,] g = new char[16, 16];
	static Color[] pal;

	static void Main(string[] args) {
		try {
			string sheet = args[0];
			Bitmap bmp;
			using (Bitmap disk = new Bitmap(sheet)) { bmp = new Bitmap(disk); }
			int cells = bmp.Width / 16;
			int start = 192;
			for (int i = 0; i < 8; i++) {
				pal = PAL[i];
				Draw(i);
				int dx = ((start + i) % cells) * 16, dy = ((start + i) / cells) * 16;
				for (int y = 0; y < 16; y++)
					for (int x = 0; x < 16; x++) {
						char ch = g[y, x];
						bmp.SetPixel(dx + x, dy + y, ch == '.' ? Color.Transparent : pal[ch - '0']);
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
				for (int ox = 0; ox < w; ox++) Px(x0 + ox, y0 + oy, c);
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

	static void Poly(int[] xs, int[] ys, char c) {
		int minY = 99, maxY = -1;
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

	static void Outline() {
		char[,] oc = (char[,])g.Clone();
		for (int y = 0; y < 16; y++)
			for (int x = 0; x < 16; x++) {
				if (g[y, x] != '.') continue;
				bool near = false;
				if (x > 0 && g[y, x - 1] != '.') near = true;
				if (x < 15 && g[y, x + 1] != '.') near = true;
				if (y > 0 && g[y - 1, x] != '.') near = true;
				if (y < 15 && g[y + 1, x] != '.') near = true;
				if (near) oc[y, x] = '1';
			}
		g = oc;
	}

	static void Draw(int k) {
		Clear();
		switch (k) {
			case 0: //占卜家：灰紫菱形
				Poly(new int[] { 7, 12, 7, 2 }, new int[] { 1, 7, 14, 7 }, '3');
				Poly(new int[] { 7, 7, 2 }, new int[] { 1, 14, 7 }, '4');
				Poly(new int[] { 7, 5, 7 }, new int[] { 11, 7, 14 }, '2');
				Px(6, 4, '5'); Px(7, 4, '5'); Px(6, 5, '5');
				break;
			case 1: //水手：幽蓝水滴
				Poly(new int[] { 7, 12, 3 }, new int[] { 2, 9, 9 }, '3');
				Circle(7.5, 10.5, 4.0, '3');
				Poly(new int[] { 7, 9, 4 }, new int[] { 3, 7, 6 }, '4');
				Circle(9.2, 11.2, 2.6, '2');
				Px(6, 8, '5'); Px(6, 9, '5');
				break;
			case 2: //猎手：猩红獠牙
				Poly(new int[] { 9, 13, 10, 6, 2 }, new int[] { 1, 4, 8, 14, 10 }, '3');
				Poly(new int[] { 9, 13, 11, 9 }, new int[] { 1, 4, 6, 7 }, '4');
				Poly(new int[] { 9, 10, 6, 2 }, new int[] { 7, 8, 14, 10 }, '2');
				Px(10, 3, '5'); Px(11, 4, '5');
				break;
			case 3: //观众：灰白面具
				Circle(7.5, 7.0, 5.6, '3');
				Poly(new int[] { 3, 12, 9 }, new int[] { 7, 7, 14 }, '3');
				Circle(7.0, 6.0, 4.2, '4');
				//眼窝
				Circle(5.0, 6.0, 1.5, '1');
				Circle(10.0, 6.0, 1.5, '1');
				//口部窄缝
				Line(6, 11, 9, 11, '1', 1);
				break;
			case 4: //偷盗者：半透明影片
				Poly(new int[] { 7, 11, 9, 5 }, new int[] { 1, 4, 15, 12 }, '3');
				Poly(new int[] { 7, 9, 8, 6 }, new int[] { 2, 4, 12, 10 }, '4');
				Poly(new int[] { 10, 11, 9 }, new int[] { 5, 4, 13 }, '2');
				break;
			case 5: //收尸人：焦痕骨片
				Poly(new int[] { 4, 10, 12, 8, 3 }, new int[] { 2, 1, 8, 14, 9 }, '3');
				Poly(new int[] { 4, 10, 9, 4 }, new int[] { 2, 1, 6, 5 }, '4');
				Poly(new int[] { 8, 12, 8, 3 }, new int[] { 14, 8, 10, 9 }, '2');
				Px(8, 8, '2'); Px(9, 9, '2'); Px(7, 9, '2');
				break;
			case 6: //律师：黑白印章
				Poly(new int[] { 3, 12, 12, 3 }, new int[] { 11, 11, 14, 14 }, '4');
				Line(3, 15, 12, 15, '2', 1);
				Poly(new int[] { 5, 10, 10, 5 }, new int[] { 4, 4, 10, 10 }, '4');
				Poly(new int[] { 7, 10, 10, 7 }, new int[] { 4, 4, 10, 10 }, '2');
				Poly(new int[] { 6, 9, 9, 6 }, new int[] { 10, 10, 11, 11 }, '5');
				Line(7, 1, 7, 4, '1', 2);
				break;
			default: //歌颂者：暖金结晶
				Poly(new int[] { 7, 12, 12, 7, 3, 3 }, new int[] { 1, 5, 11, 15, 11, 5 }, '3');
				Poly(new int[] { 7, 7, 3 }, new int[] { 1, 15, 11 }, '4');
				Poly(new int[] { 10, 12, 12 }, new int[] { 6, 5, 11 }, '2');
				Px(6, 4, '5'); Px(7, 4, '5'); Px(6, 5, '5');
				break;
		}
		Outline();
	}
}

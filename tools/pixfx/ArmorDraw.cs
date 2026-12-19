// 六途径护甲图标重绘：统一的大衣/法袍剪影 + 亮部 + 描边
// 用法: ArmorDraw.exe <sheet>
using System;
using System.Drawing;
using System.Drawing.Imaging;

static class ArmorDraw {

	// 1=描边 2=暗部 3=主体 4=亮部 5=配饰
	static Color[][] PAL = new Color[][] {
		null,
		new Color[] { Color.Empty, Color.FromArgb(0x08,0x14,0x22), Color.FromArgb(0x14,0x30,0x4C), Color.FromArgb(0x22,0x52,0x78), Color.FromArgb(0x3E,0x82,0xAC), Color.FromArgb(0xCE,0xA6,0x54) },
		new Color[] { Color.Empty, Color.FromArgb(0x1E,0x18,0x2A), Color.FromArgb(0x3A,0x30,0x50), Color.FromArgb(0x56,0x48,0x74), Color.FromArgb(0x7E,0x6E,0xA2), Color.FromArgb(0xD0,0xC0,0xEC) },
		new Color[] { Color.Empty, Color.FromArgb(0x0C,0x0A,0x12), Color.FromArgb(0x2A,0x24,0x3C), Color.FromArgb(0x42,0x3A,0x5A), Color.FromArgb(0x60,0x56,0x7E), Color.FromArgb(0xA8,0x9A,0xD8) },
		new Color[] { Color.Empty, Color.FromArgb(0x08,0x1C,0x18), Color.FromArgb(0x16,0x3A,0x32), Color.FromArgb(0x22,0x56,0x4A), Color.FromArgb(0x38,0x7A,0x68), Color.FromArgb(0xA8,0xE0,0xC8) },
		new Color[] { Color.Empty, Color.FromArgb(0x20,0x08,0x0E), Color.FromArgb(0x4C,0x16,0x20), Color.FromArgb(0x74,0x22,0x2E), Color.FromArgb(0x9E,0x36,0x42), Color.FromArgb(0xE4,0xBC,0x66) },
		new Color[] { Color.Empty, Color.FromArgb(0x2A,0x26,0x1A), Color.FromArgb(0xC0,0xB8,0xA0), Color.FromArgb(0xD4,0xCC,0xB4), Color.FromArgb(0xF6,0xF2,0xE2), Color.FromArgb(0xDE,0xB0,0x4C) }
	};

	static char[,] g = new char[16, 16];
	static Color[] pal;

	static void Main(string[] args) {
		try {
			string sheet = args[0];
			Bitmap bmp;
			using (Bitmap disk = new Bitmap(sheet)) { bmp = new Bitmap(disk); }
			int cells = bmp.Width / 16;
			for (int i = 1; i <= 6; i++) {
				pal = PAL[i];
				Draw(i);
				int idx = 180 + i;
				int dx = (idx % cells) * 16, dy = (idx / cells) * 16;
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

	// hood=true 长袍带兜帽；false 立领大衣；belt=是否画腰带
	static void Garment(bool hood, bool longSkirt, int hemY, bool belt) {
		if (hood) {
			Poly(new int[] { 5, 11, 11, 5 }, new int[] { 1, 1, 5, 5 }, '3');
			//兜帽内里的暗影
			Poly(new int[] { 6, 10, 9, 7 }, new int[] { 2, 2, 4, 4 }, '2');
		} else {
			Poly(new int[] { 4, 12, 12, 4 }, new int[] { 2, 2, 7, 7 }, '3');
			//V 字立领
			Poly(new int[] { 5, 11, 8 }, new int[] { 2, 2, 5 }, '2');
		}

		//衣身
		int top = hood ? 5 : 2;
		Poly(new int[] { 4, 11, 13, 2 }, new int[] { top, top, hemY, hemY }, '3');
		//左亮右暗
		Poly(new int[] { 4, 7, 7, 3 }, new int[] { top, top, hemY, hemY }, '4');
		Poly(new int[] { 10, 11, 13, 13 }, new int[] { top, top, hemY, hemY }, '2');

		//袖子
		Poly(new int[] { 2, 4, 3, 1 }, new int[] { top + 1, top + 1, top + 6, top + 6 }, '4');
		Poly(new int[] { 11, 14, 14, 13 }, new int[] { top + 1, top + 1, top + 6, top + 6 }, '2');

		//中缝
		for (int y = top + 2; y < hemY; y++) Px(8, y, '2');

		//下摆提亮
		for (int x = 3; x <= 12; x++) if (g[hemY, x] != '.') Px(x, hemY, '4');

		//腰带（仅大衣与制服）
		if (!longSkirt && belt) {
			for (int x = 3; x <= 12; x++) if (g[top + 4, x] != '.') Px(x, top + 4, '5');
		}
	}

	static void Draw(int k) {
		Clear();
		switch (k) {
			case 1: //水手：厚呢大衣
				Garment(false, false, 13, true);
				Px(9, 4, '5'); Px(9, 6, '5'); Px(9, 8, '5');
				break;
			case 2: //占卜家：兜帽法袍
				Garment(true, true, 15, false);
				Px(8, 7, '5'); Px(8, 10, '5'); Px(8, 13, '5');
				break;
			case 3: //偷盗者：夜行衣
				Garment(false, false, 13, false);
				//斜挎束带
				Px(4, 5, '5'); Px(5, 6, '5'); Px(6, 7, '5'); Px(7, 8, '2'); Px(9, 5, '5'); Px(10, 6, '5'); Px(11, 7, '5');
				break;
			case 4: //收尸人：长斗篷
				Garment(true, true, 15, false);
				Px(4, 10, '2'); Px(5, 12, '2');
				break;
			case 5: //律师：制服
				Garment(false, false, 13, true);
				Px(9, 4, '5'); Px(9, 6, '5');
				break;
			default: //歌颂者：白袍
				Garment(true, true, 15, false);
				for (int y = 6; y <= 14; y += 4) Px(8, y, '5');
				Px(5, 8, '5'); Px(11, 8, '5');
				break;
		}
		Outline();
	}
}

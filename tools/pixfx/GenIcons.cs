// 六途径武器图标绘制器：读取手工 16x16 像素稿，写回 items.png。
// 每个图标 16 行、每行 16 字符；'.' 透明，'1'~'6' 为该途径配色槽位。
using System;
using System.Collections.Generic;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;

static class GenIcons {

	// 1=描边 2=主体 3=亮部 4=高光 5=点缀 6=握柄 7=附加色（如剧毒绿）
	static int[][] PAL = new int[][] {
		new int[] { 0, 0x082A47, 0x3FC8F0, 0x9FE6FB, 0xEAFBFF, 0xB6F0FF, 0x6B4A2A, 0x7CE8C0 },
		new int[] { 0, 0x1E0C38, 0xA96BFF, 0xD9B8FF, 0xFFF3C8, 0x7FD8FF, 0x6B4A2A, 0x9BFF9B },
		new int[] { 0, 0x120618, 0x8B3BE0, 0xC9A0F5, 0xEAD8FF, 0xFF3B6B, 0x5A3320, 0x9BFF9B },
		new int[] { 0, 0x0A2622, 0x5FE0C0, 0x9BF0DA, 0xF2FFFB, 0x9BFF9B, 0x6B4A2A, 0x7CE8C0 },
		new int[] { 0, 0x18202F, 0xD9C27A, 0xF0E3B0, 0xFFFDF0, 0xFF4D5E, 0x6B4A2A, 0x9BFF9B },
		new int[] { 0, 0x3D1A00, 0xFFB347, 0xFFD79B, 0xFFF6DE, 0xFF7FB0, 0x6B4A2A, 0x9BFF9B },
		//通用钢铁配色，用于不属于六途径的普通物品（如投掷武器）
		new int[] { 0, 0x1B1B22, 0x8A93A8, 0xC6CEDC, 0xFFFFFF, 0xD08A3C, 0x6B4A2A, 0x9BFF9B }
	};

	static Color C(int rgb) {
		return Color.FromArgb(255, (rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF);
	}

	// 图标序号决定用哪套途径配色
	static int StyleOf(int index) {
		if (index < 512) return 6;
		if (index >= 512 && index <= 514) return 0;
		if (index >= 515 && index <= 517) return 1;
		if (index >= 518 && index <= 520) return 2;
		if (index >= 521 && index <= 523) return 3;
		if (index >= 524 && index <= 526) return 4;
		return 5;
	}

	static void Main(string[] args) {
		try {
			Run(args);
		} catch (Exception ex) {
			Console.WriteLine(ex.GetType().FullName);
			Console.WriteLine(ex.Message);
			Environment.ExitCode = 1;
		}
	}

	static void Run(string[] args) {
		string sheet = args[0];
		string src = args[1];
		string preview = args[2];

		Dictionary<int, string[]> icons = Load(src);
		Console.WriteLine("载入图标 " + icons.Count + " 个");

		//先把图集复制到内存再释放文件句柄，否则无法写回同一路径
		Bitmap bmp;
		using (Bitmap disk = new Bitmap(sheet)) {
			bmp = new Bitmap(disk);
		}
		int cells = bmp.Width / 16;

		foreach (KeyValuePair<int, string[]> kv in icons) {
			int index = kv.Key;
			string[] rows = kv.Value;
			int cx = (index % cells) * 16;
			int cy = (index / cells) * 16;
			int[] pal = PAL[StyleOf(index)];

			//先清空整格，避免旧图形残留
			for (int y = 0; y < 16; y++)
				for (int x = 0; x < 16; x++)
					bmp.SetPixel(cx + x, cy + y, Color.Transparent);

			//整理成字符网格后再做立体化处理：顶缘提亮、底/右缘压暗、最后补外描边
			char[,] grid = new char[16, 16];
			for (int y = 0; y < 16; y++)
				for (int x = 0; x < 16; x++)
					grid[y, x] = rows[y][x];

			char[,] bev = (char[,])grid.Clone();
			for (int y = 0; y < 16; y++) {
				for (int x = 0; x < 16; x++) {
					if (grid[y, x] != '3') continue;
					bool dn = y < 15 ? grid[y + 1, x] == '.' : true;
					bool rt = x < 15 ? grid[y, x + 1] == '.' : true;
					if (dn || rt) bev[y, x] = '2';
				}
			}

			char[,] outc = (char[,])bev.Clone();
			for (int y = 0; y < 16; y++) {
				for (int x = 0; x < 16; x++) {
					if (bev[y, x] != '.') continue;
					bool near = false;
					if (x > 0 && bev[y, x - 1] != '.' && bev[y, x - 1] != '1') near = true;
					if (x < 15 && bev[y, x + 1] != '.' && bev[y, x + 1] != '1') near = true;
					if (y > 0 && bev[y - 1, x] != '.' && bev[y - 1, x] != '1') near = true;
					if (y < 15 && bev[y + 1, x] != '.' && bev[y + 1, x] != '1') near = true;
					if (near) outc[y, x] = '1';
				}
			}

			for (int y = 0; y < 16; y++) {
				for (int x = 0; x < 16; x++) {
					char ch = outc[y, x];
					if (ch == '.') continue;
					int slot = ch - '0';
					bmp.SetPixel(cx + x, cy + y, C(pal[slot]));
				}
			}
		}

		bmp.Save(sheet, ImageFormat.Png);

		//预览：把所有改动过的图标排成一行，放 9 倍
		int zoom = 9;
		List<int> order = new List<int>(icons.Keys);
		order.Sort();
		int pw = 16 * zoom, ph = 16 * zoom;
		using (Bitmap pv = new Bitmap(pw * order.Count, ph, PixelFormat.Format32bppArgb)) {
			using (Graphics g = Graphics.FromImage(pv)) {
				g.Clear(Color.FromArgb(255, 18, 18, 22));
			}
			for (int i = 0; i < order.Count; i++) {
				int index = order[i];
				int cx = (index % cells) * 16;
				int cy = (index / cells) * 16;
				for (int y = 0; y < 16; y++)
					for (int x = 0; x < 16; x++) {
						Color c = bmp.GetPixel(cx + x, cy + y);
						if (c.A == 0) continue;
						for (int j = 0; j < zoom; j++)
							for (int k = 0; k < zoom; k++)
								pv.SetPixel(i * pw + x * zoom + k, y * zoom + j, c);
					}
			}
			pv.Save(preview, ImageFormat.Png);
		}
		bmp.Dispose();
		Console.WriteLine("已写回图集并导出预览");
	}

	static Dictionary<int, string[]> Load(string path) {
		Dictionary<int, string[]> result = new Dictionary<int, string[]>();
		string[] lines = File.ReadAllLines(path);
		int current = -1;
		List<string> buf = new List<string>();

		for (int i = 0; i < lines.Length; i++) {
			string line = lines[i].Trim().Replace(" ", "");
			if (line.Length == 0) continue;
			if (line.StartsWith("#")) {
				if (current >= 0) {
					result[current] = Finish(path, current, buf);
					buf.Clear();
				}
				//头部形如「#512 潮汐三叉戟」，空格可能已被压缩掉，只取开头数字
				string head = line.Substring(1);
				string num = "";
				for (int k = 0; k < head.Length && head[k] >= '0' && head[k] <= '9'; k++) num += head[k];
				if (num.Length != 3) continue; //纯注释行（如配色说明），跳过
				current = int.Parse(num);
				continue;
			}
			if (line.Length != 16)
				throw new InvalidDataException(path + " 第 " + (i + 1) + " 行宽度应为 16，实际为 " + line.Length);
			buf.Add(line);
		}
		if (current >= 0) result[current] = Finish(path, current, buf);
		return result;
	}

	static string[] Finish(string path, int index, List<string> buf) {
		if (buf.Count != 16)
			throw new InvalidDataException(path + " 图标 " + index + " 应为 16 行，实际为 " + buf.Count);
		return buf.ToArray();
	}
}

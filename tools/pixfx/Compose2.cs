// 把某个图标的头部叠到另一个底座上
// 用法: Compose2.exe <sheet> <dstIndex> <baseIndex> <headIndex> <hx> <hy>
using System;
using System.Drawing;
using System.Drawing.Imaging;

static class Compose2 {
	static void Main(string[] args) {
		try {
			string sheet = args[0];
			int dst = int.Parse(args[1]);
			int bas = int.Parse(args[2]);
			int head = int.Parse(args[3]);
			int hx = int.Parse(args[4]);
			int hy = int.Parse(args[5]);
			int sc = args.Length > 6 ? int.Parse(args[6]) : 1;

			Bitmap bmp;
			using (Bitmap disk = new Bitmap(sheet)) { bmp = new Bitmap(disk); }
			int cells = bmp.Width / 16;

			int bx = (bas % cells) * 16, by = (bas / cells) * 16;
			int gx = (head % cells) * 16, gy = (head / cells) * 16;
			int dx = (dst % cells) * 16, dy = (dst / cells) * 16;

			Color[,] baseC = new Color[16, 16];
			for (int y = 0; y < 16; y++)
				for (int x = 0; x < 16; x++) baseC[y, x] = bmp.GetPixel(bx + x, by + y);

			Color[,] headC = new Color[16, 16];
			for (int y = 0; y < 16; y++)
				for (int x = 0; x < 16; x++) headC[y, x] = bmp.GetPixel(gx + x, gy + y);

			Color[,] res = new Color[16, 16];
			Array.Copy(baseC, res, baseC.Length);
			// sc>1 时把头部按最近邻缩小后再叠，避免盖住整根杖
			int hw = 16 / sc, hh = 16 / sc;
			for (int y = 0; y < hh; y++)
				for (int x = 0; x < hw; x++) {
					Color hp = headC[y * sc, x * sc];
					if (hp.A == 0) continue;
					int tx = x + hx, ty = y + hy;
					if (tx < 0 || ty < 0 || tx > 15 || ty > 15) continue;
					res[ty, tx] = hp;
				}

			for (int y = 0; y < 16; y++)
				for (int x = 0; x < 16; x++) bmp.SetPixel(dx + x, dy + y, res[y, x]);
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

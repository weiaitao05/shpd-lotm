using System;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Drawing.Imaging;
using System.IO;

// 生成「改造前 / 改造后」对比预览图，用于肉眼校验 2 倍像素管线
// 用法: PreviewScene.exe <当前2x图集目录> <16px备份目录> <输出png>
class PreviewScene
{
	struct Entry { public string file; public int w; public int h; public int row; public string label; }

	static void Main( string[] args )
	{
		string curDir = args[0];
		string bakDir = args[1];
		string outFile = args[2];

		Entry[] list = new Entry[] {
			E("warrior.png", 12, 15, 3, "战士"),
			E("mage.png", 12, 15, 3, "法师"),
			E("rat.png", 16, 15, 0, "老鼠"),
			E("gnoll.png", 12, 15, 0, "豺狼人"),
			E("skeleton.png", 12, 15, 0, "骷髅"),
			E("crab.png", 16, 16, 0, "螃蟹"),
			E("goo.png", 20, 14, 0, "史莱姆"),
			E("bat.png", 15, 15, 0, "蝙蝠"),
			E("brute.png", 12, 16, 0, "蛮兵"),
			E("mimic.png", 16, 16, 0, "宝箱怪"),
			E("snake.png", 12, 11, 0, "蛇"),
			E("wraith.png", 14, 15, 0, "怨灵"),
		};

		int cell = 64;
		int pad = 6;
		int cols = list.Length;
		int rowH = 96;
		int panelW = cols * (cell + pad) + 20;
		int panelH = 3 * rowH + 40;

		int W = panelW + 40;
		int H = panelH + 40;

		using ( Bitmap bmp = new Bitmap( W, H, PixelFormat.Format32bppArgb ) )
		{
			using ( Graphics g = Graphics.FromImage( bmp ) )
			{
				g.Clear( Color.FromArgb( 255, 22, 22, 26 ) );
				g.InterpolationMode = InterpolationMode.NearestNeighbor;
				g.PixelOffsetMode = PixelOffsetMode.Half;

				using ( Font f = new Font( "Microsoft YaHei", 10f ) )
				using ( SolidBrush br = new SolidBrush( Color.FromArgb( 230, 230, 230 ) ) )
				{
					string[] titles = new string[] { "改造前：16px 素材（按 2 倍放大显示，可见粗颗粒）", "改造后：32px 素材（1 像素 = 1 屏幕像素）", "改造后：32px 素材（窗口 3 倍缩放时的观感）" };
					for ( int p = 0; p < 3; p++ )
					{
						int y0 = 20 + p * ( rowH + 10 );
						g.DrawString( titles[p], f, br, 20, y0 );
					}
				}

				for ( int p = 0; p < 3; p++ )
				{
					int y0 = 20 + p * ( rowH + 10 ) + 22;
					for ( int i = 0; i < list.Length; i++ )
					{
						Entry e = list[i];
						int x = 20 + i * ( cell + pad );
						DrawPanelCell( g, e, p, x, y0, cell );
					}
				}
			}

			bmp.Save( outFile, ImageFormat.Png );
			Console.WriteLine( "saved " + outFile + " " + W + "x" + H );
		}
	}

	static Entry E( string file, int w, int h, int row, string label )
	{
		Entry e = new Entry();
		e.file = file; e.w = w; e.h = h; e.row = row; e.label = label;
		return e;
	}

	static void DrawPanelCell( Graphics g, Entry e, int panel, int x, int y, int cell )
	{
		string bakDir = "E:\\shpd-web\\tools\\pixfx\\backup16";
		string curDir = "E:\\shpd-web\\core\\src\\main\\assets\\sprites";

		// 背景格，示意 16px 世界格
		using ( SolidBrush bg = new SolidBrush( Color.FromArgb( 255, 34, 36, 42 ) ) )
			g.FillRectangle( bg, x, y, cell, cell );
		using ( Pen grid = new Pen( Color.FromArgb( 60, 120, 140, 160 ) ) )
		{
			g.DrawLine( grid, x + cell / 2, y, x + cell / 2, y + cell );
			g.DrawLine( grid, x, y + cell / 2, x + cell, y + cell / 2 );
			g.DrawRectangle( grid, x, y, cell - 1, cell - 1 );
		}

		string dir = ( panel == 0 ) ? bakDir : curDir;
		string path = Path.Combine( dir, e.file );
		if ( !File.Exists( path ) ) return;

		using ( Bitmap src = new Bitmap( path ) )
		{
			int fw, fh;
			Rectangle srcRect;
			if ( panel == 0 )
			{
				fw = e.w; fh = e.h;
				srcRect = new Rectangle( 0, e.h * e.row, e.w, e.h );
			}
			else
			{
				fw = e.w * 2; fh = e.h * 2;
				srcRect = new Rectangle( 0, e.h * 2 * e.row, e.w * 2, e.h * 2 );
			}

			// 目标尺寸：都按“每世界格 32 屏幕像素”的标准呈现
			// panel0: 旧 16px 素材放大 2 倍；panel1: 新 32px 素材 1:1；panel2: 新素材 1.5 倍
			float scale = ( panel == 0 ) ? 2f : ( panel == 1 ? 1f : 1.5f );
			int dw = (int)Math.Round( fw * scale );
			int dh = (int)Math.Round( fh * scale );

			int dx = x + ( cell - dw ) / 2;
			int dy = y + cell - dh;

			Rectangle dst = new Rectangle( dx, dy, dw, dh );
			g.DrawImage( src, dst, srcRect.X, srcRect.Y, srcRect.Width, srcRect.Height, GraphicsUnit.Pixel );
		}
	}
}

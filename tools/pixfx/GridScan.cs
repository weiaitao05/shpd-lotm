using System;
using System.Collections.Generic;
using System.Drawing;
using System.IO;

// 扫描设定稿：按四角底色键控，找出每个姿态的包围盒，输出等尺寸裁切建议。
// 用法: GridScan.exe <concept.jpg> [margin] [minBlob]
class GridScan
{
	static Color BG;

	static void Main( string[] args )
	{
		string file = args[0];
		int margin = args.Length > 1 ? int.Parse( args[1] ) : 12;
		int minBlob = args.Length > 2 ? int.Parse( args[2] ) : 1500;

		Bitmap bmp;
		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( file ) ) )
			bmp = new Bitmap( ms );

		using ( bmp )
		{
			int W = bmp.Width, H = bmp.Height;
			BG = SampleBg( bmp );

			// 下采样 2x 连通域，块大小 2，避免逐像素 BFS 太慢
			int sw = W / 2, sh = H / 2;
			bool[,] solid = new bool[sw, sh];
			for ( int y = 0; y < sh; y++ )
				for ( int x = 0; x < sw; x++ )
				{
					Color c = bmp.GetPixel( x * 2, y * 2 );
					solid[x, y] = !IsBg( c );
				}

			bool[,] seen = new bool[sw, sh];
			List<Rectangle> boxes = new List<Rectangle>();
			int[] dx = { 1, -1, 0, 0 };
			int[] dy = { 0, 0, 1, -1 };
			for ( int y = 0; y < sh; y++ )
				for ( int x = 0; x < sw; x++ )
				{
					if ( seen[x, y] || !solid[x, y] ) continue;
					int x0 = x, x1 = x, y0 = y, y1 = y, count = 0;
					Queue<Point> q = new Queue<Point>();
					q.Enqueue( new Point( x, y ) );
					seen[x, y] = true;
					while ( q.Count > 0 )
					{
						Point p = q.Dequeue();
						count++;
						if ( p.X < x0 ) x0 = p.X;
						if ( p.X > x1 ) x1 = p.X;
						if ( p.Y < y0 ) y0 = p.Y;
						if ( p.Y > y1 ) y1 = p.Y;
						for ( int k = 0; k < 4; k++ )
						{
							int nx = p.X + dx[k], ny = p.Y + dy[k];
							if ( nx < 0 || ny < 0 || nx >= sw || ny >= sh ) continue;
							if ( seen[nx, ny] || !solid[nx, ny] ) continue;
							seen[nx, ny] = true;
							q.Enqueue( new Point( nx, ny ) );
						}
					}
					if ( count * 4 < minBlob ) continue;
					boxes.Add( new Rectangle( x0 * 2, y0 * 2, (x1 - x0 + 1) * 2, (y1 - y0 + 1) * 2 ) );
				}

			// 按行优先排序（y 近似同行的归到一行）
			boxes.Sort( ( a, b ) => Math.Abs( a.Y - b.Y ) > 60 ? a.Y.CompareTo( b.Y ) : a.X.CompareTo( b.X ) );

			int maxw = 0, maxh = 0;
			foreach ( Rectangle r in boxes )
			{
				Console.WriteLine( "blob " + r.X + "," + r.Y + " " + r.Width + "x" + r.Height + " center " + (r.X + r.Width / 2) + "," + (r.Y + r.Height / 2) );
				maxw = Math.Max( maxw, r.Width );
				maxh = Math.Max( maxh, r.Height );
			}
			int side = Math.Max( maxw, maxh ) + margin * 2;
			Console.WriteLine( "count " + boxes.Count + " max " + maxw + "x" + maxh + " uniform " + side );
		}
	}

	static Color SampleBg( Bitmap bmp )
	{
		int[] xs = { 2, bmp.Width - 3 };
		int[] ys = { 2, bmp.Height - 3 };
		long r = 0, g = 0, b = 0;
		foreach ( int x in xs ) foreach ( int y in ys )
		{
			Color c = bmp.GetPixel( x, y );
			r += c.R; g += c.G; b += c.B;
		}
		return Color.FromArgb( 255, (int)( r / 4 ), (int)( g / 4 ), (int)( b / 4 ) );
	}

	static bool IsBg( Color c )
	{
		return Math.Abs( c.R - BG.R ) <= 13 && Math.Abs( c.G - BG.G ) <= 13 && Math.Abs( c.B - BG.B ) <= 13;
	}
}

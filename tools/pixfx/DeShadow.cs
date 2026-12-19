using System;
using System.Collections.Generic;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;

// 去掉设定稿里的柔和地面投影：从画布边界洪泛，凡是“底色或中性浅灰”的连通像素都算背景。
// 物体有近黑描边包着，洪泛进不去；蒸汽白团内部更亮，也不会被吃。
// 用法: DeShadow.exe <in.jpg|png> <out.png> [satMax=18] [lumMin=118] [lumMax=210]
class DeShadow
{
	static void Main( string[] args )
	{
		string src = args[0], dst = args[1];
		int satMax = args.Length > 2 ? int.Parse( args[2] ) : 18;
		int lumMin = args.Length > 3 ? int.Parse( args[3] ) : 118;
		int lumMax = args.Length > 4 ? int.Parse( args[4] ) : 210;

		Bitmap bmp;
		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( src ) ) )
			bmp = new Bitmap( ms );

		using ( bmp )
		{
			int W = bmp.Width, H = bmp.Height;
			Color bg = SampleBg( bmp );
			bool[,] gone = new bool[W, H];
			Queue<Point> q = new Queue<Point>();

			// 所有底色像素都作为种子：这样连不到画布边缘的细网格线也会被吃掉
			for ( int y = 0; y < H; y++ )
				for ( int x = 0; x < W; x++ )
				{
					Color c = bmp.GetPixel( x, y );
					if ( Math.Abs( c.R - bg.R ) <= 13 && Math.Abs( c.G - bg.G ) <= 13 && Math.Abs( c.B - bg.B ) <= 13 )
						q.Enqueue( new Point( x, y ) );
				}

			int[] dx = { 1, -1, 0, 0 };
			int[] dy = { 0, 0, 1, -1 };
			while ( q.Count > 0 )
			{
				Point p = q.Dequeue();
				if ( p.X < 0 || p.Y < 0 || p.X >= W || p.Y >= H ) continue;
				if ( gone[p.X, p.Y] ) continue;
				Color c = bmp.GetPixel( p.X, p.Y );
				if ( !Removable( c, bg, satMax, lumMin, lumMax ) ) continue;
				gone[p.X, p.Y] = true;
				for ( int k = 0; k < 4; k++ )
					q.Enqueue( new Point( p.X + dx[k], p.Y + dy[k] ) );
			}

			using ( Bitmap o = new Bitmap( W, H, PixelFormat.Format32bppArgb ) )
			{
				for ( int y = 0; y < H; y++ )
					for ( int x = 0; x < W; x++ )
					{
						if ( gone[x, y] ) o.SetPixel( x, y, bg );
						else o.SetPixel( x, y, bmp.GetPixel( x, y ) );
					}
				o.Save( dst, ImageFormat.Png );
			}
		}
		Console.WriteLine( "ok " + dst );
	}

	static bool Removable( Color c, Color bg, int satMax, int lumMin, int lumMax )
	{
		if ( Math.Abs( c.R - bg.R ) <= 13 && Math.Abs( c.G - bg.G ) <= 13 && Math.Abs( c.B - bg.B ) <= 13 ) return true;
		int max = Math.Max( c.R, Math.Max( c.G, c.B ) );
		int min = Math.Min( c.R, Math.Min( c.G, c.B ) );
		int lum = (c.R + c.G + c.B) / 3;
		return (max - min) <= satMax && lum >= lumMin && lum <= lumMax;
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
}

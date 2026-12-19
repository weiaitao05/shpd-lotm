using System;
using System.Drawing;
using System.IO;

// 全表扫描：逐格统计非透明像素、平均亮度、颜色数、孤立噪点、包围盒。
// 用法: ItemsAudit.exe <sheet> <cell> [minAlpha]
class ItemsAudit
{
	static void Main( string[] args )
	{
		string file = args[0];
		int cell = args.Length > 1 ? int.Parse( args[1] ) : 16;
		int minA = args.Length > 2 ? int.Parse( args[2] ) : 40;

		Bitmap bmp;
		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( file ) ) )
			bmp = new Bitmap( ms );

		using ( bmp )
		{
			int cols = bmp.Width / cell, rows = bmp.Height / cell;
			for ( int gy = 0; gy < rows; gy++ )
				for ( int gx = 0; gx < cols; gx++ )
				{
					int idx = gx + cols * gy;
					int x0 = gx * cell, y0 = gy * cell;
					Color[,] px = new Color[cell, cell];
					int op = 0, lumSum = 0, lumMin = 255, lumMax = 0;
					int bx0 = 99, by0 = 99, bx1 = -1, by1 = -1;
					System.Collections.Generic.HashSet<int> uniq = new System.Collections.Generic.HashSet<int>();
					for ( int y = 0; y < cell; y++ )
						for ( int x = 0; x < cell; x++ )
						{
							Color c = bmp.GetPixel( x0 + x, y0 + y );
							px[x, y] = c;
							if ( c.A < minA ) continue;
							op++;
							int lum = (c.R * 299 + c.G * 587 + c.B * 114) / 1000;
							lumSum += lum;
							if ( lum < lumMin ) lumMin = lum;
							if ( lum > lumMax ) lumMax = lum;
							uniq.Add( (c.R >> 3) << 10 | (c.G >> 3) << 5 | (c.B >> 3) );
							if ( x < bx0 ) bx0 = x;
							if ( y < by0 ) by0 = y;
							if ( x > bx1 ) bx1 = x;
							if ( y > by1 ) by1 = y;
						}
					if ( op == 0 )
					{
						Console.WriteLine( idx + " u" + gx + " v" + gy + " EMPTY" );
						continue;
					}
					// 孤立噪点：与四邻差异大、邻间相似
					int speck = 0;
					for ( int y = 1; y < cell - 1; y++ )
						for ( int x = 1; x < cell - 1; x++ )
						{
							Color c = px[x, y];
							if ( c.A < minA ) continue;
							Color a = px[x - 1, y], b = px[x + 1, y], d = px[x, y - 1], e = px[x, y + 1];
							int ds = Math.Min( Math.Min( Diff( c, a ), Diff( c, b ) ), Math.Min( Diff( c, d ), Diff( c, e ) ) );
							int nn = Math.Max( Math.Max( Diff( a, b ), Diff( a, d ) ), Math.Max( Diff( b, e ), Diff( d, e ) ) );
							if ( ds > 55 && nn < 35 ) speck++;
						}
					int avg = lumSum / op;
					Console.WriteLine( idx + " u" + gx + " v" + gy + " px" + op + " lum" + avg + "[" + lumMin + "-" + lumMax + "] col" + uniq.Count + " spk" + speck
						+ " box" + (bx1 - bx0 + 1) + "x" + (by1 - by0 + 1) );
				}
		}
	}

	static int Diff( Color a, Color b )
	{
		if ( a.A < 40 || b.A < 40 ) return 255;
		return Math.Max( Math.Abs( a.R - b.R ), Math.Max( Math.Abs( a.G - b.G ), Math.Abs( a.B - b.B ) ) );
	}
}

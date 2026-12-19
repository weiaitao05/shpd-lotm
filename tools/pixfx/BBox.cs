using System;
using System.Drawing;
using System.IO;

// 求某一裁切范围内“实体”的包围盒（忽略浅灰细线/提线/阴影），用于逐格定位。
// 用法: BBox.exe <src> <x> <y> <w> <h>
class BBox
{
	static void Main( string[] args )
	{
		string file = args[0];
		int cx = int.Parse( args[1] ), cy = int.Parse( args[2] );
		int cw = int.Parse( args[3] ), ch = int.Parse( args[4] );

		Bitmap bmp;
		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( file ) ) )
			bmp = new Bitmap( ms );

		using ( bmp )
		{
			Color bg = SampleBg( bmp );
			int x0 = int.MaxValue, y0 = int.MaxValue, x1 = -1, y1 = -1;
			for ( int y = 0; y < ch; y++ )
				for ( int x = 0; x < cw; x++ )
				{
					int px = cx + x, py = cy + y;
					if ( px >= bmp.Width || py >= bmp.Height ) continue;
					if ( !Solid( bmp.GetPixel( px, py ), bg ) ) continue;
					if ( px < x0 ) x0 = px;
					if ( px > x1 ) x1 = px;
					if ( py < y0 ) y0 = py;
					if ( py > y1 ) y1 = py;
				}
			if ( x1 < 0 ) { Console.WriteLine( "empty" ); return; }
			Console.WriteLine( ( x0 ) + "," + ( y0 ) + " " + ( x1 - x0 + 1 ) + "x" + ( y1 - y0 + 1 ) );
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

	static bool Solid( Color c, Color bg )
	{
		int d = Math.Max( Math.Abs( c.R - bg.R ), Math.Max( Math.Abs( c.G - bg.G ), Math.Abs( c.B - bg.B ) ) );
		bool neutral = Math.Abs( c.R - c.G ) < 10 && Math.Abs( c.G - c.B ) < 10;
		if ( neutral && c.R >= 135 && c.R <= 228 ) return false; // 提线/阴影/网格线
		return d > 22;
	}
}

using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;

// 提亮/增饱和/加边缘高光，用于暗色怪物；保留色相
// 用法: Lift.exe <png> <gamma> <sat> <rim> [out]
class Lift
{
	static void Main( string[] args )
	{
		string file = args[0];
		float gamma = float.Parse( args[1], System.Globalization.CultureInfo.InvariantCulture );
		float sat = float.Parse( args[2], System.Globalization.CultureInfo.InvariantCulture );
		float rim = float.Parse( args[3], System.Globalization.CultureInfo.InvariantCulture );
		string outFile = args.Length > 4 ? args[4] : file;

		Bitmap bmp;
		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( file ) ) )
			bmp = new Bitmap( ms );

		using ( bmp )
		{
			int W = bmp.Width, H = bmp.Height;
			Color[,] src = new Color[W, H];
			for ( int y = 0; y < H; y++ )
				for ( int x = 0; x < W; x++ )
					src[x, y] = bmp.GetPixel( x, y );

			for ( int y = 0; y < H; y++ )
				for ( int x = 0; x < W; x++ )
				{
					Color c = src[x, y];
					if ( c.A < 96 ) continue;
					float r = c.R / 255f, g = c.G / 255f, b = c.B / 255f;
					float mx = Math.Max( r, Math.Max( g, b ) ), mn = Math.Min( r, Math.Min( g, b ) );
					float l = (mx + mn) / 2f;
					float l2 = (float)Math.Pow( l, gamma );
					// 边缘检测
					bool edge = x == 0 || y == 0 || x == W - 1 || y == H - 1
						|| src[x - 1, y].A < 96 || src[x + 1, y].A < 96 || src[x, y - 1].A < 96 || src[x, y + 1].A < 96;
					if ( edge ) l2 = Math.Min( 1f, l2 + rim );

					float dd = mx - mn;
					float s = dd == 0 ? 0 : dd / (1 - Math.Abs( 2 * l - 1 ) + 0.0001f);
					s = Math.Min( 1f, s * sat );
					float c2 = (1 - Math.Abs( 2 * l2 - 1 )) * s;
					float h = Hue( r, g, b, mx, mn );
					Color nc = FromHsl( h, c2, l2 );
					bmp.SetPixel( x, y, Color.FromArgb( c.A, nc.R, nc.G, nc.B ) );
				}

			bmp.Save( outFile, ImageFormat.Png );
		}
		Console.WriteLine( "ok " + outFile );
	}

	static float Hue( float r, float g, float b, float mx, float mn )
	{
		float d = mx - mn;
		if ( d == 0 ) return 0;
		float h;
		if ( mx == r ) h = (g - b) / d % 6;
		else if ( mx == g ) h = (b - r) / d + 2;
		else h = (r - g) / d + 4;
		h *= 60;
		if ( h < 0 ) h += 360;
		return h;
	}

	static Color FromHsl( float h, float s, float l )
	{
		float c = (1 - Math.Abs( 2 * l - 1 )) * s;
		float hp = h / 60f;
		float x = c * (1 - Math.Abs( hp % 2 - 1 ));
		float r = 0, g = 0, b = 0;
		if ( hp < 1 ) { r = c; g = x; }
		else if ( hp < 2 ) { r = x; g = c; }
		else if ( hp < 3 ) { g = c; b = x; }
		else if ( hp < 4 ) { g = x; b = c; }
		else if ( hp < 5 ) { r = x; b = c; }
		else { r = c; b = x; }
		float m = l - c / 2;
		return Color.FromArgb( Clamp( r + m ), Clamp( g + m ), Clamp( b + m ) );
	}

	static int Clamp( float v )
	{
		int i = (int)Math.Round( v * 255 );
		return i < 0 ? 0 : i > 255 ? 255 : i;
	}
}

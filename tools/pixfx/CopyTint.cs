using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;

// 把一个格子复制到另一个格子，并做“诅咒化”调色（偏血红/暗紫 + 暗红描边）
// 用法: CopyTint.exe <sheet> <src> <dst> <mode> [preview]
class CopyTint
{
	static void Main( string[] args )
	{
		string sheet = args[0];
		int srcIdx = int.Parse( args[1] );
		int dstIdx = int.Parse( args[2] );
		string mode = args[3];

		Bitmap bmp;
		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( sheet ) ) )
			bmp = new Bitmap( ms );

		int S = 16;
		using ( bmp )
		{
			int cols = bmp.Width / S;
			int sx = (srcIdx % cols) * S, sy = (srcIdx / cols) * S;
			int dx = (dstIdx % cols) * S, dy = (dstIdx / cols) * S;
			Color[,] buf = new Color[S, S];
			for ( int y = 0; y < S; y++ )
				for ( int x = 0; x < S; x++ )
					buf[x, y] = bmp.GetPixel( sx + x, sy + y );

			for ( int y = 0; y < S; y++ )
				for ( int x = 0; x < S; x++ )
				{
					Color c = buf[x, y];
					Color outC;
					if ( c.A < 96 ) outC = Color.Transparent;
					else if ( mode == "cursed" ) outC = Cursed( c );
					else outC = c;
					// 外描边：暗红
					bool edge = x == 0 || y == 0 || x == S - 1 || y == S - 1
						|| buf[x - 1, y].A < 96 || buf[x + 1, y].A < 96 || buf[x, y - 1].A < 96 || buf[x, y + 1].A < 96;
					if ( mode == "cursed" && outC.A > 0 && edge ) outC = Color.FromArgb( 255, 74, 12, 30 );
					bmp.SetPixel( dx + x, dy + y, outC );
				}

			bmp.Save( sheet, ImageFormat.Png );
		}
		Console.WriteLine( "ok " + sheet );
	}

	static Color Cursed( Color c )
	{
		// 保留原稿色相以便认出是哪件神器，只叠一层暗紫 + 压暗，形成统一的“诅咒”气质
		float r = c.R / 255f, g = c.G / 255f, b = c.B / 255f;
		float tr = 0.30f, tg = 0.06f, tb = 0.26f;
		float k = 0.42f;
		r = r * (1 - k) + tr * k;
		g = g * (1 - k) + tg * k;
		b = b * (1 - k) + tb * k;
		return Color.FromArgb( 255, Cl( r * 0.92f ), Cl( g * 0.72f ), Cl( b * 0.88f ) );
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
		float m = l - c / 2f;
		return Color.FromArgb( 255, Cl( r + m ), Cl( g + m ), Cl( b + m ) );
	}

	static int Cl( float v )
	{
		int i = (int)Math.Round( v * 255 );
		return i < 0 ? 0 : i > 255 ? 255 : i;
	}
}

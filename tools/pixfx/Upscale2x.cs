using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;
using System.Text;

// 把图集按帧格整体放大 2 倍。
// 逐帧做 Scale2x(EPX) 边缘细化：不新增调色板颜色，但把斜边/圆角补出细节，比直接双线性/最近邻更清晰。
// 单元格之外的像素用自身代替，避免相邻帧内容互相渗透。
class Upscale2x
{
	static void Main( string[] args )
	{
		string manifest = args[0];
		string backupDir = args[1];

		string[] lines = File.ReadAllLines( manifest, Encoding.UTF8 );
		int ok = 0, miss = 0;

		foreach ( string raw in lines )
		{
			string line = raw.Trim();
			if ( line.Length == 0 || line.StartsWith( "#" ) ) continue;

			string[] p = line.Split( '|' );
			string file = p[0];
			int cw = int.Parse( p[1] );
			int ch = int.Parse( p[2] );
			string mode = p.Length > 3 ? p[3] : "s2x";

			if ( !File.Exists( file ) )
			{
				Console.WriteLine( "MISS " + file );
				miss++;
				continue;
			}

			Directory.CreateDirectory( backupDir );
			string bak = Path.Combine( backupDir, Path.GetFileName( file ) );
			if ( !File.Exists( bak ) ) File.Copy( file, bak, true );

			// 备份始终保持原始 16px 规格；重复运行时不会二次放大
			using ( Bitmap src = new Bitmap( bak ) )
			{
				int w = src.Width;
				int h = src.Height;

				using ( Bitmap dst = new Bitmap( w * 2, h * 2, PixelFormat.Format32bppArgb ) )
				{
					if ( mode == "near" )
					{
						for ( int y = 0; y < h; y++ )
							for ( int x = 0; x < w; x++ )
							{
								Color c = src.GetPixel( x, y );
								dst.SetPixel( x * 2, y * 2, c );
								dst.SetPixel( x * 2 + 1, y * 2, c );
								dst.SetPixel( x * 2, y * 2 + 1, c );
								dst.SetPixel( x * 2 + 1, y * 2 + 1, c );
							}
					}
					else
					{
						int cols = ( w + cw - 1 ) / cw;
						int rows = ( h + ch - 1 ) / ch;
						for ( int cy = 0; cy < rows; cy++ )
						{
							int y0 = cy * ch;
							int y1 = Math.Min( h, y0 + ch );
							if ( y1 <= y0 ) break;
							for ( int cx = 0; cx < cols; cx++ )
							{
								int x0 = cx * cw;
								int x1 = Math.Min( w, x0 + cw );
								if ( x1 <= x0 ) break;
								ScaleCell( src, dst, x0, y0, x1, y1 );
							}
						}
					}

					dst.Save( file, ImageFormat.Png );
				}
			}

			using ( Bitmap check = new Bitmap( file ) )
			{
				Console.WriteLine( "OK " + Path.GetFileName( file ) + " -> " + check.Width + "x" + check.Height );
			}
			ok++;
		}

		Console.WriteLine( "DONE ok=" + ok + " miss=" + miss );
	}

	static int Neighbor( Bitmap b, int x, int y, int x0, int y0, int x1, int y1, int fallback )
	{
		if ( x < x0 || y < y0 || x >= x1 || y >= y1 ) return fallback;
		return b.GetPixel( x, y ).ToArgb();
	}

	static void ScaleCell( Bitmap src, Bitmap dst, int x0, int y0, int x1, int y1 )
	{
		for ( int y = y0; y < y1; y++ )
		{
			for ( int x = x0; x < x1; x++ )
			{
				int P = src.GetPixel( x, y ).ToArgb();
				int A = Neighbor( src, x, y - 1, x0, y0, x1, y1, P );
				int B = Neighbor( src, x + 1, y, x0, y0, x1, y1, P );
				int C = Neighbor( src, x - 1, y, x0, y0, x1, y1, P );
				int D = Neighbor( src, x, y + 1, x0, y0, x1, y1, P );

				int e0 = ( C == A && C != D && A != B ) ? A : P;
				int e1 = ( A == B && A != C && B != D ) ? B : P;
				int e2 = ( C == D && C != A && D != B ) ? C : P;
				int e3 = ( B == D && B != A && D != C ) ? D : P;

				dst.SetPixel( x * 2, y * 2, Color.FromArgb( e0 ) );
				dst.SetPixel( x * 2 + 1, y * 2, Color.FromArgb( e1 ) );
				dst.SetPixel( x * 2, y * 2 + 1, Color.FromArgb( e2 ) );
				dst.SetPixel( x * 2 + 1, y * 2 + 1, Color.FromArgb( e3 ) );
			}
		}
	}
}

using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;

// 多张精灵图逐帧对照：每张图渲染前 N 帧成一行，带名字
// 用法: Montage.exe <out> <zoom> <frames> <name|path|fs> ...
class Montage
{
	static void Main( string[] args )
	{
		string outFile = args[0];
		int zoom = int.Parse( args[1] );
		int frames = int.Parse( args[2] );
		int n = args.Length - 3;
		int cell = 32 * zoom, pad = 8, label = 16;
		int W = frames * (cell + pad) + pad + 90, H = n * (cell + label + pad) + pad;

		using ( Bitmap bmp = new Bitmap( W, H, PixelFormat.Format32bppArgb ) )
		using ( Graphics g = Graphics.FromImage( bmp ) )
		{
			g.Clear( Color.FromArgb( 255, 20, 20, 26 ) );
			g.InterpolationMode = System.Drawing.Drawing2D.InterpolationMode.NearestNeighbor;
			g.PixelOffsetMode = System.Drawing.Drawing2D.PixelOffsetMode.Half;
			g.TextRenderingHint = System.Drawing.Text.TextRenderingHint.SingleBitPerPixelGridFit;
			using ( Font f = new Font( "Consolas", 9f ) )
			using ( SolidBrush tb = new SolidBrush( Color.FromArgb( 255, 160, 160, 175 ) ) )
			{
				for ( int i = 0; i < n; i++ )
				{
					string spec = args[3 + i];
					string[] parts = spec.Split( '|' );
					string name = parts[0];
					string path = parts[1];
					int fs = int.Parse( parts[2] );
					int cy = pad + i * (cell + label + pad);
					g.DrawString( name, f, tb, 4, cy + cell / 2 );

					if ( !File.Exists( path ) ) { g.DrawString( "MISSING", f, Brushes.OrangeRed, 60, cy ); continue; }
					using ( Bitmap src = new Bitmap( new MemoryStream( File.ReadAllBytes( path ) ) ) )
					{
						int cols = src.Width / fs;
						int sc = 32 / fs;
						if ( sc < 1 ) sc = 1;
						for ( int k = 0; k < frames; k++ )
						{
							int sx = (k % cols) * fs, sy = (k / cols) * fs;
							if ( sy + fs > src.Height ) break;
							int cx = 92 + pad + k * (cell + pad);
							g.DrawImage( src, new Rectangle( cx, cy, fs * zoom * sc, fs * zoom * sc ), sx, sy, fs, fs, GraphicsUnit.Pixel );
							g.DrawRectangle( Pens.DimGray, cx - 1, cy - 1, fs * zoom * sc + 1, fs * zoom * sc + 1 );
						}
					}
				}
			}
			bmp.Save( outFile, ImageFormat.Png );
		}
		Console.WriteLine( "ok " + outFile );
	}
}

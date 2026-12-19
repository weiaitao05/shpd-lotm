using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;

// 网格放大预览，带序号，用于整表目检
// 用法: ContactSheet.exe <sheet> <fw> <fh> <zoom> <cols> <out> <start> <count>
class ContactSheet
{
	static void Main( string[] args )
	{
		string sheet = args[0];
		int fw = int.Parse( args[1] ), fh = int.Parse( args[2] );
		int zoom = int.Parse( args[3] );
		int cols = int.Parse( args[4] );
		string outFile = args[5];
		int start = int.Parse( args[6] ), count = int.Parse( args[7] );

		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( sheet ) ) )
		using ( Bitmap src = new Bitmap( ms ) )
		{
			int scols = src.Width / fw;
			int cw = fw * zoom, ch = fh * zoom, gap = 6, label = 13;
			int rows = (count + cols - 1) / cols;
			int W = cols * (cw + gap) + gap;
			int H = rows * (ch + label + gap) + gap;
			using ( Bitmap bmp = new Bitmap( W, H, PixelFormat.Format32bppArgb ) )
			using ( Graphics g = Graphics.FromImage( bmp ) )
			{
				g.Clear( Color.FromArgb( 255, 20, 20, 26 ) );
				g.InterpolationMode = System.Drawing.Drawing2D.InterpolationMode.NearestNeighbor;
				g.PixelOffsetMode = System.Drawing.Drawing2D.PixelOffsetMode.Half;
				g.TextRenderingHint = System.Drawing.Text.TextRenderingHint.SingleBitPerPixelGridFit;
				using ( Font f = new Font( "Consolas", 9f ) )
				using ( SolidBrush tb = new SolidBrush( Color.FromArgb( 255, 150, 150, 165 ) ) )
				{
					for ( int k = 0; k < count; k++ )
					{
						int f0 = start + k;
						int sx = (f0 % scols) * fw, sy = (f0 / scols) * fh;
						int cx = gap + (k % cols) * (cw + gap);
						int cy = gap + (k / cols) * (ch + label + gap);
						g.DrawImage( src, new Rectangle( cx, cy, cw, ch ), sx, sy, fw, fh, GraphicsUnit.Pixel );
						g.DrawRectangle( Pens.DimGray, cx - 1, cy - 1, cw + 1, ch + 1 );
						g.DrawString( f0.ToString(), f, tb, cx, cy + ch - 1 );
					}
				}
				bmp.Save( outFile, ImageFormat.Png );
			}
		}
		Console.WriteLine( "ok " + outFile );
	}
}

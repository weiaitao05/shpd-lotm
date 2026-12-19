using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;

// 放大查看某张图集里的指定帧，用于逐帧目检
// 用法: Zoom.exe <sheet> <fw> <fh> <zoom> <out> <idx,idx,...>
class Zoom
{
	static void Main( string[] args )
	{
		string sheet = args[0];
		int fw = int.Parse( args[1] );
		int fh = int.Parse( args[2] );
		int zoom = int.Parse( args[3] );
		string outFile = args[4];
		string[] idxs = args[5].Split( ',' );

		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( sheet ) ) )
		using ( Bitmap src = new Bitmap( ms ) )
		{
			int cols = src.Width / fw;
			int n = idxs.Length;
			int W = n * ( fw * zoom + 8 ) + 8;
			int H = fh * zoom + 16;
			using ( Bitmap bmp = new Bitmap( W, H, PixelFormat.Format32bppArgb ) )
			using ( Graphics g = Graphics.FromImage( bmp ) )
			{
				g.Clear( Color.FromArgb( 255, 18, 18, 22 ) );
				g.InterpolationMode = System.Drawing.Drawing2D.InterpolationMode.NearestNeighbor;
				g.PixelOffsetMode = System.Drawing.Drawing2D.PixelOffsetMode.Half;
				for ( int i = 0; i < n; i++ )
				{
					int f = int.Parse( idxs[i] );
					int sx = ( f % cols ) * fw;
					int sy = ( f / cols ) * fh;
					g.DrawImage( src, new Rectangle( 8 + i * ( fw * zoom + 8 ), 8, fw * zoom, fh * zoom ), sx, sy, fw, fh, GraphicsUnit.Pixel );
					g.DrawRectangle( Pens.DimGray, 8 + i * ( fw * zoom + 8 ) - 1, 7, fw * zoom + 1, fh * zoom + 1 );
				}
				bmp.Save( outFile, ImageFormat.Png );
			}
		}
		Console.WriteLine( "ok " + outFile );
	}
}

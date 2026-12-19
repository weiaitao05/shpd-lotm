using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;

// 从设定稿裁切指定区域并最近邻放大，用于目检取景。
// 用法: Cut.exe <src> <out> <x> <y> <w> <h> [zoom=3]
class Cut
{
	static void Main( string[] args )
	{
		string src = args[0], outFile = args[1];
		int x = int.Parse( args[2] ), y = int.Parse( args[3] );
		int w = int.Parse( args[4] ), h = int.Parse( args[5] );
		int zoom = args.Length > 6 ? int.Parse( args[6] ) : 3;

		Bitmap bmp;
		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( src ) ) )
			bmp = new Bitmap( ms );

		using ( bmp )
		using ( Bitmap o = new Bitmap( w * zoom, h * zoom ) )
		using ( Graphics g = Graphics.FromImage( o ) )
		{
			g.InterpolationMode = System.Drawing.Drawing2D.InterpolationMode.NearestNeighbor;
			g.PixelOffsetMode = System.Drawing.Drawing2D.PixelOffsetMode.Half;
			g.DrawImage( bmp, new Rectangle( 0, 0, o.Width, o.Height ), new Rectangle( x, y, w, h ), GraphicsUnit.Pixel );
			o.Save( outFile, ImageFormat.Png );
		}
		Console.WriteLine( "ok " + outFile );
	}
}

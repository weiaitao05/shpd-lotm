using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;

// 整数 2 倍放大整帧（不重排、不插值），用于把原生 1x 像素图放进 2x 密度图集。
// 用法: Up2x.exe <in.png> <out.png>
class Up2x
{
	static void Main( string[] args )
	{
		Bitmap bmp;
		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( args[0] ) ) )
			bmp = new Bitmap( ms );

		using ( bmp )
		using ( Bitmap o = new Bitmap( bmp.Width * 2, bmp.Height * 2, PixelFormat.Format32bppArgb ) )
		{
			for ( int y = 0; y < bmp.Height; y++ )
				for ( int x = 0; x < bmp.Width; x++ )
				{
					Color c = bmp.GetPixel( x, y );
					if ( c.A <= 8 ) continue;
					o.SetPixel( x * 2, y * 2, c );
					o.SetPixel( x * 2 + 1, y * 2, c );
					o.SetPixel( x * 2, y * 2 + 1, c );
					o.SetPixel( x * 2 + 1, y * 2 + 1, c );
				}
			o.Save( args[1], ImageFormat.Png );
		}
		Console.WriteLine( "ok " + args[1] );
	}
}

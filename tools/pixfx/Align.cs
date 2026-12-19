using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;

// 把一帧像素图在画布内重新对齐：内容底边贴到画布底部（留 pad 像素），可选水平居中。
// 逐像素搬运，避免 GDI+ 缩放插值产生伪影。
// 用法: Align.exe <in.png> <out.png> <fw> <fh> [bottomPad=1] [centerX=1]
class Align
{
	static void Main( string[] args )
	{
		string src = args[0], dst = args[1];
		int fw = int.Parse( args[2] ), fh = int.Parse( args[3] );
		int pad = args.Length > 4 ? int.Parse( args[4] ) : 1;
		bool centerX = args.Length <= 5 || args[5] != "0";

		Bitmap bmp;
		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( src ) ) )
			bmp = new Bitmap( ms );

		using ( bmp )
		{
			int x0 = int.MaxValue, y0 = int.MaxValue, x1 = -1, y1 = -1;
			for ( int y = 0; y < bmp.Height; y++ )
				for ( int x = 0; x < bmp.Width; x++ )
					if ( bmp.GetPixel( x, y ).A > 8 )
					{
						if ( x < x0 ) x0 = x;
						if ( x > x1 ) x1 = x;
						if ( y < y0 ) y0 = y;
						if ( y > y1 ) y1 = y;
					}

			using ( Bitmap o = new Bitmap( fw, fh, PixelFormat.Format32bppArgb ) )
			{
				if ( x1 >= 0 )
				{
					int dx = centerX ? ( fw - (x1 - x0 + 1) ) / 2 - x0 : 0;
					int dy = ( fh - pad - 1 ) - y1;
					for ( int y = 0; y < bmp.Height; y++ )
						for ( int x = 0; x < bmp.Width; x++ )
						{
							Color c = bmp.GetPixel( x, y );
							if ( c.A <= 8 ) continue;
							int nx = x + dx, ny = y + dy;
							if ( nx < 0 || ny < 0 || nx >= fw || ny >= fh ) continue;
							o.SetPixel( nx, ny, c );
						}
				}
				o.Save( dst, ImageFormat.Png );
			}
		}
		Console.WriteLine( "ok " + dst );
	}
}

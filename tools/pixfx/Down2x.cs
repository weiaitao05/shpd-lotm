using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;

// 把 2x 密度图集折成 1x，用于按“玩家实际看到的像素”预览。
// 用法: Down2x.exe <sheet.png> <fw> <fh> <cols> <rows> <out.png>
class Down2x
{
	static void Main( string[] args )
	{
		Bitmap bmp;
		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( args[0] ) ) )
			bmp = new Bitmap( ms );

		int fw = int.Parse( args[1] ), fh = int.Parse( args[2] );
		int cols = int.Parse( args[3] ), rows = int.Parse( args[4] );
		int hw = fw / 2, hh = fh / 2;

		using ( bmp )
		using ( Bitmap o = new Bitmap( hw * cols, hh * rows, PixelFormat.Format32bppArgb ) )
		{
			for ( int r = 0; r < rows; r++ )
				for ( int c = 0; c < cols; c++ )
					for ( int y = 0; y < hh; y++ )
						for ( int x = 0; x < hw; x++ )
						{
							Color s = bmp.GetPixel( c * fw + x * 2, r * fh + y * 2 );
							if ( s.A > 8 ) o.SetPixel( c * hw + x, r * hh + y, s );
						}
			o.Save( args[5], ImageFormat.Png );
		}
		Console.WriteLine( "ok " + args[5] );
	}
}

using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;

// 对一帧做最近邻缩放 + 底边居中重排：用于把偏瘦/偏小的生物拉宽、压扁或放大。
// 用法: Scale.exe <in.png> <out.png> <fw> <fh> <sx%> <sy%> [bottomPad=1]
class Scale
{
	static void Main( string[] args )
	{
		string src = args[0], dst = args[1];
		int fw = int.Parse( args[2] ), fh = int.Parse( args[3] );
		int sx = int.Parse( args[4] ), sy = int.Parse( args[5] );
		int pad = args.Length > 6 ? int.Parse( args[6] ) : 1;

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
					int bw = x1 - x0 + 1, bh = y1 - y0 + 1;
					int nw = Math.Max( 1, (int)Math.Round( bw * sx / 100.0 ) );
					int nh = Math.Max( 1, (int)Math.Round( bh * sy / 100.0 ) );
					int ox = (fw - nw) / 2;
					int oy = (fh - pad - 1) - nh + 1;
					for ( int dy = 0; dy < nh; dy++ )
					{
						int py = oy + dy;
						if ( py < 0 || py >= fh ) continue;
						int sy0 = y0 + (int)((long)dy * bh / nh);
						for ( int dx = 0; dx < nw; dx++ )
						{
							int px = ox + dx;
							if ( px < 0 || px >= fw ) continue;
							int sx0 = x0 + (int)((long)dx * bw / nw);
							Color c = bmp.GetPixel( sx0, sy0 );
							if ( c.A > 8 ) o.SetPixel( px, py, c );
						}
					}
				}
				o.Save( dst, ImageFormat.Png );
			}
		}
		Console.WriteLine( "ok " + dst );
	}
}

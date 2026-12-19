using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;

// 把一张张 32x30 的帧图直接贴进图集的指定槽位。
// 用法: SheetPut.exe <sheet.png> <fw> <fh> <slot> <src.png> [slot src.png ...]
class SheetPut
{
	static void Main( string[] args )
	{
		string sheet = args[0];
		int fw = int.Parse( args[1] );
		int fh = int.Parse( args[2] );

		Bitmap dst;
		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( sheet ) ) )
		{
			dst = new Bitmap( ms );
		}

		using ( dst )
		{
			int cols = dst.Width / fw;
			for ( int i = 3; i + 1 < args.Length; i += 2 )
			{
				int slot = int.Parse( args[i] );
				string path = args[i + 1];
				float sq = 1f;
				int star = path.LastIndexOf( '*' );
				if ( star > 0 )
				{
					sq = float.Parse( path.Substring( star + 1 ), System.Globalization.CultureInfo.InvariantCulture );
					path = path.Substring( 0, star );
				}
				Bitmap src;
				using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( path ) ) )
				{
					src = new Bitmap( ms );
				}
				int sx = ( slot % cols ) * fw;
				int sy = ( slot / cols ) * fh;
				if ( sx + fw > dst.Width || sy + fh > dst.Height )
				{
					Console.WriteLine( "slot " + slot + " out of bounds" );
					src.Dispose();
					continue;
				}
				using ( src )
				{
					for ( int y = 0; y < fh; y++ )
						for ( int x = 0; x < fw; x++ )
							dst.SetPixel( sx + x, sy + y, Color.Transparent );
					using ( Graphics g = Graphics.FromImage( dst ) )
					{
						g.CompositingMode = System.Drawing.Drawing2D.CompositingMode.SourceOver;
						int dh = (int)Math.Round( fh * sq );
						g.DrawImage( src, new Rectangle( sx, sy + ( fh - dh ), fw, dh ), 0, 0, src.Width, src.Height, GraphicsUnit.Pixel );
					}
				}
			}
			dst.Save( sheet, ImageFormat.Png );
		}
		Console.WriteLine( "ok " + sheet );
	}
}

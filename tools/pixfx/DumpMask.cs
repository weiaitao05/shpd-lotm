using System;
using System.Drawing;
using System.IO;

// 把图集某一帧的 2x 像素降采样成 1x 蒙版文本
// 用法: DumpMask.exe <sheet.png> <fw2x> <fh2x> <slot> <count>
class DumpMask
{
	static void Main( string[] args )
	{
		string path = args[0];
		int fw = int.Parse( args[1] ), fh = int.Parse( args[2] );
		int slot = int.Parse( args[3] ), count = int.Parse( args[4] );
		using ( Bitmap src = new Bitmap( new MemoryStream( File.ReadAllBytes( path ) ) ) )
		{
			int cols = src.Width / fw;
			int ow = fw / 2, oh = fh / 2;
			for ( int s = slot; s < slot + count; s++ )
			{
				int bx = (s % cols) * fw, by = (s / cols) * fh;
				Console.WriteLine( "pose f" + s );
				for ( int y = 0; y < oh; y++ )
				{
					string line = "";
					for ( int x = 0; x < ow; x++ )
					{
						bool a = false;
						for ( int dy = 0; dy < 2; dy++ )
							for ( int dx = 0; dx < 2; dx++ )
								if ( src.GetPixel( bx + x * 2 + dx, by + y * 2 + dy ).A > 40 ) a = true;
						line += a ? '#' : '.';
					}
					Console.WriteLine( line );
				}
				Console.WriteLine( "end" );
			}
		}
	}
}

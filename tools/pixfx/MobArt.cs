using System;
using System.Collections.Generic;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;
using System.Text;

// 把文本像素画（ASCII + 调色板）写入精灵图集指定帧槽位，并导出放大预览。
// 用法: MobArt.exe <sheet.png> <fw> <fh> <art.txt> <preview.png> [zoom]
class MobArt
{
	static Dictionary<char, Color> pal = new Dictionary<char, Color>();
	static Dictionary<string, string[]> poses = new Dictionary<string, string[]>();
	static List<KeyValuePair<int, string>> slots = new List<KeyValuePair<int, string>>();

	static void Main( string[] args )
	{
		string sheet = args[0];
		int fw = int.Parse( args[1] );
		int fh = int.Parse( args[2] );
		string artFile = args[3];
		string preview = args.Length > 4 ? args[4] : null;
		int zoom = args.Length > 5 ? int.Parse( args[5] ) : 8;

		ParseArt( File.ReadAllLines( artFile, Encoding.UTF8 ), fw, fh );

		Bitmap src;
		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( sheet ) ) )
		{
			src = new Bitmap( ms );
		}

		int cols = src.Width / fw;

		using ( src )
		{
			foreach ( KeyValuePair<int, string> kv in slots )
			{
				int slot = kv.Key;
				string poseName = kv.Value;
				int dy = 0;
				int dx = 0;
				float scy = 1f;
				int cut = poseName.IndexOf( ':' );
				if ( cut > 0 )
				{
					string opt = poseName.Substring( cut + 1 );
					poseName = poseName.Substring( 0, cut );
					foreach ( string o in opt.Split( ',' ) )
					{
						if ( o.StartsWith( "dy=" ) ) dy = int.Parse( o.Substring( 3 ) );
						if ( o.StartsWith( "dx=" ) ) dx = int.Parse( o.Substring( 3 ) );
						if ( o.StartsWith( "sy=" ) ) scy = float.Parse( o.Substring( 3 ), System.Globalization.CultureInfo.InvariantCulture );
					}
				}
				if ( !poses.ContainsKey( poseName ) )
				{
					Console.WriteLine( "missing pose " + poseName );
					continue;
				}
				string[] pose = poses[poseName];
				int sx = ( slot % cols ) * fw;
				int sy = ( slot / cols ) * fh;
				if ( sy + fh > src.Height )
				{
					Console.WriteLine( "slot " + slot + " out of sheet bounds" );
					continue;
				}
				for ( int y = 0; y < fh; y++ )
					for ( int x = 0; x < fw; x++ )
						src.SetPixel( sx + x, sy + y, Color.Transparent );

				for ( int y = 0; y < pose.Length && y < fh; y++ )
				{
					string row = pose[y];
					//scy 小于 1 时把整只怪压扁并贴住地面，用来做死亡/塌陷
					int ty = (int)( y * scy ) + (int)( ( 1f - scy ) * ( fh - 1 ) ) + dy;
					if ( ty < 0 || ty >= fh ) continue;
					for ( int x = 0; x < row.Length && x < fw; x++ )
					{
						char c = row[x];
						if ( c == '.' || c == ' ' ) continue;
						int tx = x + dx;
						if ( tx < 0 || tx >= fw ) continue;
						Color col;
						if ( !pal.TryGetValue( c, out col ) )
						{
							Console.WriteLine( "unknown palette char '" + c + "' in " + poseName );
							continue;
						}
						src.SetPixel( sx + tx, sy + ty, col );
					}
				}
			}

			src.Save( sheet, ImageFormat.Png );

			if ( preview != null )
			{
				int n = slots.Count;
				int W = n * ( fw * zoom + 8 ) + 8;
				int H = fh * zoom + 16;
				using ( Bitmap outb = new Bitmap( W, H, PixelFormat.Format32bppArgb ) )
				using ( Graphics g = Graphics.FromImage( outb ) )
				{
					g.Clear( Color.FromArgb( 255, 18, 18, 22 ) );
					g.InterpolationMode = System.Drawing.Drawing2D.InterpolationMode.NearestNeighbor;
					g.PixelOffsetMode = System.Drawing.Drawing2D.PixelOffsetMode.Half;
					for ( int i = 0; i < n; i++ )
					{
						int slot = slots[i].Key;
						int sx = ( slot % cols ) * fw;
						int sy = ( slot / cols ) * fh;
						g.DrawImage( src, new Rectangle( 8 + i * ( fw * zoom + 8 ), 8, fw * zoom, fh * zoom ), sx, sy, fw, fh, GraphicsUnit.Pixel );
						g.DrawRectangle( Pens.DimGray, 8 + i * ( fw * zoom + 8 ) - 1, 7, fw * zoom + 1, fh * zoom + 1 );
					}
					outb.Save( preview, ImageFormat.Png );
				}
			}
		}

		Console.WriteLine( "ok " + sheet );
	}

	static void ParseArt( string[] lines, int fw, int fh )
	{
		string pose = null;
		List<string> buf = new List<string>();
		foreach ( string raw in lines )
		{
			string line = raw.TrimEnd();
			if ( line.StartsWith( "#" ) || line.Trim().Length == 0 ) continue;

			if ( line.StartsWith( "palette " ) )
			{
				foreach ( string token in line.Substring( 8 ).Split( ' ' ) )
				{
					if ( token.Length < 3 ) continue;
					char c = token[0];
					int hex = Convert.ToInt32( token.Substring( 2 ), 16 );
					pal[c] = Color.FromArgb( 255, ( hex >> 16 ) & 0xFF, ( hex >> 8 ) & 0xFF, hex & 0xFF );
				}
				continue;
			}
			if ( line.StartsWith( "pose " ) )
			{
				pose = line.Substring( 5 ).Trim();
				buf = new List<string>();
				continue;
			}
			if ( line.StartsWith( "end" ) )
			{
				if ( pose != null ) poses[pose] = buf.ToArray();
				pose = null;
				continue;
			}
			if ( line.StartsWith( "slot " ) )
			{
				// slot <index> <pose>
				string[] p = line.Split( new char[]{ ' ' }, StringSplitOptions.RemoveEmptyEntries );
				slots.Add( new KeyValuePair<int, string>( int.Parse( p[1] ), p[2] ) );
				continue;
			}
			if ( pose != null )
			{
				buf.Add( line );
				if ( line.Length > fw )
					Console.WriteLine( "WARN pose " + pose + " row too wide (" + line.Length + " > " + fw + "): " + line );
				if ( buf.Count > fh )
					Console.WriteLine( "WARN pose " + pose + " too tall" );
			}
		}
	}
}

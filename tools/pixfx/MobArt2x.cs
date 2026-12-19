using System;
using System.Collections.Generic;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;
using System.Text;

// 把“原生 1x”文本像素画写入 2x 图集：每个字符画成 2x2 实心块，保证 0.5 渲染后无损。
// 用法: MobArt2x.exe <sheet.png> <fw2x> <fh2x> <art.txt> [preview.png] [zoom]
class MobArt2x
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

		int fw1 = fw / 2, fh1 = fh / 2;
		ParseArt( File.ReadAllLines( artFile, Encoding.UTF8 ) );

		Bitmap src;
		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( sheet ) ) )
			src = new Bitmap( ms );

		int cols = src.Width / fw;

		using ( src )
		{
			foreach ( KeyValuePair<int, string> kv in slots )
			{
				int slot = kv.Key;
				string poseName = kv.Value;
				int dy = 0, dx = 0;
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

				for ( int y = 0; y < fh; y++ )
					for ( int x = 0; x < fw; x++ )
						src.SetPixel( sx + x, sy + y, Color.Transparent );

				for ( int y = 0; y < pose.Length && y < fh1; y++ )
				{
					string row = pose[y];
					int ty = (int)Math.Round( y * scy + ( 1f - scy ) * ( fh1 - 1 ) ) + dy;
					if ( ty < 0 || ty >= fh1 ) continue;
					for ( int x = 0; x < row.Length && x < fw1; x++ )
					{
						char c = row[x];
						if ( c == '.' || c == ' ' ) continue;
						int tx = x + dx;
						if ( tx < 0 || tx >= fw1 ) continue;
						Color col;
						if ( !pal.TryGetValue( c, out col ) )
						{
							Console.WriteLine( "unknown palette char '" + c + "' in " + poseName );
							continue;
						}
						for ( int oy = 0; oy < 2; oy++ )
							for ( int ox = 0; ox < 2; ox++ )
								src.SetPixel( sx + tx * 2 + ox, sy + ty * 2 + oy, col );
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

	static void ParseArt( string[] lines )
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
				string[] p = line.Split( new char[] { ' ' }, StringSplitOptions.RemoveEmptyEntries );
				slots.Add( new KeyValuePair<int, string>( int.Parse( p[1] ), p[2] ) );
				continue;
			}
			if ( pose != null )
			{
				buf.Add( line );
				if ( line.Length > 12 ) Console.WriteLine( "WARN pose " + pose + " row too wide: " + line );
				if ( buf.Count > 15 ) Console.WriteLine( "WARN pose " + pose + " too tall" );
			}
		}
	}
}

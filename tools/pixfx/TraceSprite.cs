using System;
using System.Collections.Generic;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;

// 从三视图/设定稿里裁出某一视图，量化成指定尺寸的像素精灵。
// 用法: TraceSprite.exe <concept.png> <out.png> <x> <y> <w> <h> <fw> <fh> <palette> [preview.png] [zoom]
// palette 形如 "K=101116,f=474E5E,..."
class TraceSprite
{
	static void Main( string[] args )
	{
		string src = args[0];
		string outFile = args[1];
		int cx = int.Parse( args[2] ), cy = int.Parse( args[3] );
		int cw = int.Parse( args[4] ), ch = int.Parse( args[5] );
		int fw = int.Parse( args[6] ), fh = int.Parse( args[7] );
		string[] palDef = args[8].Split( ',' );
		string preview = args.Length > 9 ? args[9] : null;
		int zoom = args.Length > 10 ? int.Parse( args[10] ) : 12;
		//覆盖率阈值：越高越干净，但细薄部分会丢失；默认 35%
		double cov = args.Length > 11 ? int.Parse( args[11] ) / 100.0 : 0.35;

		List<string> names = new List<string>();
		List<Color> cols = new List<Color>();
		foreach ( string d in palDef )
		{
			string[] kv = d.Split( '=' );
			int hex = Convert.ToInt32( kv[1], 16 );
			names.Add( kv[0] );
			cols.Add( Color.FromArgb( 255, ( hex >> 16 ) & 0xFF, ( hex >> 8 ) & 0xFF, hex & 0xFF ) );
		}

		Bitmap bmp;
		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( src ) ) )
		{
			bmp = new Bitmap( ms );
		}

		using ( bmp )
		{
			BG = SampleBg( bmp );
			//源图裁切范围夹紧
			cx = Math.Max( 0, Math.Min( bmp.Width - 1, cx ) );
			cy = Math.Max( 0, Math.Min( bmp.Height - 1, cy ) );
			cw = Math.Min( cw, bmp.Width - cx );
			ch = Math.Min( ch, bmp.Height - cy );

			//先找出裁切范围内的实际主体包围盒，再等比缩放贴合到目标帧，避免拉伸变形
			int bx0 = int.MaxValue, by0 = int.MaxValue, bx1 = -1, by1 = -1;
			for ( int yy = 0; yy < ch; yy++ )
			{
				for ( int xx = 0; xx < cw; xx++ )
				{
					Color c = bmp.GetPixel( cx + xx, cy + yy );
					if ( IsBackground( c ) ) continue;
					if ( xx < bx0 ) bx0 = xx;
					if ( yy < by0 ) by0 = yy;
					if ( xx > bx1 ) bx1 = xx;
					if ( yy > by1 ) by1 = yy;
				}
			}
			if ( bx1 < 0 ) { Console.WriteLine( "empty crop" ); return; }

			//以裁切框为统一基准等比缩放：同尺寸裁切框出来的多帧共用同一比例与基线，不会大小跳变
			int bw = cw;
			int bh = ch;
			double scale = Math.Min( (double)fw / bw, (double)fh / bh );
			double offX = ( fw - bw * scale ) / 2.0;
			double offY = fh - bh * scale;

			double sx = scale;
			double sy = scale;

			string[] art = new string[fh];
			using ( Bitmap o = new Bitmap( fw, fh, PixelFormat.Format32bppArgb ) )
			{
				for ( int y = 0; y < fh; y++ )
				{
					char[] row = new char[fw];
					for ( int x = 0; x < fw; x++ )
					{
						int x0 = (int)( ( x - offX ) / sx );
						int x1 = (int)( ( x + 1 - offX ) / sx );
						int y0 = (int)( ( y - offY ) / sy );
						int y1 = (int)( ( y + 1 - offY ) / sy );
						if ( x1 <= x0 ) x1 = x0 + 1;
						if ( y1 <= y0 ) y1 = y0 + 1;
						if ( x < offX - 0.5 || y < offY - 0.5 )
						{
							row[x] = '.';
							o.SetPixel( x, y, Color.Transparent );
							continue;
						}

						long r = 0, g = 0, b = 0;
						int solid = 0, total = 0;
						for ( int yy = y0; yy < y1; yy++ )
						{
							if ( yy < 0 || yy >= ch ) continue;
							for ( int xx = x0; xx < x1; xx++ )
							{
								if ( xx < 0 || xx >= cw ) continue;
								Color c = bmp.GetPixel( cx + xx, cy + yy );
								total++;
								if ( IsBackground( c ) ) continue;
								solid++;
								r += c.R; g += c.G; b += c.B;
							}
						}

						if ( total == 0 || solid < total * cov )
						{
							row[x] = '.';
							o.SetPixel( x, y, Color.Transparent );
							continue;
						}

						Color avg = Color.FromArgb( (int)( r / solid ), (int)( g / solid ), (int)( b / solid ) );
						int best = 0;
						double bestD = double.MaxValue;
						for ( int i = 0; i < cols.Count; i++ )
						{
							double dr = cols[i].R - avg.R, dg = cols[i].G - avg.G, db = cols[i].B - avg.B;
							//轻微偏向暗色，避免描摹结果发灰发白
							double d = dr * dr * 0.9 + dg * dg * 1.15 + db * db * 0.8;
							if ( d < bestD ) { bestD = d; best = i; }
						}
						row[x] = names[best][0];
						o.SetPixel( x, y, cols[best] );
					}
					art[y] = new string( row );
				}

				//去掉零星噪点：只保留 4 连通的最大块
				bool[,] seen = new bool[fw, fh];
				List<List<Point>> comps = new List<List<Point>>();
				for ( int y = 0; y < fh; y++ )
					for ( int x = 0; x < fw; x++ )
					{
						if ( seen[x, y] || o.GetPixel( x, y ).A == 0 ) continue;
						List<Point> comp = new List<Point>();
						Queue<Point> qq = new Queue<Point>();
						qq.Enqueue( new Point( x, y ) );
						seen[x, y] = true;
						while ( qq.Count > 0 )
						{
							Point p = qq.Dequeue();
							comp.Add( p );
							int[] dxs = { 1, -1, 0, 0 };
							int[] dys = { 0, 0, 1, -1 };
							for ( int k = 0; k < 4; k++ )
							{
								int nx = p.X + dxs[k], ny = p.Y + dys[k];
								if ( nx < 0 || ny < 0 || nx >= fw || ny >= fh ) continue;
								if ( seen[nx, ny] || o.GetPixel( nx, ny ).A == 0 ) continue;
								seen[nx, ny] = true;
								qq.Enqueue( new Point( nx, ny ) );
							}
						}
						comps.Add( comp );
					}
				if ( comps.Count > 1 )
				{
					int biggest = 0;
					for ( int i = 1; i < comps.Count; i++ )
						if ( comps[i].Count > comps[biggest].Count ) biggest = i;
					for ( int i = 0; i < comps.Count; i++ )
					{
						if ( i == biggest || comps[i].Count >= 14 ) continue;
						foreach ( Point p in comps[i] ) o.SetPixel( p.X, p.Y, Color.Transparent );
					}
				}

				//填掉身体内部被阴影/烟雾误判出来的空洞
				bool[,] outside = new bool[fw, fh];
				Queue<Point> q = new Queue<Point>();
				for ( int x = 0; x < fw; x++ ) { q.Enqueue( new Point( x, 0 ) ); q.Enqueue( new Point( x, fh - 1 ) ); }
				for ( int y = 0; y < fh; y++ ) { q.Enqueue( new Point( 0, y ) ); q.Enqueue( new Point( fw - 1, y ) ); }
				while ( q.Count > 0 )
				{
					Point p = q.Dequeue();
					if ( p.X < 0 || p.Y < 0 || p.X >= fw || p.Y >= fh ) continue;
					if ( outside[p.X, p.Y] ) continue;
					if ( o.GetPixel( p.X, p.Y ).A != 0 ) continue;
					outside[p.X, p.Y] = true;
					q.Enqueue( new Point( p.X + 1, p.Y ) );
					q.Enqueue( new Point( p.X - 1, p.Y ) );
					q.Enqueue( new Point( p.X, p.Y + 1 ) );
					q.Enqueue( new Point( p.X, p.Y - 1 ) );
				}
				for ( int y = 0; y < fh; y++ )
				{
					for ( int x = 0; x < fw; x++ )
					{
						if ( o.GetPixel( x, y ).A != 0 || outside[x, y] ) continue;
						Dictionary<int, int> votes = new Dictionary<int, int>();
						for ( int dy = -1; dy <= 1; dy++ )
							for ( int dx = -1; dx <= 1; dx++ )
							{
								int nx = x + dx, ny = y + dy;
								if ( nx < 0 || ny < 0 || nx >= fw || ny >= fh ) continue;
								Color nc = o.GetPixel( nx, ny );
								if ( nc.A == 0 ) continue;
								int key = nc.ToArgb();
								votes[key] = votes.ContainsKey( key ) ? votes[key] + 1 : 1;
							}
						if ( votes.Count == 0 ) continue;
						int bestKey = -1, bestVotes = -1;
						foreach ( KeyValuePair<int, int> kv in votes )
							if ( kv.Value > bestVotes ) { bestVotes = kv.Value; bestKey = kv.Key; }
						o.SetPixel( x, y, Color.FromArgb( bestKey ) );
					}
				}

				//包一圈深色描边，像素画靠硬边立住形体
				Color outline = cols[0];
				Bitmap edge = new Bitmap( o );
				for ( int y = 0; y < fh; y++ )
				{
					for ( int x = 0; x < fw; x++ )
					{
						if ( o.GetPixel( x, y ).A != 0 ) continue;
						bool near = false;
						for ( int dy = -1; dy <= 1 && !near; dy++ )
							for ( int dx = -1; dx <= 1; dx++ )
							{
								int nx = x + dx, ny = y + dy;
								if ( nx < 0 || ny < 0 || nx >= fw || ny >= fh ) continue;
								if ( edge.GetPixel( nx, ny ).A != 0 ) { near = true; break; }
							}
						if ( near ) o.SetPixel( x, y, outline );
					}
				}
				edge.Dispose();

				o.Save( outFile, ImageFormat.Png );

				if ( preview != null )
				{
					using ( Bitmap p = new Bitmap( fw * zoom + 16, fh * zoom + 16, PixelFormat.Format32bppArgb ) )
					using ( Graphics gr = Graphics.FromImage( p ) )
					{
						gr.Clear( Color.FromArgb( 255, 18, 18, 22 ) );
						gr.InterpolationMode = System.Drawing.Drawing2D.InterpolationMode.NearestNeighbor;
						gr.PixelOffsetMode = System.Drawing.Drawing2D.PixelOffsetMode.Half;
						gr.DrawImage( o, new Rectangle( 8, 8, fw * zoom, fh * zoom ) );
						p.Save( preview, ImageFormat.Png );
					}
				}
			}

			Console.WriteLine( "ok " + outFile );
			foreach ( string row in art ) Console.WriteLine( row );
		}
	}

	static Color BG = Color.FromArgb( 255, 255, 255 );

	static bool IsBackground( Color c )
	{
		//按四角采样出的底色做键控：雾气的浅灰是主体，不能当背景吃掉
		if ( Math.Abs( c.R - BG.R ) <= 13 && Math.Abs( c.G - BG.G ) <= 13 && Math.Abs( c.B - BG.B ) <= 13 ) return true;
		return false;
	}

	static Color SampleBg( Bitmap bmp )
	{
		int[] xs = { 2, bmp.Width - 3 };
		int[] ys = { 2, bmp.Height - 3 };
		long r = 0, g = 0, b = 0;
		foreach ( int x in xs ) foreach ( int y in ys )
		{
			Color c = bmp.GetPixel( x, y );
			r += c.R; g += c.G; b += c.B;
		}
		return Color.FromArgb( 255, (int)( r / 4 ), (int)( g / 4 ), (int)( b / 4 ) );
	}
}

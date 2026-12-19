using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;

// 32px 原生手绘老鼠：按“形体+光照+轮廓+毛发”逐像素生成 15 帧，写回 rat.png
// 帧序与 RatSprite 一致：0,1 待机 / 2-5 攻击 / 6-10 奔跑 / 11-14 死亡
class RatArt
{
	const int FW = 32;
	const int FH = 30;

	// 调色板（ARGB）
	static readonly uint[] PAL = new uint[] {
		0x00000000, // 0 透明
		0xFF1A120E, // 1 轮廓
		0xFF2B1E15, // 2 深暗部
		0xFF3E2E22, // 3 暗部
		0xFF5C4534, // 4 中间色
		0xFF7A5F47, // 5 亮部
		0xFF9A7E60, // 6 高光
		0xFFB89C79, // 7 腹部
		0xFFCBB08A, // 8 腹部高光
		0xFFC98B7A, // 9 鼻/肉粉
		0xFFF0C63C, // 10 眼黄
		0xFFF2ECDF, // 11 牙/眼白
		0xFFD8CFBF  // 12 胡须
	};

	// 每帧参数
	struct P
	{
		public float rot;      // 整只旋转（度）
		public float dx, dy;   // 整体位移
		public float sq;       // 纵向压缩
		public float bob;      // 身体起伏
		public float headDX, headDY;
		public float tailPh;   // 尾巴相位
		public float legPh;    // 腿部相位
		public float jaw;      // 张嘴
		public int eye;        // 0 正常 1 半闭 2 闭/X
	}

	static void Main( string[] args )
	{
		string sheet = args[0];
		string preview = args[1];

		P[] frames = BuildFrames();

		using ( MemoryStream ms = new MemoryStream( File.ReadAllBytes( sheet ) ) )
		using ( Bitmap bmp = new Bitmap( ms ) )
		{
			for ( int f = 0; f < frames.Length; f++ )
			{
				int col = f % ( bmp.Width / FW );
				int row = f / ( bmp.Width / FW );
				int ox = col * FW;
				int oy = row * FH;

				int[,] art = Render( frames[f] );
				for ( int y = 0; y < FH; y++ )
				{
					for ( int x = 0; x < FW; x++ )
					{
						bmp.SetPixel( ox + x, oy + y, Color.FromArgb( unchecked( (int)PAL[art[x, y]] ) ) );
					}
				}
			}
			bmp.Save( sheet, ImageFormat.Png );
		}

		MakePreview( frames, preview );
		Console.WriteLine( "ok " + sheet );
	}

	static P[] BuildFrames()
	{
		P[] f = new P[15];

		// 0,1 待机
		f[0] = new P(); f[0].eye = 0;
		f[1] = f[0]; f[1].bob = 1; f[1].tailPh = 0.45f; f[1].headDY = 0.6f; f[1].eye = 1;

		// 2-5 攻击：前冲、张口
		f[2] = f[0]; f[2].dx = 1; f[2].headDX = 1.5f; f[2].jaw = 1; f[2].tailPh = 0.7f; f[2].legPh = 1;
		f[3] = f[0]; f[3].dx = 2.5f; f[3].headDX = 3f; f[3].jaw = 2; f[3].tailPh = 0.9f; f[3].legPh = 2; f[3].sq = 0.96f;
		f[4] = f[0]; f[4].dx = 2f; f[4].headDX = 2.5f; f[4].jaw = 2; f[4].tailPh = 1.1f; f[4].legPh = 3;
		f[5] = f[0]; f[5].dx = 0.5f; f[5].headDX = 0.8f; f[5].jaw = 1; f[5].tailPh = 1.3f;

		// 6-10 奔跑：四足交替 + 起伏
		for ( int i = 0; i < 5; i++ )
		{
			f[6 + i] = f[0];
			f[6 + i].legPh = i;
			f[6 + i].bob = ( i == 2 ) ? 2 : ( i == 1 || i == 3 ? 1 : 0 );
			f[6 + i].tailPh = i * 0.5f;
			f[6 + i].headDY = 0.6f;
		}

		// 11-14 死亡：翻倒、压扁
		f[11] = f[0]; f[11].rot = -18; f[11].dy = 1; f[11].sq = 0.95f; f[11].eye = 2; f[11].tailPh = 1.6f;
		f[12] = f[0]; f[12].rot = -42; f[12].dy = 3; f[12].sq = 0.9f; f[12].eye = 2; f[12].legPh = 2; f[12].tailPh = 1.9f;
		f[13] = f[0]; f[13].rot = -66; f[13].dy = 5; f[13].sq = 0.85f; f[13].eye = 2; f[13].legPh = 3; f[13].tailPh = 2.2f;
		f[14] = f[0]; f[14].rot = -78; f[14].dy = 6; f[14].sq = 0.8f; f[14].eye = 2; f[14].legPh = 4; f[14].tailPh = 2.5f;
		return f;
	}

	static int[,] Render( P p )
	{
		int[,] buf = new int[FW, FH];

		double rad = p.rot * Math.PI / 180.0;
		float cos = (float)Math.Cos( rad ), sin = (float)Math.Sin( rad );
		float pcx = 16f, pcy = 23f;
		float sq = p.sq > 0.05f ? p.sq : 1f;

		for ( int y = 0; y < FH; y++ )
		{
			for ( int x = 0; x < FW; x++ )
			{
				// 反变换到“美术空间”
				float sx = x + 0.5f - pcx, sy = y + 0.5f - pcy;
				float rx = sx * cos + sy * sin;
				float ry = -sx * sin + sy * cos;
				rx /= 1f; ry *= sq;
				float ax = rx + pcx - p.dx;
				float ay = ry + pcy - p.dy;

				buf[x, y] = Sample( ax, ay, p );
			}
		}

		// 外轮廓
		int[,] outb = (int[,])buf.Clone();
		for ( int y = 0; y < FH; y++ )
		{
			for ( int x = 0; x < FW; x++ )
			{
				if ( buf[x, y] == 0 ) continue;
				bool edge = false;
				if ( x == 0 || y == 0 || x == FW - 1 || y == FH - 1 ) edge = true;
				else if ( buf[x - 1, y] == 0 || buf[x + 1, y] == 0 || buf[x, y - 1] == 0 || buf[x, y + 1] == 0 ) edge = true;
				if ( edge && buf[x, y] != 10 && buf[x, y] != 11 ) outb[x, y] = 1;
			}
		}
		return outb;
	}

	// 在美术空间里按层绘制，返回颜色索引
	static int Sample( float x, float y, P p )
	{
		float bodyCY = 21.2f - p.bob * 0.4f;
		float headCX = 25.2f + p.headDX;
		float headCY = 16.4f + p.headDY - p.bob * 0.35f;

		// 五官优先，避免被后面的图层盖住
		int face = Face( x, y, p, headCX, headCY );
		if ( face != 0 ) return face;

		// 尾巴（最靠后）
		int tail = TailColor( x, y, p );
		if ( tail != 0 ) return tail;

		// 远侧腿
		int far = LegColor( x, y, p, bodyCY, true );
		if ( far != 0 ) return far;

		// 耳朵：先画，随后被头部压住底部形成层次
		if ( EarIn( x, y, headCX - 2.7f, headCY - 4.1f, 2.0f ) ) return 9;
		if ( EarIn( x, y, headCX + 0.9f, headCY - 4.6f, 1.75f ) ) return ( (int)x % 3 == 0 ) ? 7 : 9;

		float nx, ny;
		if ( Norm( x, y, 12.9f, bodyCY + 0.9f, 4.9f, 4.3f, out nx, out ny ) ) return Fur( nx, ny, true );
		if ( Norm( x, y, 17.2f, bodyCY + 0.4f, 7.9f, 5.0f, out nx, out ny ) ) return Fur( nx, ny, true );
		if ( Norm( x, y, 21.2f, bodyCY + 0.9f, 4.2f, 4.2f, out nx, out ny ) ) return Fur( nx, ny, true );

		// 近侧腿
		int near = LegColor( x, y, p, bodyCY, false );
		if ( near != 0 ) return near;

		if ( Norm( x, y, headCX, headCY, 4.5f, 3.9f, out nx, out ny ) )
		{
			float sx, sy;
			if ( Norm( x, y, headCX + 3.1f, headCY + 1.5f, 3.0f, 1.9f, out sx, out sy ) )
			{
				if ( sy > 0.55f ) return 7;
				return ( sy < -0.4f ) ? 5 : 4;
			}
			return Fur( nx, ny, false );
		}

		if ( Wisker( x, y, headCX, headCY ) ) return 12;

		return 0;
	}

	// 眼、鼻、牙
	static int Face( float x, float y, P p, float hcx, float hcy )
	{
		float ex = x - ( hcx + 1.4f ), ey = y - ( hcy - 0.8f );
		float ed = ex * ex + ey * ey;
		if ( p.eye == 2 )
		{
			if ( Math.Abs( Math.Abs( ex ) - Math.Abs( ey ) ) < 0.75f && Math.Abs( ex ) < 1.6f ) return 2;
		}
		else if ( ed <= 2.0f )
		{
			if ( p.eye == 1 ) return ( ey > 0.2f ) ? 3 : 10;
			if ( ed <= 0.55f ) return 2;
			if ( ex < -0.4f && ey < -0.4f ) return 11;
			return 10;
		}

		float nx = x - ( hcx + 5.6f ), ny = y - ( hcy + 1.7f );
		if ( nx * nx + ny * ny * 1.6f <= 1.1f ) return 9;

		float mx = x - ( hcx + 4.4f );
		float my = y - ( hcy + 2.6f );
		if ( p.jaw > 0 )
		{
			if ( Math.Abs( mx ) < 1.8f && my > 0 && my < 1.0f + p.jaw * 0.6f ) return 2;
			if ( Math.Abs( mx ) < 1.6f && my >= 1.0f + p.jaw * 0.5f && my < 2.0f + p.jaw * 0.5f ) return 11;
		}
		else if ( Math.Abs( mx ) < 1.5f && my > 0 && my < 1.4f ) return 11;

		return 0;
	}

	static bool Norm( float x, float y, float cx, float cy, float rx, float ry, out float nx, out float ny )
	{
		nx = ( x - cx ) / rx;
		ny = ( y - cy ) / ry;
		return nx * nx + ny * ny <= 1f;
	}

	static int Fur( float nx, float ny, bool allowBelly )
	{
		float t = -nx * 0.42f - ny * 0.9f;
		int c = Shade( t );
		if ( allowBelly )
		{
			if ( ny > 0.62f && Math.Abs( nx ) < 0.85f ) c = 7;
			if ( ny > 0.85f ) c = 8;
		}
		if ( ny < -0.45f && ( (int)( nx * 9f + ny * 7f ) & 3 ) == 0 ) c = 2;
		return c;
	}

	static bool EarIn( float x, float y, float cx, float cy, float r )
	{
		float dx = ( x - cx ) / r;
		float dy = ( y - cy ) / ( r * 1.15f );
		return dx * dx + dy * dy <= 1f;
	}

	static int TailColor( float x, float y, P p )
	{
		// 从身体左侧向后上方弯的三段折线
		float t0 = p.tailPh;
		PointF[] pts = new PointF[] {
			new PointF( 9.2f, 23.4f ),
			new PointF( 5.6f, 21.6f - t0 * 1.2f ),
			new PointF( 3.2f, 17.6f - t0 * 2.0f ),
			new PointF( 2.4f, 13.2f - t0 * 2.4f )
		};
		for ( int i = 0; i < pts.Length - 1; i++ )
		{
			float d = SegDist( x, y, pts[i], pts[i + 1] );
			float r = 1.5f - i * 0.2f;
			if ( d <= r ) return ( d > r - 0.6f ) ? 3 : 5;
		}
		return 0;
	}

	static int LegColor( float x, float y, P p, float bodyCY, bool far )
	{
		int i = (int)p.legPh;
		float[] farX = new float[] { 11.9f, 20.4f };
		float[] nearX = new float[] { 14.1f, 22.5f };
		float[] xs = far ? farX : nearX;

		for ( int k = 0; k < xs.Length; k++ )
		{
			int phase = far ? ( k == 0 ? 2 : 0 ) : ( k == 0 ? 1 : 3 );
			float lift = ( i % 4 == phase ) ? 1.8f : 0f;
			float lx = xs[k];
			float top = bodyCY + 1.6f;
			float bot = 28.4f - lift;
			if ( y > top && y < bot + 1.0f && Math.Abs( x - lx ) <= 1.55f )
			{
				if ( y > bot - 1.5f ) return 9;
				if ( far ) return 3;
				return ( x - lx ) < 0.4f ? 5 : 4;
			}
		}
		return 0;
	}

	static bool Wisker( float x, float y, float hcx, float hcy )
	{
		// 三根斜胡须
		for ( int k = -1; k <= 1; k++ )
		{
			float y0 = hcy + 1.4f + k * 0.9f;
			float x0 = hcx + 3.6f;
			float slope = -0.28f + k * 0.22f;
			if ( x > x0 && x < x0 + 5.2f )
			{
				float yy = y0 + ( x - x0 ) * slope;
				if ( Math.Abs( y - yy ) < 0.6f ) return true;
			}
		}
		return false;
	}

	static float SegDist( float px, float py, PointF a, PointF b )
	{
		float vx = b.X - a.X, vy = b.Y - a.Y;
		float wx = px - a.X, wy = py - a.Y;
		float len = vx * vx + vy * vy;
		float t = len == 0 ? 0 : ( wx * vx + wy * vy ) / len;
		if ( t < 0 ) t = 0; else if ( t > 1 ) t = 1;
		float dx = a.X + vx * t - px, dy = a.Y + vy * t - py;
		return (float)Math.Sqrt( dx * dx + dy * dy );
	}

	static int Shade( float t )
	{
		if ( t > 0.62f ) return 6;
		if ( t > 0.24f ) return 5;
		if ( t > -0.16f ) return 4;
		if ( t > -0.52f ) return 3;
		return 2;
	}

	static void MakePreview( P[] frames, string outFile )
	{
		int n = frames.Length;
		int dw = 48, dh = 45;          // 统一成游戏内 3 倍缩放时的屏上尺寸
		int W = n * ( dw + 6 ) + 20;
		int H = 2 * dh + 96;
		using ( Bitmap bmp = new Bitmap( W, H, PixelFormat.Format32bppArgb ) )
		using ( Graphics g = Graphics.FromImage( bmp ) )
		{
			g.Clear( Color.FromArgb( 255, 24, 24, 28 ) );
			g.InterpolationMode = System.Drawing.Drawing2D.InterpolationMode.NearestNeighbor;
			g.PixelOffsetMode = System.Drawing.Drawing2D.PixelOffsetMode.Half;

			string bak = "E:\\shpd-web\\tools\\pixfx\\backup16\\rat.png";
			using ( Bitmap old = new Bitmap( bak ) )
			using ( Bitmap now = new Bitmap( "E:\\shpd-web\\core\\src\\main\\assets\\sprites\\rat.png" ) )
			using ( Font f = new Font( "Microsoft YaHei", 9f ) )
			using ( SolidBrush br = new SolidBrush( Color.WhiteSmoke ) )
			{
				g.DrawString( "改造前：16px 素材（游戏内 3 倍缩放观感）", f, br, 10, 6 );
				g.DrawString( "改造后：32px 逐帧手绘（同样屏上尺寸）", f, br, 10, dh + 54 );
				for ( int i = 0; i < n; i++ )
				{
					int x = 10 + i * ( dw + 6 );
					g.DrawImage( old, new Rectangle( x, 24, dw, dh ), ( i % 16 ) * 16, ( i / 16 ) * 15, 16, 15, GraphicsUnit.Pixel );
					g.DrawImage( now, new Rectangle( x, dh + 72, dw, dh ), ( i % 16 ) * FW, ( i / 16 ) * FH, FW, FH, GraphicsUnit.Pixel );
				}
			}
			bmp.Save( outFile, ImageFormat.Png );
		}
	}
}

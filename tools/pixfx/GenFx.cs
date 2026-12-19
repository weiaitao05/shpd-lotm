// Pixel skill effect spritesheet generator for the six Mystery paths.
// Draws hard-edged, 4-tone pixel art frames and writes horizontal strips.
using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;

static class GenFx {

	const int SKILL_W = 48, SKILL_H = 48, SKILL_N = 6;
	const int HIT_W = 32, HIT_H = 32, HIT_N = 4;

	// ================= palette =================
	// 1 = deep, 2 = main, 3 = core, 4 = white, 5 = accent
	static Color[][] PAL = new Color[6][];

	static void InitPalette() {
		PAL[0] = new Color[]{
			Color.Empty,
			C(0x0B3C63), C(0x3FC8F0), C(0xEAFBFF), C(0xFFFFFF), C(0xB6F0FF) };
		PAL[1] = new Color[]{
			Color.Empty,
			C(0x2E1252), C(0xA96BFF), C(0xFFF3C8), C(0xFFFFFF), C(0x7FD8FF) };
		PAL[2] = new Color[]{
			Color.Empty,
			C(0x1A0A26), C(0x8B3BE0), C(0xEAD8FF), C(0xFFFFFF), C(0xFF3B6B) };
		PAL[3] = new Color[]{
			Color.Empty,
			C(0x0E332C), C(0x5FE0C0), C(0xCFFFE8), C(0xF2FFFB), C(0x9BFF9B) };
		PAL[4] = new Color[]{
			Color.Empty,
			C(0x22304A), C(0xD9C27A), C(0xFFFDF0), C(0xFFFFFF), C(0xFF4D5E) };
		PAL[5] = new Color[]{
			Color.Empty,
			C(0x5A2600), C(0xFFB347), C(0xFFF6DE), C(0xFFFFFF), C(0xFF7FB0) };
	}

	static Color C(int rgb) {
		return Color.FromArgb(255, (rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF);
	}

	// ================= raster helpers =================
	class Mask {
		public int W, H;
		public bool[] B;
		public Mask(int w, int h) { W = w; H = h; B = new bool[w * h]; }
		public void Clr() { Array.Clear(B, 0, B.Length); }
		public void Set(int x, int y) {
			if (x >= 0 && y >= 0 && x < W && y < H) B[y * W + x] = true;
		}
		public bool Has(int x, int y) {
			if (x < 0 || y < 0 || x >= W || y >= H) return false;
			return B[y * W + x];
		}
		public void Disc(double cx, double cy, double rx, double ry) {
			if (rx <= 0 || ry <= 0) return;
			int x0 = (int)Math.Floor(cx - rx), x1 = (int)Math.Ceiling(cx + rx);
			int y0 = (int)Math.Floor(cy - ry), y1 = (int)Math.Ceiling(cy + ry);
			for (int y = y0; y <= y1; y++)
				for (int x = x0; x <= x1; x++) {
					double dx = (x + 0.5 - cx) / rx, dy = (y + 0.5 - cy) / ry;
					if (dx * dx + dy * dy <= 1.0) Set(x, y);
				}
		}
		public void Line(double ax, double ay, double bx, double by, double t) {
			double len = Math.Sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay));
			int steps = (int)Math.Ceiling(len * 2) + 1;
			for (int i = 0; i <= steps; i++) {
				double k = (double)i / steps;
				Disc(ax + (bx - ax) * k, ay + (by - ay) * k, t * 0.5, t * 0.5);
			}
		}
		public void Arc(double cx, double cy, double rx, double ry, double a0, double a1, double t) {
			int steps = (int)Math.Ceiling(Math.Abs(a1 - a0) * Math.Max(rx, ry) * 2.5) + 2;
			for (int i = 0; i <= steps; i++) {
				double a = a0 + (a1 - a0) * i / steps;
				Disc(cx + Math.Cos(a) * rx, cy + Math.Sin(a) * ry, t * 0.5, t * 0.5);
			}
		}
		public void Rect(int x0, int y0, int x1, int y1) {
			for (int y = y0; y <= y1; y++)
				for (int x = x0; x <= x1; x++) Set(x, y);
		}
		public void Poly(double[] xs, double[] ys) {
			int n = xs.Length;
			for (int y = 0; y < H; y++) {
				double sy = y + 0.5;
				var list = new System.Collections.Generic.List<double>();
				for (int i = 0; i < n; i++) {
					int j = (i + 1) % n;
					double y0 = ys[i], y1 = ys[j];
					if ((y0 <= sy && y1 > sy) || (y1 <= sy && y0 > sy))
						list.Add(xs[i] + (sy - y0) / (y1 - y0) * (xs[j] - xs[i]));
				}
				list.Sort();
				for (int k = 0; k + 1 < list.Count; k += 2) {
					int xi = (int)Math.Ceiling(list[k] - 0.5);
					int xj = (int)Math.Floor(list[k + 1] - 0.5);
					for (int x = xi; x <= xj; x++) Set(x, y);
				}
			}
		}
		public void Add(Mask o) { for (int i = 0; i < B.Length; i++) if (o.B[i]) B[i] = true; }
		public void Sub(Mask o) { for (int i = 0; i < B.Length; i++) if (o.B[i]) B[i] = false; }
		public void And(Mask o) { for (int i = 0; i < B.Length; i++) if (!o.B[i]) B[i] = false; }
	}

	class Pix {
		public int W, H;
		public byte[] D;
		public Pix(int w, int h) { W = w; H = h; D = new byte[w * h]; }
		public void Clr() { Array.Clear(D, 0, D.Length); }
		public byte Get(int x, int y) {
			if (x < 0 || y < 0 || x >= W || y >= H) return 0;
			return D[y * W + x];
		}
		public void Set(int x, int y, byte c) {
			if (x >= 0 && y >= 0 && x < W && y < H) D[y * W + x] = c;
		}
		public void Blob(int x, int y, byte c, int s) {
			for (int j = 0; j < s; j++)
				for (int i = 0; i < s; i++) Set(x + i, y + j, c);
		}
		public void Stamp(Mask m, byte c) { for (int i = 0; i < D.Length; i++) if (m.B[i]) D[i] = c; }
		public void StampClip(Mask clip, Mask m, byte c) {
			for (int i = 0; i < D.Length; i++) if (m.B[i] && clip.B[i]) D[i] = c;
		}
		public void Erase(Mask m) { for (int i = 0; i < D.Length; i++) if (m.B[i]) D[i] = 0; }
		public void Shadow(Mask m, int dx, int dy, byte c) {
			for (int y = 0; y < H; y++)
				for (int x = 0; x < W; x++)
					if (m.B[y * W + x] && Get(x + dx, y + dy) == 0) Set(x + dx, y + dy, c);
		}
		// body fill with automatic top rim light and bottom shadow
		public void Fill(Mask m, byte body, byte top, byte bottom) {
			Stamp(m, body);
			for (int y = 0; y < H; y++)
				for (int x = 0; x < W; x++) {
					if (!m.B[y * W + x]) continue;
					if (!m.Has(x, y - 1)) Set(x, y, top);
					else if (!m.Has(x, y + 1)) Set(x, y, bottom);
				}
		}
		public void Ring(int cx, int cy, double rx, double ry, byte c, double phase) {
			int steps = (int)((rx + ry) * 4) + 12;
			for (int i = 0; i < steps; i++) {
				double a = phase + i * Math.PI * 2 / steps;
				Set((int)Math.Round(cx + Math.Cos(a) * rx), (int)Math.Round(cy + Math.Sin(a) * ry), c);
			}
		}
		public void Cross(int cx, int cy, int r, byte c) {
			for (int i = -r; i <= r; i++) { Set(cx + i, cy, c); Set(cx, cy + i, c); }
		}
		public void Bezier(double x0, double y0, double cx, double cy, double x1, double y1,
						   double upTo, double thick, byte c) {
			int steps = 60;
			Mask m = new Mask(W, H);
			for (int i = 0; i <= steps; i++) {
				double k = (double)i / steps * upTo;
				double u = 1 - k;
				double x = u * u * x0 + 2 * u * k * cx + k * k * x1;
				double y = u * u * y0 + 2 * u * k * cy + k * k * y1;
				m.Disc(x, y, thick * 0.5, thick * 0.5);
			}
			Stamp(m, c);
		}
	}

	static double Clamp(double v) { return v < 0 ? 0 : (v > 1 ? 1 : v); }
	static double Clamp01(double v) { return v < 0 ? 0 : (v > 1 ? 1 : v); }
	static double Smooth(double v) { v = Clamp01(v); return v * v * (3 - 2 * v); }

	// 粗细渐变的弧，用来画浪脊、翼骨、爪痕
	static void ArcTaper(Mask m, double cx, double cy, double rx, double ry,
						 double a0, double a1, double w0, double w1) {
		int steps = (int)(Math.Abs(a1 - a0) * Math.Max(rx, ry) * 3) + 8;
		for (int i = 0; i <= steps; i++) {
			double u = (double)i / steps;
			double a = a0 + (a1 - a0) * u;
			double w = w0 + (w1 - w0) * u;
			m.Disc(cx + Math.Cos(a) * rx, cy + Math.Sin(a) * ry, w * 0.5, w * 0.5);
		}
	}

	// 沿轮廓补一圈深色描边，像素画的形体靠这一圈立住
	static void Edge(Pix p, Mask m, byte c) {
		for (int y = 0; y < p.H; y++)
			for (int x = 0; x < p.W; x++) {
				if (p.Get(x, y) != 0) continue;
				if (m.Has(x - 1, y) || m.Has(x + 1, y) || m.Has(x, y - 1) || m.Has(x, y + 1))
					p.Set(x, y, c);
			}
	}

	// 逐帧打碎：amount 越大，越多的像素被挖空
	static void Dissolve(Pix p, int f, int salt, double amount) {
		for (int y = 0; y < p.H; y++)
			for (int x = 0; x < p.W; x++) {
				if (p.D[y * p.W + x] == 0) continue;
				if (Hash(x, y, f, salt) < amount) p.D[y * p.W + x] = 0;
			}
	}

	// 一根菱形星芒
	static void StarArm(Pix p, int cx, int cy, double ang, double len, double wide, byte c) {
		Mask m = new Mask(p.W, p.H);
		for (int i = 0; i <= (int)len; i++) {
			double k = i / len;
			double w = wide * (1 - k) * (1 - k) + 0.7;
			m.Disc(cx + Math.Cos(ang) * i, cy + Math.Sin(ang) * i, w * 0.5, w * 0.5);
		}
		p.Stamp(m, c);
	}

	static double Hash(int x, int y, int f, int salt) {
		unchecked {
			int h = x * 73856093 ^ y * 19349663 ^ f * 83492791 ^ salt * (int)2654435761u;
			h ^= h >> 13; h *= 0x5bd1e995; h ^= h >> 15;
			return (double)(h & 0x7fffffff) / 0x7fffffff;
		}
	}

	// ================= TIDE: 怒涛 =================
	static void TideSkill(Pix p, int f) {
		double rise = Smooth((f - 1) / 6.0);
		double fall = Clamp01((f - 8) / 3.0);
		int baseY = 47;

		// 水面
		for (int x = 4; x <= 60; x++) {
			int y = baseY + (int)Math.Round(Math.Sin(x * 0.32 + f * 0.55) * 0.8);
			p.Set(x, y, 1);
			if ((x + f) % 6 == 0) p.Set(x, y - 1, 2);
		}

		if (f >= 1 && f <= 11) {
			double cx = 33;
			double cy = 57;
			double rx = 16 + 7 * rise - 2 * fall;
			double ry = 20 + 13 * rise - 9 * fall;

			Mask body = new Mask(p.W, p.H);
			// 主浪：从左侧水面抡上去的一条粗浪脊
			ArcTaper(body, cx, cy, rx, ry, -3.05, -0.62, 6.5 - 2.5 * fall, 2.5 + 3 * rise);
			// 浪腹：内侧再补一道，让浪有厚度而不是一根细线
			Mask belly = new Mask(p.W, p.H);
			ArcTaper(belly, cx, cy, rx * 0.72, ry * 0.70, -2.75, -0.8, 4.0, 1.8);
			body.Add(belly);
			// 浪头卷钩
			if (f >= 2) {
				Mask curl = new Mask(p.W, p.H);
				double ccx = cx + Math.Cos(-3.05) * rx;
				double ccy = cy + Math.Sin(-3.05) * ry;
				ArcTaper(curl, ccx, ccy, 7 + 3 * rise, 6 + 3 * rise, -0.2, 3.4, 4.0, 1.8);
				body.Add(curl);
			}

			p.Shadow(body, 1, 2, 1);
			p.Fill(body, 2, 4, 1);
			Edge(p, body, 1);

			// 浪脊泡沫：外缘一圈不规则白块
			int n = 30;
			for (int i = 0; i < n; i++) {
				double u = i / (double)(n - 1);
				double a = -3.05 + 2.43 * u;
				double t = Math.Sin(Math.PI * Math.Pow(u, 0.8));
				double px = cx + Math.Cos(a) * (rx + 1 + 2 * t);
				double py = cy + Math.Sin(a) * (ry + 1 + 2 * t);
				if (Hash(i, f, 3, 5) < 0.5 + 0.5 * t)
					p.Blob((int)Math.Round(px), (int)Math.Round(py), 4, i % 5 == 0 ? 2 : 1);
			}
			// 浪尖水花
			if (f >= 4 && f <= 9) {
				for (int k = 0; k < 10; k++) {
					double a = -2.6 - 0.13 * k;
					double rr = 1.02 + 0.2 * ((f - 4) / 5.0);
					double sx = cx + Math.Cos(a) * rx * rr;
					double sy = cy + Math.Sin(a) * ry * rr;
					if (Hash(k, f, 4, 9) < 0.8)
						p.Blob((int)Math.Round(sx), (int)Math.Round(sy), 4, k % 3 == 0 ? 2 : 1);
				}
			}
			// 落浪
			if (fall > 0) Dissolve(p, f, 13, fall * 0.45);
			if (fall > 0.35) {
				for (int x = 8; x <= 56; x++)
					if (Hash(x, f, 17, 3) < 0.55)
						p.Blob(x, 42 + (int)(Hash(x, f, 18, 4) * 5), 4, 1);
			}
		}

		// 起手与收尾：只有水面上的碎沫
		if (f == 0) {
			for (int i = 0; i < 6; i++) {
				int x = 10 + i * 8;
				p.Blob(x, baseY - 3 - (i % 2) * 2, (byte)(i % 2 == 0 ? 4 : 2), i % 3 == 0 ? 2 : 1);
			}
		}
	}

	static void TideHit(Pix p, int f) {
		double upTo = Smooth(Clamp01((f + 1) / 4.0));
		byte body = f < 2 ? (byte)3 : (byte)2;
		// 水刃：一道弯曲的斜劈
		p.Bezier(2, 40, 20, 6, 46, 26, upTo, 6, body);
		p.Bezier(2, 40, 20, 8, 44, 28, upTo, 3, 4);
		// 尾端水珠
		for (int i = 0; i < 6; i++) {
			if (f < i / 2) continue;
			int x = 4 + i * 3 + (int)(Hash(i, f, 1, 2) * 3);
			int y = 40 - i * 2 + (int)(Hash(i, f, 2, 4) * 3);
			p.Blob(x, y, (byte)(i < 2 ? 4 : 2), i % 2 == 0 ? 2 : 1);
		}
		if (f >= 2 && f <= 4) {
			p.Cross(40, 24, 5 - (f - 2), 4);
			for (int i = 0; i < 8; i++) {
				double a = i * Math.PI / 4;
				p.Set(40 + (int)(Math.Cos(a) * 8), 24 + (int)(Math.Sin(a) * 8), 2);
			}
		}
		if (f >= 4) {
			// 破碎成泡沫
			for (int y = 0; y < p.H; y++)
				for (int x = 0; x < p.W; x++) {
					byte c = p.D[y * p.W + x];
					if ((c == 2 || c == 3) && Hash(x, y, f, 23) < (f - 3) * 0.3)
						p.D[y * p.W + x] = 0;
				}
		}
	}

	// ================= FATE: 灵视 =================
	static void FateSkill(Pix p, int f) {
		int cx = 32, cy = 31;
		double open;
		if (f < 3) open = 0.12 + 0.33 * f;
		else if (f < 9) open = 1.0;
		else open = Math.Max(0.10, 1.0 - (f - 8) * 0.30);

		int rx = 16;

		if (f == 0) {
			for (int x = cx - 10; x <= cx + 10; x++) p.Set(x, cy, 2);
			p.Blob(cx - 11, cy - 1, 3, 2);
			p.Blob(cx + 10, cy - 1, 3, 2);
			return;
		}

		// 杏眼眼睑
		Mask lid = new Mask(p.W, p.H);
		for (int x = cx - rx; x <= cx + rx; x++) {
			double u = (x - cx) / (double)rx;
			double hh = Math.Pow(Math.Max(0, 1 - u * u), 0.58) * 11.0 * open;
			int y0 = (int)Math.Round(cy - hh);
			int y1 = (int)Math.Round(cy + hh * 0.70);
			for (int y = y0; y <= y1; y++) lid.Set(x, y);
		}
		p.Shadow(lid, 0, 2, 1);
		p.Fill(lid, 4, 2, 1);

		// 虹膜与竖瞳
		if (open > 0.32) {
			Mask iris = new Mask(p.W, p.H);
			iris.Disc(cx, cy + 1, 7.2, Math.Max(2.0, 7.4 * open));
			iris.And(lid);
			p.Stamp(iris, 2);
			// 虹膜外圈的星金细环，只留上半段
			Mask ringM = new Mask(p.W, p.H);
			ringM.Arc(cx, cy + 1, 6.8, Math.Max(2.4, 7.0 * open), -2.9, 0.3, 1.2);
			ringM.And(lid);
			p.Stamp(ringM, 3);
			Mask pupil = new Mask(p.W, p.H);
			pupil.Disc(cx, cy + 1, 2.0, Math.Max(1.4, 5.4 * open));
			pupil.And(lid);
			p.Stamp(pupil, 1);
			p.Blob(cx - 3, cy - 1, 4, 1);
			p.Blob(cx + 3, cy - 1, 4, 1);
		}
		Edge(p, lid, 1);

		// 外眼角的睫毛
		if (open > 0.45) {
			for (int k = 0; k < 3; k++) {
				int ex = cx + (k == 0 ? -rx + 1 : (k == 1 ? rx - 1 : 0));
				int ey = k == 2 ? cy - (int)(11 * open) : cy - 2 + k;
				int dx = k == 0 ? -1 : (k == 1 ? 1 : 0);
				for (int i = 1; i <= 3; i++) p.Set(ex + dx * i, ey - i / 2, 1);
			}
		}

		// 四芒星
		double arm;
		if (f < 4) arm = 3 + (f - 1) * 2.5;
		else if (f < 9) arm = 10 + (f - 4) * 2.6;
		else arm = Math.Max(3, 23 - (f - 8) * 5.0);
		if (f >= 2) {
			double rot = f * 0.10;
			// 先铺一层深色底，星芒在任何底色上都立得住
			for (int d = 0; d < 4; d++) {
				double a = rot + d * Math.PI / 2;
				StarArm(p, cx, cy, a, arm + 1, 3.2, 1);
			}
			for (int d = 0; d < 4; d++) {
				double a = rot + d * Math.PI / 2;
				StarArm(p, cx, cy, a, arm, 2.8, 3);
				StarArm(p, cx, cy, a + Math.PI / 4, arm * 0.4, 2.2, 5);
			}
			p.Blob(cx - 1, cy - 1, 4, 2);
		}

		// 命运丝线
		if (f >= 5) {
			int len = Math.Min(13, 3 + (f - 5) * 3);
			for (int k = 0; k < 3; k++) {
				double x0 = cx - 9 + k * 9;
				for (int i = 0; i < len; i++) {
					double u = i / 12.0;
					double x = x0 + Math.Sin(u * 3.2 + k * 1.1) * 2.4 + u * 4;
					double y = cy + 7 + i * 1.7 + Math.Sin(u * 4 + f * 0.4) * 1.4;
					if ((i + f) % 3 != 0) p.Set((int)Math.Round(x), (int)Math.Round(y), (byte)(k == 1 ? 2 : 5));
				}
			}
		}
		if (f >= 10) {
			for (int i = 0; i < 6; i++) {
				int x = cx - 12 + (int)(Hash(i, f, 8, 1) * 24);
				int y = cy - 9 + (int)(Hash(i, f, 9, 2) * 18);
				p.Set(x, y, (byte)(i % 2 == 0 ? 5 : 3));
			}
		}
	}

	static void FateHit(Pix p, int f) {
		double grow = Smooth(Clamp01((f + 1) / 3.0));
		// 一根星金长矛贯穿
		int x0 = 2, x1 = (int)(2 + 44 * grow);
		for (int x = x0; x <= x1; x++) {
			p.Set(x, 24, 2);
			p.Set(x, 25, 3);
			if (x % 5 == 0) { p.Set(x, 23, 5); p.Set(x, 26, 1); }
		}
		// 命中点的四芒星
		if (f >= 1) {
			int r = 6 + f * 2;
			for (int i = 0; i <= r; i++) {
				int w = Math.Max(0, (r - i) / 5);
				p.Blob(24 + i, 24 - w, 3, 1 + w * 2);
				p.Blob(24 - i, 24 - w, 3, 1 + w * 2);
				p.Blob(24 - w, 24 + i, 3, 1 + w * 2);
				p.Blob(24 - w, 24 - i, 3, 1 + w * 2);
			}
			p.Blob(23, 23, 4, 2);
		}
		if (f >= 2) {
			p.Ring(24, 24, 10 + f * 3, 10 + f * 3, (byte)(f > 3 ? 1 : 5), 0.2);
		}
		if (f >= 4) {
			for (int y = 0; y < p.H; y++)
				for (int x = 0; x < p.W; x++) {
					byte c = p.D[y * p.W + x];
					if (c != 0 && Hash(x, y, f, 31) < (f - 3) * 0.35) p.D[y * p.W + x] = 0;
				}
		}
	}

	// ================= SHADOW: 三连爪 =================
	// 兜帽斗篷客的像素剪影
	static readonly string[] ROGUE_ART = {
		".....##.....",
		"....####....",
		"...######...",
		"..###..###..",
		"..##....##..",
		"..########..",
		"...######...",
		"..########..",
		".##########.",
		"###.####.###",
		"##..####..##",
		"##..####..##",
		"#...####...#",
		"....####....",
		"....##.##...",
		"....##.##...",
		"...###.###..",
	};

	static void Art(Mask m, string[] rows, int ox, int oy, int scale) {
		for (int r = 0; r < rows.Length; r++)
			for (int c = 0; c < rows[r].Length; c++)
				if (rows[r][c] == '#')
					for (int j = 0; j < scale; j++)
						for (int i = 0; i < scale; i++)
							m.Set(ox + c * scale + i, oy + r * scale + j);
	}

	static void ShadowFig(Mask sil) {
		Art(sil, ROGUE_ART, 24, 12, 2);
	}

	static void ShadowSkill(Pix p, int f) {
		Mask sil = new Mask(p.W, p.H);
		ShadowFig(sil);

		double shatter = Clamp01((f - 6) / 3.0);

		// 残影：两份错位的实体剪影
		if (f >= 2 && f <= 8) {
			for (int y = 0; y < p.H; y++)
				for (int x = 0; x < p.W; x++)
					if (sil.Has(x - 9, y + 1)) p.Set(x, y, 1);
			if (f >= 4) {
				for (int y = 0; y < p.H; y++)
					for (int x = 0; x < p.W; x++)
						if (sil.Has(x + 6, y - 1)) p.Set(x, y, 1);
			}
		}

		if (f <= 8) {
			p.Shadow(sil, 1, 2, 1);
			p.Fill(sil, 2, 3, 1);
			Edge(p, sil, 1);
			// 兜帽下的眼睛
			p.Blob(32, 20, 4, 1);
			p.Blob(36, 20, 4, 1);
			p.Set(32, 19, 3);
			// 侧举的短刃
			for (int i = 0; i < 6; i++) p.Set(48 + i, 26 - i / 2, (byte)(i < 4 ? 4 : 3));
		}

		// 三道爪痕
		int shown = f < 3 ? 0 : (f < 5 ? 1 : (f < 7 ? 2 : 3));
		for (int c = 0; c < shown; c++) {
			double off = (c - 1) * 6.0;
			double grow = Clamp01((f - 2 - c) / 2.5);
			double x0 = 52 + off * 0.3, y0 = 6 + off;
			double x1 = 52 + off * 0.3 - 38 * grow, y1 = 6 + off + 38 * grow;
			double midx = 30 + off, midy = 24 + off * 0.6;
			p.Bezier(x0, y0, midx, midy, x1, y1, 1.0, 3.8, 5);   // 血红外焰
			p.Bezier(x0, y0, midx, midy, x1, y1, 1.0, 1.6, 4);   // 白刃芯
			if (grow < 1) p.Blob((int)x1, (int)y1, 4, 2);
		}

		// 撕裂火星
		if (f >= 5) {
			for (int i = 0; i < 10; i++) {
				int x = 8 + (int)(Hash(i, f, 4, 5) * 40);
				int y = 10 + (int)(Hash(i, f, 6, 9) * 34);
				if (Hash(i, f, 7, 3) < 0.6) p.Blob(x, y, 5, 1 + i % 2);
			}
		}

		// 影块碎裂：整块位移而不是打孔，读起来像碎影
		if (shatter > 0) {
			byte[] copy = (byte[])p.D.Clone();
			for (int y = 0; y < p.H; y++)
				for (int x = 0; x < p.W; x++) {
					if (!sil.Has(x, y)) continue;
					if (Hash(x, y, f, 41) < shatter * 0.85) {
						p.D[y * p.W + x] = 0;
						int dx = (int)Math.Round((x - 36) * shatter * 0.9);
						int dy = (int)Math.Round((y - 30) * shatter * 0.9);
						p.Set(x + dx, y + dy, copy[y * p.W + x] == 3 ? (byte)2 : (byte)1);
					}
				}
		}
	}

	static void ShadowHit(Pix p, int f) {
		for (int c = 0; c < 2; c++) {
			if (f < c) continue;
			double grow = Clamp01((f - c + 1) / 1.5);
			bool flip = c == 1;
			double ax = flip ? 42 : 6, ay = 6;
			double bx = flip ? 8 : 40, by = 42;
			double mx = (ax + bx) / 2 + (flip ? -4 : 4), my = 24;
			double ex = ax + (bx - ax) * grow, ey = ay + (by - ay) * grow;
			p.Bezier(ax, ay, mx, my, ex, ey, 1.0, 5, 5);
			p.Bezier(ax, ay, mx, my, ex, ey, 1.0, 2, 4);
			if (grow < 1) p.Blob((int)ex, (int)ey, 3, 2);
		}
		if (f >= 2) {
			p.Blob(22, 22, 4, 4);
			for (int i = 0; i < 10; i++) {
				int x = 6 + (int)(Hash(i, f, 21, 1) * 36);
				int y = 8 + (int)(Hash(i, f, 22, 2) * 32);
				p.Blob(x, y, (byte)(i % 3 == 0 ? 4 : 5), i % 4 == 0 ? 2 : 1);
			}
		}
		if (f >= 4) {
			for (int y = 0; y < p.H; y++)
				for (int x = 0; x < p.W; x++) {
					byte c = p.D[y * p.W + x];
					if (c != 0 && Hash(x, y, f, 51) < (f - 3) * 0.3) p.D[y * p.W + x] = 0;
				}
		}
	}

	// ================= SOUL: 招魂 =================
	static void Flame(Pix p, double cx, double baseY, double h, double w, int f, int seed, bool core) {
		Mask m = new Mask(p.W, p.H);
		int steps = (int)(h * 3) + 8;
		for (int i = 0; i <= steps; i++) {
			double k = i / (double)steps;                    // 0 底部 -> 1 焰尖
			double half = w * Math.Pow(1 - k, 0.55);
			half *= 1 - 0.28 * Math.Sin(Math.PI * Math.Min(1, k * 1.3));
			half = Math.Max(0.5, half);
			double sway = Math.Sin(k * 4.2 + f * 0.55 + seed) * (0.4 + 1.8 * k);
			m.Disc(cx + sway, baseY - k * h, half, 1.05);
		}
		// 分叉的焰尖
		double tipX = cx + Math.Sin(4.2 + f * 0.55 + seed) * 2.2;
		m.Line(tipX, baseY - h * 0.72, tipX - 3, baseY - h - 2, 2.0);
		m.Line(tipX, baseY - h * 0.80, tipX + 3, baseY - h - 1, 1.6);

		p.Shadow(m, 0, 1, 1);
		p.Fill(m, 2, 3, 1);
		if (core) {
			Mask c = new Mask(p.W, p.H);
			int cs = (int)(h * 2) + 4;
			for (int i = 0; i <= cs; i++) {
				double k = i / (double)cs;
				if (k > 0.7) break;
				double half = w * 0.5 * Math.Pow(1 - k, 0.6);
				double sway = Math.Sin(k * 4.2 + f * 0.55 + seed) * (0.4 + 1.8 * k);
				c.Disc(cx + sway, baseY - k * h * 0.92, Math.Max(0.3, half * 0.55), 0.9);
			}
			p.Stamp(c, 4);
		}
	}

	static void Skull(Pix p, int cx, int cy, int f, bool jawOpen) {
		Mask m = new Mask(p.W, p.H);
		m.Disc(cx, cy, 8, 8.5);
		m.Rect(cx - 5, cy + 3, cx + 5, cy + 7);
		p.Shadow(m, 1, 1, 1);
		p.Fill(m, 4, 3, 1);
		Edge(p, m, 1);
		// 眼窝
		Mask eye1 = new Mask(p.W, p.H); eye1.Disc(cx - 3.6, cy - 1, 2.6, 2.8);
		Mask eye2 = new Mask(p.W, p.H); eye2.Disc(cx + 3.6, cy - 1, 2.6, 2.8);
		p.Stamp(eye1, 1); p.Stamp(eye2, 1);
		p.Blob(cx - 5, cy, 2, 2); p.Blob(cx + 3, cy, 2, 2);
		// 鼻腔
		Mask nose = new Mask(p.W, p.H);
		double[] nx = { cx - 1.6, cx + 1.6, cx };
		double[] ny = { cy + 4.5, cy + 4.5, cy + 1.5 };
		nose.Poly(nx, ny);
		p.Stamp(nose, 1);
		// 上排牙
		for (int x = cx - 5; x <= cx + 5; x += 2) p.Set(x, cy + 6, 1);
		if (jawOpen) {
			for (int y = cy + 7; y <= cy + 8; y++)
				for (int x = cx - 5; x <= cx + 5; x++) p.Set(x, y, 1);
			for (int x = cx - 5; x <= cx + 5; x += 2) p.Set(x, cy + 9, 4);
			for (int x = cx - 4; x <= cx + 4; x += 2) p.Set(x, cy + 10, 3);
			p.Blob(cx - 1, cy + 8, 2, 2);
		}
	}

	static void SoulSkill(Pix p, int f) {
		int baseY = 48;
		// 地裂：一条发着绿光的裂缝
		if (f <= 3 || f >= 9) {
			for (int x = 14; x <= 50; x++) {
				int y = baseY + ((x % 5 < 2) ? 0 : 1);
				p.Set(x, y, 1);
				if ((x + f) % 4 == 0) p.Set(x, y - 1, 2);
			}
		}
		double grow = Smooth(Clamp01((f - 2) / 4.0));
		double die = Clamp01((f - 9) / 2.5);

		// 三簇魂焰：两侧高、中间低，给骷髅留出位置
		if (f >= 2) {
			double[] xs = { 20, 32, 44 };
			double[] hs = { 30, 12, 30 };
			double[] ws = { 3.6, 3.0, 3.6 };
			for (int i = 0; i < 3; i++) {
				double h = hs[i] * grow * (1 - die * 0.55);
				if (h < 4) continue;
				Flame(p, xs[i], baseY, h, ws[i], f, i * 7, i != 1);
			}
		}
		// 骷髅
		if (f >= 5) {
			Skull(p, 32, 30, f, f >= 8);
			if (f >= 10) {
				// 骷髅升空后散成骨屑
				for (int k = 0; k < 26; k++) {
					int x = 22 + (int)(Hash(k, f, 24, 1) * 20);
					int y = 20 + (int)(Hash(k, f, 25, 2) * 22) - (f - 10) * 4;
					if (y > 0) p.Blob(x, y, (byte)(k % 3 == 0 ? 3 : 4), 1 + k % 2);
				}
			}
		}
		// 上升的骨屑与魂光
		if (f >= 4) {
			for (int i = 0; i < 10; i++) {
				int x = 18 + (int)(Hash(i, f, 14, 1) * 28);
				int y = baseY - 4 - (int)(Hash(i, f, 15, 2) * 26) - (f - 4) * 2;
				if (y > 2) p.Blob(x, y, (byte)(i % 3 == 0 ? 4 : (i % 3 == 1 ? 3 : 2)), i % 4 == 0 ? 2 : 1);
			}
		}
		if (f >= 11) {
			p.Blob(30, 30, 2, 2);
			p.Blob(33, 30, 2, 2);
			for (int i = 0; i < 6; i++) p.Blob(16 + i * 6, 44 - (i % 3) * 4, 2, 1);
		}
	}

	static void SoulHit(Pix p, int f) {
		// 骨镰弧光
		double grow = Smooth(Clamp01((f + 1) / 3.0));
		double a0 = -3.0, a1 = a0 + 2.2 * grow;
		for (int pass = 0; pass < 2; pass++) {
			Mask m = new Mask(p.W, p.H);
			m.Arc(24, 40, 26, 22, a0, a1, pass == 0 ? 6 : 3);
			p.Shadow(m, 0, 1, 1);
			p.Stamp(m, pass == 0 ? (byte)2 : (byte)4);
		}
		if (f >= 2) {
			for (int i = 0; i < 10; i++) {
				int x = 6 + (int)(Hash(i, f, 33, 1) * 34);
				int y = 8 + (int)(Hash(i, f, 34, 2) * 30);
				p.Blob(x, y, (byte)(i % 2 == 0 ? 3 : 2), i % 3 == 0 ? 2 : 1);
			}
		}
		if (f >= 4) {
			for (int y = 0; y < p.H; y++)
				for (int x = 0; x < p.W; x++) {
					byte c = p.D[y * p.W + x];
					if (c != 0 && Hash(x, y, f, 61) < (f - 3) * 0.3) p.D[y * p.W + x] = 0;
				}
		}
	}

	// ================= VERDICT: 判词 =================
	static void HexRing(Pix p, int cx, int cy, double r, double rot, byte c, bool filled) {
		double[] xs = new double[6], ys = new double[6];
		for (int i = 0; i < 6; i++) {
			double a = rot + i * Math.PI / 3.0;
			xs[i] = cx + Math.Cos(a) * r;
			ys[i] = cy + Math.Sin(a) * r * 0.92;
		}
		if (filled) {
			Mask m = new Mask(p.W, p.H);
			m.Poly(xs, ys);
			p.Stamp(m, c);
		} else {
			Mask m = new Mask(p.W, p.H);
			for (int i = 0; i < 6; i++) {
				int j = (i + 1) % 6;
				m.Line(xs[i], ys[i], xs[j], ys[j], 2.2);
				m.Disc(xs[i], ys[i], 1.8, 1.8);
			}
			p.Stamp(m, c);
		}
	}

	// 压扁在地上的判词六边法阵
	static void HexSeal(Pix p, int cx, int cy, double r, double rot, byte c) {
		Mask m = new Mask(p.W, p.H);
		double[] xs = new double[6], ys = new double[6];
		for (int i = 0; i < 6; i++) {
			double a = rot + i * Math.PI / 3.0;
			xs[i] = cx + Math.Cos(a) * r;
			ys[i] = cy + Math.Sin(a) * r * 0.40;
		}
		for (int i = 0; i < 6; i++) {
			int j = (i + 1) % 6;
			m.Line(xs[i], ys[i], xs[j], ys[j], 1.9);
			m.Disc(xs[i], ys[i], 1.6, 1.1);
		}
		p.Stamp(m, c);
	}

	static void VerdictSkill(Pix p, int f) {
		int cx = 32;
		double rot = f * 0.12;
		// 头顶法阵
		if (f <= 5) {
			double r = 7 + Math.Min(f, 3) * 3;
			HexRing(p, cx, 12, r, rot, (byte)(f < 2 ? 3 : 2), false);
			if (f >= 1) HexRing(p, cx, 12, r * 0.55, -rot, 3, false);
			// 向下的引导虚线
			for (int y = 20; y < 44; y += 3) if ((y + f) % 2 == 0) p.Set(cx, y, 2);
		}
		// 红色判词环绕
		if (f >= 2 && f <= 6) {
			for (int i = 0; i < 10; i++) {
				double a = rot * 2 + i * Math.PI / 5.0;
				int x = cx + (int)(Math.Cos(a) * 22);
				int y = 12 + (int)(Math.Sin(a) * 20);
				p.Blob(x, y, (byte)(i % 2 == 0 ? 5 : 2), 2);
			}
		}
		// 判决光柱：上窄下宽，白芯 + 金体 + 朱红外缘
		if (f >= 4 && f <= 6) {
			int glow = f == 4 ? 1 : 0;
			for (int y = 2; y <= 45; y++) {
				double k = (y - 2) / 44.0;
				int half = (int)Math.Round(2 + 3 * k) + glow;
				p.Set(cx - half - 2, y, 5);
				p.Set(cx + half + 2, y, 5);
				for (int x = -half - 1; x <= half + 1; x++) p.Set(cx + x, y, 2);
				int coreR = Math.Max(0, half - 1);
				for (int x = -coreR; x <= coreR; x++) p.Set(cx + x, y, 4);
			}
			// 法槌头压在光柱底部
			if (f >= 5) {
				for (int x = -7; x <= 7; x++)
					for (int y = 39; y <= 45; y++)
						p.Set(cx + x, y, (byte)(Math.Abs(x) <= 5 ? 4 : 2));
				for (int x = -5; x <= 5; x++) p.Set(cx + x, 46, 5);
			}
		}
		// 冲击帧
		if (f == 5) {
			p.Cross(cx, 44, 9, 4);
			p.Blob(cx - 2, 42, 4, 4);
			HexRing(p, cx, 44, 20, rot, 3, false);
			for (int i = 0; i < 8; i++) {
				double a = i * Math.PI / 4;
				p.Blob(cx + (int)(Math.Cos(a) * 14), 44 + (int)(Math.Sin(a) * 8), 5, 2);
			}
		}
		// 光柱断裂成横片
		if (f >= 6) {
			for (int band = 0; band < 6; band++) {
				int y0 = 6 + band * 7;
				int off = (int)Math.Round(Math.Sin(band * 1.7 + f) * (f - 5) * 1.6);
				if (f >= 8 && band % 2 == 0) continue;
				for (int y = y0; y < y0 + 4 && y < 44; y++) {
					if (y + band * 3 + f > 44) continue;
					for (int x = -4; x <= 4; x++) p.Set(cx + x + off, y, (byte)(Math.Abs(x) <= 1 ? 4 : 2));
				}
			}
		}
		// 地面判词法阵
		if (f >= 5) {
			double rr = 13 + (f - 5) * 4.5;
			HexSeal(p, cx, 46, rr, rot, (byte)(f > 7 ? 1 : 3));
			if (f >= 6) HexSeal(p, cx, 46, rr * 0.62, -rot * 2, 2);
		}
		// 朱红判词碎片
		if (f >= 6) {
			for (int i = 0; i < 8; i++) {
				int x = cx - 20 + (int)(Hash(i, f, 44, 1) * 40);
				int y = 20 + (int)(Hash(i, f, 45, 2) * 24) + (f - 6) * 2;
				if (y < p.H) p.Blob(x, y, 5, i % 3 == 0 ? 2 : 1);
			}
		}
		if (f >= 10) {
			p.Clr();
			for (int i = 0; i < 6; i++) p.Set(cx - 16 + i * 6, 40 + (i % 3) * 3, (byte)(i % 2 == 0 ? 2 : 5));
		}
	}

	static void VerdictHit(Pix p, int f) {
		int cx = 24, cy = 24;
		double grow = Smooth(Clamp01((f + 1) / 2.5));
		// 竖直白金线
		for (int y = (int)(cy - 20 * grow); y <= (int)(cy + 20 * grow); y++) {
			p.Set(cx - 1, y, 2); p.Set(cx, y, 4); p.Set(cx + 1, y, 2);
		}
		// 朱红横线
		if (f >= 1) {
			for (int x = (int)(cx - 20 * grow); x <= (int)(cx + 20 * grow); x++) {
				p.Set(x, cy - 1, 5); p.Set(x, cy, 5); p.Set(x, cy + 1, 2);
			}
		}
		if (f >= 2) {
			p.Blob(cx - 2, cy - 2, 4, 4);
			HexRing(p, cx, cy, 8 + f * 4, f * 0.2, (byte)(f > 3 ? 1 : 3), false);
		}
		if (f >= 4) {
			for (int i = 0; i < 10; i++) {
				int x = 2 + (int)(Hash(i, f, 55, 1) * 44);
				int y = 2 + (int)(Hash(i, f, 56, 2) * 44);
				p.Blob(x, y, (byte)(i % 3 == 0 ? 5 : 2), 1 + i % 2);
			}
		}
	}

	// ================= HYMN: 圣咏 =================
	static void Note(Pix p, int x, int y, byte c) {
		// 6x8 音符：符头 + 符干 + 符尾
		p.Blob(x, y + 5, c, 3);
		for (int i = 0; i < 7; i++) p.Set(x + 3, y + i, c);
		p.Set(x + 4, y, c);
		p.Set(x + 5, y + 1, c);
		p.Set(x + 5, y + 2, c);
	}

	static void HymnSkill(Pix p, int f) {
		int cx = 32;
		double rise = Smooth(Clamp01((f + 1) / 4.0));

		// 脚下的咏唱环
		if (f <= 6) {
			int ringY = (int)(46 - rise * 5);
			int rr = (int)(15 - rise * 3);
			p.Ring(cx, ringY, rr, rr * 0.36, (byte)(f == 0 ? 4 : 3), f * 0.12);
			p.Ring(cx, ringY, rr * 0.62, rr * 0.62 * 0.34, 2, -f * 0.2);
		}
		// 自地面向上射出的圣光刺
		if (f >= 2 && f <= 6) {
			for (int i = 0; i < 7; i++) {
				double a = -2.75 + i * 0.44;
				for (int k = 1; k <= 5; k++) {
					int x = cx + (int)(Math.Cos(a) * (15 + k * 2.2));
					int y = 42 + (int)(Math.Sin(a) * 5) - k * 2;
					if (y > 0) p.Set(x, y, (byte)(k >= 4 ? 4 : 2));
				}
			}
		}
		// 头顶的圣咏光环
		if (f >= 3) {
			double g = Smooth(Clamp01((f - 3) / 3.0));
			int hy = (int)(22 - 7 * g);
			p.Ring(cx, hy, 9 + 5 * g, (9 + 5 * g) * 0.34, 3, f * 0.10);
			p.Ring(cx, hy, 6 + 3 * g, (6 + 3 * g) * 0.30, 4, -f * 0.14);
			// 光环上的短芒
			for (int i = 0; i < 8; i++) {
				double a = i * Math.PI / 4;
				int x = cx + (int)(Math.Cos(a) * (11 + 5 * g));
				int y = hy + (int)(Math.Sin(a) * (11 + 5 * g) * 0.34);
				if (i % 2 == 0) {
					p.Set(x, y - 1, 3);
					p.Set(x, y - 2, 4);
				}
			}
		}

		// 双翼：两侧各四根羽骨，越往外越长越亮
		if (f >= 4 && f <= 10) {
			double spread = Smooth(Clamp01((f - 4) / 3.0));
			double fade = f > 8 ? Clamp01((10 - f) / 2.0) : 1.0;
			for (int s = -1; s <= 1; s += 2) {
				double bx = cx + s * 3;
				for (int r = 0; r < 4; r++) {
					double len = (16 + r * 2.6) * (0.35 + 0.65 * spread);
					double ang = -Math.PI / 2 + s * (0.22 + 0.20 * r);
					double tx = bx + Math.Cos(ang) * len;
					double ty = 30 + Math.Sin(ang) * len;
					double mx = bx + Math.Cos(ang) * len * 0.52;
					double my = 30 + Math.Sin(ang) * len * 0.52 - 3;
					double thick = 3.4 - r * 0.3;
					p.Bezier(bx, 30, mx, my, tx, ty, 1.0, thick, (byte)(r >= 2 ? 3 : 2));
					if (fade < 1) {
						for (int y = 0; y < p.H; y++)
							for (int x = 0; x < p.W; x++)
								if (p.Get(x, y) != 0 && Hash(x, y, f + r, 71) > fade) p.Set(x, y, 0);
					}
					p.Blob((int)tx, (int)ty, 4, 2);
				}
				p.Set(cx + s * 3, 29, 4);
			}
		}

		// 上升的音符与光羽
		if (f >= 3) {
			for (int i = 0; i < 5; i++) {
				int y = 40 - (f - 3) * 4 - i * 3;
				int x = cx - 15 + i * 7 + (int)(Math.Sin(f * 0.6 + i) * 2);
				if (y > 2 && y < 44) {
					if (i % 2 == 0) Note(p, x, y, 5);
					else p.Blob(x, y, (byte)(i % 3 == 0 ? 3 : 2), 2);
				}
			}
		}
		// 白色圣光点
		if (f >= 5) {
			for (int i = 0; i < 6; i++) {
				int x = cx - 16 + (int)(Hash(i, f, 81, 1) * 32);
				int y = 6 + (int)(Hash(i, f, 82, 2) * 34);
				p.Set(x, y, 4);
			}
		}
		if (f >= 11) {
			p.Ring(cx, 20, 13, 4, 3, 0.3);
			Note(p, cx - 10, 24, 5);
			Note(p, cx + 4, 16, 5);
			p.Blob(cx - 1, 8, 4, 2);
		}
	}

	static void HymnHit(Pix p, int f) {
		int cx = 24, cy = 24;
		// 三道扩散声波弧
		for (int r = 0; r < 3; r++) {
			double rad = 6 + r * 6 + f * 2.5;
			Mask m = new Mask(p.W, p.H);
			m.Arc(cx - 4, cy, rad, rad * 0.9, -1.1, 1.1, 2.0);
			p.Stamp(m, (byte)(r == 0 ? 4 : (r == 1 ? 3 : 2)));
		}
		// 中心音符
		if (f <= 3) {
			Note(p, cx - 12, cy - 10, 5);
			p.Blob(cx - 2, cy - 2, 4, 3);
		}
		if (f >= 2) {
			for (int i = 0; i < 8; i++) {
				int x = 6 + (int)(Hash(i, f, 91, 1) * 36);
				int y = 6 + (int)(Hash(i, f, 92, 2) * 36);
				p.Set(x, y, (byte)(i % 2 == 0 ? 5 : 4));
			}
		}
		if (f >= 4) {
			for (int y = 0; y < p.H; y++)
				for (int x = 0; x < p.W; x++) {
					byte c = p.D[y * p.W + x];
					if (c != 0 && Hash(x, y, f, 101) < (f - 3) * 0.3) p.D[y * p.W + x] = 0;
				}
		}
	}

	// 读取逐帧手工像素画：'.' 为透明，'1'～'5' 对应五色色阶。
	// 每帧固定 h 行，帧间空行分隔；可每 8 像素加空格，也允许半分辨率原稿整数放大，'#' 开头为注释。
	static Pix[] LoadFrames(string path, int w, int h, int expected) {
		var rows = new System.Collections.Generic.List<string>();
		string[] lines = File.ReadAllLines(path);
		int sourceW = -1;
		for (int i = 0; i < lines.Length; i++) {
			string line = lines[i].Trim().Replace(" ", "");
			if (line.Length == 0 || line.StartsWith("#")) continue;
			if (line.Length != w && line.Length != w / 2)
				throw new InvalidDataException(path + " 第 " + (i + 1) + " 行宽度应为 " + w + "（或半分辨率 " + (w / 2) + "），实际为 " + line.Length);
			if (sourceW < 0) sourceW = line.Length;
			if (line.Length != sourceW)
				throw new InvalidDataException(path + " 第 " + (i + 1) + " 行与前一帧分辨率不一致");
			for (int x = 0; x < line.Length; x++)
				if (line[x] != '.' && (line[x] < '1' || line[x] > '5'))
					throw new InvalidDataException(path + " 第 " + (i + 1) + " 行含未知像素字符：" + line[x]);
			rows.Add(line);
		}
		int pixelScale = sourceW == w ? 1 : 2;
		int sourceH = h / pixelScale;
		if (rows.Count != sourceH * expected)
			throw new InvalidDataException(path + " 应包含 " + expected + " 帧（" + (sourceH * expected) + " 行），实际为 " + rows.Count + " 行");

		Pix[] frames = new Pix[expected];
		for (int f = 0; f < expected; f++) {
			frames[f] = new Pix(w, h);
			for (int y = 0; y < sourceH; y++)
				for (int x = 0; x < sourceW; x++) {
					char c = rows[f * sourceH + y][x];
					if (c == '.') continue;
					for (int dy = 0; dy < pixelScale; dy++)
						for (int dx = 0; dx < pixelScale; dx++)
							frames[f].Set(x * pixelScale + dx, y * pixelScale + dy, (byte)(c - '0'));
				}
		}
		return frames;
	}

	// ================= output =================
	static void Export(Pix[] frames, int fw, int fh, int style, string path, string preview, int zoom, int cols) {
		int n = frames.Length;
		using (Bitmap bmp = new Bitmap(fw * n, fh, PixelFormat.Format32bppArgb)) {
			using (Graphics g = Graphics.FromImage(bmp)) {
				g.Clear(Color.Transparent);
			}
			for (int i = 0; i < n; i++)
				for (int y = 0; y < fh; y++)
					for (int x = 0; x < fw; x++) {
						byte c = frames[i].D[y * fw + x];
						if (c != 0) bmp.SetPixel(i * fw + x, y, PAL[style][c]);
					}
			bmp.Save(path, ImageFormat.Png);
		}
		// preview on checkerboard, laid out in rows
		int pw = fw * zoom, ph = fh * zoom;
		int rows = (n + cols - 1) / cols;
		using (Bitmap bmp = new Bitmap(pw * Math.Min(n, cols), ph * rows, PixelFormat.Format32bppArgb)) {
			using (Graphics g = Graphics.FromImage(bmp)) {
				g.Clear(Color.FromArgb(255, 26, 26, 30));
			}
			for (int row = 0; row < rows; row++)
				for (int i = 0; i < Math.Min(n, cols); i++)
					for (int y = 0; y < ph; y++)
						for (int x = 0; x < pw; x++) {
							if ((x / 8 + y / 8) % 2 == 0)
								bmp.SetPixel(i * pw + x, row * ph + y, Color.FromArgb(255, 40, 40, 46));
						}
			for (int i = 0; i < n; i++) {
				int col = i % cols, row = i / cols;
				for (int y = 0; y < fh; y++)
					for (int x = 0; x < fw; x++) {
						byte c = frames[i].D[y * fw + x];
						if (c == 0) continue;
						for (int j = 0; j < zoom; j++)
							for (int k = 0; k < zoom; k++)
								bmp.SetPixel(col * pw + x * zoom + k, row * ph + y * zoom + j, PAL[style][c]);
					}
			}
			bmp.Save(preview, ImageFormat.Png);
		}
	}

	static Pix[] Frames(int n, int w, int h, Action<Pix, int> draw) {
		Pix[] arr = new Pix[n];
		for (int i = 0; i < n; i++) {
			arr[i] = new Pix(w, h);
			draw(arr[i], i);
		}
		return arr;
	}

	static void Main(string[] args) {
		try {
			Run(args);
		} catch (Exception ex) {
			Console.WriteLine(ex.GetType().FullName);
			Console.WriteLine(ex.Message);
			Console.WriteLine(ex.StackTrace);
			Environment.ExitCode = 1;
		}
	}

	static void Run(string[] args) {
		string outDir = args.Length > 0 ? args[0] : ".";
		string prevDir = args.Length > 1 ? args[1] : outDir;
		string only = args.Length > 2 ? args[2] : null;
		string frameDir = Path.Combine(AppDomain.CurrentDomain.BaseDirectory, "frames");
		InitPalette();
		Directory.CreateDirectory(outDir);
		Directory.CreateDirectory(prevDir);

		string[] ids = { "tide", "fate", "shadow", "soul", "verdict", "hymn" };
		for (int s = 0; s < ids.Length; s++) {
			if (only != null && only != ids[s]) continue;
			Pix[] sk = LoadFrames(Path.Combine(frameDir, ids[s] + "_skill.txt"), SKILL_W, SKILL_H, SKILL_N);
			Export(sk, SKILL_W, SKILL_H, s,
					Path.Combine(outDir, ids[s] + "_skill.png"),
					Path.Combine(prevDir, "preview_" + ids[s] + "_skill.png"), 5, 3);
			Pix[] hf = LoadFrames(Path.Combine(frameDir, ids[s] + "_hit.txt"), HIT_W, HIT_H, HIT_N);
			Export(hf, HIT_W, HIT_H, s,
					Path.Combine(outDir, ids[s] + "_hit.png"),
					Path.Combine(prevDir, "preview_" + ids[s] + "_hit.png"), 6, 4);
			Console.WriteLine(ids[s] + "：手工像素帧导出完成");
		}
	}
}

/*
 * Lord of Mysteries conversion
 * Copyright (C) 2024-2026
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * 六条途径的专属视觉语言。
 *
 * 与 MysteriesAura 的通用圆环不同，这里每个途径都有独立的几何形状：
 * 水手是压扁的潮汐涟漪，占卜家是旋转的星芒与命运丝线，偷盗者是三道斜切影痕，
 * 收尸人是上升的魂焰柱，律师是六边判词法阵与垂直光柱，歌颂者是双层圣咏光环。
 * 命中、技能、地面冲击、序列爆发都复用同一套形状，保证“看到形状就知道是谁”。
 */
public class PathVFX {

	public static final int TIDE    = 0;
	public static final int FATE    = 1;
	public static final int SHADOW  = 2;
	public static final int SOUL    = 3;
	public static final int VERDICT = 4;
	public static final int HYMN    = 5;

	//攻击形态：同一条途径里，范围 / 贯穿 / 弹射 / 单体要长得不一样
	public static final int V_BASE  = 0;
	public static final int V_WAVE  = 1;
	public static final int V_LANCE = 2;
	public static final int V_CHAIN = 3;
	public static final int V_SPIKE = 4;

	//每个途径四档颜色：核心高光、主体、暗部、点缀
	private static final int[][] PALETTE = {
			{ 0xEAFBFF, 0x3FC8F0, 0x0B3C63, 0xB6F0FF },	//水手：深海青与浪花白
			{ 0xFFF3C8, 0xA96BFF, 0x2E1252, 0x7FD8FF },	//占卜家：紫罗兰与星金
			{ 0xEAD8FF, 0x8B3BE0, 0x1A0A26, 0xFF3B6B },	//偷盗者：暗紫与赃物血红
			{ 0xF2FFFB, 0x5FE0C0, 0x0E332C, 0xCFFFE8 },	//收尸人：骨白与幽绿魂光
			{ 0xFFFDF0, 0xD9C27A, 0x22304A, 0xFF4D5E },	//律师：白金与判词朱红
			{ 0xFFF6DE, 0xFFB347, 0x5A2600, 0xFF7FB0 }	//歌颂者：暖金与赞美诗粉
	};

	//形状编号
	private static final int P_WAVE  = 0;
	private static final int P_STAR  = 1;
	private static final int P_CLAW  = 2;
	private static final int P_FLAME = 3;
	private static final int P_SEAL  = 4;
	private static final int P_HALO  = 5;

	private static final float PI2 = 6.2831855f;

	//光点贴图边长，所有 Sigil 节点统一用它做缩放基准
	private static final float DOT = 8f;

	//粒子类型（对应 specks.png 的图集序号）与运动模式
	private static final int[][] MOTES = {
			{ 12 },	//水手：气泡
			{ 1 },	//占卜家：星芒
			{ 14 },	//偷盗者：金币
			{ 6 },	//收尸人：骨屑
			{ 2 },	//律师：光点
			{ 9 }	//歌颂者：音符
	};
	private static final int[] MOTE_MODE = {
			Mote.RISE, Mote.BURST, Mote.BURST, Mote.FALL, Mote.BURST, Mote.RISE
	};

	private static SmartTexture glow;

	//同一帧里命中过多时（怒涛/圣焰这类范围攻击），只让前几下显示完整描边
	private static float hitStamp = -1f;
	private static int hitCount = 0;

	public static int heroSignature() {
		if ( Dungeon.hero == null || Dungeon.hero.heroClass == null ) return -1;
		switch ( Dungeon.hero.heroClass ) {
			case WARRIOR:  return TIDE;
			case MAGE:     return FATE;
			case ROGUE:    return SHADOW;
			case HUNTRESS: return SOUL;
			case DUELIST:  return VERDICT;
			case CLERIC:   return HYMN;
		}
		return -1;
	}

	/** 英雄是否真的在场景里，避免读档、结算界面调用特效时炸空指针。 */
	public static boolean heroActive() {
		return Dungeon.hero != null
				&& Dungeon.hero.sprite != null
				&& Dungeon.hero.sprite.parent != null;
	}

	private static int core( int s )   { return PALETTE[s][0]; }
	private static int main( int s )   { return PALETTE[s][1]; }
	private static int deep( int s )   { return PALETTE[s][2]; }
	private static int accent( int s ) { return PALETTE[s][3]; }

	//像素光点：8x8 硬边菱形，分 4 档亮度，最近邻采样。
	//像素特效靠硬边和少色阶立住形体，柔光渐变反而会糊成一片。
	private static SmartTexture glow() {
		if ( glow == null ) {
			final int size = (int)DOT;
			SmartTexture tx = TextureCache.create( "pathvfx.pixel", size, size );
			Pixmap p = tx.bitmap;
			p.setBlending( Pixmap.Blending.None );
			for ( int y = 0; y < size; y++ ) {
				for ( int x = 0; x < size; x++ ) {
					int mdx = Math.abs( x * 2 - (size - 1) );
					int mdy = Math.abs( y * 2 - (size - 1) );
					int d = (mdx + mdy) / 2;
					float a;
					if ( d <= 1 )      a = 1f;
					else if ( d == 2 ) a = 0.8f;
					else if ( d == 3 ) a = 0.45f;
					else if ( d == 4 ) a = 0.15f;
					else               a = 0f;
					p.setColor( 1f, 1f, 1f, a );
					p.drawPixel( x, y );
				}
			}
			p.setBlending( Pixmap.Blending.SourceOver );
			tx.filter( Texture.NEAREST, Texture.NEAREST );
			tx.reload();
			glow = tx;
		}
		return glow;
	}

	// ===== 对外接口：普攻命中 =====

	public static void hit( Char target ) {
		hit( target, V_BASE );
	}

	public static void hit( Char target, int variant ) {
		int s = heroSignature();
		if ( s < 0 || !heroActive() ) return;
		if ( target == null || target.sprite == null || target.sprite.parent == null ) return;

		//同帧命中的敌人越多，单个命中越简化，避免范围攻击时满屏光点
		if ( Game.timeTotal != hitStamp ) {
			hitStamp = Game.timeTotal;
			hitCount = 0;
		}
		boolean full = hitCount++ < 4;

		//命中主体：该途径自己的逐帧像素动画。
		//之前这里还叠了一层加色柔光点，糊在贴图上反而看不出画的是什么，现已去掉。
		PathFXMovie.playHit( target );

		Emitter icons = CellEmitter.get( target.pos );
		if ( icons != null ) icons.burst( new MoteFactory( s, 0.85f ), full ? 3 : 1 );
	}

	// ===== 对外接口：贯穿 / 弹射 =====

	/** 直线贯穿：从施法者划到目标的一道光矛。 */
	public static void lance( Char from, Char to ) {
		trail( from, to, 10, 0f, 12, 5f );
	}

	/** 连锁弹射：两段折线，把第一目标连到第二目标。 */
	public static void chain( Char from, Char to ) {
		trail( from, to, 10, 10f, 14, 4f );
	}

	private static void trail( Char from, Char to, int count, float bend, int particles, float jitter ) {
		int s = heroSignature();
		if ( s < 0 || !heroActive() ) return;
		if ( from == null || to == null ) return;
		if ( from.sprite == null || to.sprite == null ) return;

		PointF a = from.sprite.center();
		PointF b = to.sprite.center();
		Emitter e = CellEmitter.center( to.pos );
		if ( e == null ) return;

		e.burst( new TrailFactory( s, a.x, a.y, b.x, b.y, bend, jitter, particles ), particles );
	}

	// ===== 对外接口：近战挥砍轨迹 =====

	/**
	 * 从攻击者划向目标的一道弧形轨迹，让普攻有明确的挥砍方向，
	 * 而不是只有命中点爆开。
	 */
	public static void swing( Char attacker, Char target ) {
		int s = heroSignature();
		if ( s < 0 || !heroActive() ) return;
		if ( attacker == null || target == null ) return;
		if ( attacker.sprite == null || target.sprite == null ) return;

		PointF a = attacker.sprite.center();
		PointF t = target.sprite.center();
		Emitter e = CellEmitter.center( target.pos );
		if ( e == null ) return;

		e.burst( new SwingFactory( s, a.x, a.y, t.x, t.y ), 7 );
	}

	// ===== 对外接口：护甲技能施放 =====

	public static void cast( Char c ) {
		cast( c, 34f, 0.8f );
	}

	public static void cast( Char c, float radius, float duration ) {
		int s = heroSignature();
		if ( s < 0 || !heroActive() ) return;
		if ( c == null || c.sprite == null || c.sprite.parent == null ) return;

		//技能主体换成该途径自己的逐帧像素动画
		PathFXMovie.playSkill( c );
		motes( c.pos, s, 5, 1.1f );
		//极轻的镜头震动，强调“技能真的发动了”
		if ( Camera.main != null ) Camera.main.shake( 0.16f, 2f );
	}

	// ===== 对外接口：地面范围 =====

	public static void area( int cell ) {
		area( cell, V_WAVE );
	}

	public static void area( int cell, int variant ) {
		int s = heroSignature();
		if ( s < 0 || !heroActive() || cell < 0 ) return;

		Emitter e = CellEmitter.center( cell );
		if ( e == null || e.parent == null ) return;

		PointF p = DungeonTilemap.raisedTileCenterToWorld( cell );
		spawn( new Sigil( patternOf( s ), s, p.x, p.y, 26f, 0.45f ), e.parent );

		if ( variant == V_WAVE ) {
			e.burst( new RingFactory( s, 22, 27f, 0.4f ), 22 );
		} else if ( variant == V_SPIKE ) {
			e.burst( new RayFactory( s, 8, 22f ), 8 );
		}
		e.burst( new MoteFactory( s, 0.85f ), 8 );
	}

	// ===== 对外接口：召唤/变身的光柱 =====

	public static void rise( Char c ) {
		int s = heroSignature();
		if ( s < 0 || !heroActive() ) return;
		if ( c == null || c.sprite == null ) return;

		Emitter e = CellEmitter.get( c.pos );
		if ( e == null ) return;
		e.burst( new MoteFactory( s, 1.2f ), 20 );

		PointF p = c.sprite.center();
		spawn( new Sigil( patternOf( s ), s, p.x, p.y + 4f, 24f, 0.6f ), c.sprite.parent );
	}

	// ===== 对外接口：补给类雾气 =====

	public static void mist( Char c ) {
		int s = heroSignature();
		if ( s < 0 || !heroActive() ) return;
		if ( c == null || c.sprite == null ) return;

		Emitter e = CellEmitter.get( c.pos );
		if ( e != null ) e.burst( new MoteFactory( s, 1f ), 14 );

		PointF p = c.sprite.center();
		spawn( new Sigil( patternOf( s ), s, p.x, p.y, 18f, 0.5f ), c.sprite.parent );
	}

	// ===== 对外接口：序列爆发 =====

	public static void burst( Char c ) {
		int s = heroSignature();
		if ( s < 0 || !heroActive() ) return;
		if ( c == null || c.sprite == null || c.sprite.parent == null ) return;

		PointF p = c.sprite.center();
		spawn( new Sigil( P_HALO, s, p.x, p.y, 46f, 1.1f ), c.sprite.parent );
		motes( c.pos, s, 18, 1.5f );
	}

	private static int patternOf( int signature ) {
		switch ( signature ) {
			case TIDE:    return P_WAVE;
			case FATE:    return P_STAR;
			case SHADOW:  return P_CLAW;
			case SOUL:    return P_FLAME;
			case VERDICT: return P_SEAL;
			case HYMN:    return P_HALO;
		}
		return P_HALO;
	}

	private static void spawn( Sigil sigil, Group parent ) {
		if ( parent != null ) parent.add( sigil );
	}

	private static void motes( int cell, int style, int count, float power ) {
		if ( cell < 0 ) return;
		Emitter e = CellEmitter.get( cell );
		if ( e == null ) return;
		e.burst( new MoteFactory( style, power ), count );
	}

	// ===== 形状本体 =====

	//每种形状最多用到的光点数；84 之后固定留给中心闪光与收尾余波
	private static final int MAX_NODES = 104;
	private static final int SHAPE_LIMIT = 84;

	/**
	 * 一组柔光点按途径形状排布，逐帧改写位置/大小/透明度。
	 * 点是密集描边而不是零散撒点，所以能连成水波、爪痕、火焰这类连续轮廓；
	 * 整组叠加混合后读起来是发光的符文/潮汐，而不是贴图。
	 */
	private static class Sigil extends Group {

		private final int pattern;
		private final float radius;
		private final float span;
		private final float cx;
		private final float cy;
		private final Image[] nodes;
		private final int[] colors = new int[4];
		private int cursor;
		private float time;
		//整体缩放：起手收缩、收尾外扩
		private float grow = 1f;

		Sigil( int pattern, int style, float cx, float cy, float radius, float span ) {
			this.pattern = pattern;
			this.cx = cx;
			this.cy = cy;
			this.radius = radius;
			//像素特效应短促有力，最长不超过 0.75 秒
			this.span = Math.max( 0.12f, Math.min( 0.75f, span ) );

			colors[0] = core( style );
			colors[1] = main( style );
			colors[2] = accent( style );
			colors[3] = deep( style );

			nodes = new Image[MAX_NODES];
			for ( int i = 0; i < MAX_NODES; i++ ) {
				Image d = new Image( glow() );
				d.originToCenter();
				d.visible = false;
				nodes[i] = d;
				add( d );
			}
			layout( 0f );
		}

		@Override
		public void update() {
			time += Game.elapsed;
			float p = Math.min( 1f, time / span );
			layout( p );
			if ( time >= span ) {
				finish();
			} else {
				super.update();
			}
		}

		@Override
		public void draw() {
			Blending.setLightMode();
			super.draw();
			Blending.setNormalMode();
		}

		private void finish() {
			for ( Image d : nodes ) {
				if ( d != null ) d.destroy();
			}
			killAndErase();
		}

		private void layout( float p ) {
			//三段式：阵纹浮现 → 稳定发光 → 外扩余波
			float fade;
			if ( p < 0.18f ) {
				float q = p / 0.18f;
				fade = q;
				grow = 0.68f + 0.32f * q;
			} else if ( p < 0.6f ) {
				fade = 1f;
				grow = 1f;
			} else {
				float q = (p - 0.6f) / 0.4f;
				fade = 1f - q * q;
				grow = 1f + 0.34f * q;
			}

			cursor = 0;
			switch ( pattern ) {
				case P_WAVE:    wave( p, fade );    break;
				case P_STAR:    star( p, fade );    break;
				case P_CLAW:    claw( p, fade );    break;
				case P_FLAME:   flame( p, fade );   break;
				case P_SEAL:    seal( p, fade );    break;
				case P_HALO:    halo( p, fade );    break;
				default:        halo( p, fade );    break;
			}
			for ( int i = cursor; i < SHAPE_LIMIT; i++ ) {
				nodes[i].visible = false;
			}

			//起手的一瞬白光，让技能有无到有的爆发感
			float flash = p < 0.18f ? 1f - p / 0.18f : 0f;
			putFixed( SHAPE_LIMIT, 0, 0, 22f + 10f * flash, flash * 0.72f, 0 );
			putFixed( SHAPE_LIMIT + 1, 0, 0, 12f, flash * 0.45f, 1 );

			//收尾向外推开的一圈余波
			float wave = p > 0.55f ? (p - 0.55f) / 0.45f : 0f;
			for ( int i = 0; i < 18; i++ ) {
				if ( wave <= 0f ) {
					putFixed( SHAPE_LIMIT + 2 + i, 0, 0, 4f, 0f, 2 );
					continue;
				}
				float ang = i * PI2 / 18f;
				float rr = radius * (1.0f + 0.55f * wave);
				putFixed( SHAPE_LIMIT + 2 + i,
						(float)Math.cos( ang ) * rr, (float)Math.sin( ang ) * rr,
						4.5f * (1f - 0.5f * wave), (1f - wave) * 0.4f, 2 );
			}
		}

		//把一个光点放到相对中心的偏移位置
		private void put( float dx, float dy, float size, float a, int slot ) {
			if ( cursor >= SHAPE_LIMIT || a <= 0.02f ) return;
			place( nodes[cursor++], dx, dy, size, a, slot );
		}

		//固定槽位，供闪光与余波使用，不占用形状自己的额度
		private void putFixed( int index, float dx, float dy, float size, float a, int slot ) {
			if ( index < 0 || index >= MAX_NODES ) return;
			if ( a <= 0.02f ) {
				nodes[index].visible = false;
				return;
			}
			place( nodes[index], dx, dy, size, a, slot );
		}

		private void place( Image d, float dx, float dy, float size, float a, int slot ) {
			d.hardlight( colors[slot] );
			d.visible = true;
			d.scale.set( Math.max( 0.25f, size ) / DOT );
			//origin 在中心，所以左上角 = 中心 - 未缩放宽度的一半
			d.x = cx + dx * grow - DOT / 2f;
			d.y = cy + dy * grow - DOT / 2f;
			d.alpha( Math.min( 1f, a ) );
		}

		//沿直线均匀铺一串点，用来画笔画
		private void line( float x0, float y0, float x1, float y1,
						   int n, float s0, float s1, float a, int slot ) {
			for ( int i = 0; i < n; i++ ) {
				float t = n == 1 ? 0f : i / (float)(n - 1);
				put( x0 + (x1 - x0) * t, y0 + (y1 - y0) * t,
						s0 + (s1 - s0) * t, a, slot );
			}
		}

		//椭圆环
		private void ring( float rx, float ry, int n, float phase, float size, float a, int slot ) {
			for ( int i = 0; i < n; i++ ) {
				float ang = phase + i * PI2 / n;
				put( (float)Math.cos( ang ) * rx, (float)Math.sin( ang ) * ry, size, a, slot );
			}
		}

		//水手：向外扩散的压扁涟漪 + 向上溅起的水珠
		private void wave( float p, float fade ) {
			float spin = p * 1.0f;
			float spread = 0.45f + 0.55f * p;
			ring( radius * spread, radius * spread * 0.42f, 26, spin, 9f, fade, 1 );
			ring( radius * spread * 0.62f, radius * spread * 0.26f, 26, -spin * 1.3f,
					7f, fade * 0.8f, 0 );
			for ( int i = 0; i < 8; i++ ) {
				float t = i / 7f;
				float x = (t - 0.5f) * radius * 1.15f + (float)Math.sin( t * 9f + p * 5f ) * 2.5f;
				float y = radius * 0.30f - p * radius * (0.75f + 0.6f * t);
				put( x, y, 6f, fade * (1f - 0.35f * t), 0 );
			}
			//环上的浪尖泡沫，明灭不一
			for ( int i = 0; i < 6; i++ ) {
				float ang = i * PI2 / 6f + spin;
				float a = fade * (0.5f + 0.5f * (float)Math.abs( Math.sin( p * 9f + i ) ));
				put( (float)Math.cos( ang ) * radius * spread,
						(float)Math.sin( ang ) * radius * spread * 0.42f, 12f, a, 0 );
			}
		}

		//占卜家：一只灵视之眼 + 竖瞳 + 四道命运星芒
		private void star( float p, float fade ) {
			float spin = p * 1.6f;
			ring( radius * 0.95f, radius * 0.5f, 28, 0f, 8f, fade * 0.95f, 1 );
			line( 0, -radius * 0.34f, 0, radius * 0.34f, 6, 8f, 8f, fade, 0 );
			for ( int arm = 0; arm < 4; arm++ ) {
				float ang = arm * (PI2 / 4f) + spin;
				float ca = (float)Math.cos( ang );
				float sa = (float)Math.sin( ang );
				for ( int i = 0; i < 6; i++ ) {
					float t = 0.4f + 0.16f * i;
					put( ca * radius * t, sa * radius * t,
							7f - 0.9f * i, fade * (0.95f - 0.1f * i), i >= 5 ? 0 : 2 );
				}
			}
			//眼后垂下的三条命运丝线，轻微摆动
			for ( int t = 0; t < 4; t++ ) {
				float ang = t * (PI2 / 4f) + spin + 0.35f;
				for ( int i = 0; i < 3; i++ ) {
					float d = 1.05f + 0.13f * i;
					put( (float)Math.cos( ang ) * radius * d
									+ (float)Math.sin( p * 4f + t ) * 2f,
							(float)Math.sin( ang ) * radius * d,
							3.2f, fade * (0.7f - 0.15f * i), 2 );
				}
			}
		}

		//偷盗者：三道平行的斜切爪痕 + 被撕出的赃物火星
		private void claw( float p, float fade ) {
			for ( int s = 0; s < 3; s++ ) {
				float off = (s - 1) * radius * 0.5f;
				line( -radius * 0.8f, radius * 0.5f + off,
						radius * 0.6f, -radius * 0.5f + off,
						14, 5f, 2.5f, fade * 0.95f, s == 1 ? 0 : 1 );
			}
			for ( int i = 0; i < 6; i++ ) {
				float ang = i * PI2 / 6f + 0.5f;
				float r = radius * (1.05f + 0.1f * p);
				put( (float)Math.cos( ang ) * r, (float)Math.sin( ang ) * r, 4f, fade * 0.8f, 3 );
			}
			//被爪痕撕开的第二重残影，略微滞后
			for ( int s = 0; s < 3; s++ ) {
				float off = (s - 1) * radius * 0.5f;
				for ( int i = 0; i < 3; i++ ) {
					float k = i / 2f;
					put( -radius * 0.7f + k * radius * 1.0f + 3f,
							radius * 0.45f - k * radius * 0.8f + off,
							4f, fade * 0.35f, 3 );
				}
			}
		}

		//收尸人：三簇摇摆上升的魂焰 + 底部余烬
		private void flame( float p, float fade ) {
			//底层的一团柔光，避免火焰看起来像插在地上的草
			put( 0, radius * 0.42f, 20f, fade * 0.45f, 1 );
			for ( int t = 0; t < 3; t++ ) {
				float baseX = (t - 1) * radius * 0.30f;
				float topY = -radius * (t == 1 ? 1.05f : 0.62f);
				for ( int i = 0; i < 12; i++ ) {
					float k = i / 11f;
					float x = baseX + (float)Math.sin( k * 3.4f + t * 1.7f + p * 2f )
							* radius * 0.16f * k;
					float y = radius * 0.42f + (topY - radius * 0.42f) * k;
					put( x, y, 12f * (1f - k * 0.62f), fade * (1f - k * 0.32f),
							t == 1 ? 0 : 1 );
				}
			}
			for ( int i = 0; i < 8; i++ ) {
				float t = i / 7f;
				put( (t - 0.5f) * radius * 1.0f, radius * 0.46f, 5f, fade * 0.7f, 3 );
			}
			//焰心的白热内芯，比外焰升得更快
			for ( int i = 0; i < 8; i++ ) {
				float k = i / 7f;
				float y = radius * 0.35f - k * radius * 1.55f;
				put( (float)Math.sin( k * 4f + p * 5f ) * radius * 0.10f, y,
						7f * (1f - 0.55f * k), fade * 0.95f, 0 );
			}
		}

		//律师：内外两层六边判词法阵 + 六个向外钉出的角标
		private void seal( float p, float fade ) {
			float spin = p * 0.6f;
			for ( int i = 0; i < 30; i++ ) {
				float ang = i * PI2 / 30f + spin;
				float r = radius * 0.88f * (0.93f + 0.07f * (float)Math.cos( ang * 6f ));
				put( (float)Math.cos( ang ) * r, (float)Math.sin( ang ) * r * 0.9f,
						8f, fade, 1 );
			}
			for ( int i = 0; i < 18; i++ ) {
				float ang = i * PI2 / 18f - spin * 1.4f;
				float r = radius * 0.5f * (0.9f + 0.1f * (float)Math.cos( ang * 6f ));
				put( (float)Math.cos( ang ) * r, (float)Math.sin( ang ) * r * 0.9f,
						6f, fade, 2 );
			}
			for ( int s = 0; s < 6; s++ ) {
				float ang = s * PI2 / 6f + spin;
				float ca = (float)Math.cos( ang );
				float sa = (float)Math.sin( ang );
				for ( int i = 0; i < 2; i++ ) {
					float r = radius * (0.97f + 0.09f * i);
					put( ca * r, sa * r * 0.9f, 4.5f - i, fade * 0.9f, 0 );
				}
			}
			//六个角标上的判词符，错拍闪烁
			for ( int s = 0; s < 6; s++ ) {
				float ang = s * PI2 / 6f + spin;
				float a = fade * (0.5f + 0.5f * (float)Math.abs(
						Math.sin( p * 16f + s * 1.3f ) ));
				put( (float)Math.cos( ang ) * radius * 1.07f,
						(float)Math.sin( ang ) * radius * 1.07f * 0.9f, 6f, a, 0 );
			}
		}

		//歌颂者：双层反向圣咏光环 + 八道向外扬起的圣芒
		private void halo( float p, float fade ) {
			float spin = p * 1.4f;
			ring( radius * 0.42f, radius * 0.42f, 20, spin, 7f, fade, 0 );
			ring( radius * 0.85f, radius * 0.85f, 26, -spin * 0.8f, 5.5f, fade * 0.85f, 1 );
			for ( int r = 0; r < 8; r++ ) {
				float ang = r * PI2 / 8f + spin * 0.4f;
				for ( int i = 0; i < 3; i++ ) {
					float rr = radius * (0.95f + 0.13f * i) * (1f + 0.06f * p);
					put( (float)Math.cos( ang ) * rr, (float)Math.sin( ang ) * rr,
							4.5f - 0.8f * i, fade * (0.9f - 0.2f * i), i >= 2 ? 0 : 2 );
				}
			}
			//随圣咏向上飘的音符光点
			for ( int i = 0; i < 8; i++ ) {
				float ang = i * (PI2 / 8f) - spin;
				float rr = radius * (0.62f + 0.32f * (i % 2));
				put( (float)Math.cos( ang ) * rr,
						(float)Math.sin( ang ) * rr - p * radius * 0.38f,
						5f, fade * 0.6f, 2 );
			}
		}
	}

	// ===== 带形状的小粒子 =====

	/**
	 * 普攻命中的描边粒子：按途径轮廓铺 12 个柔光点，寿命极短。
	 * 走 Emitter 回收池，不会像完整法阵那样每次挥砍都新建几十个对象。
	 */
	public static class FlashFactory extends Emitter.Factory {

		private final int style;
		private float dx, dy, size;
		private boolean bright;

		public FlashFactory( int style ) {
			this.style = style;
		}

		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			point( index );
			((GlowMote)emitter.recycle( GlowMote.class ))
					.reset( x + dx, y + dy, bright ? core( style ) : main( style ), size, 0.18f );
		}

		@Override
		public boolean lightMode() {
			return true;
		}

		//12 个点按途径排成一小段轮廓
		private void point( int i ) {
			bright = (i % 5 == 0);
			switch ( style ) {
				case TIDE:
					if ( i < 9 ) {
						float ang = (float)Math.PI * i / 8f;
						dx = (float)Math.cos( ang ) * 10f;
						dy = (float)Math.sin( ang ) * 3.4f;
						size = 5f;
					} else {
						int k = i - 9;
						dx = (k - 2) * 3.2f;
						dy = -6f - k * 2.6f;
						size = 4f;
					}
					break;

				case FATE:
					if ( i < 8 ) {
						int arm = i % 4;
						float d = (i / 4 + 1) * 0.42f;
						dx = (float)Math.cos( arm * (PI2 / 4f) ) * 10f * d;
						dy = (float)Math.sin( arm * (PI2 / 4f) ) * 10f * d;
						size = 5f;
					} else {
						dx = 0;
						dy = 0;
						size = 6f;
					}
					break;

				case SHADOW:
					dx = -7f + (i / 3) / 3f * 11f;
					dy = 6f - (i / 3) / 3f * 11f + (i % 3 - 1) * 5f;
					size = 4.5f;
					break;

				case SOUL:
					dx = (i % 3 - 1) * 4f + (float)Math.sin( (i / 3) * 0.9f ) * 2f;
					dy = 5f - (i / 3) / 3f * 12f;
					size = 5.5f - (i / 3) * 0.5f;
					break;

				case VERDICT:
					if ( i < 6 ) {
						float ang = i * PI2 / 6f;
						dx = (float)Math.cos( ang ) * 9f;
						dy = (float)Math.sin( ang ) * 9f * 0.9f;
						size = 4.5f;
					} else {
						float ang = i * PI2 / 6f;
						dx = (float)Math.cos( ang ) * 4f;
						dy = (float)Math.sin( ang ) * 4f;
						size = 4f;
					}
					break;

				default:
					if ( i < 6 ) {
						float ang = i * PI2 / 6f;
						dx = (float)Math.cos( ang ) * 4.5f;
						dy = (float)Math.sin( ang ) * 4.5f;
						size = 5f;
					} else {
						float ang = i * PI2 / 6f;
						dx = (float)Math.cos( ang ) * 9.5f;
						dy = (float)Math.sin( ang ) * 9.5f;
						size = 4f;
					}
					break;
			}
		}
	}

	/** 近战挥砍轨迹：沿攻击线偏移出一小段弧，末端渐隐。 */
	public static class SwingFactory extends Emitter.Factory {

		private final int style;
		private final float ax, ay, tx, ty;

		public SwingFactory( int style, float ax, float ay, float tx, float ty ) {
			this.style = style;
			this.ax = ax;
			this.ay = ay;
			this.tx = tx;
			this.ty = ty;
		}

		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			float t = (index + 1) / 7f;

			float dx = tx - ax;
			float dy = ty - ay;
			float len = (float)Math.sqrt( dx * dx + dy * dy );
			if ( len < 1f ) len = 1f;
			float nx = -dy / len;
			float ny = dx / len;

			//沿法线方向拱起，形成弧线而不是直线
			float arc = (float)Math.sin( t * Math.PI ) * 6f;
			float px = ax + dx * t + nx * arc;
			float py = ay + dy * t + ny * arc;

			//尾段错开一格并压暗，做出 1~2 帧的断裂残影
			float mul = 1f;
			if ( t > 0.62f ) {
				px += nx * 3f;
				py += ny * 3f;
				mul = 0.35f;
			}

			float size = 11f - 5f * t;
			((GlowMote)emitter.recycle( GlowMote.class ))
					.reset( px, py, t < 0.5f ? core( style ) : main( style ), size, 0.1f, mul );
		}

		@Override
		public boolean lightMode() {
			return true;
		}
	}

	/** 范围冲击：一圈等距光点，squash 小于 1 时压成水波。 */
	public static class RingFactory extends Emitter.Factory {

		private final int style;
		private final int count;
		private final float radius;
		private final float squash;

		public RingFactory( int style, int count, float radius, float squash ) {
			this.style = style;
			this.count = count;
			this.radius = radius;
			this.squash = squash;
		}

		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			float ang = index * PI2 / count;
			((GlowMote)emitter.recycle( GlowMote.class )).reset(
					x + (float)Math.cos( ang ) * radius,
					y + (float)Math.sin( ang ) * radius * squash,
					index % 3 == 0 ? core( style ) : main( style ), 6f, 0.22f );
		}

		@Override
		public boolean lightMode() {
			return true;
		}
	}

	/** 单体爆发：八道向外刺出的短芒。 */
	public static class RayFactory extends Emitter.Factory {

		private final int style;
		private final int count;
		private final float length;

		public RayFactory( int style, int count, float length ) {
			this.style = style;
			this.count = count;
			this.length = length;
		}

		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			float ang = index * PI2 / count;
			float len = length * (index % 2 == 0 ? 1f : 0.6f);
			((GlowMote)emitter.recycle( GlowMote.class )).reset(
					x + (float)Math.cos( ang ) * len,
					y + (float)Math.sin( ang ) * len,
					index % 2 == 0 ? core( style ) : accent( style ), 5f, 0.16f );
		}

		@Override
		public boolean lightMode() {
			return true;
		}
	}

	/** 冲击帧：1~2 帧的过曝十字 + 四向碎片，像素特效里最容易读出“打中了”的一拍。 */
	public static class ImpactFactory extends Emitter.Factory {

		private final int style;

		public ImpactFactory( int style ) {
			this.style = style;
		}

		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			float dx = 0, dy = 0, size = 5f;
			int color = 0xFFFFFF;

			switch ( index ) {
				case 0: size = 9f; break;
				case 1: dx = 4; size = 6f; break;
				case 2: dx = -4; size = 6f; break;
				case 3: dy = 4; size = 6f; break;
				case 4: dy = -4; size = 6f; break;
				case 5: dx = 7; dy = 7; size = 4f; color = core( style ); break;
				case 6: dx = -7; dy = 7; size = 4f; color = core( style ); break;
				case 7: dx = 7; dy = -7; size = 4f; color = core( style ); break;
				default: dx = -7; dy = -7; size = 4f; color = core( style ); break;
			}

			((GlowMote)emitter.recycle( GlowMote.class ))
					.reset( x + dx, y + dy, color, size, 0.07f, 1f );
		}

		@Override
		public boolean lightMode() {
			return true;
		}
	}

	/** 贯穿与弹射的轨迹：沿两点连线铺点，bend 让路线拱起成折线。 */
	public static class TrailFactory extends Emitter.Factory {

		private final int style;
		private final int count;
		private final float ax, ay, bx, by, bend, jitter;

		public TrailFactory( int style, float ax, float ay, float bx, float by,
							 float bend, float jitter, int count ) {
			this.style = style;
			this.ax = ax;
			this.ay = ay;
			this.bx = bx;
			this.by = by;
			this.bend = bend;
			this.jitter = jitter;
			this.count = count;
		}

		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			float t = (index + 1f) / count;

			float dx = bx - ax;
			float dy = by - ay;
			float len = (float)Math.sqrt( dx * dx + dy * dy );
			if ( len < 1f ) len = 1f;

			float arc = (float)Math.sin( t * Math.PI ) * bend;
			float px = ax + dx * t - dy / len * arc + Random.Float( -jitter, jitter );
			float py = ay + dy * t + dx / len * arc + Random.Float( -jitter, jitter );

			((GlowMote)emitter.recycle( GlowMote.class )).reset(
					px, py, t < 0.5f ? core( style ) : main( style ),
					7f - 3f * t, 0.14f );
		}

		@Override
		public boolean lightMode() {
			return true;
		}
	}

	/** 命中描边用的柔光点，可被 Emitter 回收复用。 */
	public static class GlowMote extends Image {

		private float span;
		private float life;
		private float base;
		private float alphaMul = 1f;

		public GlowMote() {
			super( glow() );
			originToCenter();
		}

		public void reset( float x, float y, int color, float size, float duration ) {
			reset( x, y, color, size, duration, 1f );
		}

		public void reset( float x, float y, int color, float size, float duration, float mul ) {
			resetColor();
			hardlight( color );
			//像素特效用整数尺寸，避免出现半像素毛边
			base = Math.max( 2f, Math.round( size ) );
			scale.set( base / DOT );
			this.x = x - DOT / 2f;
			this.y = y - DOT / 2f;
			alphaMul = mul;
			alpha( mul );
			speed.set( 0 );
			acc.set( 0 );
			span = duration;
			life = duration;
			revive();
		}

		@Override
		public void update() {
			life -= Game.elapsed;
			if ( life <= 0 ) {
				killAndErase();
				return;
			}
			float p = 1f - life / span;
			//保持满亮到最后 40% 再快速熄灭，像逐帧特效的收尾
			alpha( (p < 0.6f ? 1f : (1f - p) / 0.4f) * alphaMul );
		}
	}

	/**
	 * 直接取 specks.png 的图标：气泡、星芒、金币、骨屑、光点、音符。
	 * 保留图标原色，只做透明度与缩放变化，所以一眼就能看出是哪条途径。
	 */
	public static class Mote extends Image {

		public static final int RISE  = 0;
		public static final int FALL  = 1;
		public static final int BURST = 2;

		private float span;
		private float life;
		private float base;

		public Mote() {
			super( Assets.Effects.SPECKS );
		}

		public void reset( float x, float y, int frame, int mode, float size, float duration ) {
			frame( texture.uvRect( (frame % 18) * 7, 0, (frame % 18) * 7 + 7, 7 ) );
			originToCenter();
			resetColor();

			span = duration;
			life = duration * Random.Float( 0.85f, 1.15f );
			base = size;
			scale.set( size );

			this.x = x - width / 2f;
			this.y = y - height / 2f;

			angle = 0;
			angularSpeed = 0;
			speed.set( 0 );
			acc.set( 0 );

			switch ( mode ) {
				case RISE:
					speed.set( Random.Float( -7f, 7f ), Random.Float( -30f, -18f ) );
					acc.set( 0, -18f );
					break;
				case FALL:
					speed.set( Random.Float( -9f, 9f ), Random.Float( 10f, 24f ) );
					acc.set( 0, 42f );
					break;
				default:
					float a = Random.Float( PI2 );
					float v = Random.Float( 42f, 76f );
					speed.set( (float)Math.cos( a ) * v, (float)Math.sin( a ) * v );
					acc.set( -speed.x * 2.2f, -speed.y * 2.2f );
					break;
			}

			revive();
		}

		@Override
		public void update() {
			super.update();
			life -= Game.elapsed;
			if ( life <= 0 ) {
				killAndErase();
				return;
			}
			float p = 1f - life / span;
			alpha( p < 0.2f ? p * 5f : (1f - p) * 1.25f );
			scale.set( base * (0.55f + 0.45f * (1f - p)) );
		}
	}

	public static class MoteFactory extends Emitter.Factory {

		private final int style;
		private final float power;

		public MoteFactory( int style, float power ) {
			this.style = style;
			this.power = power;
		}

		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			int[] frames = MOTES[style];
			int frame = frames[index % frames.length];
			int mode = MOTE_MODE[style];
			float size = (0.55f + Random.Float( 0.4f )) * power;
			float duration = 0.5f + Random.Float( 0.3f );
			((Mote)emitter.recycle( Mote.class )).reset( x, y, frame, mode, size, duration );
		}

		@Override
		public boolean lightMode() {
			return false;
		}
	}
}

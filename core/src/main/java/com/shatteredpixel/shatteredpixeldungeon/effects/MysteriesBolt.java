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

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Visual;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Callback;
import com.watabou.utils.ColorMath;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * 诡秘向的神奇物品弹道/命中特效。
 *
 * 每件神奇物品都有自己的一套“灵性签名”：颜色、粒子寿命、粒子运动方式、
 * 命中时的光环形状都不同，用来和原版像素地牢的通用魔弹区分开。
 */
public class MysteriesBolt extends Emitter {

	//灵性签名
	public static final int SPIRIT  = 0;	//凝弹短哨：尖锐的金白弹丸
	public static final int EMBER   = 1;	//焚风提灯：上浮的火星
	public static final int FROST   = 2;	//霜噬怀表：缓慢飘落的霜屑
	public static final int ARC     = 3;	//雷鸣罗盘：高频抖动的电火花
	public static final int INK     = 4;	//蚀骨墨水瓶：坠落的墨滴
	public static final int VOID    = 5;	//湮灭透镜：细长的紫色裂隙碎片
	public static final int PRISM   = 6;	//棱光面镜：七彩流光
	public static final int EARTH   = 7;	//沃土铃铛：沉甸甸的土屑
	public static final int GALE    = 8;	//震荡香炉：向两侧张开的白色风环
	public static final int WHISPER = 9;	//低语头骨：缓慢上升的紫色低语
	public static final int WARD    = 10;	//守夜天平：对称展开的守望符文
	public static final int GROWTH  = 11;	//催生种囊：上升的种子与孢光
	public static final int BLOOD   = 12;	//引魂银针：坠落的暗红血珠
	public static final int FOG     = 13;	//灰雾：缓慢翻涌的灰白色雾气
	public static final int SOUL    = 14;	//引魂：上升的青白色灵魂

	private static final int[] CORE = {
			0xFFFBE0, 0xFFF0B0, 0xEAFEFF, 0xFFFFFF, 0xC8FF9A,
			0xF0D8FF, 0xFFFFFF, 0xFFE9A0, 0xFFFFFF, 0xE4C8FF,
			0xE0FFFF, 0xF0FFC0, 0xFFC8C8, 0xE8E8F0, 0xE0FFF4 };

	private static final int[] TRAIL_A = {
			0xFFD36B, 0xFF7A1A, 0x9BE8FF, 0x9ED8FF, 0x4A7A1A,
			0xA040FF, 0xFF8080, 0xB07A2A, 0xD8F0FF, 0x8A4AC8,
			0x66E0FF, 0x7FD03A, 0xD01A2A, 0x9A9AA8, 0x7FD8B0 };

	private static final int[] TRAIL_B = {
			0xFFB300, 0x8A1B00, 0x3A7AA8, 0x2A5CFF, 0x14200A,
			0x2A0A4A, 0x4060FF, 0x4A2E10, 0x88B8D8, 0x3A1050,
			0x1A4A80, 0x2A5010, 0x4A0008, 0x4A4A58, 0x2A6A50 };

	//弹体粒子基础尺寸
	private static final float[] SIZE = {
			2.5f, 4f, 3f, 3f, 3.5f,
			3f, 3f, 4f, 4.5f, 3.5f,
			3f, 3f, 3f, 5f, 3.5f };

	//弹体粒子寿命
	private static final float[] LIFE = {
			0.30f, 0.60f, 0.85f, 0.22f, 0.70f,
			0.45f, 0.50f, 0.55f, 0.50f, 0.90f,
			0.60f, 0.60f, 0.50f, 1.20f, 0.80f };

	//粒子运动模式：0 直线飘散 1 上升 2 下落 3 抖动 4 侧向张开 5 七彩
	private static final int[] MODE = {
			0, 1, 0, 3, 2,
			0, 5, 2, 4, 1,
			4, 1, 2, 1, 1 };

	//弹速
	private static final float[] SPEED = {
			300f, 210f, 240f, 360f, 230f,
			420f, 330f, 200f, 260f, 190f,
			240f, 220f, 260f, 150f, 220f };

	//命中光环
	private static final int[] IMPACT_RAYS   = { 8, 6, 6, 5, 7, 8, 8, 6, 12, 5, 6, 6, 5, 8, 6 };
	private static final float[] IMPACT_RADIUS = { 20, 32, 26, 24, 26, 30, 30, 24, 40, 26, 24, 26, 24, 36, 30 };
	private static final int[] BURST_COUNT   = { 10, 20, 16, 18, 16, 18, 22, 14, 24, 14, 14, 16, 14, 22, 18 };

	//技能光环用的主色
	public static int signatureColor( int style ){
		return CORE[style];
	}

	public static int impactRadius( int style ){
		return (int)IMPACT_RADIUS[style];
	}

	private Callback callback;

	private PointF dest;

	private float sx;
	private float sy;
	private float time;

	private int style;

	public float dirX = 1f;
	public float dirY = 0f;

	public void reset( int style, PointF from, PointF to, Callback callback ) {
		this.style = style;
		this.callback = callback;
		this.dest = to;

		x = from.x;
		y = from.y;
		width = 0;
		height = 0;

		PointF d = PointF.diff( to, from );
		float speed = SPEED[style];
		float len = d.length();
		dirX = len == 0 ? 1f : d.x / len;
		dirY = len == 0 ? 0f : d.y / len;
		sx = dirX * speed;
		sy = dirY * speed;
		time = len / speed;

		//先复活再开始发射，Emitter 才会在粒子散尽后自动回收
		revive();
		start( new Tint( style ), 0.012f, 0 );
	}

	public void reset( int style, Visual from, Visual to, Callback callback ) {
		reset( style, from.center(), to.center(), callback );
	}

	public void reset( int style, Visual from, int to, Callback callback ) {
		if (Actor.findChar( to ) != null ) {
			reset( style, from.center(), Actor.findChar( to ).sprite.destinationCenter(), callback );
		} else {
			reset( style, from.center(), DungeonTilemap.raisedTileCenterToWorld( to ), callback );
		}
	}

	public static MysteriesBolt shoot( Visual sprite, int cell, int style, Callback callback ) {
		Group parent = sprite.parent;
		MysteriesBolt bolt = (MysteriesBolt)parent.recycle( MysteriesBolt.class );
		bolt.reset( style, sprite, cell, callback );
		muzzle( sprite, style );
		return bolt;
	}

	//出膛时的一圈灵性迸发
	public static void muzzle( Visual sprite, int style ) {
		Group parent = sprite.parent;
		if ( parent == null ) return;

		PointF from = sprite.center();
		new Flare( IMPACT_RAYS[style], 10 ).color( CORE[style], true )
				.show( parent, from, 0.25f );
		Emitter flash = GameScene.emitter();
		if ( flash != null ){
			flash.pos( from.x - 3, from.y - 3, 6, 6 );
			flash.burst( new Tint( style ), 6 );
		}
	}

	public void setSpeed( float newSpeed ){
		PointF d = PointF.diff( dest, new PointF( x, y ) );
		float len = Math.max( 1f, d.length() );
		sx = d.x / len * newSpeed;
		sy = d.y / len * newSpeed;
		time = len / newSpeed;
	}

	public static void impact( int cell, int style ) {
		if ( cell < 0 ) return;

		PointF p = DungeonTilemap.raisedTileCenterToWorld( cell );
		Emitter e = CellEmitter.center( cell );
		if ( e == null ) return;

		new Flare( IMPACT_RAYS[style], IMPACT_RADIUS[style] )
				.color( CORE[style], true )
				.show( e.parent, p, 0.4f );

		e.burst( new Tint( style ), BURST_COUNT[style] );
	}

	@Override
	public void update() {
		float dt = Game.elapsed;

		x += sx * dt;
		y += sy * dt;

		super.update();

		if ( (time -= dt) <= 0 ) {
			on = false;
			if ( callback != null ) {
				Callback c = callback;
				callback = null;
				c.call();
			}
		}
	}

	@Override
	protected boolean isFrozen() {
		return false; //cannot be frozen
	}

	private static int particleColor( int style, int index ) {
		switch ( MODE[style] ) {
			case 5:
				//七彩：每颗粒子取一段不同的色相
				float hue = Random.Float( 360f );
				return hsvToRgb( hue, 0.85f, 1f );
			case 3:
				//电火花：只在两个亮色之间闪
				return Random.Int( 3 ) == 0 ? CORE[style] : ColorMath.random( TRAIL_A[style], TRAIL_A[style] );
			default:
				int r = Random.Int( 4 );
				if ( r == 0 ) return CORE[style];
				if ( r == 1 ) return ColorMath.random( TRAIL_A[style], TRAIL_B[style] );
				return ColorMath.random( TRAIL_A[style], CORE[style] );
		}
	}

	private static int hsvToRgb( float h, float s, float v ) {
		float c = v * s;
		float hh = (h % 360f) / 60f;
		float x = c * (1 - Math.abs( hh % 2 - 1 ));
		float r, g, b;
		if ( hh < 1 )      { r = c; g = x; b = 0; }
		else if ( hh < 2 ) { r = x; g = c; b = 0; }
		else if ( hh < 3 ) { r = 0; g = c; b = x; }
		else if ( hh < 4 ) { r = 0; g = x; b = c; }
		else if ( hh < 5 ) { r = x; g = 0; b = c; }
		else               { r = c; g = 0; b = x; }
		float m = v - c;
		return ((int)((r + m) * 255) << 16) | ((int)((g + m) * 255) << 8) | (int)((b + m) * 255);
	}

	public static class Wisp extends PixelParticle {

		private int mode;
		private float size;
		private float life;

		public void reset( float x, float y, int style, int index, float dirX, float dirY ) {
			revive();

			this.x = x;
			this.y = y;

			color( particleColor( style, index ) );
			size = SIZE[style] * Random.Float( 0.6f, 1.2f );
			life = LIFE[style] * Random.Float( 0.7f, 1.1f );
			left = lifespan = life;
			size( size );

			mode = MODE[style];

			switch ( mode ) {
				case 1:
					speed.set( Random.Float( -8, 8 ), Random.Float( -26, -12 ) );
					acc.set( 0, -30 );
					break;
				case 2:
					speed.set( Random.Float( -14, 14 ), Random.Float( 4, 18 ) );
					acc.set( 0, 60 );
					break;
				case 3:
					speed.set( Random.Float( -70, 70 ), Random.Float( -70, 70 ) );
					acc.set( 0 );
					break;
				case 4:
					float spread = Random.Float( -46, 46 );
					speed.set( -dirY * spread, dirX * spread );
					acc.set( 0 );
					break;
				case 5:
					speed.set( Random.Float( -12, 12 ), Random.Float( -12, 12 ) );
					acc.set( 0 );
					break;
				default:
					speed.set( Random.Float( -16, 16 ), Random.Float( -16, 16 ) );
					acc.set( 0 );
			}
		}

		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			size( size * (0.25f + 0.75f * p) );
			if ( mode == 3 && Random.Int( 4 ) == 0 ) {
				am = Random.Float( 0.4f, 1f );
			}
		}
	}

	public static class Tint extends Emitter.Factory {

		private final int style;

		public Tint( int style ) {
			this.style = style;
		}

		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			MysteriesBolt bolt = emitter instanceof MysteriesBolt ? (MysteriesBolt)emitter : null;
			float dx = bolt != null ? bolt.dirX : 1f;
			float dy = bolt != null ? bolt.dirY : 0f;
			((Wisp)emitter.recycle( Wisp.class )).reset( x, y, style, index, dx, dy );
		}

		@Override
		public boolean lightMode() {
			return true;
		}
	}
}

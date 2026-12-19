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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreatCrab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.HermitCrab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * 怪物侧的“攻击形式”。
 *
 * 原版所有怪物命中都只是同一团火星，看不出谁在打你。这里给每种非凡生物
 * 一种专属的命中形状，形状本身就是攻击方式：
 *   鼠群 = 三道撕咬痕，血蝠 = 回抽的血线，胶质 = 抛射的酸液与溅射，
 *   铁甲蟹 = 横向铁钳扫击，枯骨 = 直线骨矛突刺，犬首 = 扑咬残影。
 * 命中点固定爆一次冲击帧，保证“打中了”这一拍清楚。
 */
public class MobFX {

	public static final int NONE   = 0;
	public static final int BITE   = 1;
	public static final int DRAIN  = 2;
	public static final int ACID   = 3;
	public static final int CLAMP  = 4;
	public static final int BONE   = 5;
	public static final int POUNCE = 6;
	public static final int CHEW   = 7;
	public static final int VENOM  = 8;
	public static final int SWARM  = 9;
	public static final int SOUL   = 10;
	public static final int STEAM  = 11;
	public static final int SLASH  = 12;

	//形状内部分支
	private static final int M_RAKE  = 0;
	private static final int M_ARC   = 1;
	private static final int M_LOB   = 2;
	private static final int M_SWEEP = 3;
	private static final int M_LANCE = 4;
	private static final int M_GHOST = 5;
	private static final int M_CHEW  = 6;
	private static final int M_VENOM = 7;
	private static final int M_SWARM = 8;
	private static final int M_SOUL  = 9;
	private static final int M_STEAM = 10;
	private static final int M_SLASH = 11;

	//核心高光、主体、暗部
	private static final int[][] PALETTE = {
			{ 0xFFFFFF, 0xFFFFFF, 0xFFFFFF },
			{ 0xFFF1E8, 0xB0202C, 0x8A98AC },	//鼠群：血齿与灰雾
			{ 0xFFE0E4, 0x9A1420, 0xE0465A },	//血蝠：暗红回抽
			{ 0xF6FFF0, 0xD08880, 0x6A4038 },	//灰雾肉块：苍白肉与雾灰
			{ 0xFFF6D8, 0xD8A038, 0x8A6A28 },	//铁甲蟹：铁锈黄
			{ 0xFFF0DC, 0xC08A50, 0x6E4A2E },	//秘偶：木屑与铜钉
			{ 0xFFF2EA, 0x4A4E5C, 0x22242C },	//无面信徒：苍白面孔与黑外套
			{ 0xFFF4EC, 0xB05A5A, 0x6E7A6A },	//腐肉蛆：苍白肉与灰绿
			{ 0xEFFFD8, 0x4FBF3A, 0x2A6E22 },	//灰雾毒蛇：毒牙与蛇鳞绿
			{ 0xFFF0C0, 0x3E5A34, 0x1E2A1C },	//腐蝇群：蝇壳与酸绿
			{ 0xE0FFE8, 0x2AA85A, 0x14603A },	//亡者操纵者：魂火绿
			{ 0xFFFFFF, 0xD8A038, 0x6A6E78 },	//机关傀儡：蒸汽白与黄铜
			{ 0xFFFFFF, 0xC8D8E8, 0x5A6470 }	//刺客宗师：刀光冷白
	};

	private static final float DOT = 8f;
	private static SmartTexture glow;

	private MobFX() {}

	/** 供其他特效复用的硬边光点贴图。 */
	public static SmartTexture dot() { return glow(); }

	private static SmartTexture glow() {
		if ( glow == null ) {
			final int size = (int)DOT;
			SmartTexture tx = TextureCache.create( "mobfx.pixel", size, size );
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

	private static int core( int s )  { return PALETTE[s][0]; }
	private static int main( int s )  { return PALETTE[s][1]; }
	private static int deep( int s )  { return PALETTE[s][2]; }

	/** 这只怪物的攻击形式；没有登记的怪物返回 NONE，走原来的通用火星。 */
	public static int styleOf( Char c ) {
		if ( c instanceof Rat ) return CHEW;
		if ( c instanceof Bat ) return DRAIN;
		if ( c instanceof Slime ) return ACID;
		if ( c instanceof Crab || c instanceof GreatCrab || c instanceof HermitCrab ) return CLAMP;
		if ( c instanceof Skeleton ) return BONE;
		if ( c instanceof Gnoll || c instanceof Brute || c instanceof Guard || c instanceof Thief ) return POUNCE;
		if ( c instanceof Snake ) return VENOM;
		if ( c instanceof Swarm ) return SWARM;
		if ( c instanceof Necromancer ) return SOUL;
		if ( c instanceof DM100 ) return STEAM;
		if ( c instanceof Tengu ) return SLASH;
		return NONE;
	}

	/** 怪物命中目标时调用。 */
	public static void hit( Mob m, Char target ) {
		int s = styleOf( m );
		if ( s == NONE ) {
			MysteriesAura.legacySpark( target, MysteriesBolt.FOG );
			return;
		}
		if ( target == null || target.sprite == null || target.sprite.parent == null ) return;
		if ( m.sprite == null || m.sprite.parent == null ) return;

		Emitter e = CellEmitter.center( target.pos );
		if ( e == null ) return;

		//粒子坐标是发射器的局部坐标，所以要减去目标格中心
		PointF t = local( target.pos, target.sprite.center() );
		PointF a = local( target.pos, m.sprite.center() );

		int mode;
		int count;
		switch ( s ) {
			case CHEW:   mode = M_CHEW;  count = 20; break;
			case BITE:   mode = M_RAKE;  count = 18; break;
			case DRAIN:  mode = M_ARC;   count = 14; break;
			case ACID:   mode = M_LOB;   count = 16; break;
			case CLAMP:  mode = M_SWEEP; count = 15; break;
			case BONE:   mode = M_LANCE; count = 14; break;
			case VENOM:  mode = M_VENOM; count = 16; break;
			case SWARM:  mode = M_SWARM; count = 22; break;
			case SOUL:   mode = M_SOUL;  count = 18; break;
			case STEAM:  mode = M_STEAM; count = 18; break;
			case SLASH:  mode = M_SLASH; count = 16; break;
			default:     mode = M_GHOST; count = 18; break;
		}
		e.burst( new Burst( s, mode, a.x, a.y, t.x, t.y ), count );
	}

	private static PointF local( int cell, PointF world ) {
		PointF o = DungeonTilemap.tileToWorld( cell );
		return new PointF( world.x - (o.x + DungeonTilemap.SIZE / 2f),
						   world.y - (o.y + DungeonTilemap.SIZE / 2f) );
	}

	// ===== 粒子 =====

	/** 会飞的硬边光点：带速度、重力与寿命。 */
	public static class Shard extends Image {

		private float span;
		private float life;
		private float base;
		private float vx;
		private float vy;
		private float gravity;

		public Shard() {
			super( glow() );
			originToCenter();
		}

		public void reset( float x, float y, int color, float size,
						   float duration, float vx, float vy, float gravity ) {
			resetColor();
			hardlight( color );
			base = Math.max( 2f, Math.round( size ) );
			scale.set( base / DOT );
			this.x = x - DOT / 2f;
			this.y = y - DOT / 2f;
			this.vx = vx;
			this.vy = vy;
			this.gravity = gravity;
			span = duration;
			life = duration;
			alpha( 1f );
			revive();
		}

		@Override
		public void update() {
			float dt = Game.elapsed;
			x += vx * dt;
			y += vy * dt;
			vy += gravity * dt;
			life -= dt;
			if ( life <= 0 ) {
				killAndErase();
				return;
			}
			float p = 1f - life / span;
			alpha( p < 0.55f ? 1f : (1f - p) / 0.45f );
			scale.set( base * (1f - 0.45f * p) / DOT );
		}
	}

	/** 按攻击形式把一批光点摆成形状。 */
	private static class Burst extends Emitter.Factory {

		private final int style;
		private final int mode;
		private final float ax, ay, tx, ty;

		Burst( int style, int mode, float ax, float ay, float tx, float ty ) {
			this.style = style;
			this.mode = mode;
			this.ax = ax;
			this.ay = ay;
			this.tx = tx;
			this.ty = ty;
		}

		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			switch ( mode ) {
				case M_CHEW:  chew( emitter, index ); break;
				case M_RAKE:  rake( emitter, index ); break;
				case M_ARC:   arc( emitter, index ); break;
				case M_LOB:   lob( emitter, index ); break;
				case M_SWEEP: sweep( emitter, index ); break;
				case M_LANCE: lance( emitter, index ); break;
				case M_VENOM: venom( emitter, index ); break;
				case M_SWARM: swarm( emitter, index ); break;
				case M_SOUL:  soul( emitter, index ); break;
				case M_STEAM: steam( emitter, index ); break;
				case M_SLASH: slash( emitter, index ); break;
				default:      ghost( emitter, index ); break;
			}
		}

		@Override
		public boolean lightMode() {
			return true;
		}

		private Shard shard( Emitter emitter, float px, float py, int color,
							 float size, float dur, float vx, float vy, float g ) {
			Shard s = (Shard)emitter.recycle( Shard.class );
			s.reset( px, py, color, size, dur, vx, vy, g );
			return s;
		}

		//腐肉蛆：一圈向内咬合的细齿，齿缝里挤出苍白碎肉
		private void chew( Emitter emitter, int index ) {
			if ( index < 12 ) {
				float ang = index * 0.5236f;
				float cos = (float)Math.cos( ang );
				float sin = (float)Math.sin( ang );
				shard( emitter, tx + cos * 8f, ty + sin * 6f,
						index % 3 == 0 ? core( style ) : main( style ),
						4f, 0.2f, -cos * 34f, -sin * 26f, 0f );
			} else {
				float ang = Random.Float( 6.2832f );
				shard( emitter, tx + (float)Math.cos( ang ) * 4f,
						ty + (float)Math.sin( ang ) * 3f,
						deep( style ), 4f, 0.55f,
						Random.Float( -22f, 22f ), Random.Float( -24f, -4f ), 110f );
			}
		}

		//鼠群：三道由左上斜切到右下的撕咬痕，末端带灰雾
		private void rake( Emitter emitter, int index ) {
			if ( index < 15 ) {
				int streak = index / 5;
				float k = (index % 5) / 4f;
				float px = tx - 9f + k * 16f;
				float py = ty - 7f + streak * 7f + k * 4f;
				shard( emitter, px, py, k > 0.75f ? core( style ) : main( style ),
						4.5f - k, 0.16f, 0f, 0f, 0f );
			} else {
				float ang = Random.Float( 6.2832f );
				shard( emitter, tx + (float)Math.cos( ang ) * 7f,
						ty + (float)Math.sin( ang ) * 5f,
						deep( style ), 3.5f, 0.5f,
						Random.Float( -10f, 10f ), Random.Float( -18f, -6f ), -6f );
			}
		}

		//血蝠：从目标抽回自己身上的一条血线，末尾几点是溅出的血珠
		private void arc( Emitter emitter, int index ) {
			if ( index < 10 ) {
				float t = (index + 1) / 10f;
				float px = tx + (ax - tx) * t;
				float py = ty + (ay - ty) * t - (float)Math.sin( t * Math.PI ) * 9f;
				float dx = ax - tx;
				float dy = ay - ty;
				float len = Math.max( 1f, (float)Math.sqrt( dx * dx + dy * dy ) );
				shard( emitter, px, py, t < 0.5f ? core( style ) : main( style ),
						5f - 2f * t, 0.24f, dx / len * 46f, dy / len * 46f, 0f );
			} else {
				float ang = Random.Float( 6.2832f );
				shard( emitter, tx + (float)Math.cos( ang ) * 5f,
						ty + (float)Math.sin( ang ) * 4f,
						deep( style ), 3f, 0.45f,
						Random.Float( -24f, 24f ), Random.Float( -26f, -4f ), 90f );
			}
		}

		//胶质：沿抛物线抛出的酸液，落点是溅开的腐蚀环
		private void lob( Emitter emitter, int index ) {
			if ( index < 12 ) {
				float t = (index + 1) / 12f;
				float px = ax + (tx - ax) * t;
				float py = ay + (ty - ay) * t - (float)Math.sin( t * Math.PI ) * 18f;
				shard( emitter, px, py, index % 3 == 0 ? core( style ) : main( style ),
						5f, 0.2f, 0f, 0f, 0f );
			} else {
				float ang = index * 0.7854f;
				shard( emitter, tx + (float)Math.cos( ang ) * 8f,
						ty + (float)Math.sin( ang ) * 6f,
						main( style ), 4f, 0.35f,
						(float)Math.cos( ang ) * 34f, (float)Math.sin( ang ) * 24f - 12f, 120f );
			}
		}

		//铁甲蟹：横向扫过的铁钳弧线，末端崩出火花
		private void sweep( Emitter emitter, int index ) {
			if ( index < 11 ) {
				float t = index / 10f;
				float px = ax + (tx - ax) * t;
				float py = ay + (ty - ay) * t - (float)Math.sin( t * Math.PI ) * 7f
						+ (t - 0.5f) * 8f;
				shard( emitter, px, py, index % 3 == 0 ? core( style ) : main( style ),
						6f - 2f * t, 0.16f, 0f, 0f, 0f );
			} else {
				float ang = index * 1.0472f;
				shard( emitter, tx + (float)Math.cos( ang ) * 6f,
						ty + (float)Math.sin( ang ) * 5f,
						core( style ), 3f, 0.22f,
						(float)Math.cos( ang ) * 50f, (float)Math.sin( ang ) * 40f, 60f );
			}
		}

		//枯骨：一根笔直的骨矛从施术者捅到目标，末端碎屑
		private void lance( Emitter emitter, int index ) {
			if ( index < 10 ) {
				float t = (index + 1) / 10f;
				float px = ax + (tx - ax) * t;
				float py = ay + (ty - ay) * t;
				shard( emitter, px, py, index % 4 == 0 ? core( style ) : main( style ),
						5f - 1.5f * t, 0.18f, 0f, 0f, 0f );
			} else {
				float ang = Random.Float( 6.2832f );
				shard( emitter, tx, ty, deep( style ), 3f, 0.4f,
						(float)Math.cos( ang ) * 30f, (float)Math.sin( ang ) * 26f - 14f, 130f );
			}
		}

		//犬首：冲锋路径上留下三截残影，撞上后是一记冲击星
		private void ghost( Emitter emitter, int index ) {
			if ( index < 12 ) {
				int seg = index / 4;
				float t = 0.42f + seg * 0.19f;
				float px = ax + (tx - ax) * t + Random.Float( -3f, 3f );
				float py = ay + (ty - ay) * t + Random.Float( -4f, 4f );
				shard( emitter, px, py, seg == 2 ? main( style ) : deep( style ),
						7f, 0.22f, 0f, 0f, 0f );
			} else {
				float ang = (index - 12) * 1.0472f;
				shard( emitter, tx + (float)Math.cos( ang ) * 7f,
						ty + (float)Math.sin( ang ) * 6f,
						index % 2 == 0 ? core( style ) : main( style ), 4f, 0.14f,
						0f, 0f, 0f );
			}
		}

		//毒蛇：一对向下的毒牙，扎进目标后溅出坠落的毒液
		private void venom( Emitter emitter, int index ) {
			if ( index < 8 ) {
				int fang = index % 2;
				float px = tx + (fang == 0 ? -3f : 3f);
				float py = ty - 6.5f + (index / 2) * 3f;
				shard( emitter, px, py, index < 4 ? core( style ) : main( style ),
						4f, 0.16f, 0f, 0f, 0f );
			} else {
				float ang = Random.Float( 6.2832f );
				shard( emitter, tx + (float)Math.cos( ang ) * 5f,
						ty + (float)Math.sin( ang ) * 4f,
						deep( style ), 3.5f, 0.5f,
						Random.Float( -18f, 18f ), Random.Float( -26f, -6f ), 150f );
			}
		}

		//蝇群：一圈飞虫从四面收拢，撞上后炸成酸绿碎点
		private void swarm( Emitter emitter, int index ) {
			if ( index < 16 ) {
				float ang = index * 0.3927f;
				float cos = (float)Math.cos( ang );
				float sin = (float)Math.sin( ang );
				float px = tx + cos * 12f;
				float py = ty + sin * 9f;
				shard( emitter, px, py, index % 3 == 0 ? core( style ) : main( style ),
						3.5f, 0.26f, -cos * 46f, -sin * 34f, 0f );
			} else {
				float ang = Random.Float( 6.2832f );
				shard( emitter, tx, ty, deep( style ), 3f, 0.55f,
						Random.Float( -30f, 30f ), Random.Float( -30f, -6f ), 120f );
			}
		}

		//亡者操纵者：三缕魂火从目标被抽回施术者，边走边向上飘
		private void soul( Emitter emitter, int index ) {
			if ( index < 12 ) {
				int wisp = index % 3;
				float t = (index / 3 + 1) / 4f;
				float px = tx + (ax - tx) * t + (float)Math.sin( t * 6.2832f + wisp * 2.09f ) * 5f;
				float py = ty + (ay - ty) * t - (float)Math.sin( t * Math.PI ) * 12f;
				shard( emitter, px, py, wisp == 1 ? core( style ) : main( style ),
						4.5f - 1.5f * t, 0.3f, 0f, -10f, 0f );
			} else {
				float ang = Random.Float( 6.2832f );
				shard( emitter, tx + (float)Math.cos( ang ) * 4f,
						ty + (float)Math.sin( ang ) * 3f,
						deep( style ), 3f, 0.5f,
						Random.Float( -12f, 12f ), Random.Float( -34f, -14f ), -20f );
			}
		}

		//机关傀儡：一圈向外炸开的蒸汽与黄铜火花
		private void steam( Emitter emitter, int index ) {
			if ( index < 12 ) {
				float ang = index * 0.5236f;
				float cos = (float)Math.cos( ang );
				float sin = (float)Math.sin( ang );
				shard( emitter, tx + cos * 3f, ty + sin * 3f,
						index % 3 == 0 ? core( style ) : deep( style ),
						6f, 0.42f, cos * 22f, sin * 16f - 18f, -30f );
			} else {
				float ang = Random.Float( 6.2832f );
				shard( emitter, tx, ty, main( style ), 3f, 0.3f,
						(float)Math.cos( ang ) * 60f, (float)Math.sin( ang ) * 50f, 120f );
			}
		}

		//刺客宗师：交叉成 X 的两道刀光，末端崩出冷白火星
		private void slash( Emitter emitter, int index ) {
			if ( index < 10 ) {
				int blade = index / 5;
				float k = (index % 5) / 4f;
				float px = tx - 8f + k * 16f;
				float py = ty + (blade == 0 ? (-8f + k * 16f) : (8f - k * 16f));
				shard( emitter, px, py, k > 0.7f ? core( style ) : main( style ),
						4.5f - k, 0.14f, 0f, 0f, 0f );
			} else {
				float ang = (index - 10) * 1.0472f;
				shard( emitter, tx + (float)Math.cos( ang ) * 6f,
						ty + (float)Math.sin( ang ) * 5f,
						deep( style ), 3f, 0.3f,
						(float)Math.cos( ang ) * 44f, (float)Math.sin( ang ) * 34f, 40f );
			}
		}
	}
}

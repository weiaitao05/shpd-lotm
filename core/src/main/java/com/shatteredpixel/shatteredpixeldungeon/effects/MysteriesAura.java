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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.Visual;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;

/**
 * 途径技能的灵性光环。
 *
 * 每个技能用自己的颜色和光环形状，避免和原版护甲技能的特效混在一起。
 */
public class MysteriesAura {

	//高饱和的灵性主色，避免出现原版那种近白色的圆环
	private static final int[] AURA = {
			0xFFB84D, 0xFF6A1A, 0x6FD8FF, 0x4D9BFF, 0x6BC24D,
			0x9A4DFF, 0xFF5FA8, 0xC08A3A, 0xCFF3FF, 0x8A4AC8,
			0x5FE0C8, 0x7FD03A, 0xE0304A, 0xB8B8C8, 0x6FE0B8 };

	public static int auraColor( int style ) {
		return AURA[style % AURA.length];
	}

	//英雄在场时，所有英雄侧特效都走途径专属形状；道具与怪物另有 legacy 入口
	private static boolean pathActive() {
		return PathVFX.heroActive();
	}

	//技能发动：一圈收缩的灵性光环 + 外扩的耀斑 + 同色粒子
	public static void skill( Char c, int style ) {
		skill( c, style, 32f, 0.8f );
	}

	public static void skill( Char c, int style, float radius, float duration ) {
		if ( pathActive() && c != null ) {
			PathVFX.cast( c, radius, duration );
			return;
		}
		legacySkill( c, style, radius, duration );
	}

	//给道具/怪物保留的原版技能表现
	public static void legacySkill( Char c, int style, float radius, float duration ) {
		if ( c == null || c.sprite == null || c.sprite.parent == null ) return;

		Group parent = c.sprite.parent;
		PointF center = c.sprite.center();
		int color = auraColor( style );

		new CircleArc( 24, radius ).color( color, true ).show( parent, center, duration );
		new Flare( 6, radius * 0.65f ).color( color, true ).show( parent, center, duration * 0.7f );

		Emitter e = CellEmitter.center( c.pos );
		if ( e != null ) e.burst( new MysteriesBolt.Tint( style ), 14 );
	}

	//魔药/灵性补给：只有上升的雾粒与一次柔光，不画圆环
	public static void mist( Char c, int style ) {
		if ( pathActive() && c != null ) {
			PathVFX.mist( c );
			return;
		}
		legacyMist( c, style );
	}

	public static void legacyMist( Char c, int style ) {
		if ( c == null || c.sprite == null || c.sprite.parent == null ) return;

		Emitter e = CellEmitter.get( c.pos );
		if ( e != null ) e.burst( new MysteriesBolt.Tint( style ), 18 );

		new Flare( 5, 16 ).color( auraColor( style ), true )
				.show( c.sprite.parent, c.sprite.center(), 0.35f );
	}

	//地面冲击：一圈向外撕开的涟漪
	public static void ground( int cell, int style ) {
		if ( PathVFX.heroActive() ) {
			PathVFX.area( cell );
			return;
		}
		legacyGround( cell, style );
	}

	public static void legacyGround( int cell, int style ) {
		if ( cell < 0 ) return;

		PointF p = DungeonTilemap.raisedTileCenterToWorld( cell );
		Emitter e = CellEmitter.center( cell );
		if ( e == null ) return;

		new CircleArc( 20, 28f ).color( auraColor( style ), true )
				.show( e.parent, p, 0.55f );
		new Flare( 10, MysteriesBolt.impactRadius( style ) )
				.color( auraColor( style ), true )
				.show( e.parent, p, 0.5f );

		e.burst( new MysteriesBolt.Tint( style ), 20 );
	}

	//远程弹道：从施法者飞向目标格的灵性弹丸，只做表现，不改判定
	public static void bolt( Visual from, int cell, int style ) {
		if ( from == null || from.parent == null || cell < 0 ) return;

		MysteriesBolt.shoot( from, cell, style, null );
	}

	//近战命中：一小簇同色火星，替代纯像素打击
	public static void spark( Char target, int style ) {
		if ( PathVFX.heroActive() ) {
			PathVFX.hit( target );
			return;
		}
		legacySpark( target, style );
	}

	//给怪物打断英雄时保留的原版命中表现
	public static void legacySpark( Char target, int style ) {
		if ( target == null || target.sprite == null || target.sprite.parent == null ) return;

		new Flare( 5, 10 ).color( auraColor( style ), true )
				.show( target.sprite.parent, target.sprite.center(), 0.2f );

		Emitter e = CellEmitter.center( target.pos );
		if ( e != null ) e.burst( new MysteriesBolt.Tint( style ), 5 );
	}

	//召唤/变身：脚下升起的光柱粒子
	public static void rise( Char c, int style ) {
		if ( pathActive() && c != null ) {
			PathVFX.rise( c );
			return;
		}
		legacyRise( c, style );
	}

	public static void legacyRise( Char c, int style ) {
		if ( c == null || c.sprite == null || c.sprite.parent == null ) return;

		Emitter e = CellEmitter.get( c.pos );
		if ( e != null ) e.burst( new MysteriesBolt.Tint( style ), 24 );

		new Flare( 8, 40 ).color( auraColor( style ), true )
				.show( c.sprite, 1.2f );
	}
}

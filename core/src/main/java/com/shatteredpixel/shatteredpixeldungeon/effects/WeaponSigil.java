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
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Random;

/**
 * 各途径的初始武器灵性。
 *
 * 六条途径的开局武器各自带一种颜色与出手特效，命中时迸出对应的灵性碎屑，
 * 偶尔再炸开一圈同色光环，让“谁的武器”一眼可辨。
 */
public class WeaponSigil {

	private static int style = -1;

	public static void attune( int sigilStyle ) {
		style = sigilStyle;
	}

	public static int style() {
		return style;
	}

	//命中时迸出本途径的专属灵性碎屑（形状/配色由 PathVFX 统一决定）
	public static void spark( Char attacker, Char defender ) {
		if ( style < 0 || defender == null ) return;
		if ( attacker != Dungeon.hero ) return;

		PathVFX.hit( defender );
	}
}

/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.items.armor;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.watabou.utils.Random;

/**
 * 护甲余韵：每一档甲片都记得自己被哪位教会祝福过，受击时会短暂显露。
 */
public class ArmorRites {

	public static int proc(Armor armor, Char hero, Char enemy, int damage) {
		if (armor == null || damage <= 0 || enemy == null || enemy == hero) return damage;
		if (Random.Float() >= 0.10f) return damage;

		switch (armor.getClass().getSimpleName()) {
			//布甲：借灰雾错开一步
			case "ClothArmor":
				Buff.prolong(hero, Haste.class, 3f);
				CellEmitter.get(hero.pos).burst(Speck.factory(Speck.MASK), 3);
				break;
			//皮甲：从视线里淡出去
			case "LeatherArmor":
				Buff.prolong(hero, Invisibility.class, 2f);
				CellEmitter.get(hero.pos).burst(Speck.factory(Speck.MASK), 4);
				break;
			//锁甲：把伤害弹回去
			case "MailArmor":
				enemy.damage(3, armor);
				CellEmitter.get(enemy.pos).burst(Speck.factory(Speck.STEAM), 3);
				break;
			//鳞甲：凝出一层护壁
			case "ScaleArmor":
				Buff.affect(hero, Barrier.class).setShield(6);
				CellEmitter.get(hero.pos).burst(Speck.factory(Speck.STEAM), 4);
				break;
			//板甲：让攻击者骨折
			case "PlateArmor":
				Buff.prolong(enemy, Cripple.class, 2.5f);
				CellEmitter.get(enemy.pos).burst(Speck.factory(Speck.STEAM), 4);
				break;
			default:
				break;
		}

		return damage;
	}

}

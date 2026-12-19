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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.watabou.utils.Random;

/**
 * 武器余韵：不同形制的武器承载不同的“途径残响”，命中时有几率把对应效果带进敌人体内。
 * 二阶以下的短兵器是凡人铁匠的活计，不承载余韵。
 */
public class WeaponRites {

	public static int proc(KindOfWeapon wep, Char attacker, Char defender, int damage) {
		if (damage <= 0 || defender == null || defender == attacker || !defender.isAlive()) {
			return damage;
		}

		//远程武器：在目标身上留下“已被瞄准”的破绽
		if (wep instanceof MissileWeapon) {
			if (Random.Float() < 0.10f) {
				Buff.prolong(defender, Vulnerable.class, 2f);
				CellEmitter.get(defender.pos).burst(Speck.factory(Speck.WOOL), 3);
			}
			return damage;
		}

		if (!(wep instanceof MeleeWeapon)) {
			return damage;
		}

		MeleeWeapon w = (MeleeWeapon) wep;
		int tier = w.tier;
		if (tier < 2) return damage;

		float chance = 0.08f + 0.02f * tier;
		if (Random.Float() >= chance) return damage;

		String name = w.getClass().getSimpleName();
		float dur = 1.5f + tier * 0.3f;

		switch (name) {
			//剑：撕开破绽
			case "Shortsword": case "Sword": case "Longsword": case "Greatsword":
				Buff.prolong(defender, Vulnerable.class, dur);
				CellEmitter.get(defender.pos).burst(Speck.factory(Speck.SCREAM), 4);
				break;
			//弯刀：割裂血脉
			case "Scimitar": case "Sabre":
				Buff.prolong(defender, Weakness.class, dur);
				CellEmitter.get(defender.pos).burst(Speck.factory(Speck.RED_LIGHT), 4);
				break;
			//重武器：砸断骨头
			case "Axe": case "Battleaxe": case "Warhammer": case "Flail": case "Mace": case "HandAxe":
				Buff.prolong(defender, Cripple.class, dur);
				CellEmitter.get(defender.pos).burst(Speck.factory(Speck.STEAM), 5);
				break;
			//长柄：挑乱重心
			case "Spear": case "Glaive": case "Halberd": case "Trident":
				Buff.prolong(defender, Vertigo.class, dur);
				CellEmitter.get(defender.pos).burst(Speck.factory(Speck.LIGHT), 4);
				break;
			//棍：抽乱节奏
			case "Quarterstaff":
				Buff.prolong(defender, Slow.class, dur);
				CellEmitter.get(defender.pos).burst(Speck.factory(Speck.WOOL), 4);
				break;
			//鞭：抽碎胆气
			case "Whip":
				Buff.prolong(defender, Terror.class, dur);
				CellEmitter.get(defender.pos).burst(Speck.factory(Speck.CONFUSION), 4);
				break;
			default:
				break;
		}

		return damage;
	}

}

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

package com.shatteredpixel.shatteredpixeldungeon.mechanics;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LossOfControl;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pollution;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

/**
 * 异象：污染满溢时，灰雾另一侧的目光落了下来。
 * 三种后果都是负面的，但不致命。
 */
public class Anomaly {

	public static void trigger(Hero hero) {

		Buff.affect(hero, LossOfControl.class).set(LossOfControl.DURATION);

		switch (Random.Int(3)) {

			case 0:
				GLog.w(Messages.get(Pollution.class, "anomaly_backlash"));
				hero.damage(6 + Dungeon.depth * 2, hero);
				break;

			case 1:
				GLog.w(Messages.get(Pollution.class, "anomaly_fog"));
				Buff.affect(hero, Blindness.class, 6f);
				Buff.affect(hero, Slow.class, 6f);
				break;

			default:
				GLog.w(Messages.get(Pollution.class, "anomaly_shock"));
				Buff.affect(hero, Weakness.class, 10f);
				for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (mob.alignment == Char.Alignment.ENEMY
							&& Dungeon.level.distance(hero.pos, mob.pos) <= 3) {
						Buff.affect(mob, Terror.class, 8f).object = hero.id();
					}
				}
				break;
		}
	}

}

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

package com.shatteredpixel.shatteredpixeldungeon.items.beyonder;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/**
 * 收尸人特性：死神途径序列九。
 * 借来的是一小簇尚未熄灭的魂火，能烧灼生者，也能反过来暖一暖自己。
 */
public class CorpseCollectorCharacteristic extends BeyonderCharacteristic {

	{
		image = ItemSpriteSheet.CHAR_CORPSE;
	}

	@Override
	public String pathway() {
		return Messages.get(this, "pathway");
	}

	@Override
	public int sequence() {
		return 9;
	}

	@Override
	protected void consume(Hero hero, boolean empowered) {

		int dmg = empowered ? 14 : 9;
		int hit = 0;

		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob.alignment == Char.Alignment.ENEMY
					&& Dungeon.level.heroFOV[mob.pos]
					&& Dungeon.level.distance(hero.pos, mob.pos) <= 4) {
				mob.damage(dmg, hero);
				if (mob.sprite != null) {
					mob.sprite.centerEmitter().burst(Speck.factory(Speck.BONE), empowered ? 6 : 4);
				}
				hit++;
			}
		}

		hero.HP = Math.min(hero.HT, hero.HP + (empowered ? 8 : 5));

		GLog.p(Messages.get(this, "used", hit));
	}

}

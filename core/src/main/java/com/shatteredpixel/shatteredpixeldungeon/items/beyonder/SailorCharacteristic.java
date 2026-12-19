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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class SailorCharacteristic extends BeyonderCharacteristic {

	{
		image = ItemSpriteSheet.CHAR_SAILOR;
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

		int ward = empowered ? 22 : 15;
		Buff.affect(hero, Barrier.class).setShield(ward);

		BrokenSeal.WarriorShield seal = hero.buff(BrokenSeal.WarriorShield.class);

		if (seal != null) {
			seal.incShield(empowered ? 15 : 10);
			GLog.p(Messages.get(this, "used_seal", ward));
		} else {
			hero.HP = Math.min(hero.HT, hero.HP + 8);
			GLog.p(Messages.get(this, "used", ward));
		}
	}

}

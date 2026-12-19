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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/**
 * 歌颂者特性：太阳途径序列九。
 * 借来的是一小段日光：照亮脚下的路，灼伤黑暗里的眼睛，也让人喘上一口气。
 */
public class SunSingerCharacteristic extends BeyonderCharacteristic {

	{
		image = ItemSpriteSheet.CHAR_SUN;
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

		//日光铺开：照亮本层已探索区域
		for (int i = 0; i < Dungeon.level.length(); i++) {
			if (Dungeon.level.discoverable[i]) {
				Dungeon.level.mapped[i] = true;
			}
		}
		GameScene.updateMap();

		int blinded = 0;
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob.alignment == Char.Alignment.ENEMY
					&& Dungeon.level.heroFOV[mob.pos]
					&& Dungeon.level.distance(hero.pos, mob.pos) <= 4) {
				Buff.prolong(mob, Blindness.class, empowered ? 6f : 4f);
				blinded++;
			}
		}

		hero.HP = Math.min(hero.HT, hero.HP + (empowered ? 15 : 10));

		GLog.p(Messages.get(this, "used", blinded));
	}

}

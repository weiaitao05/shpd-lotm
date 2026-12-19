/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.levels.traps;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PathMeter;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pollution;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;

public class GreyFogRitualTrap extends Trap {

	{
		color = VIOLET;
		shape = STARS;
		canBeHidden = false;
		canBeSearched = false;
		disarmedByActivation = false;
	}

	@Override
	public void activate() {
		Char ch = Actor.findChar(pos);
		if (!(ch instanceof Hero)) return;

		disarm();
		Hero hero = (Hero) ch;
		GLog.w(Messages.get(this, "awaken"));
		hero.sprite.centerEmitter().burst(Speck.factory(Speck.MASK), 16);

		Pollution.increase(hero);
		PathMeter.getOrCreate(hero).gain(4);
		hero.addDigestion(0.10f);

		Item reward = Generator.random(hero.pathwayCharacteristicClass());
		if (reward != null) {
			Dungeon.level.drop(reward, pos).sprite.drop();
		}

		int spawned = 0;
		for (int offset : PathFinder.NEIGHBOURS8) {
			int cell = pos + offset;
			if (!Dungeon.level.solid[cell] && Actor.findChar(cell) == null) {
				if (Wraith.spawnAt(cell, Wraith.class) != null && ++spawned == 2) break;
			}
		}
		GLog.p(Messages.get(this, "reward"));
	}
}

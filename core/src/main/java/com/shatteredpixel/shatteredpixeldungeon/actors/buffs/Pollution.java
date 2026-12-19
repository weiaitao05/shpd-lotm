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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Anomaly;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

/**
 * 污染：借用非凡特性的代价。
 * 每使用一件非凡特性累积一层，满三层触发异象并清零；
 * 每深入一层地牢自动消解一层。
 */
public class Pollution extends Buff {

	private static final String COUNT = "count";
	private static final String DEPTH = "depth";

	public static final int MAX = 3;

	private int count = 0;
	private int lastDepth = 0;

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	public static int count(Hero hero) {
		Pollution p = hero.buff(Pollution.class);
		return p == null ? 0 : p.count;
	}

	public static void increase(Hero hero) {
		Pollution p = Buff.affect(hero, Pollution.class);
		p.lastDepth = Dungeon.depth;

		p.count++;

		if (p.count >= MAX) {
			p.count = 0;
			Anomaly.trigger(hero);
		} else {
			GLog.w(Messages.get(Pollution.class, "gain", p.count));
		}
	}

	/** 涤净若干层污染（安宁灵液、涤罪灵液等），并平息正在持续的失控。 */
	public static void reduce(Hero hero, int amount) {
		Pollution p = hero.buff(Pollution.class);
		LossOfControl loss = hero.buff(LossOfControl.class);
		if ((p == null || p.count <= 0) && loss == null) return;
		if (p != null && p.count > 0) {
			p.count = Math.max(0, p.count - amount);
			GLog.i(Messages.get(Pollution.class, "purge", p.count));
		}
		if (loss != null) {
			loss.detach();
			GLog.i(Messages.get(Pollution.class, "calm"));
		}
	}

	@Override
	public boolean act() {
		spend(TICK);

		if (lastDepth != Dungeon.depth) {
			lastDepth = Dungeon.depth;
			if (count > 0) {
				count--;
				GLog.i(Messages.get(this, "settle"));
			}
			LossOfControl loss = target instanceof Hero ? target.buff(LossOfControl.class) : null;
			if (count == 0 && loss != null) {
				loss.detach();
				GLog.i(Messages.get(Pollution.class, "calm"));
			}
		}

		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.CORRUPT;
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString(count);
	}

	@Override
	public String name() {
		return Messages.get(this, "name");
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", count, MAX);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(COUNT, count);
		bundle.put(DEPTH, lastDepth);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		count = bundle.getInt(COUNT);
		lastDepth = bundle.getInt(DEPTH);
	}

}

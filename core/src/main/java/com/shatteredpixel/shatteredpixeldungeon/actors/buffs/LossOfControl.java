/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class LossOfControl extends Buff {

	public static final float DURATION = 12f;

	private static final String LEFT = "left";
	private static final String PULSE = "pulse";

	private float left;
	private int pulse;

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	public LossOfControl set(float duration) {
		left = duration;
		pulse = 0;
		return this;
	}

	@Override
	public boolean act() {
		spend(TICK);
		left -= TICK;
		if (left <= 0) {
			detach();
			if (target instanceof Hero) GLog.i(Messages.get(this, "fade"));
			return true;
		}

		if (++pulse >= 4) {
			pulse = 0;
			if (target instanceof Hero) triggerPulse((Hero) target);
		}
		return true;
	}

	private void triggerPulse(Hero hero) {
		switch (Random.Int(3)) {
			case 0:
				Buff.affect(hero, Vertigo.class, 3f);
				GLog.w(Messages.get(this, "vertigo"));
				break;
			case 1:
				int drain = Math.min(2, PathMeter.count(hero));
				PathMeter meter = hero.buff(PathMeter.class);
				if (meter != null && drain > 0) meter.spend(drain);
				GLog.w(Messages.get(this, "drain", drain));
				break;
			default:
				Hunger hunger = hero.buff(Hunger.class);
				if (hunger != null) hunger.affectHunger(15f);
				GLog.w(Messages.get(this, "hunger"));
				break;
		}
	}

	@Override
	public int icon() {
		return BuffIndicator.CORRUPT;
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString((int)Math.ceil(left));
	}

	@Override
	public String name() {
		return Messages.get(this, "name");
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", (int)Math.ceil(left));
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(LEFT, left);
		bundle.put(PULSE, pulse);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		left = bundle.getFloat(LEFT);
		pulse = bundle.getInt(PULSE);
	}
}

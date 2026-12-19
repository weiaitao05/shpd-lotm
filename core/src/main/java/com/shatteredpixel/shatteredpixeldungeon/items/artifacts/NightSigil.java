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

package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pollution;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Pathway;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

/**
 * 黑夜圣徽：黑夜教会（死神途径）的非凡物。
 * 它不发光，只是让周围的东西想起自己终有一死。
 */
public class NightSigil extends BeyonderArtifact {

	{
		image = ItemSpriteSheet.ARTIFACT_NIGHTSIGIL;
		corruptedImage = ItemSpriteSheet.ARTIFACT_NIGHTSIGIL_CURSED;
		auraSpeck = Speck.SCREAM;
		auraColor = 0xBB66FF;
		levelCap = 10;
		charge = 0;
		partialCharge = 0;
		chargeCap = 60;
		defaultAction = AC_HUSH;
	}

	public static final String AC_HUSH = "HUSH";

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && !cursed) {
			actions.add(AC_HUSH);
		}
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_HUSH)) {
			if (!isEquipped(hero)) {
				GLog.i(Messages.get(Artifact.class, "need_to_equip"));
			} else if (charge < 20) {
				GLog.i(Messages.get(this, "low_charge"));
			} else {
				charge -= 20;
				partialCharge = 0;
				grow();

				//污染已深时，圣徽会替你向黑夜多借一点
				boolean overload = Pollution.count(hero) >= 2;
				int r = rank();
				//借来的力量会在体内留下痕迹
				Pollution.increase(hero);
				resonate(hero, Pathway.DEATH);

				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY
							&& Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= (overload ? 5 : 4) + (r >= 4 ? 1 : 0)) {
						Buff.prolong(m, Terror.class, (overload ? 8f : 5f) + r);
					}
				}

				//黑夜的低语也会安抚自己的灵性
				Hunger hunger = hero.buff(Hunger.class);
				if (hunger != null) {
					hunger.affectHunger(-((overload ? 0.22f : 0.12f) + r * 0.02f) * Hunger.STARVING);
				}

				if (overload) {
					GLog.w(Messages.get(this, "overload"));
					hero.damage(4, this);
					hero.sprite.centerEmitter().burst(Speck.factory(Speck.SCREAM), 8);
				}
				hero.sprite.centerEmitter().burst(Speck.factory(Speck.SCREAM), overload ? 18 : 10);
				GLog.p(Messages.get(this, "used"));
				updateQuickslot();
			}
		}
	}

	@Override
	public void charge(Hero target, float amount) {
		if (cursed) return;
		if (charge < chargeCap) {
			partialCharge += amount;
			while (partialCharge >= 1f) {
				charge++;
				partialCharge--;
			}
			if (charge >= chargeCap) {
				charge = chargeCap;
				partialCharge = 0;
			}
			updateQuickslot();
		}
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new NightWhisper();
	}

	public class NightWhisper extends ArtifactBuff {
		@Override
		public boolean act() {
			if (target instanceof Hero) {
				charge((Hero) target, 0.4f);
			}
			overloadAura(target);
			spend(TICK);
			return true;
		}
	}

}

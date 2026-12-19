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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pollution;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Pathway;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * 风暴之眼：暴君途径的非凡物。
 * 一颗被封在玻璃里的雷暴，安静地等着你告诉它该劈谁。
 */
public class EyeOfStorm extends BeyonderArtifact {

	{
		image = ItemSpriteSheet.ARTIFACT_STORMEYE;
		corruptedImage = ItemSpriteSheet.ARTIFACT_STORMEYE_CURSED;
		auraSpeck = Speck.LIGHT;
		auraColor = 0x66CCFF;
		levelCap = 10;
		charge = 0;
		partialCharge = 0;
		chargeCap = 70;
		defaultAction = AC_BOLT;
	}

	public static final String AC_BOLT = "BOLT";

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && !cursed) {
			actions.add(AC_BOLT);
		}
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_BOLT)) {
			if (!isEquipped(hero)) {
				GLog.i(Messages.get(Artifact.class, "need_to_equip"));
			} else if (charge < 25) {
				GLog.i(Messages.get(this, "low_charge"));
			} else {
				Mob target = null;
				float best = Float.MAX_VALUE;
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY
							&& Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= 8) {
						float d = Dungeon.level.distance(hero.pos, m.pos);
						if (d < best) {
							best = d;
							target = m;
						}
					}
				}

				if (target == null) {
					GLog.i(Messages.get(this, "no_target"));
					return;
				}

				charge -= 25;
				partialCharge = 0;
				grow();

				//污染已深时，眼里的雷暴会顺着你的手一起炸开
				boolean overload = Pollution.count(hero) >= 2;
				int r = rank();
				//借来的力量会在体内留下痕迹
				Pollution.increase(hero);
				resonate(hero, Pathway.TYRANT);

				CellEmitter.get(target.pos).burst(Speck.factory(Speck.LIGHT), overload ? 20 : 12);
				Sample.INSTANCE.play(Assets.Sounds.LIGHTNING, 0.8f);
				int lo = 10 + r * 2 + (overload ? 8 : 0);
				int hi = 16 + r * 3 + (overload ? 10 : 0);
				target.damage(Random.NormalIntRange(lo, hi), this);
				Buff.prolong(target, Paralysis.class, (overload ? 3f : 2f) + r * 0.2f);
				if (overload) {
					GLog.w(Messages.get(this, "overload"));
					hero.damage(6, this);
					hero.sprite.centerEmitter().burst(Speck.factory(Speck.SCREAM), 8);
				}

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
		return new StormCharge();
	}

	public class StormCharge extends ArtifactBuff {
		@Override
		public boolean act() {
			if (target instanceof Hero) {
				charge((Hero) target, 0.5f);
			}
			overloadAura(target);
			spend(TICK);
			return true;
		}
	}

}

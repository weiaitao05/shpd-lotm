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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pollution;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Pathway;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

/**
 * 太阳胸针：太阳途径的非凡物。
 * 它把一小片日光别在胸口，持续烤着佩戴者，也持续替他修补伤口。
 */
public class SunBrooch extends BeyonderArtifact {

	{
		image = ItemSpriteSheet.ARTIFACT_SUNBROOCH;
		corruptedImage = ItemSpriteSheet.ARTIFACT_SUNBROOCH_CURSED;
		auraSpeck = Speck.YELLOW_LIGHT;
		auraColor = 0xFFCC55;
		levelCap = 10;
		charge = 0;
		partialCharge = 0;
		chargeCap = 80;
		defaultAction = AC_DAWN;
	}

	public static final String AC_DAWN = "DAWN";

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && !cursed) {
			actions.add(AC_DAWN);
		}
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_DAWN)) {
			if (!isEquipped(hero)) {
				GLog.i(Messages.get(Artifact.class, "need_to_equip"));
			} else if (charge < 30) {
				GLog.i(Messages.get(this, "low_charge"));
			} else {
				charge -= 30;
				partialCharge = 0;
				grow();
				//污染已深时，胸针会把日光一股脑灌进你体内
				boolean overload = Pollution.count(hero) >= 2;
				int r = rank();
				//借来的力量会在体内留下痕迹
				Pollution.increase(hero);
				resonate(hero, Pathway.SUN);
				hero.HP = Math.min(hero.HT, hero.HP + (overload ? 28 : 15) + r * 3);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY
							&& Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= 4) {
						Buff.prolong(m, Blindness.class, (overload ? 6f : 4f) + r * 0.4f);
					}
				}
				if (overload) {
					GLog.w(Messages.get(this, "overload"));
					hero.damage(5, this);
					hero.sprite.centerEmitter().burst(Speck.factory(Speck.SCREAM), 8);
				}
				hero.sprite.centerEmitter().burst(Speck.factory(Speck.YELLOW_LIGHT), overload ? 22 : 14);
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
		return new SunWarmth();
	}

	public class SunWarmth extends ArtifactBuff {

		private int turns = 0;

		@Override
		public boolean act() {
			if (target instanceof Hero) {
				Hero hero = (Hero) target;
				charge(hero, 0.35f);
				turns++;
				if (turns >= Math.max(6, 12 - rank())) {
					turns = 0;
					if (hero.HP < hero.HT) {
						hero.HP = Math.min(hero.HT, hero.HP + 1);
						hero.sprite.centerEmitter().burst(Speck.factory(Speck.HEALING), 1);
					}
				}
			}
			overloadAura(target);
			spend(TICK);
			return true;
		}
	}

}

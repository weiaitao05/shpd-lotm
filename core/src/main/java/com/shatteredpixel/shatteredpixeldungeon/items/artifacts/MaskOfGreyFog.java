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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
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
 * 灰雾面具：错误途径的非凡物。
 * 戴上它，别人会忘记你刚才站在那里；代价是面具后面那点东西也在慢慢忘记你。
 */
public class MaskOfGreyFog extends BeyonderArtifact {

	{
		image = ItemSpriteSheet.ARTIFACT_FOGMASK;
		corruptedImage = ItemSpriteSheet.ARTIFACT_FOGMASK_CURSED;
		auraSpeck = Speck.MASK;
		auraColor = 0x9B8CFF;
		levelCap = 10;
		charge = 0;
		partialCharge = 0;
		chargeCap = 60;
		defaultAction = AC_VEIL;
	}

	public static final String AC_VEIL = "VEIL";

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && !cursed) {
			actions.add(AC_VEIL);
		}
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_VEIL)) {
			if (!isEquipped(hero)) {
				GLog.i(Messages.get(Artifact.class, "need_to_equip"));
			} else if (charge < 20) {
				GLog.i(Messages.get(this, "low_charge"));
			} else {
				charge -= 20;
				partialCharge = 0;
				grow();
				//污染已深时，面具会自行决定要披多厚
				boolean overload = Pollution.count(hero) >= 2;
				int r = rank();
				//借来的力量会在体内留下痕迹
				Pollution.increase(hero);
				resonate(hero, Pathway.ERROR);
				Buff.prolong(hero, Invisibility.class, (overload ? 16f : 10f) + r * 1.5f);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY
							&& Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= (overload ? 5 : 3) + (r >= 3 ? 1 : 0)) {
						Buff.prolong(m, Blindness.class, (overload ? 3f : 2f) + r * 0.25f);
					}
				}
				if (overload) {
					GLog.w(Messages.get(this, "overload"));
					hero.damage(4, this);
					hero.sprite.centerEmitter().burst(Speck.factory(Speck.SCREAM), 8);
				}
				hero.sprite.centerEmitter().burst(Speck.factory(Speck.MASK), overload ? 18 : 10);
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
		return new Veil();
	}

	public class Veil extends ArtifactBuff {
		@Override
		public boolean act() {
			if (target instanceof Hero) {
				charge((Hero) target, 0.35f);
			}
			overloadAura(target);
			spend(TICK);
			return true;
		}
	}

}

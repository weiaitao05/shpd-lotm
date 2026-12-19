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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pollution;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public abstract class BeyonderCharacteristic extends Item {

	public static final String AC_CONSUME = "CONSUME";

	{
		stackable = false;
		unique = true;
		levelKnown = true;
		cursedKnown = true;
		defaultAction = AC_CONSUME;
	}

	/** 这条特性属于哪条途径 */
	public abstract String pathway();

	/** 这条特性对应的序列 */
	public abstract int sequence();

	/** 实际生效的效果，empowered 表示污染已在加深，力量更强、代价也更高 */
	protected abstract void consume(Hero hero, boolean empowered);

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_CONSUME);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {

		super.execute(hero, action);

		if (action.equals(AC_CONSUME)) {

			boolean empowered = Pollution.count(hero) >= 2;

			detach(hero.belongings.backpack);

			hero.spend(1f);
			hero.busy();
			hero.sprite.operate(hero.pos);

			Sample.INSTANCE.play(Assets.Sounds.READ);

			if (empowered) {
				GLog.w(Messages.get(this, "empowered"));
			}

			boolean samePath = hero.pathway().containsName(pathway());
			boolean fusedMatch = hero.fusedPathway != null && hero.fusedPathway.equals(pathway());
			boolean foreign = !samePath && !fusedMatch;

			consume(hero, empowered);

			Catalog.countUse(getClass());

			Pollution.increase(hero);

			if (samePath) {
				//同途径特性：推进扮演消化，是晋升的主要燃料
				if (hero.digestion < 1f) {
					hero.addDigestion(0.15f);
					GLog.p(Messages.get(this, "digest"));
				}
			} else if (foreign) {
				//异途径特性：额外的侵蚀，并可能在污染与消化足够时触发融合
				Pollution.increase(hero);
				GLog.w(Messages.get(this, "foreign"));
				if (hero.fusedPathway == null
						&& Pollution.count(hero) >= 2
						&& hero.digestion >= 0.5f
						&& hero.fuseWith(pathway())) {
					GLog.p(Messages.get(this, "fusion", pathway()));
				}
			}
		}
	}

	@Override
	public String info() {
		String info = super.info();
		info += "\n\n" + Messages.get(this, "pathway_desc", pathway(), sequence());
		info += "\n\n" + statsDesc();
		return info;
	}

	public String statsDesc() {
		return Messages.get(this, "stats_desc");
	}

	@Override
	public int value() {
		return 60 * quantity;
	}

	@Override
	public int energyVal() {
		return 10 * quantity;
	}

}

/*
 * Lord of Mysteries conversion
 * Copyright (C) 2024-2026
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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

/**
 * 途径灵性槽。
 *
 * 战斗体系的核心资源：每次命中积攒 1 点，护甲技能消耗 3 点换取「序列共鸣」。
 * 积满之后进入「序列爆发」，该途径获得一项常驻强化。
 */
public class PathMeter extends Buff {

	{
		type = buffType.POSITIVE;
		announced = false;
	}

	public static final int SPEND_PER_SKILL = 3;
	//序列爆发期间每次放技能只需 1 点灵性
	public static final int BURST_SPEND = 1;

	private int charges = 0;
	private int pathway = -1;

	public int charges() {
		return charges;
	}

	public int pathway() {
		return pathway;
	}

	public int max() {
		int base = 10;
		int cap = 20;
		if (target instanceof Hero) {
			Hero h = (Hero) target;
			//随序列晋升成长：每 3 级 +1 上限，让越后期灵性越充沛
			base += h.lvl / 3;
			//T3 命运编织：提升灵性上限与上限封顶，让灵性能蓄得更满
			int fw = h.pointsInTalent( Talent.FATE_WEAVING );
			if ( fw > 0 ) { base += 3 * fw; cap += 3 * fw; }
		}
		return Math.min(base, cap);
	}

	public boolean full() {
		return charges >= max();
	}

	public void gain(int amount) {
		if (amount <= 0) return;
		boolean wasFull = charges >= max();
		charges = Math.min(max(), charges + amount);
		//首次积满时播放本途径的爆发阵，让“灵性满了”在画面上说得清
		if (!wasFull && charges >= max() && target instanceof Hero) {
			com.shatteredpixel.shatteredpixeldungeon.effects.PathVFX.burst((Hero) target);
		}
	}

	public boolean spend(int amount) {
		if (charges < amount) return false;
		charges -= amount;
		return true;
	}

	public static PathMeter getOrCreate(Hero hero) {
		PathMeter meter = hero.buff(PathMeter.class);
		if (meter == null) {
			meter = Buff.affect(hero, PathMeter.class);
			meter.pathway = hero.heroClass == null ? -1 : hero.heroClass.ordinal();
		}
		return meter;
	}

	public static int count(Hero hero) {
		PathMeter meter = hero.buff(PathMeter.class);
		return meter == null ? 0 : meter.charges;
	}

	/** 受击回灵：每次实际受伤积攒 1 点灵性（越挨打灵性越足）。 */
	public static void gainOnDamaged( Hero hero, int damage ){
		if (hero == null || damage <= 0) return;
		getOrCreate( hero ).gain( 1 );
	}

	/** 击杀回灵：每击杀一个敌人积攒 2 点灵性（HEROIC_ENERGY +4 时为 3 点）。 */
	public static void gainOnKill( Hero hero ){
		if (hero == null) return;
		int amt = 2;
		if ( hero.hasTalent( Talent.HEROIC_ENERGY ) && hero.pointsInTalent( Talent.HEROIC_ENERGY ) >= 4 ) {
			amt = 3;
		}
		getOrCreate( hero ).gain( amt );
	}

	@Override
	public int icon() {
		return BuffIndicator.COMBO;
	}

	@Override
	public void tintIcon(Image icon) {
		float[] c = color();
		icon.hardlight(c[0], c[1], c[2]);
	}

	private float[] color() {
		switch (pathway) {
			case 0: return new float[]{0.35f, 0.8f, 1f};
			case 1: return new float[]{0.75f, 0.6f, 1f};
			case 2: return new float[]{0.6f, 0.45f, 0.9f};
			case 3: return new float[]{0.7f, 1f, 0.95f};
			case 4: return new float[]{1f, 0.85f, 0.5f};
			case 5: return new float[]{1f, 0.95f, 0.6f};
			default: return new float[]{1f, 1f, 1f};
		}
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString(charges);
	}

	@Override
	public String name() {
		return pathName() + "·灵性";
	}

	@Override
	public String desc() {
		return "序列 " + pathName() + " 的灵性槽，最多 " + max() + " 点（随等级成长）。\n"
				+ "获取：命中 +1、受击 +1、击杀 +2。\n"
				+ "施放途径技能消耗 " + SPEND_PER_SKILL + " 点，换取 " + (int) com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SequenceSurge.DURATION + " 回合「序列共鸣」，强化普攻。\n"
				+ "积满进入「序列爆发」：技能仅耗 " + BURST_SPEND + " 点，且 " + burstText() + "。";
	}

	private String pathName() {
		HeroClass cls = pathway >= 0 && pathway < HeroClass.values().length
				? HeroClass.values()[pathway] : null;
		if (cls == null) return "非凡";
		switch (cls) {
			case WARRIOR: return "水手";
			case MAGE: return "占卜家";
			case ROGUE: return "偷盗者";
			case HUNTRESS: return "收尸人";
			case DUELIST: return "律师";
			case CLERIC: return "歌颂者";
		}
		return "非凡";
	}

	private String burstText() {
		HeroClass cls = pathway >= 0 && pathway < HeroClass.values().length
				? HeroClass.values()[pathway] : null;
		if (cls == null) return "攻击附带灵性伤害";
		switch (cls) {
			case WARRIOR: return "每次命中都将目标浇透（咸潮）";
			case MAGE: return "每次命中附带 3 点灵视伤害";
			case ROGUE: return "每次命中回复 3 点生命";
			case HUNTRESS: return "每次命中向周围溅射 3 点魂火";
			case DUELIST: return "每次命中使目标陷入 1 回合易伤";
			case CLERIC: return "每次命中回复 2 点生命";
		}
		return "攻击附带灵性伤害";
	}

	@Override
	public boolean act() {
		spend(TICK);
		return true;
	}

	private static final String CHARGES = "charges";
	private static final String PATHWAY = "pathway";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(CHARGES, charges);
		bundle.put(PATHWAY, pathway);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		charges = bundle.getInt(CHARGES);
		pathway = bundle.getInt(PATHWAY);
	}
}

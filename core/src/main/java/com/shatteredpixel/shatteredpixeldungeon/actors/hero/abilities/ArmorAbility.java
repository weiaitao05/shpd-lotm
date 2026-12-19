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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PathMeter;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pollution;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SequenceSurge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

public abstract class ArmorAbility implements Bundlable {

	protected float baseChargeUse = 35;

	public void use( ClassArmor armor, Hero hero ){
		if (targetingPrompt() == null){
			spendMeter(hero);
			activate(armor, hero, hero.pos);
			//动用非凡能力会牵动灵性，留下污染；同时推进扮演消化
			Pollution.increase(hero);
			hero.addDigestion(0.01f);
		} else {
			GameScene.selectCell(new CellSelector.Listener() {
				@Override
				public void onSelect(Integer cell) {
					if (cell == null) return;
					spendMeter(hero);
					activate(armor, hero, cell);
					Pollution.increase(hero);
					hero.addDigestion(0.01f);
				}

				@Override
				public String prompt() {
					return targetingPrompt();
				}
			});
		}
	}

	/**
	 * 施放本技能实际需要的灵性点数。
	 * 统一供 ClassArmor 门槛检查与实际扣减使用，避免出现双重消耗。
	 */
	public static int spiritCost( Hero hero ){
		int cost = PathMeter.SPEND_PER_SKILL;
		PathMeter meter = hero.buff( PathMeter.class );
		//序列爆发期间技能几乎免费
		if ( meter != null && meter.full() ){
			cost = PathMeter.BURST_SPEND;
		}
		//HEROIC_ENERGY 天赋：降低灵性消耗（原版是降护甲充能，现改为降灵性）
		if ( hero.hasTalent( Talent.HEROIC_ENERGY ) ){
			switch ( hero.pointsInTalent( Talent.HEROIC_ENERGY ) ){
				case 1: default:
					cost = Math.max( 1, cost - 1 );
					break;
				case 2:
					cost = Math.max( 1, cost - 1 );
					break;
				case 3:
					cost = Math.max( 1, cost - 2 );
					break;
				case 4:
					cost = 1;
					break;
			}
		}
		//T3 命运编织：爆发期技能进一步减耗（最低 0，配合爆发可零耗连放）
		if ( meter != null && meter.full() ){
			int fw = hero.pointsInTalent( Talent.FATE_WEAVING );
			if ( fw > 0 ) cost = Math.max( 0, cost - fw );
		}
		return cost;
	}

	//消耗途径灵性，换取序列共鸣（HEROIC_ENERGY +2 起共鸣延长 1 回合）
	private void spendMeter( Hero hero ){
		PathMeter meter = PathMeter.getOrCreate( hero );
		if ( meter.spend( spiritCost( hero ) ) ){
			float dur = SequenceSurge.DURATION;
			if ( hero.pointsInTalent( Talent.HEROIC_ENERGY ) >= 2 ) {
				dur += 1f;
			}
			Buff.prolong( hero, SequenceSurge.class, dur );
			GLog.i( "序列共鸣：灵性回响，接下来 " + (int)dur + " 回合普攻被本途径强化。" );
		}
	}

	//leave null for no targeting
	public String targetingPrompt(){
		return null;
	}

	public boolean useTargeting(){
		return targetingPrompt() != null;
	}

	public int targetedPos( Char user, int dst ){
		return new Ballistica( user.pos, dst, Ballistica.PROJECTILE ).collisionPos;
	}

	public float chargeUse( Hero hero ){
		float chargeUse = baseChargeUse;
		if (hero.hasTalent(Talent.HEROIC_ENERGY)){
			//reduced charge use by 12%/23%/32%/40%
			switch (hero.pointsInTalent(Talent.HEROIC_ENERGY)){
				case 1: default:
					chargeUse *= 0.88f;
					break;
				case 2:
					chargeUse *= 0.77f;
					break;
				case 3:
					chargeUse *= 0.68f;
					break;
				case 4:
					chargeUse *= 0.6f;
					break;
			}
		}
		return chargeUse;
	}

	protected abstract void activate( ClassArmor armor, Hero hero, Integer target );

	public String name(){
		return Messages.get(this, "name");
	}

	public String shortDesc(){
		return Messages.get(this, "short_desc");
	}

	public String desc(){
		Hero h = Dungeon.hero;
		int cost = (h != null) ? spiritCost(h) : PathMeter.SPEND_PER_SKILL;
		return Messages.get(this, "desc")
				+ "\n\n灵性消耗：" + cost + " 点（序列爆发期间降至 " + PathMeter.BURST_SPEND + " 点）"
				+ "\n\n战斗循环：命中 +1、受击 +1、击杀 +2 积攒途径灵性，施放本技能获得 "
				+ (int)SequenceSurge.DURATION + " 回合「序列共鸣」。";
	}

	public int icon(){
		return HeroIcon.NONE;
	}

	public abstract Talent[] talents();

	@Override
	public void storeInBundle(Bundle bundle) {
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
	}
}

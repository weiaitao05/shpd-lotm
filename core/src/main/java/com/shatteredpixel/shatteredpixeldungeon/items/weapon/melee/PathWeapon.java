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
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PathMeter;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Wet;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.MysteriesAura;
import com.shatteredpixel.shatteredpixeldungeon.effects.MysteriesBolt;
import com.shatteredpixel.shatteredpixeldungeon.effects.PathVFX;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * 途径专属起始武器。
 *
 * 每条途径一把，第 1 层就发放，起始已强化，带有贴合该途径序列特性的 proc，
 * 且命中能与灵性槽共鸣——让专属武器既是战力也是能量来源，可正常用升级卷轴成长。
 */
public class PathWeapon extends MeleeWeapon {

	private static final String PATH = "path";
	private static final String MORPH = "morph";

	private HeroClass path = HeroClass.WARRIOR;
	//武器形态：0=途径基础形态，1/2=T1 两个分支形态。单一状态源，由 refreshMorph 统一刷新。
	private int morph = 0;

	{
		hitSoundPitch = 1.1f;
		unique = true;
		bones = false;
	}

	public PathWeapon() {
		super();
		applyPath();
	}

	public PathWeapon( HeroClass path ) {
		super();
		this.path = path;
		applyPath();
	}

	//只负责途径的基础数值与音效；外观图标由 applyMorph 按形态统一决定
	private void applyPath() {
		switch ( path ) {
			case WARRIOR:
				hitSound = Assets.Sounds.HIT_SLASH;
				tier = 2;
				DLY = 1f;
				break;
			case ROGUE:
				hitSound = Assets.Sounds.HIT_STAB;
				tier = 1;
				DLY = 0.5f;   //快攻：连击积攒灵性更快
				break;
			case HUNTRESS:
				hitSound = Assets.Sounds.HIT_SLASH;
				tier = 2;
				DLY = 1f;
				break;
			case DUELIST:
				hitSound = Assets.Sounds.HIT_STAB;
				tier = 2;
				DLY = 1f;
				break;
			case CLERIC:
				hitSound = Assets.Sounds.HIT;
				tier = 2;
				DLY = 1f;
				break;
			case MAGE:
			default:
				hitSound = Assets.Sounds.HIT;
				tier = 2;
				DLY = 1f;
				break;
		}
		applyMorph();
	}

	//按途径 + 形态决定武器图标：morph 0 与原基础外观一致，1/2 为 T1 两个分支的专属外观
	private void applyMorph() {
		switch ( path ) {
			case WARRIOR:
				image = ( morph == 2 ) ? ItemSpriteSheet.PATH_W2
						: ( morph == 1 ) ? ItemSpriteSheet.PATH_W1
						: ItemSpriteSheet.PATH_W0;
				break;
			case ROGUE:
				image = ( morph == 2 ) ? ItemSpriteSheet.PATH_R2
						: ( morph == 1 ) ? ItemSpriteSheet.PATH_R1
						: ItemSpriteSheet.PATH_R0;
				break;
			case HUNTRESS:
				image = ( morph == 2 ) ? ItemSpriteSheet.PATH_H2
						: ( morph == 1 ) ? ItemSpriteSheet.PATH_H1
						: ItemSpriteSheet.PATH_H0;
				break;
			case DUELIST:
				image = ( morph == 2 ) ? ItemSpriteSheet.PATH_D2
						: ( morph == 1 ) ? ItemSpriteSheet.PATH_D1
						: ItemSpriteSheet.PATH_D0;
				break;
			case CLERIC:
				image = ( morph == 2 ) ? ItemSpriteSheet.PATH_C2
						: ( morph == 1 ) ? ItemSpriteSheet.PATH_C1
						: ItemSpriteSheet.PATH_C0;
				break;
			case MAGE:
			default:
				image = ( morph == 2 ) ? ItemSpriteSheet.PATH_M2
						: ( morph == 1 ) ? ItemSpriteSheet.PATH_M1
						: ItemSpriteSheet.PATH_M0;
				break;
		}
	}

	//统一刷新入口：根据英雄当前 T1 分支天赋点数重算 morph，变化则刷新外观
	public void refreshMorph( Hero hero ) {
		int m = 0;
		switch ( path ) {
			case WARRIOR:
				if ( hero.pointsInTalent( Talent.STORM_SPEAR ) > 0 )      m = 2;
				else if ( hero.pointsInTalent( Talent.TIDAL_WAVE ) > 0 )  m = 1;
				break;
			case MAGE:
				if ( hero.pointsInTalent( Talent.PRISM_BOUNCE ) > 0 )    m = 2;
				else if ( hero.pointsInTalent( Talent.FATE_THREAD ) > 0 ) m = 1;
				break;
			case ROGUE:
				if ( hero.pointsInTalent( Talent.SHADOW_DANCE ) > 0 )    m = 2;
				else if ( hero.pointsInTalent( Talent.VENOM_BLADE ) > 0 ) m = 1;
				break;
			case HUNTRESS:
				if ( hero.pointsInTalent( Talent.SOUL_REAPER ) > 0 )     m = 2;
				else if ( hero.pointsInTalent( Talent.GHOST_FIRE ) > 0 ) m = 1;
				break;
			case DUELIST:
				if ( hero.pointsInTalent( Talent.BINDING_CONTRACT ) > 0 ) m = 2;
				else if ( hero.pointsInTalent( Talent.VERDICT_RULE ) > 0 ) m = 1;
				break;
			case CLERIC:
				if ( hero.pointsInTalent( Talent.GOSPEL ) > 0 )          m = 2;
				else if ( hero.pointsInTalent( Talent.HOLY_FLAME ) > 0 ) m = 1;
				break;
		}
		if ( m != morph ) {
			morph = m;
			applyMorph();
		}
	}

	public HeroClass path() {
		return path;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		int dmg = super.proc( attacker, defender, damage );
		if ( attacker instanceof Hero ) {
			Hero hero = (Hero) attacker;
			//挥砍轨迹：先划出本途径的光弧，再接命中描边
			PathVFX.swing( hero, defender );
			//途径武器与灵性共鸣：命中有几率额外积攒 1 点灵性，加速技能循环
			if ( Random.Int( 100 ) < 35 ) {
				PathMeter.getOrCreate( hero ).gain( 1 );
			}
			switch ( path ) {
				case WARRIOR:
					//潮汐三叉戟：带起咸潮
					if ( Random.Float() < 0.3f ) {
						Buff.prolong( defender, Wet.class, Wet.DURATION );
						MysteriesAura.spark( defender, MysteriesBolt.ARC );
					}
					break;
				case ROGUE:
					//裂影短刃：顺手窃取生命
					if ( Random.Float() < 0.25f ) {
						hero.HP = Math.min( hero.HT, hero.HP + 2 );
						MysteriesAura.spark( defender, MysteriesBolt.WHISPER );
					}
					break;
				case HUNTRESS:
					//魂裁弯刀：点燃魂火
					if ( Random.Float() < 0.3f ) {
						defender.damage( Random.IntRange( 2, 4 ), hero );
						MysteriesAura.spark( defender, MysteriesBolt.SOUL );
					}
					break;
				case DUELIST:
					//判词刺剑：咬住破绽
					if ( Random.Float() < 0.25f ) {
						Buff.prolong( defender, Vulnerable.class, 2f );
						MysteriesAura.ground( defender.pos, MysteriesBolt.WARD );
					}
					break;
				case CLERIC:
					//圣咏权杖：圣咏回流
					if ( Random.Float() < 0.3f ) {
						hero.HP = Math.min( hero.HT, hero.HP + 3 );
						MysteriesAura.spark( defender, MysteriesBolt.EMBER );
					}
					break;
			}
		}
		return dmg;
	}

	@Override
	public String name() {
		String key = "name_" + path.name().toLowerCase();
		if ( morph > 0 ) key += "_m" + morph;
		return Messages.get( this, key );
	}

	@Override
	public String desc() {
		String key = "desc_" + path.name().toLowerCase();
		if ( morph > 0 ) key += "_m" + morph;
		return Messages.get( this, key );
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PATH, path.name() );
		bundle.put( MORPH, morph );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		try {
			path = HeroClass.valueOf( bundle.getString( PATH ) );
		} catch ( Exception e ) {
			path = HeroClass.WARRIOR;
		}
		//旧存档无 morph 字段，默认 0（基础形态），保证兼容
		morph = bundle.contains( MORPH ) ? bundle.getInt( MORPH ) : 0;
		applyPath();
	}

}

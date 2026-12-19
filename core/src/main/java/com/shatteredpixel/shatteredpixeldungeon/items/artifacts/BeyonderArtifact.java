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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PathMeter;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pollution;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Pathway;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

/**
 * 非凡物的共同基底：它们会随着被使用而“认识”主人，效果逐阶增强。
 * 每使用 4 次提升 1 阶，最多 5 阶。
 */
public abstract class BeyonderArtifact extends Artifact {

	public static final int MAX_RANK = 5;

	/** 失控形态下的物品图标（污染 ≥2 层且已装备时替换）。 */
	protected int corruptedImage = 0;
	/** 失控光环使用的粒子与颜色。 */
	protected int auraSpeck = Speck.SCREAM;
	protected int auraColor = 0xFF3355;

	public int rank() {
		return Math.min(MAX_RANK, exp / 4);
	}

	private boolean overloaded() {
		return corruptedImage != 0
				&& Dungeon.hero != null
				&& isEquipped(Dungeon.hero)
				&& Pollution.count(Dungeon.hero) >= 2;
	}

	@Override
	public int image() {
		return overloaded() ? corruptedImage : super.image();
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return overloaded() ? new ItemSprite.Glowing(auraColor) : super.glowing();
	}

	/** 污染过深时，非凡物会持续渗出失控的余韵。 */
	protected void overloadAura(Char target) {
		if (target == null || Dungeon.hero == null || !isEquipped(Dungeon.hero)) return;
		if (Pollution.count(Dungeon.hero) < 2) return;
		if (Random.Int(6) != 0) return;
		target.sprite.centerEmitter().burst(Speck.factory(auraSpeck), 2);
	}

	/** 记录一次使用，用于成长。 */
	protected void grow() {
		exp++;
	}

	/** 同途径或已融合途径获得灵性回馈；跨途径强行使用则额外累积污染。 */
	protected void resonate(Hero hero, Pathway pathway) {
		boolean attuned = hero.pathway() == pathway
				|| (hero.fusedPathway != null && pathway.containsName(hero.fusedPathway));
		if (attuned) {
			int gain = 2 + rank() / 2;
			PathMeter.getOrCreate(hero).gain(gain);
			GLog.p(Messages.get(BeyonderArtifact.class, "resonance", gain));
		} else {
			Pollution.increase(hero);
			GLog.w(Messages.get(BeyonderArtifact.class, "dissonance"));
		}
	}

	@Override
	public String name() {
		String n = super.name();
		return rank() > 0 ? n + " +" + rank() : n;
	}

	@Override
	public String desc() {
		String d = super.desc();
		if (rank() > 0) {
			d += "\n\n" + Messages.get(BeyonderArtifact.class, "rank_bonus", rank());
		}
		d += "\n\n" + Messages.get(BeyonderArtifact.class, "attunement_hint");
		d += "\n\n" + Messages.get(BeyonderArtifact.class, "overload_hint");
		return d;
	}

}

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

import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

/**
 * 序列共鸣。
 *
 * 消耗灵性槽发动护甲技能后获得，持续 3 回合：
 * 这段时间内的普攻会被该途径的非凡特性强化。
 */
public class SequenceSurge extends FlavourBuff {

	//共鸣持续 5 回合，让一次技能的收益能覆盖多轮普攻
	public static final float DURATION = 5f;

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	@Override
	public int icon() {
		return BuffIndicator.FURY;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(1f, 0.9f, 0.5f);
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}

	@Override
	public String name() {
		return "序列共鸣";
	}

	@Override
	public String desc() {
		return "灵性仍在体内回响，接下来 " + (int)DURATION + " 回合的普攻获得本途径的额外效果。";
	}
}

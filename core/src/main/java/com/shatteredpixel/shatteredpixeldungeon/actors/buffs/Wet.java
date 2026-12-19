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
 * 咸潮：被海水与雷云浸透。
 *
 * 受到雷鸣/电弧伤害时额外承受 30%，并让目标在数回合内难以站稳。
 */
public class Wet extends FlavourBuff {

	public static final float DURATION = 3f;

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	@Override
	public int icon() {
		return BuffIndicator.FROST;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 0.35f, 0.8f, 1f );
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}

	@Override
	public String name() {
		return "咸潮";
	}

	@Override
	public String desc() {
		return "海水与雷云浸透了这具身体。受到雷鸣与电弧伤害时额外承受 30%，持续 " + (int)DURATION + " 回合。";
	}
}

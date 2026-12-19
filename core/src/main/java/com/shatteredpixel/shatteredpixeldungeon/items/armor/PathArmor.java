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

package com.shatteredpixel.shatteredpixeldungeon.items.armor;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

/**
 * 途径专属起始护甲。
 *
 * 仍是布甲级别的防护，但每个途径有自己的名称、徽记与配色，
 * 穿在身上时角色会带上该途径的色调。
 */
public class PathArmor extends ClassArmor {

	private static final String PATH = "path";

	private HeroClass path = HeroClass.WARRIOR;

	{
		//途径起始护甲仍是布甲级防护，但继承 ClassArmor 以获得途径技能入口
		bones = false;
	}

	public PathArmor() {
		super();
		this.tier = 1;
		applyPath();
	}

	public PathArmor( HeroClass path ) {
		super();
		this.tier = 1;
		this.path = path;
		applyPath();
	}

	private void applyPath() {
		image = ItemSpriteSheet.ARMOR_WARRIOR + path.ordinal();
	}

	public HeroClass path() {
		return path;
	}

	public int tintColor() {
		switch (path) {
			case MAGE:     return 0x8A5AC8;
			case ROGUE:    return 0x2A2438;
			case HUNTRESS: return 0x6FD8C8;
			case DUELIST:  return 0x8A2438;
			case CLERIC:   return 0xC8A050;
			case WARRIOR:
			default:       return 0x2A5C8A;
		}
	}

	@Override
	public String name() {
		return Messages.get(this, "name_" + path.name().toLowerCase());
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc_" + path.name().toLowerCase());
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(PATH, path.name());
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		//旧存档的 PathArmor 是 ClothArmor，不含 ClassArmor 的 armortier 字段，
		//这里强制修正为布甲级 tier，避免护甲数值错乱。
		this.tier = 1;
		try {
			path = HeroClass.valueOf(bundle.getString(PATH));
		} catch (Exception e) {
			path = HeroClass.WARRIOR;
		}
		applyPath();
	}

}

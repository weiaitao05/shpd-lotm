/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GreyFogRitualTrap;
import com.watabou.utils.Point;

public class GreyFogRitualRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 7; }

	@Override
	public int minHeight() { return 7; }

	@Override
	public void paint(Level level) {
		Painter.fill(level, this, Terrain.WALL);
		Painter.fill(level, this, 1, Terrain.EMPTY);

		Point c = center();
		Painter.fill(level, c.x - 1, c.y - 1, 3, 3, Terrain.EMBERS);
		Painter.set(level, c, Terrain.PEDESTAL);

		Painter.set(level, new Point(c.x - 2, c.y - 2), Terrain.STATUE);
		Painter.set(level, new Point(c.x + 2, c.y - 2), Terrain.STATUE);
		Painter.set(level, new Point(c.x - 2, c.y + 2), Terrain.STATUE);
		Painter.set(level, new Point(c.x + 2, c.y + 2), Terrain.STATUE);

		int cell = level.pointToCell(c);
		level.setTrap(new GreyFogRitualTrap().set(cell).reveal(), cell);
		entrance().set(Door.Type.EMPTY);
	}
}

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

package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

/**
 * 六条途径的逐帧像素特效。
 *
 * 每个途径都有一张自己画的 spritesheet：
 * 水手的涌浪、占卜家的灵视之眼、偷盗者的兜帽残影与三连爪、
 * 收尸人的魂焰骷髅、律师的判词光柱、歌颂者的圣咏光翼。
 *
 * 技能播 6 帧（48px），普攻命中播 4 帧（32px），播完自动销毁。
 * 所有画面均为逐帧手工像素画；这里只负责播放，粒子与震屏仍由 PathVFX 叠加。
 */
public class PathFXMovie extends MovieClip {

	private static final int SKILL_SIZE = 48;
	private static final int SKILL_FRAMES = 6;
	private static final int SKILL_FPS = 9;

	private static final int HIT_SIZE = 32;
	private static final int HIT_FRAMES = 4;
	private static final int HIT_FPS = 20;

	private float life;
	private float span;

	private PathFXMovie( String texturePath, int size, int frames, int fps, float scale ) {
		texture( texturePath );
		//像素特效必须最近邻采样，放大后不能有插值糊边
		texture.filter( Texture.NEAREST, Texture.NEAREST );

		TextureFilm film = new TextureFilm( texture, size, size );
		RectF[] rects = new RectF[frames];
		for ( int i = 0; i < frames; i++ ) {
			rects[i] = film.get( i );
		}
		play( new MovieClip.Animation( fps, false ).frames( rects ) );

		this.scale.set( scale );
		this.span = frames / (float)fps;
	}

	/** 技能发动：在角色中心播一整段专属动画。 */
	public static void playSkill( Char c ) {
		int style = PathVFX.heroSignature();
		if ( style < 0 || !PathVFX.heroActive() ) return;
		if ( c == null || c.sprite == null || c.sprite.parent == null ) return;

		spawn( c.sprite.parent, skillTexture( style ), SKILL_SIZE, SKILL_FRAMES, SKILL_FPS,
				1.0f, c.sprite.center() );
	}

	/** 普攻命中：在被打中的目标身上播一小段专属斩击。 */
	public static void playHit( Char target ) {
		int style = PathVFX.heroSignature();
		if ( style < 0 || !PathVFX.heroActive() ) return;
		if ( target == null || target.sprite == null || target.sprite.parent == null ) return;

		spawn( target.sprite.parent, hitTexture( style ), HIT_SIZE, HIT_FRAMES, HIT_FPS,
				1.0f, target.sprite.center() );
	}

	private static void spawn( Group parent, String path, int size, int frames,
							   int fps, float scale, PointF center ) {
		if ( parent == null || path == null ) return;
		PathFXMovie fx = new PathFXMovie( path, size, frames, fps, scale );
		fx.originToCenter();
		fx.x = center.x - size / 2f;
		fx.y = center.y - size / 2f;
		parent.add( fx );
	}

	private static String skillTexture( int style ) {
		switch ( style ) {
			case PathVFX.TIDE:    return Assets.Effects.PATH_TIDE_SKILL;
			case PathVFX.FATE:    return Assets.Effects.PATH_FATE_SKILL;
			case PathVFX.SHADOW:  return Assets.Effects.PATH_SHADOW_SKILL;
			case PathVFX.SOUL:    return Assets.Effects.PATH_SOUL_SKILL;
			case PathVFX.VERDICT: return Assets.Effects.PATH_VERDICT_SKILL;
			case PathVFX.HYMN:    return Assets.Effects.PATH_HYMN_SKILL;
		}
		return null;
	}

	private static String hitTexture( int style ) {
		switch ( style ) {
			case PathVFX.TIDE:    return Assets.Effects.PATH_TIDE_HIT;
			case PathVFX.FATE:    return Assets.Effects.PATH_FATE_HIT;
			case PathVFX.SHADOW:  return Assets.Effects.PATH_SHADOW_HIT;
			case PathVFX.SOUL:    return Assets.Effects.PATH_SOUL_HIT;
			case PathVFX.VERDICT: return Assets.Effects.PATH_VERDICT_HIT;
			case PathVFX.HYMN:    return Assets.Effects.PATH_HYMN_HIT;
		}
		return null;
	}

	@Override
	public void update() {
		super.update();
		life += Game.elapsed;
		if ( life >= span ) {
			killAndErase();
		}
	}
}

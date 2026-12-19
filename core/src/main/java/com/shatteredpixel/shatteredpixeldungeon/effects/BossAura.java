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

import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Random;

/**
 * Boss 的灰雾符文光环。
 *
 * 首领脚下不该和杂兵一样安静。这里挂一圈缓慢逆向旋转的暗金 / 灰白符文，
 * 让 Boss 一进场就能被认出来，同时不遮挡本体轮廓。
 */
public class BossAura {

	private static final int[] RUNE = { 0xC8A24A, 0x8A6A2E, 0xB8B8C8, 0xE8D8A8 };

	public static final Emitter.Factory FACTORY = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			Rune r = (Rune)emitter.recycle( Rune.class );
			r.reset( x, y );
		}

		@Override
		public boolean lightMode() {
			return true;
		}
	};

	public static final Emitter.Factory FEATHER_FACTORY = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			Feather f = (Feather)emitter.recycle( Feather.class );
			f.reset( x, y );
		}
	};

	public static final Emitter.Factory FEATHER_BURST = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			FeatherBurst f = (FeatherBurst)emitter.recycle( FeatherBurst.class );
			f.reset( x, y );
		}
	};

	/** 给首领精灵挂上常驻符文环。 */
	public static void attach( MobSprite s ) {
		if ( s == null ) return;
		Emitter e = s.centerEmitter();
		if ( e == null ) return;
		e.autoKill = false;
		e.pour( FACTORY, 0.10f );
	}

	public static void attachTengu( MobSprite s ) {
		if ( s == null ) return;
		Emitter e = s.centerEmitter();
		if ( e == null ) return;
		e.autoKill = false;
		e.pour( FEATHER_FACTORY, 0.08f );
	}

	public static class Rune extends Image {

		private float cx, cy;
		private float ang;
		private float rad;
		private float spd;
		private float span;
		private float life;
		private float rise;

		public Rune() {
			super( MobFX.dot() );
			originToCenter();
		}

		void reset( float x, float y ) {
			hardlight( RUNE[Random.Int( RUNE.length )] );
			cx = x;
			cy = y;
			ang = Random.Float( 6.2832f );
			rad = Random.Float( 15f, 24f );
			spd = Random.Float( 0.9f, 1.8f ) * (Random.Int( 2 ) == 0 ? -1 : 1);
			rise = Random.Float( -14f, 6f );
			span = Random.Float( 0.7f, 1.3f );
			life = span;
			scale.set( Random.Float( 2f, 3.5f ) / 8f );
			alpha( 0.9f );
			revive();
		}

		@Override
		public void update() {
			float dt = Game.elapsed;
			ang += spd * dt;
			life -= dt;
			if ( life <= 0 ) {
				killAndErase();
				return;
			}
			float p = 1f - life / span;
			x = cx + (float)Math.cos( ang ) * rad - 4f;
			y = cy + (float)Math.sin( ang ) * rad * 0.42f + rise * p - 4f;
			alpha( 0.9f * (1f - p * 0.35f) );
		}
	}

	private static final int[] FEATHERS = { 0xC62B3F, 0x8F1428, 0x3A111B, 0x15121B };

	public static class Feather extends Image {

		private float cx, cy;
		private float ang;
		private float rad;
		private float spd;
		private float life;
		private float span;

		public Feather() {
			super( MobFX.dot() );
			originToCenter();
		}

		void reset( float x, float y ) {
			hardlight( FEATHERS[Random.Int( FEATHERS.length )] );
			cx = x;
			cy = y;
			ang = Random.Float( 6.2832f );
			rad = Random.Float( 12f, 22f );
			spd = Random.Float( 1.4f, 2.4f ) * (Random.Int( 2 ) == 0 ? -1 : 1);
			span = Random.Float( 0.8f, 1.4f );
			life = span;
			scale.set( Random.Float( 0.55f, 0.85f ), Random.Float( 0.12f, 0.22f ) );
			angle = Random.Float( 360 );
			alpha( 0.9f );
			revive();
		}

		@Override
		public void update() {
			float dt = Game.elapsed;
			ang += spd * dt;
			angle += spd * 90 * dt;
			life -= dt;
			if ( life <= 0 ) {
				killAndErase();
				return;
			}
			float p = 1f - life / span;
			x = cx + (float)Math.cos( ang ) * rad;
			y = cy + (float)Math.sin( ang ) * rad * 0.42f - 10f * p;
			alpha( 0.9f * (1f - p) );
		}
	}

	public static class FeatherBurst extends Image {

		private float vx, vy;
		private float spin;
		private float life;

		public FeatherBurst() {
			super( MobFX.dot() );
			originToCenter();
		}

		void reset( float x, float y ) {
			hardlight( FEATHERS[Random.Int( FEATHERS.length )] );
			this.x = x;
			this.y = y;
			float a = Random.Float( 6.2832f );
			float speed = Random.Float( 30f, 70f );
			vx = (float)Math.cos( a ) * speed;
			vy = (float)Math.sin( a ) * speed - 25f;
			spin = Random.Float( -360f, 360f );
			life = Random.Float( 0.45f, 0.8f );
			scale.set( Random.Float( 0.6f, 1f ), Random.Float( 0.12f, 0.22f ) );
			angle = Random.Float( 360 );
			alpha( 1f );
			revive();
		}

		@Override
		public void update() {
			float dt = Game.elapsed;
			life -= dt;
			if ( life <= 0 ) {
				killAndErase();
				return;
			}
			x += vx * dt;
			y += vy * dt;
			vy += 80f * dt;
			angle += spin * dt;
			alpha( Math.min( 1f, life * 2f ) );
		}
	}
}

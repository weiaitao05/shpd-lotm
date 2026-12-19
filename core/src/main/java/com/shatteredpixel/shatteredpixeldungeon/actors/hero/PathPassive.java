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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PathMeter;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PhysicalEmpower;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SequenceSurge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Wet;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.NaturesPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.effects.MysteriesAura;
import com.shatteredpixel.shatteredpixeldungeon.effects.MysteriesBolt;
import com.shatteredpixel.shatteredpixeldungeon.effects.PathVFX;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * 六条途径的「序列特性」。
 *
 * 战斗循环：普攻命中积攒灵性槽 → 护甲技能消耗 3 点换取「序列共鸣」→ 共鸣期间的普攻更强；
 * 灵性槽积满时进入「序列爆发」，提供该途径的常驻强化。
 */
public class PathPassive {

	public static int proc( Hero hero, Char enemy, int damage ) {
		if ( hero == null || enemy == null || enemy == hero ) return damage;
		if ( enemy.alignment != Char.Alignment.ENEMY
				&& !(enemy instanceof Mimic && enemy.alignment == Char.Alignment.NEUTRAL) ){
			return damage;
		}

		PathMeter meter = PathMeter.getOrCreate( hero );
		boolean full = meter.full();
		boolean surge = hero.buff( SequenceSurge.class ) != null;
		//序列成长：每 3 级 +1，让共鸣/爆发随等级质变（20 级时 +6）
		int growth = hero.lvl / 3;

		//命中积攒灵性
		meter.gain( 1 );

		switch ( hero.heroClass ) {

			case WARRIOR:
				//T4 分支：潮汐主权——爆发期雷弧伤害翻倍
				boolean tidalSovereign = hero.hasTalent(Talent.TIDAL_SOVEREIGN);
				//T3 分支点数
				int tidalFury = hero.pointsInTalent(Talent.TIDAL_FURY);
				int currentVitality = hero.pointsInTalent(Talent.CURRENT_VITALITY);
				//水手：每一击都可能带起咸潮与雷鸣
				if ( Random.Int(100) < 30 ){
					int arc = Random.IntRange( 3 + growth, 6 + growth );
					if ( enemy.buff( Wet.class ) != null ){
						arc = Math.round( arc * 1.3f );
					}
					if ( tidalSovereign && full ) arc *= 2;
					enemy.damage( arc, hero );
					Buff.prolong( enemy, Wet.class, Wet.DURATION );
					MysteriesAura.spark( enemy, MysteriesBolt.ARC );
				}
				//水手：海的眷者——站在水里的目标更容易被雷与浪咬住
				if ( Dungeon.level.water[enemy.pos] ){
					enemy.damage( 2 + growth, hero );
				}
				//序列爆发：每次命中都将目标浇透
				if ( full ){
					Buff.prolong( enemy, Wet.class, Wet.DURATION );
					//潮汐主权：爆发期每次命中额外回灵
					if ( tidalSovereign ) meter.gain( 1 );
					//洋流生机：爆发期每次命中额外回灵
					if ( currentVitality > 0 ) meter.gain( 1 );
				}
				if ( surge ){
					enemy.damage( 3 + growth, hero );
					MysteriesAura.spark( enemy, MysteriesBolt.GALE );
					//T4 分支：利维坦之血——共鸣期命中回血
					if ( hero.hasTalent(Talent.LEVIATHAN_BLOOD) ){
						hero.HP = Math.min( hero.HT, hero.HP + 3 + growth );
					}
					//T3 分支：潮汐狂怒——共鸣期额外雷伤（潮湿目标加成）
					if ( tidalFury > 0 ){
						int bonus = tidalFury;
						if ( enemy.buff( Wet.class ) != null ) bonus = Math.round( bonus * 1.5f );
						enemy.damage( bonus, hero );
						MysteriesAura.spark( enemy, MysteriesBolt.ARC );
					}
					//T3 分支：洋流生机——共鸣期每击回复生命
					if ( currentVitality > 0 ){
						hero.HP = Math.min( hero.HT, hero.HP + currentVitality );
					}
				}
				// ===== 途径 T1/T2 分支攻击形态 =====
				int t1wave = hero.pointsInTalent(Talent.TIDAL_WAVE);
				int t1spear = hero.pointsInTalent(Talent.STORM_SPEAR);
				int t2billow = hero.pointsInTalent(Talent.BILLOW);
				int t2chain = hero.pointsInTalent(Talent.STORM_CHAIN);
				//T1 怒涛：掀起水波，对周围八格敌人造成范围伤害（潮湿目标加成；巨浪强化）
				if ( t1wave > 0 && Random.Int(100) < 50 + 15 * t1wave ){
					int waveDmg = (1 + growth) * t1wave + t2billow;
					for ( int i : PathFinder.NEIGHBOURS8 ){
						Char near = Actor.findChar( enemy.pos + i );
						if ( near != null && near != hero && near.alignment == Char.Alignment.ENEMY ){
							int wd = waveDmg;
							if ( near.buff( Wet.class ) != null ) wd = Math.round( wd * 1.5f );
							near.damage( wd, hero );
							PathVFX.hit( near, PathVFX.V_WAVE );
						}
					}
					PathVFX.area( enemy.pos, PathVFX.V_WAVE );
					if ( t2billow > 0 ) Buff.prolong( enemy, Wet.class, Wet.DURATION );
				}
				//T1 雷矛：直线穿透雷击，命中十字方向相邻敌人
				if ( t1spear > 0 && Random.Int(100) < 50 + 15 * t1spear ){
					//风暴连锁协同：点了 STORM_CHAIN 时雷矛额外增伤，与怒涛吃 BILLOW 对称
					int spearDmg = (2 + growth) * t1spear + t2chain;
					PathVFX.lance( hero, enemy );
					for ( int off : PathFinder.NEIGHBOURS4 ){
						Char near = Actor.findChar( enemy.pos + off );
						if ( near != null && near != hero && near.alignment == Char.Alignment.ENEMY ){
							int sd = spearDmg;
							if ( near.buff( Wet.class ) != null ) sd = Math.round( sd * 1.5f );
							near.damage( sd, hero );
							PathVFX.hit( near, PathVFX.V_LANCE );
						}
					}
				}
				//T2 风暴：连锁闪电弹射到附近另一敌人
				if ( t2chain > 0 && Random.Int(100) < 30 + 10 * t2chain ){
					Char link = nearestOtherEnemy( hero, enemy, 4 );
					if ( link != null ){
						int ld = 2 + growth;
						if ( link.buff( Wet.class ) != null ) ld = Math.round( ld * 1.5f );
						link.damage( ld, hero );
						PathVFX.chain( enemy, link );
						PathVFX.hit( link, PathVFX.V_CHAIN );
					}
				}
				break;

			case MAGE:
				boolean mysticOverload = hero.hasTalent(Talent.MYSTIC_OVERLOAD);
				boolean fateSeer = hero.hasTalent(Talent.FATE_SEER);
				//T3 分支点数（命运编织的上限加成与爆发减耗在 PathMeter/ArmorAbility 中处理）
				int arcaneInsight = hero.pointsInTalent(Talent.ARCANE_INSIGHT);
				//占卜家：灵视撕开敌人的感知（命运之眼共鸣期灵视伤害翻倍；奥术洞察提升几率与伤害）
				if ( Random.Int(100) < 25 + 10 * arcaneInsight ){
					int visDmg = 2 + growth + arcaneInsight;
					if ( fateSeer && surge ) visDmg *= 2;
					enemy.damage( visDmg, hero );
					Buff.prolong( enemy, Blindness.class, 1f );
					MysteriesAura.spark( enemy, MysteriesBolt.PRISM );
				}
				//T4 分支：神秘过载——每次命中额外回灵
				if ( mysticOverload ) meter.gain( 1 );
				//T3 分支：奥术洞察——每次命中额外回灵
				if ( arcaneInsight > 0 ) meter.gain( 1 );
				//T4 分支：命运之眼——共鸣期命中施加易伤
				if ( fateSeer && surge ) Buff.prolong( enemy, Vulnerable.class, 2f );
				//序列爆发 / 共鸣：灵视直接转化为伤害
				if ( full ) {
					enemy.damage( 3 + growth, hero );
					//神秘过载：爆发期灵视向周围溅射
					if ( mysticOverload && enemy.isAlive() ){
						for ( int i : PathFinder.NEIGHBOURS8 ){
							Char near = Actor.findChar( enemy.pos + i );
							if ( near != null && near != hero && near.alignment == Char.Alignment.ENEMY ){
								near.damage( 3 + growth, hero );
								PathVFX.hit( near, PathVFX.V_WAVE );
							}
						}
					}
				}
				if ( surge ) enemy.damage( 3 + growth, hero );
				// ===== 途径 T1/T2 分支攻击形态 =====
				int t1thread = hero.pointsInTalent(Talent.FATE_THREAD);
				int t1prism = hero.pointsInTalent(Talent.PRISM_BOUNCE);
				int t2star = hero.pointsInTalent(Talent.STAR_PROJECTION);
				int t2destiny = hero.pointsInTalent(Talent.DESTINY_DRIFT);
				//T1 命运之线：几率引爆命运，对目标及周围造成范围伤害并施加易伤
				if ( t1thread > 0 && Random.Int(100) < 20 + 10 * t1thread ){
					int fateDmg = (2 + growth) * t1thread;
					enemy.damage( fateDmg, hero );
					Buff.prolong( enemy, Vulnerable.class, 2f );
					for ( int i : PathFinder.NEIGHBOURS8 ){
						Char near = Actor.findChar( enemy.pos + i );
						if ( near != null && near != hero && near.alignment == Char.Alignment.ENEMY ){
							near.damage( fateDmg, hero );
							Buff.prolong( near, Vulnerable.class, 2f );
							PathVFX.hit( near, PathVFX.V_WAVE );
						}
					}
					PathVFX.area( enemy.pos, PathVFX.V_WAVE );
				}
				//T1 棱光弹射：命中后弹射到最近另一敌人
				if ( t1prism > 0 ){
					Char bounce = nearestOtherEnemy( hero, enemy, 3 );
					if ( bounce != null ){
						bounce.damage( (2 + growth) * t1prism, hero );
						PathVFX.chain( enemy, bounce );
							PathVFX.hit( bounce, PathVFX.V_CHAIN );
					}
				}
				//T2 星界投影：几率使目标减速并致盲
				if ( t2star > 0 && Random.Int(100) < 25 + 10 * t2star ){
					Buff.prolong( enemy, Cripple.class, 2f );
					Buff.prolong( enemy, Blindness.class, 1f );
					MysteriesAura.spark( enemy, MysteriesBolt.ARC );
				}
				//T2 宿命：共鸣期几率延长共鸣；爆发期额外伤害
				if ( t2destiny > 0 ){
					if ( surge && Random.Int(100) < 20 + 20 * t2destiny ){
						Buff.prolong( hero, SequenceSurge.class, 1f );
					}
					if ( full ) enemy.damage( 1 + growth, hero );
				}
				break;

			case ROGUE:
				boolean phantomLarceny = hero.hasTalent(Talent.PHANTOM_LARCENY);
				//T3 分支点数
				int swiftLarceny = hero.pointsInTalent(Talent.SWIFT_LARCENY);
				int shadowStrike = hero.pointsInTalent(Talent.SHADOW_STRIKE);
				//偷盗者：顺手窃取一点生命（幻影窃取：几率与回血翻倍；迅捷窃取：额外几率）
				int larcenyChance = (phantomLarceny ? 50 : 25) + 15 * swiftLarceny;
				if ( Random.Int(100) < larcenyChance ){
					enemy.damage( 2 + growth, hero );
					int heal = 1 + growth / 2;
					if ( phantomLarceny ) heal *= 2;
					hero.HP = Math.min( hero.HT, hero.HP + heal );
					MysteriesAura.spark( enemy, MysteriesBolt.WHISPER );
				}
				//T3 分支：迅捷窃取——每次命中额外回灵
				if ( swiftLarceny > 0 ) meter.gain( 1 );
				//幻影窃取：爆发期每次命中额外回灵
				if ( phantomLarceny && full ) meter.gain( 1 );
				//T4 分支：暗影处刑——共鸣期对半血以下敌人追加处决伤害
				if ( hero.hasTalent(Talent.SHADOW_EXECUTION) && surge && enemy.HP < enemy.HT / 2 ){
					enemy.damage( 5 + growth, hero );
					MysteriesAura.spark( enemy, MysteriesBolt.WHISPER );
				}
				//T3 分支：暗影突袭——共鸣期额外伤害；爆发期对高血量敌人追加伤害
				if ( surge && shadowStrike > 0 ){
					enemy.damage( shadowStrike, hero );
					MysteriesAura.spark( enemy, MysteriesBolt.WHISPER );
				}
				if ( full && shadowStrike > 0 && enemy.HP >= enemy.HT / 2 ){
					enemy.damage( shadowStrike + growth, hero );
					MysteriesAura.spark( enemy, MysteriesBolt.WHISPER );
				}
				//序列爆发：把窃取变成常驻回复
				if ( full ){
					hero.HP = Math.min( hero.HT, hero.HP + 3 + growth );
				} else if ( surge ){
					hero.HP = Math.min( hero.HT, hero.HP + 2 + growth );
				}
				// ===== 途径 T1/T2 分支攻击形态 =====
				int t1venom = hero.pointsInTalent(Talent.VENOM_BLADE);
				int t1shadow = hero.pointsInTalent(Talent.SHADOW_DANCE);
				int t2mirage = hero.pointsInTalent(Talent.MIRAGE_STRIKE);
				int t2grab = hero.pointsInTalent(Talent.SWIFT_GRAB);
				//T1 淬毒：命中叠加剧毒，持续伤害随点数提升
				if ( t1venom > 0 ){
					Buff.affect( enemy, Poison.class ).set( (float)(2 + t1venom) );
					MysteriesAura.spark( enemy, MysteriesBolt.WHISPER );
				}
				//T1 暗影步：对目标周围敌人造成范围暗伤
				if ( t1shadow > 0 && Random.Int(100) < 50 + 15 * t1shadow ){
					int shadowDmg = (1 + growth) * t1shadow;
					for ( int i : PathFinder.NEIGHBOURS8 ){
						Char near = Actor.findChar( enemy.pos + i );
						if ( near != null && near != hero && near.alignment == Char.Alignment.ENEMY ){
							near.damage( shadowDmg, hero );
							PathVFX.hit( near, PathVFX.V_WAVE );
						}
					}
				}
				//T2 幻影：几率对另一敌人追加一次打击
				if ( t2mirage > 0 && Random.Int(100) < 25 + 10 * t2mirage ){
					Char mirage = nearestOtherEnemy( hero, enemy, 3 );
					if ( mirage != null ){
						mirage.damage( 2 + growth, hero );
						MysteriesAura.spark( mirage, MysteriesBolt.WHISPER );
					}
				}
				//T2 神偷：几率造成额外伤害并窃取金币
				if ( t2grab > 0 && Random.Int(100) < 20 * t2grab ){
					enemy.damage( 1 + growth + t2grab, hero );
					Dungeon.gold += Random.Int( 1, 2 + t2grab );
					MysteriesAura.spark( enemy, MysteriesBolt.WARD );
				}
				break;

			case HUNTRESS:
				boolean soulHarvest = hero.hasTalent(Talent.SOUL_HARVEST);
				boolean deathScry = hero.hasTalent(Talent.DEATH_SCRY);
				//T3 分支点数
				int soulIgnition = hero.pointsInTalent(Talent.SOUL_IGNITION);
				int deathAffinity = hero.pointsInTalent(Talent.DEATH_AFFINITY);
				//收尸人：魂火无视护甲（灵魂点燃：提升几率与伤害）
				if ( Random.Int(100) < 30 + 10 * soulIgnition ){
					enemy.damage( Random.IntRange( 2 + growth + soulIgnition, 4 + growth + soulIgnition ), hero );
					PathVFX.hit( enemy, PathVFX.V_SPIKE );
					if ( hero.buff( NaturesPower.naturesPowerTracker.class ) != null ){
						hero.HP = Math.min( hero.HT, hero.HP + 2 + growth );
					}
				}
				//T3 分支：灵魂点燃——每次命中额外回灵
				if ( soulIgnition > 0 ) meter.gain( 1 );
				//收尸人：死亡之眼——看穿亡灵与恶魔的弱点（死亡占卜共鸣期翻倍；死亡亲和额外伤害）
				if ( enemy.properties().contains( Char.Property.UNDEAD )
						|| enemy.properties().contains( Char.Property.DEMONIC ) ){
					int baneDmg = 3 + growth + 2 * deathAffinity;
					if ( deathScry && surge ) baneDmg *= 2;
					enemy.damage( baneDmg, hero );
					PathVFX.hit( enemy, PathVFX.V_SPIKE );
				}
				//T4 分支：死亡占卜——共鸣期命中延长序列共鸣
				if ( deathScry && surge ) Buff.prolong( hero, SequenceSurge.class, 1f );
				//序列爆发：魂火向四周溅射（灵魂收割：溅射伤害翻倍）
				if ( full && enemy.isAlive() ){
					int splash = soulHarvest ? (3 + growth) * 2 : (3 + growth);
					for ( int i : PathFinder.NEIGHBOURS8 ){
						Char near = Actor.findChar( enemy.pos + i );
						if ( near != null && near != hero && near != enemy
								&& near.alignment == Char.Alignment.ENEMY ){
							near.damage( splash, hero );
							PathVFX.hit( near, PathVFX.V_WAVE );
						}
					}
				}
				if ( surge ){
					enemy.damage( 3 + growth, hero );
					PathVFX.hit( enemy, PathVFX.V_SPIKE );
				}
				// ===== 途径 T1/T2 分支攻击形态 =====
				int t1ghost = hero.pointsInTalent(Talent.GHOST_FIRE);
				int t1reaper = hero.pointsInTalent(Talent.SOUL_REAPER);
				int t2mist = hero.pointsInTalent(Talent.DEATH_MIST);
				int t2drain = hero.pointsInTalent(Talent.SOUL_DRAIN);
				//T1 魂火：命中点燃魂火（剧毒表现），目标死亡时魂火爆炸（见 onKill）
				if ( t1ghost > 0 ){
					Buff.affect( enemy, Poison.class ).set( (float)(2 + t1ghost) );
					PathVFX.hit( enemy, PathVFX.V_SPIKE );
				}
				//T1 亡灵收割：对低血量敌人追加斩杀伤害
				if ( t1reaper > 0 && enemy.HP < enemy.HT / 3 ){
					enemy.damage( (3 + growth) * t1reaper, hero );
					PathVFX.hit( enemy, PathVFX.V_SPIKE );
				}
				//T2 死亡之雾：命中使目标及周围敌人减速
				if ( t2mist > 0 ){
					Buff.prolong( enemy, Cripple.class, 2f );
					for ( int i : PathFinder.NEIGHBOURS8 ){
						Char near = Actor.findChar( enemy.pos + i );
						if ( near != null && near != hero && near.alignment == Char.Alignment.ENEMY ){
							Buff.prolong( near, Cripple.class, 2f );
						}
					}
					PathVFX.area( enemy.pos, PathVFX.V_WAVE );
				}
				//T2 灵魂汲取：命中回复生命
				if ( t2drain > 0 ){
					hero.HP = Math.min( hero.HT, hero.HP + t2drain );
				}
				break;

			case DUELIST:
				boolean judgeAuthority = hero.hasTalent(Talent.JUDGEMENT_AUTHORITY);
				boolean barristerAegis = hero.hasTalent(Talent.BARRISTER_AEGIS);
				//T3 分支点数
				int silverTongue = hero.pointsInTalent(Talent.SILVER_TONGUE);
				int verdictFeedback = hero.pointsInTalent(Talent.VERDICT_FEEDBACK);
				//T3 分支：雄辩之舌——每次命中额外回灵
				if ( silverTongue > 0 ) meter.gain( 1 );
				//律师：连续命中同一目标，宣读判词（审判权威：共鸣期一击即判词；雄辩之舌：降低阈值与增伤）
				JudgementTracker judge = hero.buff( JudgementTracker.class );
				if ( judge == null || judge.enemyId != enemy.id() ){
					judge = Buff.affect( hero, JudgementTracker.class, 30f );
					judge.enemyId = enemy.id();
					judge.hits = 0;
				}
				judge.hits++;
				int judgeThreshold = (judgeAuthority && surge) ? 1 : (silverTongue > 0 ? 2 : 3);
				if ( judge.hits >= judgeThreshold ){
					//T3 分支：判词回馈——爆发期判词不重置计数，可持续触发
					if ( !(full && verdictFeedback > 0) ) judge.hits = 0;
					int jdmg = Random.IntRange( 3 + growth, 6 + growth ) + silverTongue;
					if ( judgeAuthority ) jdmg *= 2;
					enemy.damage( jdmg, hero );
					Buff.prolong( enemy, Vulnerable.class, 2f );
					PathVFX.area( enemy.pos, PathVFX.V_WAVE );
					//T4 分支：讼师护盾——共鸣期判词弹射周围敌人并回复自身
					if ( barristerAegis && surge ){
						hero.HP = Math.min( hero.HT, hero.HP + 2 + growth );
						for ( int i : PathFinder.NEIGHBOURS8 ){
							Char near = Actor.findChar( enemy.pos + i );
							if ( near != null && near != hero && near != enemy
									&& near.alignment == Char.Alignment.ENEMY ){
								near.damage( 3 + growth, hero );
								Buff.prolong( near, Vulnerable.class, 1f );
								PathVFX.area( near.pos, PathVFX.V_WAVE );
							}
						}
					}
					//T3 分支：判词回馈——共鸣期判词命中回复生命
					if ( verdictFeedback > 0 && surge ){
						hero.HP = Math.min( hero.HT, hero.HP + verdictFeedback );
					}
				}
				//序列爆发：每次命中都咬住破绽
				if ( full ){
					Buff.prolong( enemy, Vulnerable.class, 1f );
				}
				if ( surge ){
					enemy.damage( 3 + growth, hero );
					PathVFX.area( enemy.pos, PathVFX.V_WAVE );
				}
				// ===== 途径 T1/T2 分支攻击形态 =====
				int t1rule = hero.pointsInTalent(Talent.VERDICT_RULE);
				int t1contract = hero.pointsInTalent(Talent.BINDING_CONTRACT);
				int t2decree = hero.pointsInTalent(Talent.DECREE_LAW);
				int t2appeal = hero.pointsInTalent(Talent.APPEAL_STRIKE);
				//T1 律令：几率宣读律令，对目标及周围造成范围伤害
				if ( t1rule > 0 && Random.Int(100) < 20 + 10 * t1rule ){
					int ruleDmg = (2 + growth) * t1rule;
					enemy.damage( ruleDmg, hero );
					for ( int i : PathFinder.NEIGHBOURS8 ){
						Char near = Actor.findChar( enemy.pos + i );
						if ( near != null && near != hero && near.alignment == Char.Alignment.ENEMY ){
							near.damage( ruleDmg, hero );
							PathVFX.area( near.pos, PathVFX.V_WAVE );
						}
					}
					PathVFX.area( enemy.pos, PathVFX.V_WAVE );
				}
				//T1 契约：几率定身目标
				if ( t1contract > 0 && Random.Int(100) < 20 + 10 * t1contract ){
					Buff.prolong( enemy, Roots.class, 2f );
					PathVFX.area( enemy.pos, PathVFX.V_WAVE );
				}
				//T2 律法：几率使周围敌人陷入易伤
				if ( t2decree > 0 && Random.Int(100) < 30 + 10 * t2decree ){
					for ( int i : PathFinder.NEIGHBOURS8 ){
						Char near = Actor.findChar( enemy.pos + i );
						if ( near != null && near != hero && near.alignment == Char.Alignment.ENEMY ){
							Buff.prolong( near, Vulnerable.class, 2f );
						}
					}
				}
				//T2 上诉：几率追加一次打击
				if ( t2appeal > 0 && Random.Int(100) < 20 + 10 * t2appeal ){
					enemy.damage( 2 + growth, hero );
					PathVFX.area( enemy.pos, PathVFX.V_WAVE );
				}
				break;

			case CLERIC:
				boolean divineHymn = hero.hasTalent(Talent.DIVINE_HYMN);
				boolean revelationLight = hero.hasTalent(Talent.REVELATION_LIGHT);
				//T3 分支点数
				int ferventPrayer = hero.pointsInTalent(Talent.FERVENT_PRAYER);
				int blessedVigor = hero.pointsInTalent(Talent.BLESSED_VIGOR);
				//T3 分支：热忱祈祷——每次命中额外回灵
				if ( ferventPrayer > 0 ) meter.gain( 1 );
				//歌颂者：圣咏顺着武器回流（神圣赞美诗：回血翻倍；热忱祈祷：额外回血）
				if ( Random.Int(100) < 25 ){
					int hymnHeal = 2 + growth + ferventPrayer;
					if ( divineHymn ) hymnHeal *= 2;
					hero.HP = Math.min( hero.HT, hero.HP + hymnHeal );
					PathVFX.hit( enemy, PathVFX.V_SPIKE );
				}
				if ( full ) {
					int fullHeal = 2 + growth + ferventPrayer;
					if ( divineHymn ) fullHeal *= 2;
					hero.HP = Math.min( hero.HT, hero.HP + fullHeal );
				}
				if ( surge ) {
					int surgeHeal = 3 + growth + ferventPrayer;
					if ( divineHymn ) surgeHeal *= 2;
					hero.HP = Math.min( hero.HT, hero.HP + surgeHeal );
					//T4 分支：神圣赞美诗——共鸣期每次命中额外回灵
					if ( divineHymn ) meter.gain( 1 );
					//T3 分支：祝福活力——共鸣期每击回复生命
					if ( blessedVigor > 0 ){
						hero.HP = Math.min( hero.HT, hero.HP + blessedVigor );
					}
				}
				//T4 分支：启示之光——共鸣期命中施加燃烧与圣焰伤害
				if ( revelationLight && surge ){
					Buff.affect( enemy, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning.class ).reignite( enemy, 2f );
					enemy.damage( 2 + growth, hero );
					PathVFX.hit( enemy, PathVFX.V_SPIKE );
				}
				// ===== 途径 T1/T2 分支攻击形态 =====
				int t1flame = hero.pointsInTalent(Talent.HOLY_FLAME);
				int t1gospel = hero.pointsInTalent(Talent.GOSPEL);
				int t2choir = hero.pointsInTalent(Talent.CHOIR_SHIELD);
				int t2smite = hero.pointsInTalent(Talent.DIVINE_SMITE);
				//T1 圣焰：溅射圣焰范围伤害，对亡灵与恶魔加成
				if ( t1flame > 0 && Random.Int(100) < 50 + 15 * t1flame ){
					int flameDmg = (1 + growth) * t1flame;
					for ( int i : PathFinder.NEIGHBOURS8 ){
						Char near = Actor.findChar( enemy.pos + i );
						if ( near != null && near != hero && near.alignment == Char.Alignment.ENEMY ){
							int fd = flameDmg;
							if ( near.properties().contains( Char.Property.UNDEAD )
									|| near.properties().contains( Char.Property.DEMONIC ) ){
								fd *= 2;
							}
							near.damage( fd, hero );
							PathVFX.hit( near, PathVFX.V_WAVE );
						}
					}
				}
				//T1 福音：命中回复生命（共鸣期翻倍）
				if ( t1gospel > 0 ){
					int heal = surge ? t1gospel * 2 : t1gospel;
					hero.HP = Math.min( hero.HT, hero.HP + heal );
				}
				//T2 唱诗：命中获得护盾（共鸣期翻倍）
				if ( t2choir > 0 ){
					int shield = surge ? t2choir * 2 : t2choir;
					Buff.affect( hero, Barrier.class ).setShield( shield );
				}
				//T2 神罚：几率触发天降光柱，对目标及周围造成审判伤害
				if ( t2smite > 0 && Random.Int(100) < 20 + 10 * t2smite ){
					int smiteDmg = 3 + growth;
					enemy.damage( smiteDmg, hero );
					for ( int i : PathFinder.NEIGHBOURS8 ){
						Char near = Actor.findChar( enemy.pos + i );
						if ( near != null && near != hero && near.alignment == Char.Alignment.ENEMY ){
							near.damage( smiteDmg, hero );
						}
					}
					MysteriesAura.rise( enemy, MysteriesBolt.EMBER );
				}
				break;
		}

		return damage;
	}

	/**
	 * 英雄击杀敌人时触发的途径 T4 分支效果（由 Char.die 调用）。
	 * 处理依赖"击杀"事件的分支，与命中 proc 互补。
	 */
	public static void onKill( Hero hero, Char victim ){
		if ( hero == null || victim == null ) return;
		PathMeter meter = PathMeter.getOrCreate( hero );

		// ===== 原食物天赋改造：改为序列击杀被动（食物不再与任何天赋关联）=====
		//水手·潮汐坚韧：击杀回复生命
		int tHearty = hero.pointsInTalent( Talent.HEARTY_MEAL );
		if ( tHearty > 0 ) hero.HP = Math.min( hero.HT, hero.HP + 2 + 2 * tHearty );
		//法师·星象推演：击杀额外积攒灵性
		int tEmpower = hero.pointsInTalent( Talent.EMPOWERING_MEAL );
		if ( tEmpower > 0 ) meter.gain( tEmpower );
		//偷盗者·暗影储备：击杀额外积攒灵性
		int tCached = hero.pointsInTalent( Talent.CACHED_RATIONS );
		if ( tCached > 0 ) meter.gain( tCached );
		//收尸人·亡魂献祭：击杀回复生命与灵性
		int tBounty = hero.pointsInTalent( Talent.NATURES_BOUNTY );
		if ( tBounty > 0 ) { hero.HP = Math.min( hero.HT, hero.HP + 1 + tBounty ); meter.gain( 1 ); }
		//律师·铁律：击杀获得护盾
		int tStrength = hero.pointsInTalent( Talent.STRENGTHENING_MEAL );
		if ( tStrength > 0 ) { Barrier tb = Buff.affect( hero, Barrier.class ); if ( tb.shielding() < 2 + tStrength ) tb.setShield( 2 + tStrength ); }
		//歌颂者·圣歌庇护：击杀获得护盾
		int tSatiated = hero.pointsInTalent( Talent.SATIATED_SPELLS );
		if ( tSatiated > 0 ) { Barrier sb = Buff.affect( hero, Barrier.class ); if ( sb.shielding() < 1 + tSatiated ) sb.setShield( 1 + tSatiated ); }
		//水手·深渊耐受：击杀获得护盾
		int tIron = hero.pointsInTalent( Talent.IRON_STOMACH );
		if ( tIron > 0 ) { Barrier ib = Buff.affect( hero, Barrier.class ); if ( ib.shielding() < 2 + tIron ) ib.setShield( 2 + tIron ); }
		//法师·奥术循环：击杀延展或开启序列共鸣
		if ( hero.hasTalent( Talent.ENERGIZING_MEAL ) ) Buff.prolong( hero, SequenceSurge.class, 1f );
		//偷盗者·幻影回声：击杀后短暂加速
		int tMystical = hero.pointsInTalent( Talent.MYSTICAL_MEAL );
		if ( tMystical > 0 ) Buff.prolong( hero, Haste.class, 1f + tMystical );
		//收尸人·收割迅捷：击杀后强化下一次普攻
		int tInvig = hero.pointsInTalent( Talent.INVIGORATING_MEAL );
		if ( tInvig > 0 ) Buff.affect( hero, PhysicalEmpower.class ).set( 2 + tInvig, 1 );
		//律师·契约专注：击杀回复灵性与生命
		int tFocused = hero.pointsInTalent( Talent.FOCUSED_MEAL );
		if ( tFocused > 0 ) { meter.gain( tFocused ); hero.HP = Math.min( hero.HT, hero.HP + tFocused ); }
		//歌颂者·神恩循环：击杀延长共鸣并回护盾
		int tEnlight = hero.pointsInTalent( Talent.ENLIGHTENING_MEAL );
		if ( tEnlight > 0 ) { Buff.prolong( hero, SequenceSurge.class, 1f ); Barrier eb = Buff.affect( hero, Barrier.class ); if ( eb.shielding() < 1 + tEnlight ) eb.setShield( 1 + tEnlight ); }

		switch ( hero.heroClass ) {
			case WARRIOR:
				//利维坦之血：击杀收割海怪之血，额外回灵
				if ( hero.hasTalent(Talent.LEVIATHAN_BLOOD) ) meter.gain( 1 );
				break;
			case HUNTRESS:
				//灵魂收割：击杀收割残魂，额外回灵
				if ( hero.hasTalent(Talent.SOUL_HARVEST) ) meter.gain( 2 );
				//T3 死亡亲和：击杀额外回灵
				if ( hero.hasTalent(Talent.DEATH_AFFINITY) ) meter.gain( 1 );
				//T1 亡灵收割：击杀额外回灵
				if ( hero.hasTalent(Talent.SOUL_REAPER) ) meter.gain( 1 );
				//T1 魂火：目标死亡时魂火爆炸，对周围敌人造成伤害
				if ( hero.hasTalent(Talent.GHOST_FIRE) && Random.Int(100) < 50 ){
					int ghostDmg = 2 + hero.lvl / 3;
					for ( int i : PathFinder.NEIGHBOURS8 ){
						Char near = Actor.findChar( victim.pos + i );
						if ( near != null && near != hero && near.alignment == Char.Alignment.ENEMY ){
							near.damage( ghostDmg, hero );
							PathVFX.hit( near, PathVFX.V_WAVE );
						}
					}
					MysteriesAura.ground( victim.pos, MysteriesBolt.SOUL );
				}
				break;
			case CLERIC:
				//T3 祝福活力：击杀回复生命
				int bv = hero.pointsInTalent(Talent.BLESSED_VIGOR);
				if ( bv > 0 ) hero.HP = Math.min( hero.HT, hero.HP + 2 * bv );
				break;
			default:
				break;
		}
	}

	//寻找范围内最近的另一个敌人（供连锁弹射类攻击形态使用）
	private static Char nearestOtherEnemy( Hero hero, Char exclude, int range ){
		Char best = null;
		int bestDist = range + 1;
		for ( Char c : Actor.chars() ){
			if ( c == null || c == exclude || c == hero || !c.isAlive() ) continue;
			if ( c.alignment != Char.Alignment.ENEMY ) continue;
			int d = Dungeon.level.distance( hero.pos, c.pos );
			if ( d <= range && d < bestDist ){
				bestDist = d;
				best = c;
			}
		}
		return best;
	}

	public static class JudgementTracker extends FlavourBuff {
		public int enemyId = -1;
		public int hits = 0;
	}
}

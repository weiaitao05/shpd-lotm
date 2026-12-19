/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * 本文件为《诡秘灰雾之下》新增的途径数据模型。
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

/**
 * 六条可扮演的非凡途径。序列由 9（低序列）下行至 0（真神）。
 * 名称取自《诡秘之主》原著途径与序列表。
 */
public enum Pathway {

	TYRANT(HeroClass.WARRIOR, "暴君",
			new String[]{"水手","暴怒之民","航海家","风眷者","海洋歌者","灾难主祭","海王","天灾","雷神","暴君"},
			0x6FD8FF),

	FOOL(HeroClass.MAGE, "愚者",
			new String[]{"占卜家","小丑","魔术师","无面人","秘偶大师","诡法师","古代学者","奇迹师","诡秘侍者","愚者"},
			0xB07CFF),

	ERROR(HeroClass.ROGUE, "错误",
			new String[]{"偷盗者","诈骗师","解密学者","盗火人","窃梦家","寄生者","欺瞒导师","命运木马","时之虫","错误"},
			0x8A7AFF),

	DEATH(HeroClass.HUNTRESS, "死神",
			new String[]{"收尸人","掘墓人","通灵者","死灵导师","看门人","不死者","摆渡人","死亡执政官","苍白皇帝","死神"},
			0xBFE3E0),

	BLACK_EMPEROR(HeroClass.DUELIST, "黑皇帝",
			new String[]{"律师","野蛮人","贿赂者","腐化男爵","混乱导师","堕落伯爵","狂乱法师","熵之公爵","弑序亲王","黑皇帝"},
			0xC05A5A),

	SUN(HeroClass.CLERIC, "太阳",
			new String[]{"歌颂者","祈光人","太阳神官","公证人","光之祭司","无暗者","正义导师","逐光者","纯白天使","太阳"},
			0xFFE0A0);

	public final HeroClass heroClass;
	public final String title;
	public final int color;

	private final String[] names;

	Pathway(HeroClass heroClass, String title, String[] names, int color) {
		this.heroClass = heroClass;
		this.title = title;
		this.names = names;
		this.color = color;
	}

	public static Pathway of(HeroClass c) {
		for (Pathway p : values()) {
			if (p.heroClass == c) return p;
		}
		return TYRANT;
	}

	/** 序列 9..0 对应的名称。越界时取端点。 */
	public String sequenceName(int seq) {
		int idx = 9 - seq;
		if (idx < 0) idx = 0;
		if (idx >= names.length) idx = names.length - 1;
		return names[idx];
	}

	/** 判断某个名字是否属于本途径的任一序列（用于识别同途径非凡特性）。 */
	public boolean containsName(String n) {
		if (n == null) return false;
		for (String s : names) {
			if (s.equals(n)) return true;
		}
		return false;
	}

	public String[] allNames() {
		return names.clone();
	}
}

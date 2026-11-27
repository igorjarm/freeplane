package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.Color;
import javax.swing.UIManager;

final class Colors {
	private Colors() {
	}

	static Color of(String hex, Color fallback) {
		return hex == null ? fallback : Color.decode(hex.substring(0, Math.min(hex.length(), 7)));
	}

	static Color background() {
		return UIManager.getColor("List.background");
	}

	static Color text() {
		return UIManager.getColor("List.foreground");
	}

	static Color header() {
		Color panel = UIManager.getColor("Panel.background");
		boolean light = panel.getRed() + panel.getGreen() + panel.getBlue() > 384;
		int shift = light ? -28 : 28;
		return new Color(clamp(panel.getRed() + shift), clamp(panel.getGreen() + shift),
				clamp(panel.getBlue() + shift));
	}

	private static int clamp(int value) {
		return Math.max(0, Math.min(255, value));
	}
}

package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.AlphaComposite;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.Icon;

class DimmedIcon implements Icon {
	private static final float OPACITY = 0.3f;

	private final Icon icon;

	DimmedIcon(Icon icon) {
		this.icon = icon;
	}

	@Override
	public void paintIcon(Component component, Graphics g, int x, int y) {
		Graphics2D dimmed = (Graphics2D) g.create();
		dimmed.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, OPACITY));
		icon.paintIcon(component, dimmed, x, y);
		dimmed.dispose();
	}

	@Override
	public int getIconWidth() {
		return icon.getIconWidth();
	}

	@Override
	public int getIconHeight() {
		return icon.getIconHeight();
	}
}

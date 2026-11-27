package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.UIManager;

class RowPanel extends JPanel {
	private static final long serialVersionUID = 1L;

	private int insertionIndex = -1;

	RowPanel() {
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setOpaque(false);
	}

	void showInsertionAt(int index) {
		insertionIndex = index;
		repaint();
	}

	@Override
	protected void paintChildren(Graphics g) {
		super.paintChildren(g);
		if (insertionIndex < 0)
			return;
		Component[] rows = getComponents();
		int y = rows.length == 0 ? 0
				: insertionIndex < rows.length ? rows[insertionIndex].getY()
						: rows[rows.length - 1].getY() + rows[rows.length - 1].getHeight() - 2;
		Color color = UIManager.getColor("List.selectionBackground");
		g.setColor(color == null ? Color.BLUE : color);
		g.fillRect(0, y, getWidth(), 2);
	}
}

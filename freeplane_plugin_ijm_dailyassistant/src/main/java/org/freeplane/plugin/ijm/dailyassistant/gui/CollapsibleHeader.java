package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;

class CollapsibleHeader extends JLabel {
	private static final long serialVersionUID = 1L;

	private final String title;
	private boolean collapsed;

	CollapsibleHeader(String title, Consumer<Boolean> onToggle) {
		this.title = title;
		setOpaque(true);
		setBackground(Colors.header());
		setFont(getFont().deriveFont(Font.BOLD));
		setBorder(BorderFactory.createEmptyBorder(3, 5, 3, 5));
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				setCollapsed(!collapsed);
				onToggle.accept(collapsed);
			}
		});
		setCollapsed(false);
	}

	boolean isCollapsed() {
		return collapsed;
	}

	void setCollapsed(boolean newCollapsed) {
		collapsed = newCollapsed;
		setText((collapsed ? "\u25b8 " : "\u25be ") + title);
	}

	@Override
	public Dimension getMaximumSize() {
		return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
	}
}

package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;

import org.freeplane.plugin.ijm.dailyassistant.view.HeaderTitle;

class CollapsibleHeader extends JLabel {
	private static final long serialVersionUID = 1L;

	private final String title;
	private String alertTitle;
	private String detail;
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
		addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent e) {
				showText();
			}
		});
		setCollapsed(false);
	}

	boolean isCollapsed() {
		return collapsed;
	}

	void setCollapsed(boolean newCollapsed) {
		collapsed = newCollapsed;
		showText();
	}

	void showAlert(String newAlertTitle, Color alertColor) {
		alertTitle = newAlertTitle;
		setBackground(alertColor != null ? alertColor : Colors.header());
		showText();
	}

	void showDetail(String newDetail) {
		detail = newDetail;
		setToolTipText(newDetail == null || newDetail.isEmpty() ? null : newDetail);
		showText();
	}

	private void showText() {
		String marker = collapsed ? "\u25b8 " : "\u25be ";
		if (alertTitle != null) {
			setText(marker + alertTitle);
			return;
		}
		FontMetrics metrics = getFontMetrics(getFont());
		Insets insets = getInsets();
		setText(HeaderTitle.of(marker + title, detail, getWidth() - insets.left - insets.right, metrics::stringWidth));
	}

	@Override
	public Dimension getMaximumSize() {
		return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
	}
}

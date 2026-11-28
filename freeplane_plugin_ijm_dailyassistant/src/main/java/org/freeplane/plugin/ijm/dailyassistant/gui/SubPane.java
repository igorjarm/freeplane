package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.util.function.Consumer;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;

import org.freeplane.core.ui.components.UITools;

class SubPane extends JPanel {
	private static final long serialVersionUID = 1L;

	private final CollapsibleHeader header;
	private final JScrollPane scrollPane;

	SubPane(String title, Component content, Consumer<Boolean> onToggle) {
		super(new BorderLayout());
		scrollPane = new JScrollPane(content, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
				ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.getViewport().setBackground(Colors.background());
		UITools.setScrollbarIncrement(scrollPane);
		header = new CollapsibleHeader(title, collapsed -> {
			scrollPane.setVisible(!collapsed);
			onToggle.accept(collapsed);
			getParent().revalidate();
			getParent().repaint();
		});
		add(header, BorderLayout.NORTH);
		add(scrollPane, BorderLayout.CENTER);
	}

	boolean isCollapsed() {
		return header.isCollapsed();
	}

	void setCollapsed(boolean collapsed) {
		header.setCollapsed(collapsed);
		scrollPane.setVisible(!collapsed);
		revalidate();
	}

	void showDetail(String detail) {
		header.showDetail(detail);
	}

	void showAlert(String alertTitle, Color alertColor) {
		header.showAlert(alertTitle, alertColor);
		Color background = alertColor == null ? Colors.background() : alertColor;
		scrollPane.getViewport().setBackground(background);
		scrollPane.getViewport().getView().setBackground(background);
	}

	int headerHeight() {
		return header.getPreferredSize().height;
	}

	JScrollPane scrollPane() {
		return scrollPane;
	}
}

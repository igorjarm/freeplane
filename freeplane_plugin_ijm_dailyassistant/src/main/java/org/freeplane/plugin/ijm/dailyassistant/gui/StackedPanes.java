package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.LayoutManager;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.JPanel;

import org.freeplane.plugin.ijm.dailyassistant.view.PaneHeights;

class StackedPanes extends JPanel {
	private static final long serialVersionUID = 1L;
	private static final int DIVIDER_HEIGHT = 5;
	private static final int MINIMUM_CONTENT_HEIGHT = 20;

	private final SubPane[] panes;
	private final JPanel[] dividers;
	private final transient PaneHeights heights;

	StackedPanes(PaneHeights heights, Consumer<PaneHeights> onResize, SubPane... panes) {
		this.heights = heights;
		this.panes = panes;
		this.dividers = new JPanel[panes.length - 1];
		setLayout(new Layout());
		for (SubPane pane : panes)
			add(pane);
		for (int i = 0; i < dividers.length; i++) {
			dividers[i] = divider(i, onResize);
			add(dividers[i]);
		}
	}

	private JPanel divider(int index, Consumer<PaneHeights> onResize) {
		JPanel divider = new JPanel();
		divider.setCursor(Cursor.getPredefinedCursor(Cursor.N_RESIZE_CURSOR));
		MouseAdapter dragging = new MouseAdapter() {
			private int pressedAt;

			@Override
			public void mousePressed(MouseEvent e) {
				pressedAt = e.getY();
			}

			@Override
			public void mouseDragged(MouseEvent e) {
				heights.drag(index, e.getY() - pressedAt, contentSpace(), collapsed(), MINIMUM_CONTENT_HEIGHT);
				revalidate();
				repaint();
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				onResize.accept(heights);
			}
		};
		divider.addMouseListener(dragging);
		divider.addMouseMotionListener(dragging);
		return divider;
	}

	private boolean[] collapsed() {
		boolean[] collapsed = new boolean[panes.length];
		for (int i = 0; i < panes.length; i++)
			collapsed[i] = panes[i].isCollapsed();
		return collapsed;
	}

	private int contentSpace() {
		int space = getHeight() - dividers.length * DIVIDER_HEIGHT;
		for (SubPane pane : panes)
			space -= pane.headerHeight();
		return space;
	}

	private final class Layout implements LayoutManager {
		@Override
		public void layoutContainer(Container parent) {
			int[] contentHeights = heights.distribute(contentSpace(), collapsed());
			int y = 0;
			for (int i = 0; i < panes.length; i++) {
				int height = panes[i].headerHeight() + contentHeights[i];
				panes[i].setBounds(0, y, getWidth(), height);
				y += height;
				if (i < dividers.length) {
					dividers[i].setBounds(0, y, getWidth(), DIVIDER_HEIGHT);
					y += DIVIDER_HEIGHT;
				}
			}
		}

		@Override
		public Dimension preferredLayoutSize(Container parent) {
			return new Dimension(0, 0);
		}

		@Override
		public Dimension minimumLayoutSize(Container parent) {
			return new Dimension(0, 0);
		}

		@Override
		public void addLayoutComponent(String name, Component component) {
		}

		@Override
		public void removeLayoutComponent(Component component) {
		}
	}
}

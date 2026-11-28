package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.Point;
import java.awt.event.MouseWheelEvent;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;

import org.freeplane.core.ui.components.UITools;
import org.freeplane.plugin.ijm.dailyassistant.view.TopListScrolling;

class TopList extends JScrollPane {
	private static final long serialVersionUID = 1L;

	private final WidthTrackingPanel rows = new WidthTrackingPanel();
	private boolean newestRequested;

	TopList() {
		super(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		rows.setOpaque(false);
		setViewportView(rows);
		setBorder(BorderFactory.createLineBorder(Colors.text()));
		setOpaque(false);
		getViewport().setOpaque(false);
		getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
		UITools.setScrollbarIncrement(this);
	}

	void show(List<ItemRow> shown, boolean boardOpened) {
		if (TopListScrolling.showsNewest(boardOpened, rows.getComponentCount(), shown.size()))
			newestRequested = true;
		rows.removeAll();
		shown.forEach(rows::add);
	}

	@Override
	public Dimension getPreferredSize() {
		Insets insets = getInsets();
		List<Integer> heights = Arrays.stream(rows.getComponents())
				.map(Component::getPreferredSize)
				.map(size -> size.height)
				.collect(Collectors.toList());
		return new Dimension(rows.getPreferredSize().width + insets.left + insets.right,
				TopListScrolling.height(heights) + insets.top + insets.bottom);
	}

	@Override
	public Dimension getMaximumSize() {
		return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
	}

	@Override
	public void doLayout() {
		super.doLayout();
		JViewport viewport = getViewport();
		if (!newestRequested || viewport.getHeight() <= 0)
			return;
		viewport.doLayout();
		viewport.setViewPosition(new Point(0, Math.max(0, rows.getHeight() - viewport.getHeight())));
		newestRequested = false;
	}

	@Override
	protected void processMouseWheelEvent(MouseWheelEvent event) {
		JScrollBar bar = getVerticalScrollBar();
		if (TopListScrolling.canScroll(event.getPreciseWheelRotation(), bar.getValue(), bar.getVisibleAmount(),
				bar.getMaximum()))
			super.processMouseWheelEvent(event);
		else {
			Component outer = SwingUtilities.getAncestorOfClass(JScrollPane.class, this);
			if (outer != null)
				outer.dispatchEvent(SwingUtilities.convertMouseEvent(this, event, outer));
		}
	}
}

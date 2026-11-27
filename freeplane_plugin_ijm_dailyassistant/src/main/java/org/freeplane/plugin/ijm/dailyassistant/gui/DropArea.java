package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Point;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;

import org.freeplane.plugin.ijm.dailyassistant.view.Area;

final class DropArea extends DropTargetAdapter {
	private final JComponent component;
	private final Container rows;
	private final Area area;
	private final PanelListener listener;
	private final IntConsumer indicator;

	private DropArea(JComponent component, Container rows, Area area, PanelListener listener, IntConsumer indicator) {
		this.component = component;
		this.rows = rows;
		this.area = area;
		this.listener = listener;
		this.indicator = indicator;
	}

	static void install(JComponent component, Container rows, Area area, PanelListener listener,
			IntConsumer indicator) {
		new DropTarget(component, new DropArea(component, rows, area, listener, indicator));
	}

	@Override
	public void dragEnter(DropTargetDragEvent event) {
		dragOver(event);
	}

	@Override
	public void dragOver(DropTargetDragEvent event) {
		if (listener.canDrop(event.getTransferable(), area)) {
			event.acceptDrag(event.getDropAction());
			indicator.accept(indexAt(event.getLocation()));
		}
		else {
			event.rejectDrag();
			indicator.accept(-1);
		}
	}

	@Override
	public void dragExit(DropTargetEvent event) {
		indicator.accept(-1);
	}

	@Override
	public void drop(DropTargetDropEvent event) {
		indicator.accept(-1);
		if (!listener.canDrop(event.getTransferable(), area)) {
			event.rejectDrop();
			return;
		}
		event.acceptDrop(event.getDropAction());
		int index = indexAt(event.getLocation());
		listener.drop(event.getTransferable(), area, index);
		event.dropComplete(true);
	}

	private int indexAt(Point location) {
		List<ItemRow> shown = itemRows();
		if (!rows.isShowing() || !rows.isVisible())
			return shown.size();
		int y = SwingUtilities.convertPoint(component, location, rows).y;
		if (y < 0)
			return shown.size();
		int index = 0;
		while (index < shown.size() && y > shown.get(index).getY() + shown.get(index).getHeight() / 2)
			index++;
		return index;
	}

	private List<ItemRow> itemRows() {
		List<ItemRow> shown = new ArrayList<>();
		for (Component child : rows.getComponents())
			if (child instanceof ItemRow)
				shown.add((ItemRow) child);
		return shown;
	}
}

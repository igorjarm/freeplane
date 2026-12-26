package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.dnd.DnDConstants;
import java.awt.dnd.DragSource;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;

import org.freeplane.plugin.ijm.dailyassistant.view.Area;
import org.freeplane.plugin.ijm.dailyassistant.view.ItemRef;
import org.freeplane.plugin.ijm.dailyassistant.view.ItemView;

class RowRegistry {
	private final Map<ItemRef, ItemRow> rows = new LinkedHashMap<>();
	private final PanelListener listener;
	private final Consumer<ItemRef> onSelect;

	RowRegistry(PanelListener listener, Consumer<ItemRef> onSelect) {
		this.listener = listener;
		this.onSelect = onSelect;
	}

	void clear() {
		rows.clear();
	}

	ItemRow row(ItemRef ref, ItemView item) {
		ItemRow row = new ItemRow(item, ref.area() == Area.TOP_LIST);
		row.setAlignmentX(ItemRow.CENTER_ALIGNMENT);
		row.addMouseListener(mouseListener(ref, row));
		if (ref.area() == Area.PENDING || ref.area() == Area.RECURRING || ref.area() == Area.BACKLOG
				|| ref.area() == Area.EXECUTION || ref.area() == Area.BOOKMARKS)
			DragSource.getDefaultDragSource().createDefaultDragGestureRecognizer(row, DnDConstants.ACTION_MOVE,
					event -> event.startDrag(DragSource.DefaultMoveDrop, new ItemDrag(ref)));
		rows.put(ref, row);
		return row;
	}

	Optional<ItemRow> find(ItemRef ref) {
		return Optional.ofNullable(rows.get(ref));
	}

	void highlight(ItemRef selected) {
		rows.forEach((ref, row) -> row.setSelected(ref.equals(selected)));
	}

	private MouseAdapter mouseListener(ItemRef ref, ItemRow row) {
		return new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				onSelect.accept(ref);
				showMenu(e);
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				showMenu(e);
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e))
					listener.goTo(ref);
			}

			private void showMenu(MouseEvent e) {
				if (!e.isPopupTrigger())
					return;
				JPopupMenu menu = listener.menuFor(ref);
				if (menu.getComponentCount() > 0)
					menu.show(row, e.getX(), e.getY());
			}
		};
	}
}

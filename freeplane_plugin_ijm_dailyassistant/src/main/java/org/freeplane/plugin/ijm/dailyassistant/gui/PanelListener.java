package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.datatransfer.Transferable;
import javax.swing.JPopupMenu;

import org.freeplane.plugin.ijm.dailyassistant.view.Area;
import org.freeplane.plugin.ijm.dailyassistant.view.ItemRef;

public interface PanelListener {
	void addBoard();

	void selectionChanged();

	void goTo(ItemRef item);

	JPopupMenu menuFor(ItemRef item);

	JPopupMenu menuForHistoryDate(java.time.LocalDate date);

	JPopupMenu menuForHistoryRecord(ItemRef item, java.time.LocalDate date);

	boolean canDrop(Transferable dropped, Area target);

	void drop(Transferable dropped, Area target, int shownIndex);

	void use(ToolButton button);
}

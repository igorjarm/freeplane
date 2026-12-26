package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;

import org.freeplane.core.util.TextUtils;
import org.freeplane.features.map.NodeModel;
import org.freeplane.features.map.clipboard.MindMapNodesSelection;
import org.freeplane.plugin.ijm.dailyassistant.action.Command;
import org.freeplane.plugin.ijm.dailyassistant.gui.ItemDrag;
import org.freeplane.plugin.ijm.dailyassistant.gui.PanelListener;
import org.freeplane.plugin.ijm.dailyassistant.gui.ToolButton;
import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.view.Area;
import org.freeplane.plugin.ijm.dailyassistant.view.DropRules;
import org.freeplane.plugin.ijm.dailyassistant.view.ItemRef;

final class PanelController implements PanelListener {
	private final Assistant assistant;

	PanelController(Assistant assistant) {
		this.assistant = assistant;
	}

	@Override
	public void addBoard() {
		assistant.addBoardIfPossible();
	}

	@Override
	public void selectionChanged() {
		assistant.refreshActions();
	}

	@Override
	public void goTo(ItemRef item) {
		if (assistant.nodeExists(item.nodeId()))
			assistant.run(Command.GOTO, item.nodeId());
	}

	@Override
	public JPopupMenu menuFor(ItemRef item) {
		JPopupMenu menu = new JPopupMenu();
		for (Command command : assistant.commandsFor(item)) {
			JMenuItem entry = new JMenuItem(
					TextUtils.getText("IjmDailyAssistant.node." + command.name().toLowerCase(Locale.ROOT) + ".text"));
			entry.addActionListener(event -> assistant.run(command, item.nodeId()));
			menu.add(entry);
		}
		if (item.area() == Area.TOP_LIST)
			menu.add(summaryEntry(null));
		return menu;
	}

	@Override
	public JPopupMenu menuForHistoryRecord(ItemRef item, LocalDate date) {
		JPopupMenu menu = menuFor(item);
		if (date != null)
			menu.add(summaryEntry(date));
		return menu;
	}

	private JMenuItem summaryEntry(LocalDate date) {
		JMenuItem entry = new JMenuItem(TextUtils.getText("IjmDailyAssistant.summary.text"));
		entry.addActionListener(event -> assistant.showSummary(date));
		return entry;
	}

	@Override
	public JPopupMenu menuForHistoryDate(LocalDate date) {
		JPopupMenu menu = new JPopupMenu();
		menu.add(summaryEntry(date));
		if (assistant.canRenameHistoryDate()) {
			JMenuItem entry = new JMenuItem(TextUtils.getText("IjmDailyAssistant.history.rename_date.text"));
			entry.addActionListener(event -> assistant.renameHistoryDate(date));
			menu.add(entry);
		}
		return menu;
	}

	@Override
	public boolean canDrop(Transferable dropped, Area target) {
		return effectOf(dropped, target) != DropRules.Effect.REJECT;
	}

	@Override
	public void drop(Transferable dropped, Area target, int shownIndex) {
		DropRules.Effect effect = effectOf(dropped, target);
		Optional<ItemRef> draggedItem = draggedItem(dropped);
		Area source = draggedItem.map(ItemRef::area).orElse(null);
		Optional<String> nodeId = draggedItem.map(ItemRef::nodeId);
		if (!nodeId.isPresent())
			nodeId = draggedNode(dropped).map(NodeModel::createID);
		if (effect == DropRules.Effect.REJECT || !nodeId.isPresent())
			return;
		String id = nodeId.get();
		SwingUtilities.invokeLater(() -> perform(effect, id, source, target, shownIndex));
	}

	@Override
	public void use(ToolButton button) {
		assistant.use(button);
	}

	private void perform(DropRules.Effect effect, String nodeId, Area source, Area target, int shownIndex) {
		if (target == Area.BOOKMARKS)
			performOnBookmarks(effect, nodeId, shownIndex);
		else if (effect == DropRules.Effect.SELECT)
			assistant.reveal(nodeId);
		else if (target == Area.URGENT)
			assistant.run(Command.CREATE_URGENT, nodeId);
		else {
			Place place = placeOf(target);
			List<String> list = assistant.board().liveItems().in(place);
			List<String> shown = new ArrayList<>(list);
			shown.removeIf(id -> !assistant.nodeExists(id));
			int index = source == Area.EXECUTION && place == Place.RECURRING && list.contains(nodeId)
					? list.indexOf(nodeId)
					: DropRules.insertionIndex(list, shown, shownIndex, nodeId);
			if (effect == DropRules.Effect.CREATE)
				assistant.create(nodeId, place, index);
			else
				assistant.move(nodeId, place, index);
		}
	}

	private void performOnBookmarks(DropRules.Effect effect, String nodeId, int shownIndex) {
		if (effect == DropRules.Effect.SELECT) {
			assistant.revealBookmark(nodeId);
			return;
		}
		List<String> list = assistant.board().bookmarks().all();
		List<String> shown = new ArrayList<>(list);
		shown.removeIf(id -> !assistant.nodeExists(id));
		int index = DropRules.insertionIndex(list, shown, shownIndex, nodeId);
		if (effect == DropRules.Effect.BOOKMARK)
			assistant.bookmark(nodeId, index);
		else if (effect == DropRules.Effect.REORDER_BOOKMARK)
			assistant.moveBookmark(nodeId, index);
	}

	private static Place placeOf(Area target) {
		switch (target) {
		case PENDING:
			return Place.PENDING;
		case RECURRING:
			return Place.RECURRING;
		default:
			return Place.BACKLOG;
		}
	}

	private DropRules.Effect effectOf(Transferable dropped, Area target) {
		Optional<ItemRef> item = draggedItem(dropped);
		if (item.isPresent())
			return DropRules.forItem(item.get().area(), target, assistant.canMove(item.get().nodeId()));
		return draggedNode(dropped)
				.map(node -> DropRules.forNode(target, assistant.hasLiveItem(node.getID()),
						assistant.hasBookmark(node.getID())))
				.orElse(DropRules.Effect.REJECT);
	}

	private static Optional<ItemRef> draggedItem(Transferable dropped) {
		return data(dropped, ItemDrag.FLAVOR).map(ItemRef.class::cast);
	}

	private Optional<NodeModel> draggedNode(Transferable dropped) {
		Optional<Object> nodes = data(dropped, MindMapNodesSelection.mindMapNodeObjectsFlavor);
		if (!nodes.isPresent())
			nodes = data(dropped, MindMapNodesSelection.mindMapNodeSingleObjectsFlavor);
		return nodes.map(Collection.class::cast)
				.filter(collection -> collection.size() == 1)
				.map(collection -> (NodeModel) collection.iterator().next())
				.filter(assistant::isEditableBoardNode);
	}

	private static Optional<Object> data(Transferable dropped, DataFlavor flavor) {
		if (!dropped.isDataFlavorSupported(flavor))
			return Optional.empty();
		try {
			return Optional.ofNullable(dropped.getTransferData(flavor));
		}
		catch (UnsupportedFlavorException | IOException e) {
			return Optional.empty();
		}
	}
}

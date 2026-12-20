package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.awt.Color;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.Year;
import java.util.Collections;

import org.freeplane.features.edge.EdgeController;
import org.freeplane.features.edge.EdgeModel;
import org.freeplane.features.edge.mindmapmode.MEdgeController;
import org.freeplane.features.map.IMapSelection;
import org.freeplane.features.map.NodeModel;
import org.freeplane.features.map.mindmapmode.MMapController;
import org.freeplane.features.mode.ModeController;
import org.freeplane.features.nodestyle.NodeStyleController;
import org.freeplane.features.nodestyle.NodeStyleModel;
import org.freeplane.features.nodestyle.mindmapmode.MNodeStyleController;
import org.freeplane.features.text.TextController;
import org.freeplane.features.text.mindmapmode.MTextController;

final class CompletedStructure {
	private final ModeController modeController;
	private final SubnodeCreator creator;

	CompletedStructure(ModeController modeController) {
		this.modeController = modeController;
		this.creator = new SubnodeCreator(modeController);
	}

	void complete(NodeModel node, LocalDate date) {
		NodeModel parent = node.getParentNode();
		NodeModel existing = findContainer(parent);
		boolean containerExisted = existing != null;
		NodeModel container = containerExisted ? existing
				: creator.createChild(parent, CompletedTitle.of(0), parent.getChildCount());
		makeLessVisible(container);
		NodeModel year = childOrCreate(container, Year.from(date).toString());
		NodeModel month = childOrCreate(year, YearMonth.from(date).toString());
		NodeModel day = childOrCreate(month, date.toString());
		mapController().moveNodes(Collections.singletonList(node), day, day.getChildCount());
		refreshTitle(container);
		if (!containerExisted)
			fold(container);
	}

	void uncomplete(NodeModel node, NodeModel originalParent) {
		NodeModel emptied = node.getParentNode();
		mapController().moveNodes(Collections.singletonList(node), originalParent, originalParent.getChildCount());
		NodeModel container = containerOf(emptied);
		if (!deleteEmptyScaffolding(emptied) && container != null)
			refreshTitle(container);
	}

	private static NodeModel findContainer(NodeModel parent) {
		for (NodeModel child : parent.getChildren())
			if (CompletedContainer.isContainer(child))
				return child;
		return null;
	}

	private static NodeModel containerOf(NodeModel node) {
		for (NodeModel current = node; current != null; current = current.getParentNode())
			if (CompletedContainer.isContainer(current))
				return current;
		return null;
	}

	private void refreshTitle(NodeModel container) {
		String title = CompletedTitle.of(CompletedContainer.countCompleted(container));
		if (!title.equals(CompletedContainer.textOf(container))) {
			MTextController texts = (MTextController) modeController.getExtension(TextController.class);
			texts.setNodeText(container, title);
		}
	}

	private void makeLessVisible(NodeModel container) {
		Color grey = Color.decode(CompletedContainer.GREY);
		MNodeStyleController styles = (MNodeStyleController) modeController.getExtension(NodeStyleController.class);
		if (!Integer.valueOf(CompletedContainer.FONT_SIZE).equals(NodeStyleModel.getFontSize(container)))
			styles.setFontSize(container, CompletedContainer.FONT_SIZE);
		if (!grey.equals(NodeStyleModel.getColor(container)))
			styles.setColor(container, grey);
		EdgeModel edge = EdgeModel.getModel(container);
		if (edge == null || !grey.equals(edge.getColor())) {
			MEdgeController edges = (MEdgeController) modeController.getExtension(EdgeController.class);
			edges.setColor(container, grey);
		}
	}

	private boolean deleteEmptyScaffolding(NodeModel node) {
		boolean containerDeleted = false;
		while (node != null && node.getChildCount() == 0 && (CompletedContainer.isPeriod(node) || CompletedContainer.isContainer(node))) {
			NodeModel parent = node.getParentNode();
			containerDeleted |= CompletedContainer.isContainer(node);
			mapController().deleteNode(node);
			node = parent;
		}
		return containerDeleted;
	}

	private NodeModel childOrCreate(NodeModel parent, String title) {
		NodeModel existing = child(parent, title);
		if (existing != null)
			return existing;
		return creator.createChild(parent, title, insertionIndex(parent, title));
	}

	private static int insertionIndex(NodeModel parent, String title) {
		if (!CompletedContainer.isPeriodTitle(title))
			return parent.getChildCount();
		int index = 0;
		while (index < parent.getChildCount() && CompletedContainer.isPeriod(parent.getChildAt(index))
				&& CompletedContainer.textOf(parent.getChildAt(index)).compareTo(title) < 0)
			index++;
		return index;
	}

	private static NodeModel child(NodeModel parent, String title) {
		for (NodeModel child : parent.getChildren())
			if (title.equals(CompletedContainer.textOf(child)))
				return child;
		return null;
	}

	private void fold(NodeModel container) {
		IMapSelection selection = modeController.getController().getSelection();
		mapController().setFolded(container, true, selection.getFilter());
	}

	private MMapController mapController() {
		return (MMapController) modeController.getMapController();
	}
}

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

final class CompletedStructure {
	private final ModeController modeController;
	private final SubnodeCreator creator;

	CompletedStructure(ModeController modeController) {
		this.modeController = modeController;
		this.creator = new SubnodeCreator(modeController);
	}

	void complete(NodeModel node, LocalDate date) {
		NodeModel parent = node.getParentNode();
		boolean containerExisted = child(parent, CompletedContainer.TITLE) != null;
		NodeModel container = childOrCreate(parent, CompletedContainer.TITLE);
		makeLessVisible(container);
		NodeModel year = childOrCreate(container, Year.from(date).toString());
		NodeModel month = childOrCreate(year, YearMonth.from(date).toString());
		NodeModel day = childOrCreate(month, date.toString());
		mapController().moveNodes(Collections.singletonList(node), day, day.getChildCount());
		if (!containerExisted)
			fold(container);
	}

	void uncomplete(NodeModel node, NodeModel originalParent) {
		NodeModel emptied = node.getParentNode();
		mapController().moveNodes(Collections.singletonList(node), originalParent, originalParent.getChildCount());
		deleteEmptyScaffolding(emptied);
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

	private void deleteEmptyScaffolding(NodeModel node) {
		while (node != null && node.getChildCount() == 0 && (CompletedContainer.isPeriod(node) || CompletedContainer.isContainer(node))) {
			NodeModel parent = node.getParentNode();
			mapController().deleteNode(node);
			node = parent;
		}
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

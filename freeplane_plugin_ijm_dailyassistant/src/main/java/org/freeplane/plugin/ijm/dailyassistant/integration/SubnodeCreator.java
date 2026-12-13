package org.freeplane.plugin.ijm.dailyassistant.integration;

import org.freeplane.features.map.IMapSelection;
import org.freeplane.features.map.MapModel;
import org.freeplane.features.map.NodeModel;
import org.freeplane.features.map.NodeModel.Side;
import org.freeplane.features.map.mindmapmode.MMapController;
import org.freeplane.features.mode.ModeController;
import org.freeplane.features.styles.mindmapmode.NewNodeStyle;

final class SubnodeCreator {
	private final ModeController modeController;

	SubnodeCreator(ModeController modeController) {
		this.modeController = modeController;
	}

	NodeModel createLastChild(NodeModel parent, String name) {
		return createChild(parent, name, parent.getChildCount());
	}

	NodeModel createChild(NodeModel parent, String name, int index) {
		MMapController mapController = (MMapController) modeController.getMapController();
		IMapSelection selection = modeController.getController().getSelection();
		if (parent.isFolded())
			mapController.setFolded(parent, false, selection.getFilter());
		MapModel map = parent.getMap();
		NodeModel child = mapController.newNode(name, map);
		NodeModel selectionRoot = selection.getSelectionRoot() != null ? selection.getSelectionRoot() : map.getRootNode();
		Side side = parent.suggestNewChildSide(selectionRoot);
		child.setSide(side);
		NewNodeStyle.assignStyleToNewNode(child);
		if (!mapController.addNewNode(child, parent, index))
			throw new IllegalStateException("node can't be created under a write protected node");
		return child;
	}
}

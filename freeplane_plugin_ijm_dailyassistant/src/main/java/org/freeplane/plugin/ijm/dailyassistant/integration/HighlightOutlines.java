package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.awt.Color;

import org.freeplane.features.map.MapModel;
import org.freeplane.features.map.NodeModel;
import org.freeplane.features.map.NodeOutline;
import org.freeplane.features.map.NodeOutlines;
import org.freeplane.plugin.ijm.dailyassistant.model.Highlights;

final class HighlightOutlines implements NodeOutlines {
	private static final NodeOutline OUTLINE = new NodeOutline(Color.BLACK, 1f);

	private MapModel boardMap;
	private Highlights highlights = Highlights.none();
	private boolean shown = true;

	void update(MapModel boardMap, Highlights highlights) {
		this.boardMap = boardMap;
		this.highlights = highlights;
	}

	void show(boolean shown) {
		this.shown = shown;
	}

	boolean isShown() {
		return shown;
	}

	@Override
	public NodeOutline outlineOf(NodeModel node) {
		if (!shown || boardMap == null || node.getMap() != boardMap)
			return null;
		return highlights.contains(node.getID()) ? OUTLINE : null;
	}
}

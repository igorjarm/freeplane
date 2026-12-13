package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.freeplane.features.map.MapModel;
import org.freeplane.features.map.NodeModel;
import org.freeplane.plugin.ijm.dailyassistant.action.CompletionTree;

final class MapCompletionTree implements CompletionTree {
	private final MapModel map;

	MapCompletionTree(MapModel map) {
		this.map = map;
	}

	@Override
	public boolean exists(String nodeId) {
		return map.getNodeForID(nodeId) != null;
	}

	@Override
	public Optional<String> parentIdOf(String nodeId) {
		NodeModel node = map.getNodeForID(nodeId);
		if (node == null || node.getParentNode() == null)
			return Optional.empty();
		return Optional.of(node.getParentNode().createID());
	}

	@Override
	public List<String> descendantIdsOf(String nodeId) {
		List<String> ids = new ArrayList<>();
		NodeModel node = map.getNodeForID(nodeId);
		if (node != null)
			NodeSubtree.of(node).stream().skip(1).forEach(descendant -> ids.add(descendant.createID()));
		return ids;
	}

	@Override
	public boolean isInsideCompletedContainer(String nodeId) {
		NodeModel node = map.getNodeForID(nodeId);
		return node != null && CompletedContainer.isInside(node);
	}
}

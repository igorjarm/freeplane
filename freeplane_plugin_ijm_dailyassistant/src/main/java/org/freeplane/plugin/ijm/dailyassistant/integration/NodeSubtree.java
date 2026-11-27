package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.util.ArrayList;
import java.util.List;

import org.freeplane.features.map.EncryptionModel;
import org.freeplane.features.map.NodeModel;

final class NodeSubtree {
	private NodeSubtree() {
	}

	static List<NodeModel> of(NodeModel root) {
		List<NodeModel> nodes = new ArrayList<>();
		collect(root, nodes);
		return nodes;
	}

	static boolean hidesLockedContent(NodeModel root) {
		return of(root).stream()
				.map(EncryptionModel::getModel)
				.anyMatch(encryption -> encryption != null && !encryption.isAccessible());
	}

	private static void collect(NodeModel node, List<NodeModel> nodes) {
		nodes.add(node);
		node.getChildren().forEach(child -> collect(child, nodes));
	}
}

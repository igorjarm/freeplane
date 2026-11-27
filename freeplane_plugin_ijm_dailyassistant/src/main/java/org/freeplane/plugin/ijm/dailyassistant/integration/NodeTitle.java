package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import org.freeplane.features.map.NodeModel;

final class NodeTitle {
	private static final String SEPARATOR = " / ";

	private NodeTitle() {
	}

	static String of(NodeModel node, Function<NodeModel, String> text) {
		List<String> path = new ArrayList<>();
		for (NodeModel current = node; current.getParentNode() != null; current = current.getParentNode())
			path.add(text.apply(current).trim());
		Collections.reverse(path);
		return String.join(SEPARATOR, path);
	}
}

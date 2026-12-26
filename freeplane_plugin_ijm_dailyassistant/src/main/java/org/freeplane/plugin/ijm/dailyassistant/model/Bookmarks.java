package org.freeplane.plugin.ijm.dailyassistant.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Bookmarks {
	private final List<String> nodeIds = new ArrayList<>();

	Bookmarks() {
	}

	public boolean contains(String nodeId) {
		return nodeIds.contains(nodeId);
	}

	public List<String> all() {
		return new ArrayList<>(nodeIds);
	}

	public int indexOf(String nodeId) {
		return nodeIds.indexOf(nodeId);
	}

	public boolean isEmpty() {
		return nodeIds.isEmpty();
	}

	public boolean add(String nodeId) {
		return add(nodeId, nodeIds.size());
	}

	public boolean add(String nodeId, int index) {
		Objects.requireNonNull(nodeId);
		if (nodeIds.contains(nodeId))
			return false;
		nodeIds.add(Math.max(0, Math.min(index, nodeIds.size())), nodeId);
		return true;
	}

	public boolean remove(String nodeId) {
		return nodeIds.remove(nodeId);
	}

	public void move(String nodeId, int index) {
		if (!nodeIds.remove(nodeId))
			throw new IllegalArgumentException("not bookmarked: " + nodeId);
		nodeIds.add(Math.max(0, Math.min(index, nodeIds.size())), nodeId);
	}

	void replaceWith(Bookmarks other) {
		nodeIds.clear();
		nodeIds.addAll(other.nodeIds);
	}
}

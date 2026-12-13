package org.freeplane.plugin.ijm.dailyassistant.model;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class CompletedNodes {
	private final Map<String, String> originalParents = new LinkedHashMap<>();

	CompletedNodes() {
	}

	public boolean isCompleted(String nodeId) {
		return originalParents.containsKey(nodeId);
	}

	public Optional<String> originalParentOf(String nodeId) {
		return Optional.ofNullable(originalParents.get(nodeId));
	}

	public Map<String, String> all() {
		return new LinkedHashMap<>(originalParents);
	}

	public void add(String nodeId, String originalParentId) {
		originalParents.put(Objects.requireNonNull(nodeId), Objects.requireNonNull(originalParentId));
	}

	public void remove(String nodeId) {
		originalParents.remove(nodeId);
	}

	void replaceWith(CompletedNodes other) {
		originalParents.clear();
		originalParents.putAll(other.originalParents);
	}
}

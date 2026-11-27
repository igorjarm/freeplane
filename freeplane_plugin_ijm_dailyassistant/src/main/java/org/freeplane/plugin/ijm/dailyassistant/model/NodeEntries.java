package org.freeplane.plugin.ijm.dailyassistant.model;

import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class NodeEntries {
	private final Clock clock;
	private final Map<String, NodeEntry> entries = new LinkedHashMap<>();

	NodeEntries(Clock clock) {
		this.clock = clock;
	}

	public Optional<NodeEntry> find(String nodeId) {
		return Optional.ofNullable(entries.get(nodeId));
	}

	public List<NodeEntry> all() {
		return new ArrayList<>(entries.values());
	}

	public boolean isUrgent(String nodeId) {
		return entryOf(nodeId).isUrgent();
	}

	public void restore(NodeEntry entry) {
		store(entry);
	}

	public void setStatus(String nodeId, Status status) {
		store(entryOf(nodeId).withStatus(status));
	}

	public void markUrgent(String nodeId) {
		if (!isUrgent(nodeId))
			store(entryOf(nodeId).withUrgentSince(clock.instant()));
	}

	void remove(String nodeId) {
		entries.remove(nodeId);
	}

	void replaceAll(List<NodeEntry> newEntries) {
		entries.clear();
		newEntries.forEach(this::store);
	}

	void unmarkUrgent(String nodeId) {
		store(entryOf(nodeId).withUrgentSince(null));
	}

	private NodeEntry entryOf(String nodeId) {
		return find(nodeId).orElseGet(() -> new NodeEntry(nodeId, null, null, null));
	}

	private void store(NodeEntry entry) {
		if (entry.isEmpty())
			entries.remove(entry.nodeId());
		else
			entries.put(entry.nodeId(), entry);
	}
}

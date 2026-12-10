package org.freeplane.plugin.ijm.dailyassistant.model;

import java.util.Objects;

public final class LiveItem {
	private final String nodeId;
	private final boolean started;
	private final boolean createdAsUrgent;

	public LiveItem(String nodeId, boolean started, boolean createdAsUrgent) {
		this.nodeId = Objects.requireNonNull(nodeId);
		this.started = started;
		this.createdAsUrgent = createdAsUrgent;
	}

	public String nodeId() {
		return nodeId;
	}

	public boolean isStarted() {
		return started;
	}

	public boolean isCreatedAsUrgent() {
		return createdAsUrgent;
	}

	LiveItem asNotStarted() {
		return new LiveItem(nodeId, false, createdAsUrgent);
	}

	LiveItem asStarted() {
		return new LiveItem(nodeId, true, createdAsUrgent);
	}
}

package org.freeplane.plugin.ijm.dailyassistant.model;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public final class NodeEntry {
	private final String nodeId;
	private final Status status;
	private final Status statusBeforeBlock;
	private final Instant urgentSince;

	public NodeEntry(String nodeId, Status status, Status statusBeforeBlock, Instant urgentSince) {
		this.nodeId = Objects.requireNonNull(nodeId);
		if (statusBeforeBlock != null && status != Status.BLOCKED)
			throw new IllegalArgumentException("status before block without being blocked: " + nodeId);
		this.status = status;
		this.statusBeforeBlock = statusBeforeBlock;
		this.urgentSince = urgentSince;
	}

	public String nodeId() {
		return nodeId;
	}

	public Optional<Status> status() {
		return Optional.ofNullable(status);
	}

	public Optional<Status> statusBeforeBlock() {
		return Optional.ofNullable(statusBeforeBlock);
	}

	public Optional<Instant> urgentSince() {
		return Optional.ofNullable(urgentSince);
	}

	public boolean isUrgent() {
		return urgentSince != null;
	}

	boolean isEmpty() {
		return status == null && urgentSince == null;
	}

	NodeEntry withStatus(Status newStatus) {
		Objects.requireNonNull(newStatus);
		Status newStatusBeforeBlock = null;
		if (newStatus == Status.BLOCKED)
			newStatusBeforeBlock = status == Status.BLOCKED ? statusBeforeBlock : status;
		return new NodeEntry(nodeId, newStatus, newStatusBeforeBlock, urgentSince);
	}

	NodeEntry withUrgentSince(Instant newUrgentSince) {
		return new NodeEntry(nodeId, status, statusBeforeBlock, newUrgentSince);
	}
}

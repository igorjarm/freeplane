package org.freeplane.plugin.ijm.dailyassistant.action;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

final class CompletionTestTree implements CompletionTree {
	private final String nodeId;
	private final String parentId;

	CompletionTestTree(String nodeId, String parentId) {
		this.nodeId = nodeId;
		this.parentId = parentId;
	}

	@Override
	public boolean exists(String id) {
		return id.equals(nodeId) || id.equals(parentId);
	}

	@Override
	public Optional<String> parentIdOf(String id) {
		return id.equals(nodeId) ? Optional.of(parentId) : Optional.empty();
	}

	@Override
	public List<String> descendantIdsOf(String id) {
		return Collections.emptyList();
	}

	@Override
	public boolean isInsideCompletedContainer(String id) {
		return false;
	}
}

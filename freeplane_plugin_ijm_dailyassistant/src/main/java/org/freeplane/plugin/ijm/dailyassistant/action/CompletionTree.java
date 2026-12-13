package org.freeplane.plugin.ijm.dailyassistant.action;

import java.util.List;
import java.util.Optional;

public interface CompletionTree {
	boolean exists(String nodeId);

	Optional<String> parentIdOf(String nodeId);

	List<String> descendantIdsOf(String nodeId);

	boolean isInsideCompletedContainer(String nodeId);
}

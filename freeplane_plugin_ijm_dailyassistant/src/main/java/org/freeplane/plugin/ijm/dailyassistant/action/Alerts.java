package org.freeplane.plugin.ijm.dailyassistant.action;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.NodeEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;

public final class Alerts {
	private Alerts() {
	}

	public static Set<Alert> of(Board board) {
		return highestOf(board).map(EnumSet::of).orElseGet(() -> EnumSet.noneOf(Alert.class));
	}

	private static Optional<Alert> highestOf(Board board) {
		if (board.liveItems().isPaused())
			return Optional.of(Alert.PAUSED);
		Optional<String> active = board.liveItems().activeNodeId();
		if (active.filter(board.nodeEntries()::isUrgent).isPresent())
			return Optional.empty();
		if (board.liveItems().urgent().stream().anyMatch(nodeId -> isWaiting(board, nodeId)))
			return Optional.of(Alert.URGENT);
		return active.isPresent() ? Optional.empty() : Optional.of(Alert.START_WORK);
	}

	private static boolean isWaiting(Board board, String nodeId) {
		return board.nodeEntries().find(nodeId)
				.flatMap(NodeEntry::status)
				.filter(status -> status == Status.TODO || status == Status.IN_PROGRESS)
				.isPresent();
	}
}

package org.freeplane.plugin.ijm.dailyassistant.action;

import java.time.Clock;
import java.time.LocalDate;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;

final class Actions {
	private Actions() {
	}

	static void begin(Board board, Clock clock, BoardAction action, String nodeId) {
		if (!new Availability(board).isAvailable(action, nodeId))
			throw new IllegalStateException(action + " is not available for " + nodeId);
		markActionDate(board, clock);
	}

	static void markActionDate(Board board, Clock clock) {
		board.setLastActionDate(LocalDate.now(clock));
	}
}

package org.freeplane.plugin.ijm.dailyassistant.action;

import java.util.EnumSet;
import java.util.Set;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.LiveItem;
import org.freeplane.plugin.ijm.dailyassistant.model.NodeEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;

public final class Alerts {
	private Alerts() {
	}

	public static Set<Alert> of(Board board) {
		Set<Alert> alerts = EnumSet.noneOf(Alert.class);
		if (!board.liveItems().activeNodeId().isPresent())
			alerts.add(Alert.START_WORK);
		if (board.liveItems().isPaused())
			alerts.add(Alert.PAUSED);
		if (board.liveItems().all().stream().anyMatch(item -> isWaitingUrgent(board, item)))
			alerts.add(Alert.URGENT);
		return alerts;
	}

	private static boolean isWaitingUrgent(Board board, LiveItem item) {
		return !item.isStarted() && board.nodeEntries().find(item.nodeId())
				.filter(NodeEntry::isUrgent)
				.flatMap(NodeEntry::status)
				.filter(Status.TODO::equals)
				.isPresent();
	}
}

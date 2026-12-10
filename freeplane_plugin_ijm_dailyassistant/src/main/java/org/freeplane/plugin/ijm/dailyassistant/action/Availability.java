package org.freeplane.plugin.ijm.dailyassistant.action;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.LiveItem;
import org.freeplane.plugin.ijm.dailyassistant.model.NodeEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;

public final class Availability {
	private final Board board;

	public Availability(Board board) {
		this.board = board;
	}

	public boolean isAvailable(BoardAction action, String nodeId) {
		Optional<LiveItem> item = board.liveItems().find(nodeId);
		Status status = board.nodeEntries().find(nodeId).flatMap(NodeEntry::status).orElse(null);
		boolean active = board.liveItems().activeNodeId().filter(nodeId::equals).isPresent();
		boolean unfinished = status != Status.DONE && status != Status.IRRELEVANT;
		switch (action) {
		case START:
			return !item.isPresent() || !active && unfinished && status != Status.BLOCKED && status != Status.TBD;
		case PAUSE:
			return active && !board.liveItems().isPaused();
		case RESUME:
			return active && board.liveItems().isPaused();
		case STOP:
			return active;
		case BLOCK:
			return item.isPresent() && unfinished && status != Status.BLOCKED;
		case UNBLOCK:
			return status == Status.BLOCKED;
		case FINISH:
		case MARK_IRRELEVANT:
			return item.isPresent() && unfinished && !board.liveItems().isRecurring(nodeId);
		case REOPEN:
			return status == Status.DONE;
		case UNDETERMINE:
			return item.isPresent() && unfinished && status != Status.TBD;
		case SET_TODO:
			return !active && (status == Status.TBD || status == Status.IRRELEVANT && !isStartedWithoutPlace(item)
					|| item.isPresent() && (status == Status.IN_PROGRESS || status == Status.BLOCKED));
		case SET_INFORMATION:
			return !item.isPresent();
		case CREATE:
			return true;
		case MOVE:
			return item.isPresent() && !active && !board.nodeEntries().isUrgent(nodeId) && isInMovablePlace(nodeId, unfinished);
		case MARK_URGENT:
			return !board.nodeEntries().isUrgent(nodeId);
		case UNMARK_URGENT:
			return board.nodeEntries().isUrgent(nodeId);
		case REMOVE:
			return item.isPresent() && !active;
		default:
			throw new IllegalArgumentException("unknown action: " + action);
		}
	}

	public Set<BoardAction> availableFor(String nodeId) {
		Set<BoardAction> available = EnumSet.allOf(BoardAction.class);
		available.removeIf(action -> !isAvailable(action, nodeId));
		return available;
	}

	private boolean isStartedWithoutPlace(Optional<LiveItem> item) {
		return item.filter(LiveItem::isStarted)
				.filter(started -> !board.liveItems().placeOf(started.nodeId()).isPresent())
				.isPresent();
	}

	private boolean isInMovablePlace(String nodeId, boolean unfinished) {
		Optional<Place> place = board.liveItems().placeOf(nodeId);
		return place.isPresent() && (place.get() != Place.BOTTOM_LIST || unfinished);
	}
}

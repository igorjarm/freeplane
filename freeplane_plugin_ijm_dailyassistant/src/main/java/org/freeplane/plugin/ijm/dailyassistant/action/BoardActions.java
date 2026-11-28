package org.freeplane.plugin.ijm.dailyassistant.action;

import java.time.Clock;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.LiveItem;
import org.freeplane.plugin.ijm.dailyassistant.model.NodeEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;

public final class BoardActions {
	private final Board board;
	private final Clock clock;

	public BoardActions(Board board, Clock clock) {
		this.board = board;
		this.clock = clock;
	}

	public boolean create(String nodeId, CreateTarget target) {
		if (target == CreateTarget.URGENT)
			return createUrgent(nodeId);
		Place place = target == CreateTarget.PENDING ? Place.PENDING : Place.BACKLOG;
		return create(nodeId, place, board.liveItems().in(place).size());
	}

	public boolean create(String nodeId, Place place, int index) {
		requirePlanningPlace(place);
		if (board.liveItems().find(nodeId).isPresent())
			return false;
		board.liveItems().add(new LiveItem(nodeId, false, false), place, index);
		becomeTodo(nodeId);
		return true;
	}

	public void move(String nodeId, Place place, int index) {
		requirePlanningPlace(place);
		Actions.begin(board, clock, BoardAction.MOVE, nodeId);
		board.liveItems().move(nodeId, place, index);
	}

	public void markUrgent(String nodeId) {
		Actions.begin(board, clock, BoardAction.MARK_URGENT, nodeId);
		board.nodeEntries().markUrgent(nodeId);
	}

	public void unmarkUrgent(String nodeId) {
		Actions.begin(board, clock, BoardAction.UNMARK_URGENT, nodeId);
		board.liveItems().find(nodeId)
				.filter(item -> !board.liveItems().placeOf(nodeId).isPresent())
				.ifPresent(this::leaveUrgentOnlyItem);
		board.unmarkUrgent(nodeId);
	}

	public void remove(String nodeId) {
		Actions.begin(board, clock, BoardAction.REMOVE, nodeId);
		board.liveItems().remove(nodeId);
	}

	private boolean createUrgent(String nodeId) {
		if (board.liveItems().find(nodeId).isPresent())
			return false;
		board.nodeEntries().markUrgent(nodeId);
		board.liveItems().addWithoutPlace(new LiveItem(nodeId, false, true));
		becomeTodo(nodeId);
		return true;
	}

	private void becomeTodo(String nodeId) {
		board.nodeEntries().setStatus(nodeId, Status.TODO);
		Actions.markActionDate(board, clock);
	}

	private void leaveUrgentOnlyItem(LiveItem item) {
		if (item.isStarted() || isFinished(item.nodeId()))
			board.liveItems().remove(item.nodeId());
		else
			board.liveItems().move(item.nodeId(), Place.PENDING, 0);
	}

	private boolean isFinished(String nodeId) {
		return board.nodeEntries().find(nodeId).flatMap(NodeEntry::status)
				.filter(status -> status == Status.DONE || status == Status.IRRELEVANT)
				.isPresent();
	}

	private void requirePlanningPlace(Place place) {
		if (place == Place.BOTTOM_LIST)
			throw new IllegalArgumentException("only backlog and pending can be chosen");
	}
}

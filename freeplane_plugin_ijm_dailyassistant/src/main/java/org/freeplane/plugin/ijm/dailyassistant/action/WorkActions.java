package org.freeplane.plugin.ijm.dailyassistant.action;

import java.time.Clock;
import java.util.Optional;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.LiveItem;
import org.freeplane.plugin.ijm.dailyassistant.model.NodeEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.PauseReasons;
import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;

public final class WorkActions {
	private final Board board;
	private final Clock clock;
	private final WorkSessions sessions;
	private final RecordFactory records;

	public WorkActions(Board board, Clock clock, RecordFactory records) {
		this.board = board;
		this.clock = clock;
		this.records = records;
		this.sessions = new WorkSessions(board, clock, records);
	}

	public void start(String nodeId) {
		begin(BoardAction.START, nodeId);
		if (board.liveItems().activeNodeId().isPresent())
			sessions.endActive();
		if (!board.liveItems().find(nodeId).isPresent())
			board.liveItems().add(new LiveItem(nodeId, false, false), Place.BOTTOM_LIST, 0);
		setStatus(nodeId, Status.IN_PROGRESS);
		sessions.begin(nodeId);
	}

	public void pause(String nodeId, String reason, String note) {
		begin(BoardAction.PAUSE, nodeId);
		sessions.pause(reason, note);
	}

	public void resume(String nodeId) {
		begin(BoardAction.RESUME, nodeId);
		sessions.resume();
	}

	public void stop(String nodeId) {
		begin(BoardAction.STOP, nodeId);
		sessions.endActive();
	}

	public void block(String nodeId) {
		begin(BoardAction.BLOCK, nodeId);
		setStatus(nodeId, Status.BLOCKED);
		sessions.endIfActive(nodeId);
	}

	public void unblock(String nodeId) {
		begin(BoardAction.UNBLOCK, nodeId);
		setStatus(nodeId, wasStarted(nodeId) ? Status.IN_PROGRESS : Status.TODO);
	}

	public void undetermine(String nodeId) {
		begin(BoardAction.UNDETERMINE, nodeId);
		setStatus(nodeId, Status.TBD);
		sessions.endIfActive(nodeId);
	}

	public void finish(String nodeId) {
		close(BoardAction.FINISH, nodeId, Status.DONE);
	}

	public void markIrrelevant(String nodeId) {
		close(BoardAction.MARK_IRRELEVANT, nodeId, Status.IRRELEVANT);
	}

	public void reopen(String nodeId) {
		begin(BoardAction.REOPEN, nodeId);
		Place place = reopenRecord(nodeId) ? Place.BOTTOM_LIST : Place.PENDING;
		setStatus(nodeId, Status.TODO);
		if (board.liveItems().find(nodeId).isPresent())
			board.liveItems().remove(nodeId);
		int index = place == Place.BOTTOM_LIST && board.liveItems().activeNodeId().isPresent() ? 1 : 0;
		board.liveItems().add(new LiveItem(nodeId, false, false), place, index);
	}

	private boolean reopenRecord(String nodeId) {
		Optional<WorkRecord> latest = board.records().latestOnTopList(nodeId).filter(record -> record.status() == Status.DONE);
		if (!latest.isPresent())
			return false;
		if (latest.get().hasSession()) {
			setStatus(nodeId, Status.IN_PROGRESS);
			board.records().restyleLatestOnTopList(nodeId,
					records.recordOf(nodeId, Status.IN_PROGRESS, board.nodeEntries().isUrgent(nodeId)));
			return true;
		}
		boolean onlyRecordOfItem = board.records().countOnTopList(nodeId) == 1;
		board.records().removeLatestOnTopList(nodeId);
		return !onlyRecordOfItem;
	}

	public void setTodo(String nodeId) {
		begin(BoardAction.SET_TODO, nodeId);
		setStatus(nodeId, Status.TODO);
	}

	public void setInformation(String nodeId) {
		begin(BoardAction.SET_INFORMATION, nodeId);
		setStatus(nodeId, Status.INFORMATION);
	}

	public void pauseForClosing() {
		if (!board.liveItems().isPaused() && board.liveItems().activeNodeId().isPresent())
			sessions.pause(PauseReasons.CLOSED, null);
	}

	private void close(BoardAction action, String nodeId, Status status) {
		begin(action, nodeId);
		setStatus(nodeId, status);
		if (board.liveItems().activeNodeId().filter(nodeId::equals).isPresent())
			sessions.endActive();
		else
			sessions.recordWithoutSession(nodeId);
		if (board.liveItems().placeOf(nodeId).isPresent())
			leavePlace(nodeId);
	}

	private void leavePlace(String nodeId) {
		if (board.nodeEntries().isUrgent(nodeId))
			board.liveItems().leavePlace(nodeId);
		else
			board.liveItems().remove(nodeId);
	}

	private boolean wasStarted(String nodeId) {
		return board.liveItems().find(nodeId).map(LiveItem::isStarted).orElseGet(() -> board.nodeEntries()
				.find(nodeId).flatMap(NodeEntry::statusBeforeBlock).filter(Status.IN_PROGRESS::equals).isPresent());
	}

	private void begin(BoardAction action, String nodeId) {
		Actions.begin(board, clock, action, nodeId);
	}

	private void setStatus(String nodeId, Status status) {
		board.nodeEntries().setStatus(nodeId, status);
	}
}

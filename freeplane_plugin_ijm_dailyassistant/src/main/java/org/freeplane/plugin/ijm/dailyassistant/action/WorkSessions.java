package org.freeplane.plugin.ijm.dailyassistant.action;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.NodeEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.SessionTimes;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;
import org.freeplane.plugin.ijm.dailyassistant.model.TimeLogEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;

final class WorkSessions {
	private final Board board;
	private final Clock clock;
	private final RecordFactory records;

	WorkSessions(Board board, Clock clock, RecordFactory records) {
		this.board = board;
		this.clock = clock;
		this.records = records;
	}

	void begin(String nodeId) {
		board.liveItems().activate(nodeId);
		board.addTimeLogEntry(TimeLogEntry.work(nodeId, clock.instant(), null));
	}

	void pause(String reason, String note) {
		String nodeId = activeNodeId();
		board.liveItems().pause();
		board.addTimeLogEntry(TimeLogEntry.pause(nodeId, clock.instant(), null, reason, note));
	}

	void resume() {
		board.endRunningPause(activeNodeId(), clock.instant());
		board.liveItems().resume();
	}

	void endActive() {
		String nodeId = activeNodeId();
		Instant now = clock.instant();
		Optional<SessionTimes.Session> session = SessionTimes.runningSession(board.timeLog(), nodeId, now);
		board.endRunningPause(nodeId, now);
		board.endRunningWork(nodeId, now);
		board.liveItems().deactivate();
		WorkRecord record = recordOf(nodeId);
		board.records().addToTopList(
				session.map(found -> record.withSession(found.start, found.workTime)).orElse(record));
	}

	void recordWithoutSession(String nodeId) {
		WorkRecord record = recordOf(nodeId);
		if (!board.records().restyleLatestOnTopList(nodeId, record))
			board.records().addToTopList(record.withoutSession());
	}

	void endIfActive(String nodeId) {
		if (board.liveItems().activeNodeId().filter(nodeId::equals).isPresent())
			endActive();
	}

	private WorkRecord recordOf(String nodeId) {
		Status status = board.nodeEntries().find(nodeId).flatMap(NodeEntry::status)
				.orElseThrow(() -> new IllegalStateException("work item without status: " + nodeId));
		return records.recordOf(nodeId, status, board.nodeEntries().isUrgent(nodeId));
	}

	private String activeNodeId() {
		return board.liveItems().activeNodeId().orElseThrow(() -> new IllegalStateException("no active item"));
	}
}

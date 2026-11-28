package org.freeplane.plugin.ijm.dailyassistant.action;

import java.time.Clock;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.NodeEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.PauseReason;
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

	void pause(PauseReason reason, String note) {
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
		board.endRunningPause(nodeId, clock.instant());
		board.endRunningWork(nodeId, clock.instant());
		board.liveItems().deactivate();
		board.records().addToTopList(recordOf(nodeId));
	}

	void recordWithoutSession(String nodeId) {
		board.records().addToTopList(recordOf(nodeId).withoutSession());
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

package org.freeplane.plugin.ijm.dailyassistant.action;

import java.time.Clock;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Predicate;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.LiveItem;
import org.freeplane.plugin.ijm.dailyassistant.model.NodeEntry;

public final class NodeRemoval {
	private final Board board;
	private final Clock clock;
	private final WorkSessions sessions;

	public NodeRemoval(Board board, Clock clock, RecordFactory records) {
		this.board = board;
		this.clock = clock;
		this.sessions = new WorkSessions(board, clock, records);
	}

	public void delete(String nodeId) {
		sessions.endIfActive(nodeId);
		board.forgetNode(nodeId);
	}

	public void forgetMissing(Predicate<String> exists) {
		Set<String> missing = new LinkedHashSet<>();
		board.nodeEntries().all().stream().map(NodeEntry::nodeId).forEach(missing::add);
		board.liveItems().all().stream().map(LiveItem::nodeId).forEach(missing::add);
		missing.addAll(board.bookmarks().all());
		missing.removeIf(exists);
		missing.forEach(this::forget);
	}

	private void forget(String nodeId) {
		board.endRunningPause(nodeId, clock.instant());
		board.endRunningWork(nodeId, clock.instant());
		board.forgetNode(nodeId);
	}
}

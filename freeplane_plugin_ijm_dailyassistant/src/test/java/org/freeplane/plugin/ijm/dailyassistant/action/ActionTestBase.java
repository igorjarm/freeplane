package org.freeplane.plugin.ijm.dailyassistant.action;

import java.time.Duration;
import java.util.Collections;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.LiveItems;
import org.freeplane.plugin.ijm.dailyassistant.model.MutableClock;
import org.freeplane.plugin.ijm.dailyassistant.model.NodeEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;

public class ActionTestBase {
	final MutableClock clock = new MutableClock("2026-11-27T10:00:00Z");
	final Board board = new Board(clock);
	final LiveItems items = board.liveItems();
	final RecordFactory recordFactory = (nodeId, status, urgent) -> new WorkRecord(nodeId, nodeId, status, urgent,
			Collections.emptyList(), null, null);
	final WorkActions work = new WorkActions(board, clock, recordFactory);
	final BoardActions actions = new BoardActions(board, clock);
	final NewDay newDay = new NewDay(board, clock, recordFactory);
	final Availability availability = new Availability(board);

	void pending(String... nodeIds) {
		for (String nodeId : nodeIds)
			actions.create(nodeId, CreateTarget.PENDING);
	}

	void urgent(String nodeId) {
		actions.create(nodeId, CreateTarget.URGENT);
	}

	void moveBack(String nodeId) {
		work.stop(nodeId);
		actions.move(nodeId, Place.PENDING, 0);
	}

	void hours(int hours) {
		clock.advance(Duration.ofHours(hours));
	}

	Status status(String nodeId) {
		return board.nodeEntries().find(nodeId).flatMap(NodeEntry::status).get();
	}
}

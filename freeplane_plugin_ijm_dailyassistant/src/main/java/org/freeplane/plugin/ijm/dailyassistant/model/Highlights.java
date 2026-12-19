package org.freeplane.plugin.ijm.dailyassistant.model;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public final class Highlights {
	private static final Highlights NONE = new Highlights(new HashSet<>());

	private final Set<String> nodeIds;

	private Highlights(Set<String> nodeIds) {
		this.nodeIds = nodeIds;
	}

	public static Highlights none() {
		return NONE;
	}

	public static Highlights of(Board board) {
		Set<String> nodeIds = new HashSet<>();
		board.liveItems().all().forEach(item -> nodeIds.add(item.nodeId()));
		Records records = board.records();
		records.topList().forEach(record -> nodeIds.add(record.nodeId()));
		for (LocalDate date : records.historyDates())
			records.historyOf(date).forEach(record -> nodeIds.add(record.nodeId()));
		return new Highlights(nodeIds);
	}

	public boolean contains(String nodeId) {
		return nodeId != null && nodeIds.contains(nodeId);
	}

	public int size() {
		return nodeIds.size();
	}
}

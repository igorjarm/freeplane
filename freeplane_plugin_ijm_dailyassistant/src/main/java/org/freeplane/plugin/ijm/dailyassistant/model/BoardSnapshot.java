package org.freeplane.plugin.ijm.dailyassistant.model;

import java.time.LocalDate;
import java.util.List;

public final class BoardSnapshot {
	final List<NodeEntry> nodeEntries;
	final LiveItems liveItems;
	final Records records;
	final CompletedNodes completedNodes;
	final List<TimeLogEntry> timeLog;
	final LocalDate lastActionDate;

	BoardSnapshot(List<NodeEntry> nodeEntries, LiveItems liveItems, Records records, CompletedNodes completedNodes,
			List<TimeLogEntry> timeLog, LocalDate lastActionDate) {
		this.nodeEntries = nodeEntries;
		this.liveItems = liveItems;
		this.records = records;
		this.completedNodes = completedNodes;
		this.timeLog = timeLog;
		this.lastActionDate = lastActionDate;
	}
}

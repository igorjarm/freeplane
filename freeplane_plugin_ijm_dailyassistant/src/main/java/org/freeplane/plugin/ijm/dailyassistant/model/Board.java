package org.freeplane.plugin.ijm.dailyassistant.model;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class Board {
	private final NodeEntries nodeEntries;
	private final LiveItems liveItems;
	private final Records records = new Records();
	private final List<TimeLogEntry> timeLog = new ArrayList<>();
	private final ViewState viewState;
	private LocalDate lastActionDate;

	public Board(Clock clock) {
		nodeEntries = new NodeEntries(clock);
		liveItems = new LiveItems(nodeEntries);
		viewState = new ViewState(LocalDate.now(clock));
	}

	public NodeEntries nodeEntries() {
		return nodeEntries;
	}

	public LiveItems liveItems() {
		return liveItems;
	}

	public Records records() {
		return records;
	}

	public ViewState viewState() {
		return viewState;
	}

	public List<TimeLogEntry> timeLog() {
		return Collections.unmodifiableList(new ArrayList<>(timeLog));
	}

	public void addTimeLogEntry(TimeLogEntry entry) {
		timeLog.add(Objects.requireNonNull(entry));
	}

	public void endRunningWork(String nodeId, Instant end) {
		endRunning(nodeId, false, end);
	}

	public void endRunningPause(String nodeId, Instant end) {
		endRunning(nodeId, true, end);
	}

	private void endRunning(String nodeId, boolean pause, Instant end) {
		timeLog.replaceAll(entry -> entry.nodeId().equals(nodeId) && entry.isPause() == pause
				&& !entry.end().isPresent() ? entry.endedAt(end) : entry);
	}

	public Optional<LocalDate> lastActionDate() {
		return Optional.ofNullable(lastActionDate);
	}

	public void setLastActionDate(LocalDate date) {
		lastActionDate = date;
	}

	public void unmarkUrgent(String nodeId) {
		if (liveItems.find(nodeId).isPresent() && !liveItems.placeOf(nodeId).isPresent())
			throw new IllegalStateException("the item would be left without a place: " + nodeId);
		nodeEntries.unmarkUrgent(nodeId);
	}
}

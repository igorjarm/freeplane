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
	private final CompletedNodes completedNodes = new CompletedNodes();
	private final Bookmarks bookmarks = new Bookmarks();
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

	public CompletedNodes completedNodes() {
		return completedNodes;
	}

	public Bookmarks bookmarks() {
		return bookmarks;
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

	public BoardSnapshot snapshot() {
		LiveItems itemsCopy = new LiveItems(nodeEntries);
		itemsCopy.replaceWith(liveItems);
		Records recordsCopy = new Records();
		recordsCopy.replaceWith(records);
		CompletedNodes completedCopy = new CompletedNodes();
		completedCopy.replaceWith(completedNodes);
		Bookmarks bookmarksCopy = new Bookmarks();
		bookmarksCopy.replaceWith(bookmarks);
		return new BoardSnapshot(nodeEntries.all(), itemsCopy, recordsCopy, completedCopy, bookmarksCopy, timeLog(),
				lastActionDate);
	}

	public void restore(BoardSnapshot snapshot) {
		nodeEntries.replaceAll(snapshot.nodeEntries);
		liveItems.replaceWith(snapshot.liveItems);
		records.replaceWith(snapshot.records);
		completedNodes.replaceWith(snapshot.completedNodes);
		bookmarks.replaceWith(snapshot.bookmarks);
		timeLog.clear();
		timeLog.addAll(snapshot.timeLog);
		lastActionDate = snapshot.lastActionDate;
	}

	public void forgetNode(String nodeId) {
		if (liveItems.activeNodeId().filter(nodeId::equals).isPresent())
			liveItems.deactivate();
		if (liveItems.find(nodeId).isPresent())
			liveItems.remove(nodeId);
		nodeEntries.remove(nodeId);
		completedNodes.remove(nodeId);
		bookmarks.remove(nodeId);
	}

	public void unmarkUrgent(String nodeId) {
		if (liveItems.find(nodeId).isPresent() && !liveItems.placeOf(nodeId).isPresent())
			throw new IllegalStateException("the item would be left without a place: " + nodeId);
		nodeEntries.unmarkUrgent(nodeId);
	}
}

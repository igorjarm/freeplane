package org.freeplane.plugin.ijm.dailyassistant.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

public final class Records {
	private final List<WorkRecord> topList = new ArrayList<>();
	private final NavigableMap<LocalDate, List<WorkRecord>> history = new TreeMap<>();

	Records() {
	}

	public List<WorkRecord> topList() {
		return Collections.unmodifiableList(new ArrayList<>(topList));
	}

	public List<LocalDate> historyDates() {
		return new ArrayList<>(history.keySet());
	}

	public List<WorkRecord> historyOf(LocalDate date) {
		return Collections.unmodifiableList(new ArrayList<>(history.getOrDefault(date, Collections.emptyList())));
	}

	public void addToTopList(WorkRecord record) {
		topList.add(Objects.requireNonNull(record));
	}

	public Optional<WorkRecord> latestOnTopList(String nodeId) {
		int index = latestIndex(nodeId);
		return index < 0 ? Optional.empty() : Optional.of(topList.get(index));
	}

	public int countOnTopList(String nodeId) {
		return (int) topList.stream().filter(record -> record.nodeId().equals(nodeId)).count();
	}

	public boolean restyleLatestOnTopList(String nodeId, WorkRecord fresh) {
		int index = latestIndex(nodeId);
		if (index < 0)
			return false;
		topList.set(index, topList.get(index).withLookOf(fresh));
		return true;
	}

	public void removeLatestOnTopList(String nodeId) {
		int index = latestIndex(nodeId);
		if (index >= 0)
			topList.remove(index);
	}

	private int latestIndex(String nodeId) {
		for (int i = topList.size() - 1; i >= 0; i--)
			if (topList.get(i).nodeId().equals(nodeId))
				return i;
		return -1;
	}

	public void addToHistory(LocalDate date, WorkRecord record) {
		Objects.requireNonNull(record);
		history.computeIfAbsent(Objects.requireNonNull(date), key -> new ArrayList<>()).add(record);
	}

	void replaceWith(Records other) {
		topList.clear();
		topList.addAll(other.topList);
		history.clear();
		other.history.forEach((date, records) -> history.put(date, new ArrayList<>(records)));
	}

	public void renameHistoryDate(LocalDate from, LocalDate to) {
		if (!history.containsKey(from))
			throw new IllegalArgumentException("no history for " + from);
		if (history.containsKey(to))
			throw new IllegalArgumentException("history already has " + to);
		history.put(to, history.remove(from));
	}

	public void moveTopListToHistory(LocalDate date) {
		topList.forEach(record -> addToHistory(date, record));
		topList.clear();
	}
}

package org.freeplane.plugin.ijm.dailyassistant.model;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public final class TimeLogEntry {
	private final String nodeId;
	private final Instant start;
	private final Instant end;
	private final PauseReason pauseReason;
	private final String pauseNote;

	private TimeLogEntry(String nodeId, Instant start, Instant end, PauseReason pauseReason, String pauseNote) {
		this.nodeId = Objects.requireNonNull(nodeId);
		this.start = Objects.requireNonNull(start);
		if (end != null && end.isBefore(start))
			throw new IllegalArgumentException("end before start: " + nodeId);
		this.end = end;
		this.pauseReason = pauseReason;
		this.pauseNote = pauseNote;
	}

	public static TimeLogEntry work(String nodeId, Instant start, Instant end) {
		return new TimeLogEntry(nodeId, start, end, null, null);
	}

	public static TimeLogEntry pause(String nodeId, Instant start, Instant end, PauseReason reason, String note) {
		return new TimeLogEntry(nodeId, start, end, Objects.requireNonNull(reason), note);
	}

	TimeLogEntry endedAt(Instant newEnd) {
		Instant notBeforeStart = newEnd.isBefore(start) ? start : newEnd;
		return new TimeLogEntry(nodeId, start, notBeforeStart, pauseReason, pauseNote);
	}

	public boolean isPause() {
		return pauseReason != null;
	}

	public String nodeId() {
		return nodeId;
	}

	public Instant start() {
		return start;
	}

	public Optional<Instant> end() {
		return Optional.ofNullable(end);
	}

	public Optional<PauseReason> pauseReason() {
		return Optional.ofNullable(pauseReason);
	}

	public Optional<String> pauseNote() {
		return Optional.ofNullable(pauseNote);
	}
}

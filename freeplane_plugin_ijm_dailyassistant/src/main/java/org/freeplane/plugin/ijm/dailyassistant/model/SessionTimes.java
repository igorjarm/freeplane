package org.freeplane.plugin.ijm.dailyassistant.model;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public final class SessionTimes {
	public static final class Session {
		public final Instant start;
		public final Duration workTime;

		public Session(Instant start, Duration workTime) {
			this.start = start;
			this.workTime = workTime;
		}
	}

	private SessionTimes() {
	}

	public static Optional<Session> runningSession(List<TimeLogEntry> log, String nodeId, Instant now) {
		Optional<TimeLogEntry> work = Optional.empty();
		for (TimeLogEntry entry : log)
			if (entry.nodeId().equals(nodeId) && !entry.isPause() && !entry.end().isPresent())
				work = Optional.of(entry);
		if (!work.isPresent())
			return Optional.empty();
		Instant start = work.get().start();
		Duration paused = Duration.ZERO;
		for (TimeLogEntry entry : log)
			if (entry.nodeId().equals(nodeId) && entry.isPause() && !entry.start().isBefore(start))
				paused = paused.plus(Duration.between(entry.start(), entry.end().orElse(now)));
		Duration worked = Duration.between(start, now).minus(paused);
		return Optional.of(new Session(start, worked.isNegative() ? Duration.ZERO : worked));
	}
}

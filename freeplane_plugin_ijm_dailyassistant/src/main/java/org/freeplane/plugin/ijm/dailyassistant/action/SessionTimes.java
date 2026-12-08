package org.freeplane.plugin.ijm.dailyassistant.action;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.freeplane.plugin.ijm.dailyassistant.model.TimeLogEntry;

final class SessionTimes {
	static final class Session {
		final Instant start;
		final Duration workTime;

		Session(Instant start, Duration workTime) {
			this.start = start;
			this.workTime = workTime;
		}
	}

	private SessionTimes() {
	}

	static Optional<Session> runningSession(List<TimeLogEntry> log, String nodeId, Instant now) {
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

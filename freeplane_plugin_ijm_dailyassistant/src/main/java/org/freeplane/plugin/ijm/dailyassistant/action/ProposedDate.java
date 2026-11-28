package org.freeplane.plugin.ijm.dailyassistant.action;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.TimeLogEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;

final class ProposedDate {
	private final Board board;
	private final Instant now;
	private final ZoneId zone;
	private final NavigableMap<LocalDate, Duration> workPerDay = new TreeMap<>();

	ProposedDate(Board board, Clock clock) {
		this.board = board;
		this.now = clock.instant();
		this.zone = clock.getZone();
	}

	LocalDate date() {
		sessionsBehindTopList().forEach(this::addWorkOf);
		return workPerDay.entrySet().stream()
				.reduce((best, next) -> next.getValue().compareTo(best.getValue()) >= 0 ? next : best)
				.map(Map.Entry::getKey)
				.orElseGet(() -> dayOf(now));
	}

	private List<TimeLogEntry> sessionsBehindTopList() {
		List<TimeLogEntry> unmatched = new ArrayList<>(board.timeLog());
		unmatched.removeIf(TimeLogEntry::isPause);
		List<TimeLogEntry> sessions = new ArrayList<>();
		unmatched.stream()
				.filter(session -> !session.end().isPresent())
				.filter(session -> board.liveItems().activeNodeId().filter(session.nodeId()::equals).isPresent())
				.forEach(sessions::add);
		unmatched.removeIf(session -> !session.end().isPresent());
		for (WorkRecord record : board.records().topList()) {
			if (!record.hasSession())
				continue;
			for (int index = unmatched.size() - 1; index >= 0; index--) {
				if (unmatched.get(index).nodeId().equals(record.nodeId())) {
					sessions.add(unmatched.remove(index));
					break;
				}
			}
		}
		return sessions;
	}

	private void addWorkOf(TimeLogEntry session) {
		Instant from = session.start();
		Instant to = session.end().orElse(now);
		addPerDay(from, to, false);
		board.timeLog().stream()
				.filter(TimeLogEntry::isPause)
				.filter(pause -> pause.nodeId().equals(session.nodeId()))
				.forEach(pause -> addPerDay(later(from, pause.start()), earlier(to, pause.end().orElse(now)), true));
	}

	private void addPerDay(Instant from, Instant to, boolean paused) {
		Instant start = from;
		while (start.isBefore(to)) {
			LocalDate day = dayOf(start);
			Instant end = earlier(to, day.plusDays(1).atStartOfDay(zone).toInstant());
			Duration duration = Duration.between(start, end);
			workPerDay.merge(day, paused ? duration.negated() : duration, Duration::plus);
			start = end;
		}
	}

	private LocalDate dayOf(Instant instant) {
		return instant.atZone(zone).toLocalDate();
	}

	private static Instant earlier(Instant first, Instant second) {
		return first.isBefore(second) ? first : second;
	}

	private static Instant later(Instant first, Instant second) {
		return first.isAfter(second) ? first : second;
	}
}

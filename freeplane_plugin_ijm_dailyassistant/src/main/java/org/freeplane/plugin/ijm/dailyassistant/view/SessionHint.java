package org.freeplane.plugin.ijm.dailyassistant.view;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Optional;

import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;

public final class SessionHint {
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
	private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
	private static final SessionHint NO_SESSION = new SessionHint(null);

	private final String line;

	private SessionHint(String line) {
		this.line = line;
	}

	public static Optional<SessionHint> of(WorkRecord record, LocalDate filedUnder, ZoneId zone) {
		if (!record.hasSession())
			return Optional.of(NO_SESSION);
		if (!record.sessionStart().isPresent() || !record.workTime().isPresent())
			return Optional.empty();
		java.time.ZonedDateTime start = record.sessionStart().get().atZone(zone);
		DateTimeFormatter format = start.toLocalDate().equals(filedUnder) ? TIME : DATE_TIME;
		return Optional.of(new SessionHint(start.format(format) + " : " + DurationText.of(record.workTime().get())));
	}

	public boolean isNoSession() {
		return line == null;
	}

	public String line() {
		return line;
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof SessionHint && Objects.equals(line, ((SessionHint) other).line);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(line);
	}
}

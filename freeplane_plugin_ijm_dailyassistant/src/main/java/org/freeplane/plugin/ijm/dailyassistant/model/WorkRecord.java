package org.freeplane.plugin.ijm.dailyassistant.model;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class WorkRecord {
	private final String nodeId;
	private final String title;
	private final Status status;
	private final boolean urgent;
	private final List<String> icons;
	private final String backgroundColor;
	private final String textColor;
	private final boolean hasSession;
	private final Instant sessionStart;
	private final Duration workTime;

	public WorkRecord(String nodeId, String title, Status status, boolean urgent, List<String> icons,
			String backgroundColor, String textColor) {
		this(nodeId, title, status, urgent, icons, backgroundColor, textColor, true, null, null);
	}

	private WorkRecord(String nodeId, String title, Status status, boolean urgent, List<String> icons,
			String backgroundColor, String textColor, boolean hasSession, Instant sessionStart, Duration workTime) {
		this.nodeId = Objects.requireNonNull(nodeId);
		this.title = Objects.requireNonNull(title);
		this.status = Objects.requireNonNull(status);
		this.urgent = urgent;
		this.icons = Collections.unmodifiableList(new ArrayList<>(icons));
		this.backgroundColor = backgroundColor;
		this.textColor = textColor;
		this.hasSession = hasSession;
		this.sessionStart = sessionStart;
		this.workTime = workTime;
	}

	public WorkRecord withoutSession() {
		return new WorkRecord(nodeId, title, status, urgent, icons, backgroundColor, textColor, false, null, null);
	}

	public WorkRecord withLookOf(WorkRecord fresh) {
		return new WorkRecord(nodeId, title, fresh.status, urgent, fresh.icons, fresh.backgroundColor,
				fresh.textColor, hasSession, sessionStart, workTime);
	}

	public WorkRecord withSession(Instant start, Duration work) {
		return new WorkRecord(nodeId, title, status, urgent, icons, backgroundColor, textColor, true,
				Objects.requireNonNull(start), Objects.requireNonNull(work));
	}

	public Optional<Instant> sessionStart() {
		return Optional.ofNullable(sessionStart);
	}

	public Optional<Duration> workTime() {
		return Optional.ofNullable(workTime);
	}

	public boolean hasSession() {
		return hasSession;
	}

	public String nodeId() {
		return nodeId;
	}

	public String title() {
		return title;
	}

	public Status status() {
		return status;
	}

	public boolean isUrgent() {
		return urgent;
	}

	public List<String> icons() {
		return icons;
	}

	public Optional<String> backgroundColor() {
		return Optional.ofNullable(backgroundColor);
	}

	public Optional<String> textColor() {
		return Optional.ofNullable(textColor);
	}
}

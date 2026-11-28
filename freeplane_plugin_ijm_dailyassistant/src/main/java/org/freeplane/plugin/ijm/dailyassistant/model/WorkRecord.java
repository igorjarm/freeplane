package org.freeplane.plugin.ijm.dailyassistant.model;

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

	public WorkRecord(String nodeId, String title, Status status, boolean urgent, List<String> icons,
			String backgroundColor, String textColor) {
		this(nodeId, title, status, urgent, icons, backgroundColor, textColor, true);
	}

	private WorkRecord(String nodeId, String title, Status status, boolean urgent, List<String> icons,
			String backgroundColor, String textColor, boolean hasSession) {
		this.nodeId = Objects.requireNonNull(nodeId);
		this.title = Objects.requireNonNull(title);
		this.status = Objects.requireNonNull(status);
		this.urgent = urgent;
		this.icons = Collections.unmodifiableList(new ArrayList<>(icons));
		this.backgroundColor = backgroundColor;
		this.textColor = textColor;
		this.hasSession = hasSession;
	}

	public WorkRecord withoutSession() {
		return new WorkRecord(nodeId, title, status, urgent, icons, backgroundColor, textColor, false);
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

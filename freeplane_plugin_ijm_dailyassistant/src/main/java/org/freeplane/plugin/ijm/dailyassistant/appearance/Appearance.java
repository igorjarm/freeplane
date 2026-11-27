package org.freeplane.plugin.ijm.dailyassistant.appearance;

import java.util.Optional;

import org.freeplane.plugin.ijm.dailyassistant.model.NodeEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;

public final class Appearance {
	public static final String BLOCKED_ICON = "stop-sign";

	private static final String BLACK = "#000000";
	private static final String WHITE = "#ffffff";

	private final String backgroundColor;
	private final String textColor;
	private final boolean blocked;

	private Appearance(String backgroundColor, String textColor, boolean blocked) {
		this.backgroundColor = backgroundColor;
		this.textColor = textColor;
		this.blocked = blocked;
	}

	public static Optional<Appearance> of(NodeEntry entry) {
		return entry.status().map(status -> of(status, entry.statusBeforeBlock().orElse(null), entry.isUrgent()));
	}

	private static Appearance of(Status status, Status statusBeforeBlock, boolean urgent) {
		boolean blocked = status == Status.BLOCKED;
		Status colored = blocked ? statusBeforeBlock : status;
		if (colored == null)
			return new Appearance(null, null, blocked);
		switch (colored) {
		case TODO:
			return new Appearance(urgent ? "#ff0000" : "#ffcccc", BLACK, blocked);
		case IN_PROGRESS:
			return new Appearance(urgent ? "#ffff00" : "#ffffaa", BLACK, blocked);
		case DONE:
			return urgent ? new Appearance("#00ff00", BLACK, blocked) : new Appearance("#ccffcc", "#aaaaaa", blocked);
		case TBD:
			return new Appearance(urgent ? "#ff00ff" : "#e0c2ff", BLACK, blocked);
		case IRRELEVANT:
			return new Appearance("#ececec", "#bfbfbf", blocked);
		case INFORMATION:
			return urgent ? new Appearance("#0000ff", WHITE, blocked) : new Appearance("#c0e2ff", BLACK, blocked);
		default:
			throw new IllegalArgumentException("no color for status " + colored);
		}
	}

	public Optional<String> backgroundColor() {
		return Optional.ofNullable(backgroundColor);
	}

	public Optional<String> textColor() {
		return Optional.ofNullable(textColor);
	}

	public boolean isBlocked() {
		return blocked;
	}
}

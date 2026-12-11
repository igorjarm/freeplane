package org.freeplane.plugin.ijm.dailyassistant.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

public final class ItemView {
	private final String nodeId;
	private final String title;
	private final List<String> icons;
	private final String backgroundColor;
	private final String textColor;
	private final boolean active;
	private final SessionHint hint;
	private final Supplier<Optional<SessionHint>> runningHint;

	public ItemView(String nodeId, String title, List<String> icons, String backgroundColor, String textColor,
			boolean active) {
		this(nodeId, title, icons, backgroundColor, textColor, active, null);
	}

	public ItemView(String nodeId, String title, List<String> icons, String backgroundColor, String textColor,
			boolean active, SessionHint hint) {
		this(nodeId, title, icons, backgroundColor, textColor, active, hint, null);
	}

	private ItemView(String nodeId, String title, List<String> icons, String backgroundColor, String textColor,
			boolean active, SessionHint hint, Supplier<Optional<SessionHint>> runningHint) {
		this.nodeId = Objects.requireNonNull(nodeId);
		this.title = Objects.requireNonNull(title);
		this.icons = Collections.unmodifiableList(new ArrayList<>(icons));
		this.backgroundColor = backgroundColor;
		this.textColor = textColor;
		this.active = active;
		this.hint = hint;
		this.runningHint = runningHint;
	}

	public String nodeId() {
		return nodeId;
	}

	public String title() {
		return title;
	}

	public List<String> icons() {
		return icons;
	}

	public String backgroundColor() {
		return backgroundColor;
	}

	public String textColor() {
		return textColor;
	}

	public Optional<SessionHint> hint() {
		return Optional.ofNullable(hint);
	}

	public Optional<SessionHint> currentHint() {
		if (runningHint != null)
			return runningHint.get();
		return hint();
	}

	public boolean isActive() {
		return active;
	}

	ItemView asActive(Supplier<Optional<SessionHint>> running) {
		return new ItemView(nodeId, title, icons, backgroundColor, textColor, true, hint, running);
	}

	@Override
	public boolean equals(Object other) {
		if (!(other instanceof ItemView))
			return false;
		ItemView item = (ItemView) other;
		return active == item.active && nodeId.equals(item.nodeId) && title.equals(item.title)
				&& icons.equals(item.icons) && Objects.equals(backgroundColor, item.backgroundColor)
				&& Objects.equals(textColor, item.textColor) && Objects.equals(hint, item.hint);
	}

	@Override
	public int hashCode() {
		return Objects.hash(nodeId, title, icons, backgroundColor, textColor, active, hint);
	}
}

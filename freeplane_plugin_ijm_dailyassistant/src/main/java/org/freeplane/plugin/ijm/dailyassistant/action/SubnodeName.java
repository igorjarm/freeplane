package org.freeplane.plugin.ijm.dailyassistant.action;

import java.util.Optional;

public final class SubnodeName {
	private SubnodeName() {
	}

	public static boolean isValid(String input) {
		return of(input).isPresent();
	}

	public static Optional<String> of(String input) {
		if (input == null)
			return Optional.empty();
		String trimmed = input.trim();
		return trimmed.isEmpty() ? Optional.empty() : Optional.of(trimmed);
	}
}

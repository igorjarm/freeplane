package org.freeplane.plugin.ijm.dailyassistant.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class PauseReasons {
	public static final String CLOSED = "Closed";
	public static final List<String> DEFAULTS = Collections.unmodifiableList(Arrays.asList("Lunch", "Break",
			"Meeting", "Call", "Interruption", "Private", "End of day", "Other"));

	private PauseReasons() {
	}

	public static List<String> parse(List<String> lines) {
		List<String> reasons = new ArrayList<>();
		for (String line : lines) {
			String reason = line.trim();
			if (!reason.isEmpty() && !reason.startsWith("#") && !reasons.contains(reason))
				reasons.add(reason);
		}
		return reasons.isEmpty() ? DEFAULTS : Collections.unmodifiableList(reasons);
	}

	public static String preselected(List<String> reasons, String last) {
		return last != null && reasons.contains(last) ? last : reasons.get(0);
	}
}

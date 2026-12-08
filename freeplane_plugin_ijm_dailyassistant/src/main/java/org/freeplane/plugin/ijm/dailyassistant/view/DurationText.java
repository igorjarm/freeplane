package org.freeplane.plugin.ijm.dailyassistant.view;

import java.time.Duration;

public final class DurationText {
	private DurationText() {
	}

	public static String of(Duration duration) {
		long total = Math.max(0, duration.getSeconds());
		long days = total / 86400;
		long hours = total % 86400 / 3600;
		long minutes = total % 3600 / 60;
		long seconds = total % 60;
		if (days > 0)
			return days + "d " + hours + "h " + minutes + "m " + seconds + "s";
		if (hours > 0)
			return hours + "h " + minutes + "m " + seconds + "s";
		if (minutes > 0)
			return minutes + "m " + seconds + "s";
		return seconds + "s";
	}
}

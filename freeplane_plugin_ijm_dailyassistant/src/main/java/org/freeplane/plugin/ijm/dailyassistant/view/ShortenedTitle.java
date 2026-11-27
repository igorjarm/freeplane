package org.freeplane.plugin.ijm.dailyassistant.view;

import java.util.function.ToIntFunction;

public final class ShortenedTitle {
	private static final String ELLIPSIS = "\u2026";

	private ShortenedTitle() {
	}

	public static String fromLeft(String title, int availableWidth, ToIntFunction<String> width) {
		if (width.applyAsInt(title) <= availableWidth)
			return title;
		int start = 1;
		while (start < title.length() - 1 && width.applyAsInt(ELLIPSIS + title.substring(start)) > availableWidth)
			start++;
		return ELLIPSIS + title.substring(start);
	}
}

package org.freeplane.plugin.ijm.dailyassistant.view;

import java.util.function.ToIntFunction;

public final class HeaderTitle {
	private static final String SEPARATOR = " - ";

	private HeaderTitle() {
	}

	public static String of(String name, String detail, int availableWidth, ToIntFunction<String> width) {
		if (detail == null || detail.isEmpty())
			return name;
		String prefix = name + SEPARATOR;
		return prefix + ShortenedTitle.fromLeft(detail, availableWidth - width.applyAsInt(prefix), width);
	}
}

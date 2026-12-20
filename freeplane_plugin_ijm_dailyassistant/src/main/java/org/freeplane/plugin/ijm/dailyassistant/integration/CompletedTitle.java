package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.util.regex.Pattern;

final class CompletedTitle {
	static final String LEGACY = ">>> COMPLETED <<<";

	private static final Pattern CONTAINER_TITLE = Pattern.compile(">>> COMPLETED( : \\d+)? <<<");
	private static final Pattern DATE_TITLE = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");

	private CompletedTitle() {
	}

	static String of(int count) {
		return ">>> COMPLETED : " + count + " <<<";
	}

	static boolean isContainerTitle(String title) {
		return CONTAINER_TITLE.matcher(title).matches();
	}

	static boolean isDateTitle(String title) {
		return DATE_TITLE.matcher(title).matches();
	}
}

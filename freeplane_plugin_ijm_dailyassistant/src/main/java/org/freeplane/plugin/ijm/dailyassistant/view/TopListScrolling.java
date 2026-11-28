package org.freeplane.plugin.ijm.dailyassistant.view;

import java.util.List;

public final class TopListScrolling {
	private static final int VISIBLE_ROWS = 5;

	private TopListScrolling() {
	}

	public static int height(List<Integer> rowHeights) {
		return rowHeights.stream()
				.skip(Math.max(0, rowHeights.size() - VISIBLE_ROWS))
				.mapToInt(Integer::intValue)
				.sum();
	}

	public static boolean showsNewest(boolean boardOpened, int previousCount, int count) {
		return boardOpened || count > previousCount;
	}

	public static boolean canScroll(double wheelRotation, int value, int extent, int maximum) {
		return wheelRotation < 0 ? value > 0 : value + extent < maximum;
	}
}

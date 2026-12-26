package org.freeplane.plugin.ijm.dailyassistant.view;

import java.util.ArrayList;
import java.util.List;

public final class DropRules {
	public enum Effect {
		MOVE, CREATE, SELECT, REJECT, BOOKMARK, REORDER_BOOKMARK
	}

	private DropRules() {
	}

	public static Effect forItem(Area source, Area target, boolean movable) {
		if (source == Area.BOOKMARKS)
			return target == Area.BOOKMARKS ? Effect.REORDER_BOOKMARK : Effect.REJECT;
		return isMovableArea(source) && isPlanningArea(target) && movable ? Effect.MOVE : Effect.REJECT;
	}

	public static Effect forNode(Area target, boolean hasLiveItem, boolean hasBookmark) {
		if (target == Area.BOOKMARKS)
			return hasBookmark ? Effect.SELECT : Effect.BOOKMARK;
		return forNode(target, hasLiveItem);
	}

	public static Effect forNode(Area target, boolean hasLiveItem) {
		if (!isPlanningArea(target) && target != Area.URGENT)
			return Effect.REJECT;
		return hasLiveItem ? Effect.SELECT : Effect.CREATE;
	}

	private static boolean isMovableArea(Area area) {
		return area == Area.EXECUTION || isPlanningArea(area);
	}

	private static boolean isPlanningArea(Area area) {
		return area == Area.PENDING || area == Area.RECURRING || area == Area.BACKLOG;
	}

	public static int insertionIndex(List<String> list, List<String> shown, int shownIndex, String droppedNodeId) {
		List<String> others = new ArrayList<>(list);
		others.remove(droppedNodeId);
		for (int i = Math.max(0, shownIndex); i < shown.size(); i++) {
			int index = others.indexOf(shown.get(i));
			if (index >= 0)
				return index;
		}
		return others.size();
	}
}

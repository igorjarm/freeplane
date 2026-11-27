package org.freeplane.plugin.ijm.dailyassistant.view;

import java.util.ArrayList;
import java.util.List;

public final class DropRules {
	public enum Effect {
		MOVE, CREATE, SELECT, REJECT
	}

	private DropRules() {
	}

	public static Effect forItem(Area source, Area target, boolean movable) {
		boolean fromMovableArea = source == Area.EXECUTION || source == Area.PENDING || source == Area.BACKLOG;
		boolean toPlanningArea = target == Area.PENDING || target == Area.BACKLOG;
		return fromMovableArea && toPlanningArea && movable ? Effect.MOVE : Effect.REJECT;
	}

	public static Effect forNode(Area target, boolean hasLiveItem) {
		if (target != Area.PENDING && target != Area.BACKLOG && target != Area.URGENT)
			return Effect.REJECT;
		return hasLiveItem ? Effect.SELECT : Effect.CREATE;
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

package org.freeplane.plugin.ijm.dailyassistant.view;

import java.util.List;
import java.util.Optional;

public final class Selection {
	private Selection() {
	}

	public static Optional<ItemRef> follow(ItemRef selected, BoardView view) {
		if (selected.area() == Area.HISTORY)
			return Optional.empty();
		if (selected.area() == Area.TOP_LIST)
			return Optional.of(selected).filter(ref -> ref.position() < view.topList().size()
					&& view.topList().get(ref.position()).nodeId().equals(ref.nodeId()));
		if (contains(view, selected.area(), selected.nodeId()))
			return Optional.of(selected);
		if (selected.area() == Area.BOOKMARKS)
			return Optional.empty();
		return liveItem(view, selected.nodeId());
	}

	public static Optional<ItemRef> liveItem(BoardView view, String nodeId) {
		for (Area area : new Area[] { Area.EXECUTION, Area.PENDING, Area.RECURRING, Area.BACKLOG, Area.URGENT })
			if (contains(view, area, nodeId))
				return Optional.of(ItemRef.live(area, nodeId));
		return Optional.empty();
	}

	private static boolean contains(BoardView view, Area area, String nodeId) {
		return items(view, area).stream().anyMatch(item -> item.nodeId().equals(nodeId));
	}

	private static List<ItemView> items(BoardView view, Area area) {
		switch (area) {
		case EXECUTION:
			return view.bottomList();
		case PENDING:
			return view.pending();
		case RECURRING:
			return view.recurring();
		case BACKLOG:
			return view.backlog();
		case URGENT:
			return view.urgent();
		case BOOKMARKS:
			return view.bookmarks();
		default:
			throw new IllegalArgumentException("not an area of live items: " + area);
		}
	}
}

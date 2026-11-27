package org.freeplane.plugin.ijm.dailyassistant.view;

import java.util.Objects;

public final class ItemRef {
	private final Area area;
	private final String nodeId;
	private final int position;

	private ItemRef(Area area, String nodeId, int position) {
		this.area = Objects.requireNonNull(area);
		this.nodeId = Objects.requireNonNull(nodeId);
		this.position = position;
	}

	public static ItemRef live(Area area, String nodeId) {
		return new ItemRef(area, nodeId, 0);
	}

	public static ItemRef record(Area area, String nodeId, int position) {
		return new ItemRef(area, nodeId, position);
	}

	public Area area() {
		return area;
	}

	public String nodeId() {
		return nodeId;
	}

	public int position() {
		return position;
	}

	public boolean isRecord() {
		return area == Area.TOP_LIST || area == Area.HISTORY;
	}

	@Override
	public boolean equals(Object other) {
		if (!(other instanceof ItemRef))
			return false;
		ItemRef ref = (ItemRef) other;
		return area == ref.area && position == ref.position && nodeId.equals(ref.nodeId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(area, nodeId, position);
	}

	@Override
	public String toString() {
		return area + " " + nodeId + " " + position;
	}
}

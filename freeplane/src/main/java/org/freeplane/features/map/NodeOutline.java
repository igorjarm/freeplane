package org.freeplane.features.map;

import java.awt.Color;
import java.util.Objects;

public final class NodeOutline {
	private final Color color;
	private final float unzoomedWidth;

	public NodeOutline(Color color, float unzoomedWidth) {
		this.color = Objects.requireNonNull(color);
		this.unzoomedWidth = unzoomedWidth;
	}

	public Color getColor() {
		return color;
	}

	public float getUnzoomedWidth() {
		return unzoomedWidth;
	}
}

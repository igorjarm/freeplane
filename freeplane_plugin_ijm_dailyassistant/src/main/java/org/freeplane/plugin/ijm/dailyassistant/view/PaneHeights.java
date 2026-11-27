package org.freeplane.plugin.ijm.dailyassistant.view;

import java.util.Arrays;

public final class PaneHeights {
	private final double[] weights;

	public PaneHeights(double[] weights) {
		this.weights = weights.clone();
	}

	public static PaneHeights parse(String value, double[] defaults) {
		try {
			double[] weights = Arrays.stream(value.split(",")).mapToDouble(Double::parseDouble).toArray();
			if (weights.length == defaults.length && Arrays.stream(weights).allMatch(weight -> weight > 0))
				return new PaneHeights(weights);
		}
		catch (NumberFormatException e) {
			return new PaneHeights(defaults);
		}
		return new PaneHeights(defaults);
	}

	public String format() {
		return Arrays.stream(weights).mapToObj(Double::toString).reduce((a, b) -> a + "," + b).orElse("");
	}

	public int[] distribute(int available, boolean[] collapsed) {
		int[] heights = new int[weights.length];
		double totalWeight = 0;
		int last = -1;
		for (int i = 0; i < weights.length; i++)
			if (!collapsed[i]) {
				totalWeight += weights[i];
				last = i;
			}
		int used = 0;
		for (int i = 0; i < weights.length; i++)
			if (!collapsed[i]) {
				heights[i] = i == last ? Math.max(0, available - used)
						: (int) Math.round(Math.max(0, available) * weights[i] / totalWeight);
				used += heights[i];
			}
		return heights;
	}

	public void drag(int divider, int delta, int available, boolean[] collapsed, int minimum) {
		int above = divider;
		while (above >= 0 && collapsed[above])
			above--;
		int below = divider + 1;
		while (below < weights.length && collapsed[below])
			below++;
		if (above < 0 || below >= weights.length)
			return;
		int[] heights = distribute(available, collapsed);
		int lowest = Math.min(0, minimum - heights[above]);
		int highest = Math.max(0, heights[below] - minimum);
		int moved = Math.max(lowest, Math.min(highest, delta));
		double pairWeight = weights[above] + weights[below];
		int pairHeight = heights[above] + heights[below];
		if (pairHeight <= 0)
			return;
		weights[above] = Math.max(1e-6, pairWeight * (heights[above] + moved) / pairHeight);
		weights[below] = Math.max(1e-6, pairWeight - weights[above]);
	}
}

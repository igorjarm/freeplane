package org.freeplane.plugin.ijm.dailyassistant.view;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

public class PaneHeightsTest {
	private static final boolean[] ALL_OPEN = { false, false, false };
	private final PaneHeights heights = new PaneHeights(new double[] { 1, 1, 2 });

	@Test
	public void sharesTheSpaceAmongExpandedPanes() {
		assertThat(heights.distribute(400, ALL_OPEN)).containsExactly(100, 100, 200);
		assertThat(heights.distribute(300, new boolean[] { false, true, false })).containsExactly(100, 0, 200);
	}

	@Test
	public void dragMovesSpaceAcrossCollapsedPanes() {
		boolean[] middleCollapsed = { false, true, false };

		heights.drag(0, 50, 300, middleCollapsed, 20);

		assertThat(heights.distribute(300, middleCollapsed)).containsExactly(150, 0, 150);
	}

	@Test
	public void dragStopsAtTheMinimum() {
		heights.drag(0, 1000, 400, ALL_OPEN, 20);

		assertThat(heights.distribute(400, ALL_OPEN)).containsExactly(180, 20, 200);
	}

	@Test
	public void survivesStoringAndIgnoresBrokenValues() {
		double[] defaults = { 1, 1, 1 };

		assertThat(PaneHeights.parse(heights.format(), defaults).distribute(400, ALL_OPEN))
				.containsExactly(100, 100, 200);
		assertThat(PaneHeights.parse("nonsense", defaults).distribute(300, ALL_OPEN)).containsExactly(100, 100, 100);
		assertThat(PaneHeights.parse("1,-1,1", defaults).distribute(300, ALL_OPEN)).containsExactly(100, 100, 100);
	}
}

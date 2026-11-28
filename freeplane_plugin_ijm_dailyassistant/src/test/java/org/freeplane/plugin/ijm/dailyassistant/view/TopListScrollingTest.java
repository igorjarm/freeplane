package org.freeplane.plugin.ijm.dailyassistant.view;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class TopListScrollingTest {
	@Test
	public void isAsHighAsFewRows() {
		assertThat(TopListScrolling.height(Collections.emptyList())).isZero();
		assertThat(TopListScrolling.height(Arrays.asList(10, 20))).isEqualTo(30);
	}

	@Test
	public void isAsHighAsTheNewestFiveRows() {
		assertThat(TopListScrolling.height(Arrays.asList(100, 10, 10, 10, 10, 20))).isEqualTo(60);
	}

	@Test
	public void showsTheNewestRecordWhenOpenedOrGrown() {
		assertThat(TopListScrolling.showsNewest(true, 3, 3)).isTrue();
		assertThat(TopListScrolling.showsNewest(false, 3, 4)).isTrue();
		assertThat(TopListScrolling.showsNewest(false, 3, 3)).isFalse();
		assertThat(TopListScrolling.showsNewest(false, 3, 2)).isFalse();
	}

	@Test
	public void scrollsOnlyAwayFromTheReachedEnd() {
		assertThat(TopListScrolling.canScroll(-1, 0, 50, 80)).isFalse();
		assertThat(TopListScrolling.canScroll(1, 0, 50, 80)).isTrue();
		assertThat(TopListScrolling.canScroll(-1, 30, 50, 80)).isTrue();
		assertThat(TopListScrolling.canScroll(1, 30, 50, 80)).isFalse();
		assertThat(TopListScrolling.canScroll(1, 0, 50, 50)).isFalse();
	}
}

package org.freeplane.plugin.ijm.dailyassistant.view;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

public class ShortenedTitleTest {
	@Test
	public void keepsTheEndOfALongTitle() {
		assertThat(ShortenedTitle.fromLeft("Topic / Task", 20, String::length)).isEqualTo("Topic / Task");
		assertThat(ShortenedTitle.fromLeft("Topic / Task", 7, String::length)).isEqualTo("\u2026/ Task");
		assertThat(ShortenedTitle.fromLeft("Task", 0, String::length)).isEqualTo("\u2026k");
	}
}

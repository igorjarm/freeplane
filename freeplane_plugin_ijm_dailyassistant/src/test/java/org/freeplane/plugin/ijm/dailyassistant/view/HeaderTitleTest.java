package org.freeplane.plugin.ijm.dailyassistant.view;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

public class HeaderTitleTest {
	@Test
	public void isTheNameWithoutADetail() {
		assertThat(HeaderTitle.of("Work", null, 100, String::length)).isEqualTo("Work");
		assertThat(HeaderTitle.of("Work", "", 100, String::length)).isEqualTo("Work");
	}

	@Test
	public void appendsTheDetail() {
		assertThat(HeaderTitle.of("Work", "Topic / Task", 100, String::length)).isEqualTo("Work - Topic / Task");
	}

	@Test
	public void shortensOnlyTheDetail() {
		assertThat(HeaderTitle.of("Work", "Topic / Task", 14, String::length)).isEqualTo("Work - \u2026/ Task");
		assertThat(HeaderTitle.of("Work", "Task", 0, String::length)).isEqualTo("Work - \u2026k");
	}
}

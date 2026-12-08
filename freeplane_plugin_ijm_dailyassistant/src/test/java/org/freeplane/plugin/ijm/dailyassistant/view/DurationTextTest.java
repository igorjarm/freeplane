package org.freeplane.plugin.ijm.dailyassistant.view;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.Test;

public class DurationTextTest {
	@Test
	public void omitsLeadingZeroUnitsOnly() {
		assertThat(DurationText.of(Duration.ZERO)).isEqualTo("0s");
		assertThat(DurationText.of(Duration.ofSeconds(59))).isEqualTo("59s");
		assertThat(DurationText.of(Duration.ofSeconds(303))).isEqualTo("5m 3s");
		assertThat(DurationText.of(Duration.ofSeconds(2 * 3600 + 4))).isEqualTo("2h 0m 4s");
		assertThat(DurationText.of(Duration.ofSeconds(86400 + 5))).isEqualTo("1d 0h 0m 5s");
		assertThat(DurationText.of(Duration.ofSeconds(2 * 86400 - 1))).isEqualTo("1d 23h 59m 59s");
	}

	@Test
	public void cutsOffFractionsAndNegativeValues() {
		assertThat(DurationText.of(Duration.ofMillis(1999))).isEqualTo("1s");
		assertThat(DurationText.of(Duration.ofSeconds(-5))).isEqualTo("0s");
	}
}

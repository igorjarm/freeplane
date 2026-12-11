package org.freeplane.plugin.ijm.dailyassistant.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class PauseReasonsTest {
	@Test
	public void defaultsOfferEndOfDay() {
		assertThat(PauseReasons.DEFAULTS).containsExactly("Lunch", "Break", "Meeting", "Call", "Interruption",
				"Private", "End of day", "Other");
	}

	@Test
	public void closedIsNotOneOfTheDefaults() {
		assertThat(PauseReasons.DEFAULTS).doesNotContain(PauseReasons.CLOSED);
	}

	@Test
	public void parseKeepsOrderAndSkipsBlanksCommentsAndDuplicates() {
		assertThat(PauseReasons.parse(Arrays.asList("# comment", "  Gym ", "", "Lunch", "Gym", "   ")))
				.containsExactly("Gym", "Lunch");
	}

	@Test
	public void parseFallsBackToDefaultsWhenNothingIsLeft() {
		assertThat(PauseReasons.parse(Arrays.asList("# only", ""))).isEqualTo(PauseReasons.DEFAULTS);
		assertThat(PauseReasons.parse(Collections.emptyList())).isEqualTo(PauseReasons.DEFAULTS);
	}

	@Test
	public void preselectsTheLastReasonWhenStillListedOtherwiseTheFirst() {
		java.util.List<String> reasons = Arrays.asList("A", "B");

		assertThat(PauseReasons.preselected(reasons, "B")).isEqualTo("B");
		assertThat(PauseReasons.preselected(reasons, "gone")).isEqualTo("A");
		assertThat(PauseReasons.preselected(reasons, null)).isEqualTo("A");
	}
}

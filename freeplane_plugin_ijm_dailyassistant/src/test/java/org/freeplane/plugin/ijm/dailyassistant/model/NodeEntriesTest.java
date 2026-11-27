package org.freeplane.plugin.ijm.dailyassistant.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;

import org.junit.Test;

public class NodeEntriesTest {
	private final MutableClock clock = new MutableClock("2026-11-27T10:00:00Z");
	private final Board board = new Board(clock);
	private final NodeEntries entries = board.nodeEntries();

	@Test
	public void nodeWithoutStatusAndFlagHasNoEntry() {
		assertThat(entries.find("a")).isEmpty();
		assertThat(entries.isUrgent("a")).isFalse();
		assertThat(entries.all()).isEmpty();
	}

	@Test
	public void flaggedNodeNeedsNoStatus() {
		entries.markUrgent("a");

		assertThat(entries.find("a").get().status()).isEmpty();
		assertThat(entries.find("a").get().urgentSince()).contains(Instant.parse("2026-11-27T10:00:00Z"));
	}

	@Test
	public void markingAgainKeepsTimeOfFirstFlagging() {
		entries.markUrgent("a");
		clock.advance(Duration.ofHours(1));
		entries.markUrgent("a");

		assertThat(entries.find("a").get().urgentSince()).contains(Instant.parse("2026-11-27T10:00:00Z"));
	}

	@Test
	public void entryDisappearsWithItsLastContent() {
		entries.markUrgent("a");
		board.unmarkUrgent("a");

		assertThat(entries.find("a")).isEmpty();
	}

	@Test
	public void entryWithStatusSurvivesUnflagging() {
		entries.setStatus("a", Status.TODO);
		entries.markUrgent("a");
		board.unmarkUrgent("a");

		assertThat(entries.find("a").get().status()).contains(Status.TODO);
		assertThat(entries.isUrgent("a")).isFalse();
	}

	@Test
	public void blockingKeepsPreviousStatus() {
		entries.setStatus("a", Status.IN_PROGRESS);
		entries.setStatus("a", Status.BLOCKED);
		entries.setStatus("a", Status.BLOCKED);

		assertThat(entries.find("a").get().statusBeforeBlock()).contains(Status.IN_PROGRESS);
	}

	@Test
	public void leavingBlockedForgetsPreviousStatus() {
		entries.setStatus("a", Status.TODO);
		entries.setStatus("a", Status.BLOCKED);
		entries.setStatus("a", Status.DONE);

		assertThat(entries.find("a").get().statusBeforeBlock()).isEmpty();
	}

	@Test
	public void statusBeforeBlockRequiresBlockedStatus() {
		assertThatThrownBy(() -> new NodeEntry("a", Status.TODO, Status.TODO, null))
				.isInstanceOf(IllegalArgumentException.class);
	}
}

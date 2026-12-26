package org.freeplane.plugin.ijm.dailyassistant.view;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import org.freeplane.plugin.ijm.dailyassistant.model.Status;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;
import org.junit.Test;

public class WorkSummaryTest {
	private static final Instant START = Instant.parse("2026-11-27T09:00:00Z");

	private static WorkRecord record(String nodeId, String title, long seconds) {
		return new WorkRecord(nodeId, title, Status.IN_PROGRESS, false, Collections.emptyList(), null, null)
				.withSession(START, Duration.ofSeconds(seconds));
	}

	private static WorkRecord withoutTime(String nodeId, String title) {
		return new WorkRecord(nodeId, title, Status.DONE, false, Collections.emptyList(), null, null)
				.withoutSession();
	}

	private static WorkRecord oldRecord(String nodeId, String title) {
		return new WorkRecord(nodeId, title, Status.IN_PROGRESS, false, Collections.emptyList(), null, null);
	}

	private static Optional<WorkSummary.RunningWork> running(String nodeId, String title, long seconds,
			boolean paused) {
		return Optional.of(new WorkSummary.RunningWork(nodeId, title, Duration.ofSeconds(seconds), paused));
	}

	@Test
	public void anEmptyListGivesAnEmptyText() {
		assertThat(WorkSummary.of(Collections.emptyList())).isEmpty();
	}

	@Test
	public void oneLinePerNodeWithTheSumOfItsWorkTimes() {
		String text = WorkSummary.of(Arrays.asList(record("a", "Topic / A", 3600), record("b", "Topic / B", 90),
				record("a", "Topic / A", 125)));

		assertThat(text).isEqualTo("Topic / A - 1h 2m 5s\nTopic / B - 1m 30s");
	}

	@Test
	public void linesFollowTheFirstRecordOfEachNode() {
		String text = WorkSummary.of(Arrays.asList(record("b", "B", 10), record("a", "A", 20), record("b", "B", 30)));

		assertThat(text).isEqualTo("B - 40s\nA - 20s");
	}

	@Test
	public void theTitleIsTheOneOfTheLastRecord() {
		String text = WorkSummary.of(Arrays.asList(record("a", "Old name", 10), record("b", "B", 5),
				record("a", "New name", 20)));

		assertThat(text).isEqualTo("New name - 30s\nB - 5s");
	}

	@Test
	public void differentNodesWithTheSamePathAreDifferentLines() {
		String text = WorkSummary.of(Arrays.asList(record("a", "Same", 10), record("b", "Same", 20)));

		assertThat(text).isEqualTo("Same - 10s\nSame - 20s");
	}

	@Test
	public void recordsWithoutWorkTimeCountAsZero() {
		String text = WorkSummary.of(Arrays.asList(withoutTime("a", "Only finished"), oldRecord("b", "Old"),
				record("c", "Mixed", 60), withoutTime("c", "Mixed")));

		assertThat(text).isEqualTo("Only finished - 0s\nOld - 0s\nMixed - 1m 0s");
	}

	@Test
	public void aRunningItemWithRecordsAddsItsSessionToItsLineAndIsMarked() {
		String text = WorkSummary.of(Arrays.asList(record("a", "A", 600), record("b", "B", 60)),
				running("a", "ignored", 65, false));

		assertThat(text).isEqualTo("A - 11m 5s (running)\nB - 1m 0s");
	}

	@Test
	public void aPausedItemIsMarkedPaused() {
		String text = WorkSummary.of(Collections.singletonList(record("a", "A", 60)), running("a", "A", 3900, true));

		assertThat(text).isEqualTo("A - 1h 6m 0s (paused)");
	}

	@Test
	public void aRunningItemWithoutRecordsComesLast() {
		String text = WorkSummary.of(Arrays.asList(record("a", "A", 60)), running("b", "Topic / B", 30, false));

		assertThat(text).isEqualTo("A - 1m 0s\nTopic / B - 30s (running)");
	}

	@Test
	public void aRunningItemWithoutRecordsAndWithoutATitleIsLeftOut() {
		String text = WorkSummary.of(Arrays.asList(record("a", "A", 60)), running("b", null, 30, false));

		assertThat(text).isEqualTo("A - 1m 0s");
	}

	@Test
	public void aRunningItemAloneMakesTheWholeSummary() {
		assertThat(WorkSummary.of(Collections.emptyList(), running("a", "A", 5, false))).isEqualTo("A - 5s (running)");
	}
}

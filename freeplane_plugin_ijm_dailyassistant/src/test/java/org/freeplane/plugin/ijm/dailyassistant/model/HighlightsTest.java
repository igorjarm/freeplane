package org.freeplane.plugin.ijm.dailyassistant.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Collections;

import org.junit.Test;

public class HighlightsTest {
	private final Board board = new Board(new MutableClock("2026-11-27T10:00:00Z"));

	private static WorkRecord record(String nodeId) {
		return new WorkRecord(nodeId, nodeId, Status.DONE, false, Collections.emptyList(), null, null);
	}

	private void liveItem(String nodeId) {
		board.liveItems().add(new LiveItem(nodeId, false, false), Place.PENDING, 0);
	}

	@Test
	public void emptyBoardHighlightsNothing() {
		Highlights highlights = Highlights.of(board);

		assertThat(highlights.size()).isZero();
		assertThat(highlights.contains("a")).isFalse();
	}

	@Test
	public void liveItemIsHighlighted() {
		liveItem("a");

		assertThat(Highlights.of(board).contains("a")).isTrue();
	}

	@Test
	public void recordInTopListIsHighlighted() {
		board.records().addToTopList(record("a"));

		assertThat(Highlights.of(board).contains("a")).isTrue();
	}

	@Test
	public void recordInHistoryIsHighlighted() {
		board.records().addToHistory(LocalDate.of(2025, 1, 2), record("a"));

		assertThat(Highlights.of(board).contains("a")).isTrue();
	}

	@Test
	public void nodeWithLiveItemAndRecordsIsCountedOnce() {
		liveItem("a");
		board.records().addToTopList(record("a"));
		board.records().addToHistory(LocalDate.of(2025, 1, 2), record("a"));

		assertThat(Highlights.of(board).size()).isEqualTo(1);
	}

	@Test
	public void removedLiveItemWithoutRecordLosesTheHighlight() {
		liveItem("a");
		board.liveItems().remove("a");

		assertThat(Highlights.of(board).contains("a")).isFalse();
	}

	@Test
	public void removedLiveItemWithRecordKeepsTheHighlight() {
		liveItem("a");
		board.records().addToTopList(record("a"));
		board.liveItems().remove("a");

		assertThat(Highlights.of(board).contains("a")).isTrue();
	}

	@Test
	public void newDayKeepsTheHighlightOfFinishedWork() {
		board.records().addToTopList(record("a"));
		board.records().moveTopListToHistory(LocalDate.of(2026, 11, 26));

		assertThat(Highlights.of(board).contains("a")).isTrue();
	}

	@Test
	public void restoringASnapshotRestoresTheHighlights() {
		BoardSnapshot before = board.snapshot();
		liveItem("a");
		assertThat(Highlights.of(board).contains("a")).isTrue();

		board.restore(before);

		assertThat(Highlights.of(board).contains("a")).isFalse();
	}

	@Test
	public void unknownAndMissingIdsAreNotHighlighted() {
		liveItem("a");
		Highlights highlights = Highlights.of(board);

		assertThat(highlights.contains("b")).isFalse();
		assertThat(highlights.contains(null)).isFalse();
		assertThat(Highlights.none().contains("a")).isFalse();
	}

	@Test
	public void thousandsOfHighlightsAreLookedUpFast() {
		for (int i = 0; i < 10000; i++)
			board.records().addToHistory(LocalDate.of(2025, 1, 1 + i % 28), record("n" + i));

		Highlights highlights = Highlights.of(board);

		assertThat(highlights.size()).isEqualTo(10000);
		assertThat(highlights.contains("n9999")).isTrue();
	}
}

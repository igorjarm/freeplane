package org.freeplane.plugin.ijm.dailyassistant.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.util.Collections;

import org.junit.Test;

public class BoardTest {
	private final Board board = new Board(new MutableClock("2026-11-27T10:00:00Z"));
	private final Records records = board.records();

	private static WorkRecord record(String nodeId) {
		return new WorkRecord(nodeId, "title " + nodeId, Status.IN_PROGRESS, false, Collections.emptyList(), null, null);
	}

	@Test
	public void topListKeepsRepeatsOldestFirst() {
		records.addToTopList(record("a"));
		records.addToTopList(record("b"));
		records.addToTopList(record("a"));

		assertThat(records.topList()).extracting(WorkRecord::nodeId).containsExactly("a", "b", "a");
	}

	@Test
	public void historyDatesAreOrderedNewestLast() {
		records.addToHistory(LocalDate.of(2026, 11, 26), record("a"));
		records.addToHistory(LocalDate.of(2025, 12, 31), record("b"));

		assertThat(records.historyDates()).containsExactly(LocalDate.of(2025, 12, 31), LocalDate.of(2026, 11, 26));
	}

	@Test
	public void movingTopListAppendsToTheDate() {
		LocalDate date = LocalDate.of(2026, 11, 26);
		records.addToTopList(record("a"));
		records.moveTopListToHistory(date);
		records.addToTopList(record("b"));
		records.moveTopListToHistory(date);

		assertThat(records.historyOf(date)).extracting(WorkRecord::nodeId).containsExactly("a", "b");
		assertThat(records.topList()).isEmpty();
	}

	@Test
	public void emptyTopListAddsNoDate() {
		records.moveTopListToHistory(LocalDate.of(2026, 11, 26));

		assertThat(records.historyDates()).isEmpty();
	}

	@Test
	public void firstViewExpandsEverythingButBookmarksBacklogAndOldHistory() {
		ViewState viewState = board.viewState();

		assertThat(viewState.collapsedSections()).containsExactlyInAnyOrder(Section.BOOKMARKS, Section.BACKLOG);
		assertThat(viewState.expandedYears()).containsExactly(Year.of(2026));
		assertThat(viewState.expandedMonths()).containsExactly(YearMonth.of(2026, 11));
		assertThat(viewState.expandedDates()).isEmpty();
	}
}

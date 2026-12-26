package org.freeplane.plugin.ijm.dailyassistant.view;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.util.Collections;
import java.util.Optional;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.LiveItem;
import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;
import org.junit.Test;

public class BoardViewTest {
	private final Board board = new Board(java.time.Clock.systemUTC());

	private static Optional<ItemView> node(String id) {
		return id.equals("cut") ? Optional.empty()
				: Optional.of(new ItemView(id, "title " + id, Collections.emptyList(), null, null, false));
	}

	private static WorkRecord record(String id) {
		return new WorkRecord(id, "frozen " + id, Status.DONE, false, Collections.singletonList("call"), "#ccffcc",
				"#aaaaaa");
	}

	@Test
	public void listsSectionsAndMarksTheActiveItem() {
		board.liveItems().add(new LiveItem("a", false, false), Place.PENDING, 0);
		board.liveItems().add(new LiveItem("cut", false, false), Place.PENDING, 1);
		board.liveItems().add(new LiveItem("b", false, false), Place.BACKLOG, 0);
		board.liveItems().activate("a");
		board.records().addToTopList(record("old"));

		BoardView view = BoardView.of(board, BoardViewTest::node);

		assertThat(view.bottomList()).extracting(ItemView::isActive).containsExactly(true);
		assertThat(view.pending()).isEmpty();
		assertThat(view.backlog()).extracting(ItemView::title).containsExactly("title b");
		assertThat(view.topList()).extracting(ItemView::title).containsExactly("frozen old");
	}

	@Test
	public void bookmarksAreListedInOrderWithoutTheOnesWhoseNodeIsMissingAndNeverShowAsActive() {
		board.bookmarks().add("b");
		board.bookmarks().add("cut");
		board.bookmarks().add("a");
		board.liveItems().add(new LiveItem("a", false, false), Place.PENDING, 0);
		board.liveItems().activate("a");

		BoardView view = BoardView.of(board, BoardViewTest::node);

		assertThat(view.bookmarks()).extracting(ItemView::title).containsExactly("title b", "title a");
		assertThat(view.bookmarks()).extracting(ItemView::isActive).containsExactly(false, false);
		assertThat(view.bottomList()).extracting(ItemView::isActive).containsExactly(true);
	}

	@Test
	public void namesTheActiveItemOnlyWhileOneIsShown() {
		board.liveItems().add(new LiveItem("a", false, false), Place.PENDING, 0);
		board.liveItems().add(new LiveItem("cut", false, false), Place.PENDING, 1);

		assertThat(BoardView.of(board, BoardViewTest::node).activeTitle()).isEmpty();
		board.liveItems().activate("a");
		assertThat(BoardView.of(board, BoardViewTest::node).activeTitle()).contains("title a");
		board.liveItems().activate("cut");
		assertThat(BoardView.of(board, BoardViewTest::node).activeTitle()).isEmpty();
	}

	@Test
	public void groupsHistoryByYearAndMonthOldestFirst() {
		board.records().addToHistory(LocalDate.of(2027, 1, 4), record("a"));
		board.records().addToHistory(LocalDate.of(2026, 12, 30), record("a"));
		board.records().addToHistory(LocalDate.of(2026, 12, 31), record("a"));

		assertThat(HistoryView.of(board.records()).keySet()).containsExactly(Year.of(2026), Year.of(2027));
		assertThat(HistoryView.of(board.records()).get(Year.of(2026)).get(YearMonth.of(2026, 12)))
				.containsExactly(LocalDate.of(2026, 12, 30), LocalDate.of(2026, 12, 31));
	}

	private static java.time.Clock clockAt(String instant) {
		return java.time.Clock.fixed(java.time.Instant.parse(instant), java.time.ZoneOffset.UTC);
	}

	private ItemView activeItem(java.time.Clock clock) {
		return BoardView.of(board, BoardViewTest::node, clock).bottomList().get(0);
	}

	private void startAt(String instant) {
		board.liveItems().add(new LiveItem("a", false, false), Place.BOTTOM_LIST, 0);
		board.liveItems().activate("a");
		board.addTimeLogEntry(org.freeplane.plugin.ijm.dailyassistant.model.TimeLogEntry.work("a",
				java.time.Instant.parse(instant), null));
	}

	@Test
	public void activeItemShowsTheRunningSessionComputedWhenAsked() {
		startAt("2026-11-27T09:32:00Z");

		assertThat(activeItem(clockAt("2026-11-27T09:44:04Z")).currentHint().get().line()).isEqualTo("09:32 : 12m 4s");
	}

	@Test
	public void activeItemHintFollowsTheClockOfEachCall() {
		startAt("2026-11-27T09:32:00Z");
		java.time.Instant[] now = { java.time.Instant.parse("2026-11-27T09:33:00Z") };
		java.time.Clock moving = new java.time.Clock() {
			public java.time.ZoneId getZone() { return java.time.ZoneOffset.UTC; }
			public java.time.Clock withZone(java.time.ZoneId zone) { return this; }
			public java.time.Instant instant() { return now[0]; }
		};
		ItemView item = activeItem(moving);

		assertThat(item.currentHint().get().line()).isEqualTo("09:32 : 1m 0s");
		now[0] = java.time.Instant.parse("2026-11-27T09:35:30Z");
		assertThat(item.currentHint().get().line()).isEqualTo("09:32 : 3m 30s");
	}

	@Test
	public void pausedActiveItemHintIsFrozenAtTheStartOfThePause() {
		startAt("2026-11-27T09:32:00Z");
		board.addTimeLogEntry(org.freeplane.plugin.ijm.dailyassistant.model.TimeLogEntry.pause("a",
				java.time.Instant.parse("2026-11-27T09:40:00Z"), null,
				"Lunch", null));

		assertThat(activeItem(clockAt("2026-11-27T13:00:00Z")).currentHint().get().line()).isEqualTo("09:32 : 8m 0s");
	}

	@Test
	public void finishedPausesAreExcludedFromTheActiveItemHint() {
		startAt("2026-11-27T09:32:00Z");
		board.addTimeLogEntry(org.freeplane.plugin.ijm.dailyassistant.model.TimeLogEntry.pause("a",
				java.time.Instant.parse("2026-11-27T09:40:00Z"), java.time.Instant.parse("2026-11-27T10:00:00Z"),
				"Lunch", null));

		assertThat(activeItem(clockAt("2026-11-27T10:05:00Z")).currentHint().get().line()).isEqualTo("09:32 : 13m 0s");
	}

	@Test
	public void activeItemHintShowsTheDateWhenTheSessionStartedBeforeToday() {
		startAt("2026-11-26T23:50:00Z");

		assertThat(activeItem(clockAt("2026-11-27T00:10:00Z")).currentHint().get().line())
				.isEqualTo("2026-11-26 23:50 : 20m 0s");
	}

	@Test
	public void activeItemWithoutOpenSessionAndOtherItemsHaveNoHint() {
		board.liveItems().add(new LiveItem("a", false, false), Place.BOTTOM_LIST, 0);
		board.liveItems().add(new LiveItem("b", false, false), Place.PENDING, 0);
		board.liveItems().activate("a");
		BoardView view = BoardView.of(board, BoardViewTest::node);

		assertThat(view.bottomList().get(0).currentHint()).isEmpty();
		assertThat(view.pending().get(0).currentHint()).isEmpty();
	}

	@Test
	public void activeItemShowsTheHintOnEveryRow() {
		board.liveItems().add(new LiveItem("a", true, false), Place.RECURRING, 0);
		board.liveItems().addBottomListPlaceOfRecurring("a", 0);
		board.liveItems().activate("a");
		board.addTimeLogEntry(org.freeplane.plugin.ijm.dailyassistant.model.TimeLogEntry.work("a",
				java.time.Instant.parse("2026-11-27T09:32:00Z"), null));
		BoardView view = BoardView.of(board, BoardViewTest::node, clockAt("2026-11-27T09:33:00Z"));

		assertThat(view.recurring().get(0).currentHint().get().line()).isEqualTo("09:32 : 1m 0s");
		assertThat(view.bottomList().get(0).currentHint().get().line()).isEqualTo("09:32 : 1m 0s");
	}
}

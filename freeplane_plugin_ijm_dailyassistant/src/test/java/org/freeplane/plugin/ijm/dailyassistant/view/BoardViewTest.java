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
}

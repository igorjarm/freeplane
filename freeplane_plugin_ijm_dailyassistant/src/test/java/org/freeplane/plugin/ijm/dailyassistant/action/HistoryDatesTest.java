package org.freeplane.plugin.ijm.dailyassistant.action;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;

import org.freeplane.plugin.ijm.dailyassistant.model.TimeLogEntry;
import org.junit.Test;

public class HistoryDatesTest extends ActionTestBase {
	private static final LocalDate DAY_1 = LocalDate.parse("2026-11-24");
	private static final LocalDate DAY_2 = LocalDate.parse("2026-11-25");
	private final HistoryDates dates = new HistoryDates(board, clock);

	private void twoDays() {
		pending("a", "b");
		work.start("a");
		work.stop("a");
		newDay.run(DAY_2);
		work.start("b");
		work.stop("b");
		newDay.run(LocalDate.parse("2026-11-26"));
	}

	@Test
	public void renamesTheWholeDayKeepingTheRecords() {
		twoDays();
		java.util.List<org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord> before = board.records().historyOf(DAY_2);

		dates.rename(DAY_2, DAY_1);

		assertThat(board.records().historyDates()).containsExactly(DAY_1, LocalDate.parse("2026-11-26"));
		assertThat(board.records().historyOf(DAY_1)).isEqualTo(before);
	}

	@Test
	public void leavesTheTimeLogAndOtherBoardDataAlone() {
		twoDays();
		java.util.List<TimeLogEntry> log = board.timeLog();

		dates.rename(DAY_2, DAY_1);

		assertThat(board.timeLog()).isEqualTo(log);
		assertThat(status("a")).isNotNull();
	}

	@Test
	public void refusesUnchangedFutureAndExistingDates() {
		twoDays();

		assertThat(dates.check(DAY_2, DAY_2)).isEqualTo(HistoryDates.Check.UNCHANGED);
		assertThat(dates.check(DAY_2, LocalDate.parse("2026-11-28"))).isEqualTo(HistoryDates.Check.IN_THE_FUTURE);
		assertThat(dates.check(DAY_2, LocalDate.parse("2026-11-26"))).isEqualTo(HistoryDates.Check.ALREADY_EXISTS);
		assertThat(dates.check(DAY_2, LocalDate.parse("2026-11-27"))).isEqualTo(HistoryDates.Check.OK);
		assertThatThrownBy(() -> dates.rename(DAY_2, LocalDate.parse("2026-11-26")))
				.isInstanceOf(IllegalStateException.class);
	}

	@Test
	public void refusesADateWithoutHistory() {
		twoDays();

		assertThatThrownBy(() -> dates.rename(LocalDate.parse("2026-01-01"), DAY_1))
				.isInstanceOf(IllegalStateException.class);
	}

	@Test
	public void expandedStateFollowsTheDateAndPeriodsOfTheNewDateAreExpanded() {
		twoDays();
		board.viewState().expandedDates().add(DAY_2);
		LocalDate older = LocalDate.parse("2025-03-05");

		dates.rename(DAY_2, older);

		assertThat(board.viewState().expandedDates()).containsExactly(older);
		assertThat(board.viewState().expandedYears()).contains(Year.of(2025));
		assertThat(board.viewState().expandedMonths()).contains(YearMonth.of(2025, 3));
	}

	@Test
	public void doesNotTouchTheLastActionDate() {
		twoDays();
		LocalDate lastAction = board.lastActionDate().orElse(null);

		dates.rename(DAY_2, DAY_1);

		assertThat(board.lastActionDate().orElse(null)).isEqualTo(lastAction);
	}
}

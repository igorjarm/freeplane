package org.freeplane.plugin.ijm.dailyassistant.action;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.freeplane.plugin.ijm.dailyassistant.model.PauseReason;
import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;
import org.junit.Test;

public class NewDayTest extends ActionTestBase {
	private static final LocalDate TODAY = LocalDate.of(2026, 11, 27);

	@Test
	public void movesTopListToHistoryAndDropsFinishedItems() {
		pending("done", "open", "waiting");
		urgent("urgentDone");
		actions.create("irrelevant", CreateTarget.BACKLOG);
		work.start("urgentDone");
		work.finish("urgentDone");
		work.finish("done");
		work.markIrrelevant("irrelevant");
		work.start("open");
		work.pause("open", PauseReason.PRIVATE, null);

		newDay.run(TODAY);

		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("open");
		assertThat(items.in(Place.PENDING)).containsExactly("waiting");
		assertThat(items.in(Place.BACKLOG)).isEmpty();
		assertThat(items.urgent()).isEmpty();
		assertThat(items.activeNodeId()).isEmpty();
		assertThat(board.records().topList()).isEmpty();
		assertThat(board.records().historyOf(TODAY)).extracting(WorkRecord::nodeId)
				.containsExactly("urgentDone", "open");
	}

	@Test
	public void needsNoDateWithoutAnyWork() {
		pending("a");

		assertThat(newDay.proposedDate()).isEmpty();
		newDay.run(null);

		assertThat(board.records().historyDates()).isEmpty();
	}

	@Test
	public void proposingADateChangesNothing() {
		pending("a");
		work.start("a");

		assertThat(newDay.proposedDate()).contains(TODAY);

		assertThat(items.activeNodeId()).contains("a");
		assertThat(board.records().topList()).isEmpty();
		assertThatThrownBy(() -> newDay.run(null)).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	public void proposesTheDayWithMostWork() {
		pending("a");
		hours(10);
		work.start("a");
		hours(5);
		work.stop("a");

		assertThat(newDay.proposedDate()).contains(TODAY);
	}

	@Test
	public void pausedTimeDoesNotCount() {
		pending("a");
		hours(11);
		work.start("a");
		hours(1);
		work.pause("a", PauseReason.OTHER, null);
		hours(20);
		work.resume("a");
		hours(2);

		assertThat(newDay.proposedDate()).contains(TODAY.plusDays(1));
	}

	@Test
	public void ignoresSessionsOfEarlierDays() {
		pending("a");
		work.start("a");
		hours(8);
		work.stop("a");
		newDay.run(TODAY);
		hours(16);
		work.start("a");
		hours(1);
		work.stop("a");

		assertThat(newDay.proposedDate()).contains(TODAY.plusDays(1));
	}

	@Test
	public void remindsOnceOnALaterCalendarDay() {
		assertThat(newDay.isReminderDue()).isFalse();
		pending("a");
		assertThat(newDay.isReminderDue()).isFalse();

		hours(24);
		assertThat(newDay.isReminderDue()).isTrue();
		newDay.reminderAsked();

		assertThat(newDay.isReminderDue()).isFalse();
	}

	@Test
	public void alertsFollowTheState() {
		assertThat(Alerts.of(board)).containsExactly(Alert.START_WORK);
		urgent("a");
		assertThat(Alerts.of(board)).containsExactly(Alert.START_WORK, Alert.URGENT);

		work.start("a");
		assertThat(Alerts.of(board)).isEmpty();

		work.pause("a", PauseReason.LUNCH, null);
		assertThat(Alerts.of(board)).containsExactly(Alert.PAUSED);

		work.stop("a");
		assertThat(Alerts.of(board)).containsExactly(Alert.START_WORK);
	}

	@Test
	public void blockedUrgentItemDoesNotAlert() {
		urgent("a");

		work.block("a");

		assertThat(Alerts.of(board)).containsExactly(Alert.START_WORK);
	}

	@Test
	public void expandsAMonthThatIsNewInHistory() {
		pending("a");
		work.start("a");
		newDay.run(LocalDate.of(2027, 1, 4));

		assertThat(board.viewState().expandedYears()).contains(java.time.Year.of(2027));
		assertThat(board.viewState().expandedMonths()).contains(java.time.YearMonth.of(2027, 1));

		board.viewState().expandedMonths().clear();
		work.start("a");
		newDay.run(LocalDate.of(2027, 1, 5));

		assertThat(board.viewState().expandedMonths()).isEmpty();
	}
}

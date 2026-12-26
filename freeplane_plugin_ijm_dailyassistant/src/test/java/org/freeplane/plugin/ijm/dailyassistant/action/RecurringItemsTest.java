package org.freeplane.plugin.ijm.dailyassistant.action;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;
import org.junit.Test;

public class RecurringItemsTest extends ActionTestBase {
	private static final LocalDate TODAY = LocalDate.of(2026, 11, 27);

	private final Commands commands = new Commands(board, clock, recordFactory);

	private void recurring(String... nodeIds) {
		for (String nodeId : nodeIds)
			actions.create(nodeId, CreateTarget.RECURRING);
	}

	@Test
	public void createPutsTheItemAtTheEndOfRecurringAsTodo() {
		recurring("a", "b");

		assertThat(items.in(Place.RECURRING)).containsExactly("a", "b");
		assertThat(status("a")).isEqualTo(Status.TODO);
	}

	@Test
	public void aRecurringItemCannotBeStartedButCanStillBeUsedAsAParent() {
		recurring("a");

		assertThat(commands.isAvailable(Command.START, "a")).isFalse();
		assertThat(commands.isAvailable(Command.START_NEW, "a")).isTrue();
	}

	@Test
	public void aStartedRecurringItemCannotBeStartedAgainFromAnyOfItsPlaces() {
		recurring("a");
		work.start("a");
		work.stop("a");

		assertThat(items.placesOf("a")).containsExactlyInAnyOrder(Place.RECURRING, Place.BOTTOM_LIST);
		assertThat(commands.isAvailable(Command.START, "a")).isFalse();
	}

	@Test
	public void anActiveRecurringItemKeepsItsOtherActions() {
		recurring("a");
		work.start("a");

		assertThat(commands.isAvailable(Command.STOP, "a")).isTrue();
		assertThat(commands.isAvailable(Command.PAUSE, "a")).isTrue();
		assertThat(commands.isAvailable(Command.BLOCK, "a")).isTrue();
		assertThat(commands.isAvailable(Command.START_NEW, "a")).isTrue();
	}

	@Test
	public void anItemMovedOutOfRecurringCanBeStartedAgain() {
		recurring("a");
		commands.execute(Command.MOVE_TO_PENDING, "a");

		assertThat(commands.isAvailable(Command.START, "a")).isTrue();
	}

	@Test
	public void startKeepsTheItemInRecurringAndAddsItToTheBottomList() {
		recurring("a", "b");
		pending("c");
		work.start("c");

		work.start("b");

		assertThat(items.in(Place.RECURRING)).containsExactly("a", "b");
		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("b", "c");
		assertThat(items.activeNodeId()).contains("b");
		assertThat(status("b")).isEqualTo(Status.IN_PROGRESS);
	}

	@Test
	public void stopLeavesTheItemInBothPlaces() {
		recurring("a");
		work.start("a");

		work.stop("a");

		assertThat(items.in(Place.RECURRING)).containsExactly("a");
		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("a");
		assertThat(status("a")).isEqualTo(Status.IN_PROGRESS);
	}

	@Test
	public void startingAgainMovesTheBottomListEntryToTheTop() {
		recurring("a");
		pending("b");
		work.start("a");
		work.start("b");

		work.start("a");

		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("a", "b");
		assertThat(items.in(Place.RECURRING)).containsExactly("a");
	}

	@Test
	public void finishAndMarkIrrelevantAreNotAvailable() {
		recurring("a");

		assertThat(availability.isAvailable(BoardAction.FINISH, "a")).isFalse();
		assertThat(availability.isAvailable(BoardAction.MARK_IRRELEVANT, "a")).isFalse();
		work.start("a");
		assertThat(availability.isAvailable(BoardAction.FINISH, "a")).isFalse();
		assertThat(commands.isAvailable(Command.FINISH, "a")).isFalse();
	}

	@Test
	public void otherStatusActionsStayAvailable() {
		recurring("a");

		assertThat(availability.isAvailable(BoardAction.BLOCK, "a")).isTrue();
		assertThat(availability.isAvailable(BoardAction.UNDETERMINE, "a")).isTrue();
		work.block("a");
		assertThat(availability.isAvailable(BoardAction.START, "a")).isFalse();
		assertThat(availability.isAvailable(BoardAction.SET_TODO, "a")).isTrue();
		work.setTodo("a");
		assertThat(items.in(Place.RECURRING)).containsExactly("a");
	}

	@Test
	public void movingAnUnstartedItemLeavesRecurring() {
		recurring("a");

		commands.execute(Command.MOVE_TO_BACKLOG, "a");

		assertThat(items.in(Place.RECURRING)).isEmpty();
		assertThat(items.in(Place.BACKLOG)).containsExactly("a");
	}

	@Test
	public void movingAStartedItemToPendingLeavesRecurringButKeepsTheBottomList() {
		recurring("a");
		work.start("a");
		work.stop("a");

		commands.execute(Command.MOVE_TO_PENDING, "a");

		assertThat(items.in(Place.RECURRING)).isEmpty();
		assertThat(items.in(Place.PENDING)).containsExactly("a");
		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("a");
	}

	@Test
	public void movingIntoRecurringLeavesTheBottomList() {
		pending("a");
		work.start("a");
		work.stop("a");

		commands.execute(Command.MOVE_TO_RECURRING, "a");

		assertThat(items.in(Place.RECURRING)).containsExactly("a");
		assertThat(items.in(Place.BOTTOM_LIST)).isEmpty();
		assertThat(status("a")).isEqualTo(Status.IN_PROGRESS);
	}

	@Test
	public void moveToRecurringOfAStartedRecurringItemOnlyLeavesTheBottomList() {
		recurring("a", "b", "c");
		work.start("a");
		work.stop("a");

		assertThat(commands.isAvailable(Command.MOVE_TO_RECURRING, "a")).isTrue();
		commands.execute(Command.MOVE_TO_RECURRING, "a");

		assertThat(items.in(Place.RECURRING)).containsExactly("a", "b", "c");
		assertThat(items.in(Place.BOTTOM_LIST)).isEmpty();
	}

	@Test
	public void moveToRecurringIsNotOfferedForAnItemAlreadyOnlyThere() {
		recurring("a");

		assertThat(commands.isAvailable(Command.MOVE_TO_RECURRING, "a")).isFalse();
		assertThat(commands.isAvailable(Command.MOVE_TO_PENDING, "a")).isTrue();
	}

	@Test
	public void theActiveItemCannotBeMoved() {
		recurring("a");
		work.start("a");

		assertThat(availability.isAvailable(BoardAction.MOVE, "a")).isFalse();
	}

	@Test
	public void urgentFlagKeepsItInRecurringAndBlocksMoving() {
		recurring("a");

		actions.markUrgent("a");

		assertThat(items.in(Place.RECURRING)).containsExactly("a");
		assertThat(items.urgent()).containsExactly("a");
		assertThat(availability.isAvailable(BoardAction.MOVE, "a")).isFalse();
		actions.unmarkUrgent("a");
		assertThat(items.in(Place.RECURRING)).containsExactly("a");
	}

	@Test
	public void removeTakesTheItemOffEveryPlace() {
		recurring("a");
		work.start("a");
		work.stop("a");

		actions.remove("a");

		assertThat(items.find("a")).isEmpty();
		assertThat(items.in(Place.RECURRING)).isEmpty();
		assertThat(items.in(Place.BOTTOM_LIST)).isEmpty();
	}

	@Test
	public void newDayTakesRecurringItemsOutOfTheBottomListAndResetsThem() {
		recurring("worked", "blocked", "open");
		pending("plain");
		work.start("worked");
		work.start("blocked");
		work.block("blocked");
		work.start("plain");
		work.stop("plain");

		newDay.run(TODAY);

		assertThat(items.in(Place.RECURRING)).containsExactly("worked", "blocked", "open");
		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("plain");
		assertThat(status("worked")).isEqualTo(Status.TODO);
		assertThat(status("blocked")).isEqualTo(Status.BLOCKED);
		assertThat(status("open")).isEqualTo(Status.TODO);
		assertThat(items.find("worked").get().isStarted()).isFalse();
		assertThat(items.find("blocked").get().isStarted()).isFalse();
		assertThat(board.records().historyOf(TODAY)).hasSize(3);
	}

	@Test
	public void newDayKeepsUndeterminedStatusAndResetsASentBackItem() {
		recurring("tbd", "sentBack");
		work.undetermine("tbd");
		work.start("sentBack");
		work.stop("sentBack");
		commands.execute(Command.MOVE_TO_RECURRING, "sentBack");

		newDay.run(TODAY);

		assertThat(status("tbd")).isEqualTo(Status.TBD);
		assertThat(status("sentBack")).isEqualTo(Status.TODO);
	}

	@Test
	public void unblockAfterNewDayGivesTodo() {
		recurring("a");
		work.start("a");
		work.block("a");
		newDay.run(TODAY);

		work.unblock("a");

		assertThat(status("a")).isEqualTo(Status.TODO);
	}

	@Test
	public void startedRecurringItemOfAnotherActiveItemGetsARecordWhenInterrupted() {
		recurring("a");
		pending("b");
		work.start("a");

		work.start("b");

		assertThat(board.records().topList()).hasSize(1);
		assertThat(items.in(Place.RECURRING)).containsExactly("a");
		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("b", "a");
	}
}

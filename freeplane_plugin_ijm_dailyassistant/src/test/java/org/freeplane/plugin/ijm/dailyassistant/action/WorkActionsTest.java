package org.freeplane.plugin.ijm.dailyassistant.action;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;
import org.freeplane.plugin.ijm.dailyassistant.model.TimeLogEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;
import org.junit.Test;

public class WorkActionsTest extends ActionTestBase {

	@Test
	public void startingAnotherItemRecordsAndKeepsTheInterruptedOne() {
		pending("a", "b");
		work.start("a");
		work.pause("a", "Lunch", null);

		work.start("b");

		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("b", "a");
		assertThat(items.isPaused()).isFalse();
		assertThat(status("b")).isEqualTo(Status.IN_PROGRESS);
		assertThat(board.records().topList()).extracting(WorkRecord::nodeId).containsExactly("a");
		assertThat(board.timeLog()).filteredOn(entry -> !entry.end().isPresent())
				.extracting(TimeLogEntry::nodeId).containsExactly("b");
	}

	@Test
	public void recordsSessionAndPauseTimes() {
		pending("a");
		work.start("a");
		hours(1);
		work.pause("a", "Call", "boss");
		hours(1);
		work.resume("a");
		hours(1);

		work.stop("a");

		TimeLogEntry session = board.timeLog().get(0);
		TimeLogEntry pause = board.timeLog().get(1);
		assertThat(session.end().get()).isEqualTo(session.start().plusSeconds(3 * 3600));
		assertThat(pause.end().get()).isEqualTo(pause.start().plusSeconds(3600));
		assertThat(pause.pauseReason()).contains("Call");
		assertThat(pause.pauseNote()).contains("boss");
		assertThat(items.activeNodeId()).isEmpty();
		assertThat(board.records().topList()).hasSize(1);
	}

	@Test
	public void closingPausesAnActiveItemWithTheClosedReasonAndStopsNothing() {
		pending("a");
		work.start("a");

		work.pauseForClosing();

		assertThat(items.activeNodeId()).contains("a");
		assertThat(items.isPaused()).isTrue();
		assertThat(board.records().topList()).isEmpty();
		TimeLogEntry pause = board.timeLog().get(board.timeLog().size() - 1);
		assertThat(pause.pauseReason()).contains("Closed");
		assertThat(pause.pauseNote()).isEmpty();
		assertThat(pause.end()).isEmpty();
	}

	@Test
	public void closingLeavesAnAlreadyPausedItemUnchanged() {
		pending("a");
		work.start("a");
		work.pause("a", "Other", "x");
		int entries = board.timeLog().size();

		work.pauseForClosing();

		assertThat(board.timeLog()).hasSize(entries);
		assertThat(board.timeLog().get(entries - 1).pauseReason()).contains("Other");
		assertThat(items.activeNodeId()).contains("a");
	}

	@Test
	public void closingWithNothingActiveChangesNothing() {
		pending("a");

		work.pauseForClosing();

		assertThat(board.timeLog()).isEmpty();
		assertThat(items.isPaused()).isFalse();
	}

	@Test
	public void closedPauseIsNotWorkTimeAfterResuming() {
		pending("a");
		work.start("a");
		work.pauseForClosing();
		work.resume("a");

		assertThat(items.isPaused()).isFalse();
		assertThat(board.timeLog().get(board.timeLog().size() - 1).end()).isPresent();
	}

	@Test
	public void finishingTheActiveItemRecordsItAsDoneAndRemovesIt() {
		pending("a");
		work.start("a");

		work.finish("a");

		assertThat(items.find("a")).isEmpty();
		assertThat(status("a")).isEqualTo(Status.DONE);
		assertThat(board.records().topList()).extracting(WorkRecord::status).containsExactly(Status.DONE);
	}

	@Test
	public void finishingAnInterruptedItemRecordsItAsDoneAndRemovesIt() {
		pending("a", "b");
		work.start("a");
		work.start("b");

		work.finish("a");

		assertThat(items.find("a")).isEmpty();
		assertThat(board.records().topList()).extracting(WorkRecord::status)
				.containsExactly(Status.DONE);
	}

	@Test
	public void finishingAnInactiveItemWithoutRecordAddsOneWithoutSession() {
		pending("a");

		work.finish("a");

		assertThat(board.records().topList()).extracting(WorkRecord::status).containsExactly(Status.DONE);
		assertThat(board.records().topList().get(0).hasSession()).isFalse();
	}

	@Test
	public void markingIrrelevantFlipsTheExistingRecordInPlace() {
		pending("a", "b");
		work.start("a");
		work.start("b");

		work.markIrrelevant("a");

		assertThat(board.records().topList()).extracting(WorkRecord::status).containsExactly(Status.IRRELEVANT);
	}

	@Test
	public void reopeningFlipsTheDoneRecordAndPutsTheItemOnTheBottomList() {
		pending("a", "b");
		work.start("a");
		work.finish("a");

		work.reopen("a");

		assertThat(board.records().topList()).extracting(WorkRecord::status).containsExactly(Status.IN_PROGRESS);
		assertThat(status("a")).isEqualTo(Status.TODO);
		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("a");
		assertThat(items.in(Place.PENDING)).containsExactly("b");
	}

	@Test
	public void reopeningTheOnlyRecordWithoutTimeRemovesItAndGoesToPending() {
		pending("a");
		work.finish("a");

		work.reopen("a");

		assertThat(board.records().topList()).isEmpty();
		assertThat(items.in(Place.PENDING)).containsExactly("a");
	}

	@Test
	public void reopeningARecordWithoutTimeWhenTheItemHasOthersGoesToBottomList() {
		pending("a");
		work.start("a");
		work.stop("a");
		work.finish("a");
		board.records().addToTopList(new WorkRecord("a", "a", Status.DONE, false, java.util.Collections.emptyList(),
				null, null).withoutSession());

		work.reopen("a");

		assertThat(board.records().topList()).hasSize(1);
		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("a");
	}

	@Test
	public void reopeningWithAnActiveItemPutsItBehindTheActiveOne() {
		pending("a", "b");
		work.start("a");
		work.finish("a");
		work.start("b");

		work.reopen("a");

		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("b", "a");
	}

	@Test
	public void reopeningWithoutADoneRecordGoesToPending() {
		pending("a");
		work.finish("a");
		board.records().moveTopListToHistory(java.time.LocalDate.of(2026, 1, 1));

		work.reopen("a");

		assertThat(items.in(Place.PENDING)).containsExactly("a");
		assertThat(board.records().topList()).isEmpty();
	}

	@Test
	public void finishedItemLeavesPendingAndBacklogAndIsRecorded() {
		pending("a");
		actions.create("b", CreateTarget.BACKLOG);

		work.finish("a");
		work.markIrrelevant("b");

		assertThat(items.all()).isEmpty();
		assertThat(board.records().topList()).extracting(WorkRecord::status)
				.containsExactly(Status.DONE, Status.IRRELEVANT);
	}

	@Test
	public void finishedUrgentItemInPendingStaysOnlyInUrgentUntilUnmarked() {
		pending("a");
		actions.markUrgent("a");

		work.finish("a");

		assertThat(items.urgent()).containsExactly("a");
		assertThat(items.placeOf("a")).isEmpty();

		actions.unmarkUrgent("a");

		assertThat(items.find("a")).isEmpty();
	}

	@Test
	public void finishedUrgentItemStaysOnlyInUrgent() {
		urgent("a");
		work.start("a");

		work.finish("a");

		assertThat(items.urgent()).containsExactly("a");
		assertThat(items.placeOf("a")).isEmpty();
	}

	@Test
	public void blockedItemStaysAndReturnsToItsStateWhenUnblocked() {
		pending("a", "b");
		work.start("a");

		work.block("a");
		work.block("b");

		assertThat(items.activeNodeId()).isEmpty();
		assertThat(board.records().topList()).extracting(WorkRecord::status).containsExactly(Status.BLOCKED);
		assertThat(availability.isAvailable(BoardAction.START, "a")).isFalse();

		work.unblock("a");
		work.unblock("b");

		assertThat(status("a")).isEqualTo(Status.IN_PROGRESS);
		assertThat(status("b")).isEqualTo(Status.TODO);
		assertThat(items.in(Place.PENDING)).containsExactly("b");
	}

	@Test
	public void recordKeepsTheStartAndTheWorkTimeWithoutPauses() {
		pending("a");
		java.time.Instant start = clock.instant();
		work.start("a");
		hours(1);
		work.pause("a", "Lunch", null);
		hours(2);
		work.resume("a");
		hours(3);
		work.stop("a");

		org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord record = board.records().topList().get(0);

		assertThat(record.sessionStart()).contains(start);
		assertThat(record.workTime()).contains(java.time.Duration.ofHours(4));
	}

	@Test
	public void recordOfAFinishedItemThatWasNotActiveHasNoSession() {
		pending("a");

		work.finish("a");

		org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord record = board.records().topList().get(0);
		assertThat(record.hasSession()).isFalse();
		assertThat(record.sessionStart()).isEmpty();
	}

	@Test
	public void undeterminedItemNeedsSetTodoBeforeStarting() {
		pending("a");
		work.undetermine("a");
		assertThatThrownBy(() -> work.start("a")).isInstanceOf(IllegalStateException.class);

		work.setTodo("a");

		assertThat(availability.isAvailable(BoardAction.START, "a")).isTrue();
	}

	@Test
	public void reopenedItemIsNeverStartedAndOnTopOfPending() {
		pending("a", "b");
		work.start("a");
		work.finish("a");
		board.records().moveTopListToHistory(java.time.LocalDate.of(2026, 1, 1));

		work.reopen("a");

		assertThat(items.in(Place.PENDING)).containsExactly("a", "b");
		assertThat(items.find("a").get().isStarted()).isFalse();
		assertThat(status("a")).isEqualTo(Status.TODO);
	}

	@Test
	public void setTodoChangesOnlyTheStatusOfAStartedItem() {
		pending("a", "b");
		work.start("a");
		work.start("b");

		assertThat(availability.isAvailable(BoardAction.SET_TODO, "b")).isFalse();
		assertThat(availability.isAvailable(BoardAction.SET_TODO, "a")).isTrue();
		work.setTodo("a");

		assertThat(status("a")).isEqualTo(Status.TODO);
		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("b", "a");
		assertThat(items.activeNodeId()).contains("b");
		assertThat(items.find("a").get().isStarted()).isTrue();
		assertThat(availability.isAvailable(BoardAction.SET_TODO, "a")).isFalse();
		assertThat(availability.isAvailable(BoardAction.START, "a")).isTrue();
	}

	@Test
	public void setTodoOnABlockedItemRemovesTheBlock() {
		pending("a");
		work.block("a");

		work.setTodo("a");

		assertThat(status("a")).isEqualTo(Status.TODO);
		assertThat(board.nodeEntries().find("a").get().statusBeforeBlock()).isEmpty();
	}

	@Test
	public void setTodoIsNotOfferedForTodoDoneInformationOrNodesWithoutStatus() {
		pending("a", "b");
		work.start("b");
		work.finish("b");
		work.setInformation("c");

		assertThat(availability.isAvailable(BoardAction.SET_TODO, "a")).isFalse();
		assertThat(availability.isAvailable(BoardAction.SET_TODO, "b")).isFalse();
		assertThat(availability.isAvailable(BoardAction.SET_TODO, "c")).isFalse();
		assertThat(availability.isAvailable(BoardAction.SET_TODO, "unknown")).isFalse();
	}

	@Test
	public void setTodoIsNotOfferedForStartedIrrelevantItemShownOnlyInUrgent() {
		urgent("a");
		urgent("b");
		work.start("a");
		work.markIrrelevant("a");
		work.markIrrelevant("b");

		assertThat(availability.isAvailable(BoardAction.SET_TODO, "a")).isFalse();
		assertThat(availability.isAvailable(BoardAction.SET_TODO, "b")).isTrue();
	}

	@Test
	public void informationNeedsANodeWithoutAnItem() {
		pending("a");
		assertThatThrownBy(() -> work.setInformation("a")).isInstanceOf(IllegalStateException.class);

		work.setInformation("b");

		assertThat(status("b")).isEqualTo(Status.INFORMATION);
	}

	@Test
	public void startCreatesTheMissingItemOnTopOfTheBottomList() {
		pending("a");
		work.start("a");

		work.start("b");

		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("b", "a");
		assertThat(items.in(Place.PENDING)).isEmpty();
		assertThat(items.activeNodeId()).contains("b");
		assertThat(items.find("b").get().isStarted()).isTrue();
		assertThat(status("b")).isEqualTo(Status.IN_PROGRESS);
		assertThat(board.records().topList()).extracting(WorkRecord::nodeId).containsExactly("a");
	}

	@Test
	public void startWithoutAnItemTakesAnyStatus() {
		for (Status previous : Status.values()) {
			String nodeId = previous.name();
			board.nodeEntries().setStatus(nodeId, previous);

			work.start(nodeId);

			assertThat(status(nodeId)).as(nodeId).isEqualTo(Status.IN_PROGRESS);
			assertThat(board.nodeEntries().find(nodeId).get().statusBeforeBlock()).as(nodeId).isEmpty();
		}
	}

	@Test
	public void startedUrgentNodeWithoutAnItemShowsInUrgentToo() {
		board.nodeEntries().markUrgent("a");

		work.start("a");

		assertThat(items.urgent()).containsExactly("a");
		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("a");
	}

	@Test
	public void offersActionsByState() {
		pending("a");
		assertThat(availability.availableFor("a")).containsExactlyInAnyOrder(BoardAction.START, BoardAction.BLOCK,
				BoardAction.FINISH, BoardAction.UNDETERMINE, BoardAction.MARK_IRRELEVANT, BoardAction.CREATE,
				BoardAction.MOVE, BoardAction.MARK_URGENT, BoardAction.REMOVE);

		work.start("a");
		assertThat(availability.availableFor("a")).containsExactlyInAnyOrder(BoardAction.PAUSE, BoardAction.STOP,
				BoardAction.BLOCK, BoardAction.FINISH, BoardAction.UNDETERMINE, BoardAction.MARK_IRRELEVANT,
				BoardAction.CREATE, BoardAction.MARK_URGENT);

		assertThat(availability.availableFor("unknown")).containsExactlyInAnyOrder(BoardAction.START,
				BoardAction.SET_INFORMATION, BoardAction.CREATE, BoardAction.MARK_URGENT);
	}
}

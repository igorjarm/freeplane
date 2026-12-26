package org.freeplane.plugin.ijm.dailyassistant.action;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;

import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.junit.Test;

public class CommandsTest extends ActionTestBase {
	private final Commands commands = new Commands(board, clock, recordFactory);

	@Test
	public void creatingAnExistingItemChangesNothing() {
		assertThat(commands.changesNothing(Command.CREATE_URGENT, "a")).isFalse();

		commands.execute(Command.CREATE_PENDING, "a");

		assertThat(commands.changesNothing(Command.CREATE_URGENT, "a")).isTrue();
	}

	@Test
	public void bookmarkingIsAvailableForAnyNodeWithoutABookmark() {
		assertThat(commands.isAvailable(Command.BOOKMARK, "a")).isTrue();
		assertThat(commands.isAvailable(Command.REMOVE_BOOKMARK, "a")).isFalse();

		commands.execute(Command.BOOKMARK, "a");

		assertThat(commands.isAvailable(Command.BOOKMARK, "a")).isFalse();
		assertThat(commands.isAvailable(Command.REMOVE_BOOKMARK, "a")).isTrue();
		assertThat(board.bookmarks().all()).containsExactly("a");
	}

	@Test
	public void bookmarkingAnAlreadyBookmarkedNodeChangesNothing() {
		assertThat(commands.changesNothing(Command.BOOKMARK, "a")).isFalse();

		commands.execute(Command.BOOKMARK, "a");

		assertThat(commands.changesNothing(Command.BOOKMARK, "a")).isTrue();
	}

	@Test
	public void removingABookmarkLeavesTheRestOfTheBoardAlone() {
		pending("a");
		work.start("a");
		commands.execute(Command.BOOKMARK, "a");

		commands.execute(Command.REMOVE_BOOKMARK, "a");

		assertThat(board.bookmarks().all()).isEmpty();
		assertThat(items.activeNodeId()).contains("a");
		assertThat(status("a")).isEqualTo(org.freeplane.plugin.ijm.dailyassistant.model.Status.IN_PROGRESS);
	}

	@Test
	public void bookmarkingTouchesNeitherTheStatusNorTheLastActionDate() {
		commands.execute(Command.BOOKMARK, "a");

		assertThat(board.nodeEntries().find("a")).isEmpty();
		assertThat(items.find("a")).isEmpty();
		assertThat(board.lastActionDate()).isEmpty();
	}

	@Test
	public void bookmarksAreNeverInTheContextMenuOfAnItemOrRecord() {
		pending("a");
		commands.execute(Command.BOOKMARK, "a");

		assertThat(commands.isInContextMenu(Command.BOOKMARK, "a", false)).isFalse();
		assertThat(commands.isInContextMenu(Command.REMOVE_BOOKMARK, "a", false)).isFalse();
		assertThat(commands.isInContextMenu(Command.REMOVE_BOOKMARK, "a", true)).isFalse();
	}

	@Test
	public void bookmarksAtPositionsAndReorderingKeepEveryBookmark() {
		commands.bookmark("a", 0);
		commands.bookmark("b", 0);
		commands.bookmark("c", 1);

		commands.moveBookmark("b", 2);

		assertThat(board.bookmarks().all()).containsExactly("c", "a", "b");
	}

	@Test
	public void movesToTheEndOfTheTarget() {
		pending("a", "b");

		commands.execute(Command.MOVE_TO_PENDING, "a");

		assertThat(items.in(Place.PENDING)).containsExactly("b", "a");
	}

	@Test
	public void gotoNeedsAnItem() {
		assertThat(commands.isAvailable(Command.GOTO, "a")).isFalse();
		pending("a");

		assertThat(commands.isAvailable(Command.GOTO, "a")).isTrue();
	}

	@Test
	public void recordOfAFinishedNodeOffersReopenOnly() {
		pending("a", "b");
		work.start("a");
		work.start("b");
		work.finish("a");

		assertThat(Arrays.stream(Command.values())
				.filter(command -> commands.isInContextMenu(command, "a", true)))
				.containsExactly(Command.REOPEN);
	}

	@Test
	public void recordOfAnUnfinishedNodeOffersNoChange() {
		pending("a");
		work.start("a");
		work.stop("a");

		assertThat(Arrays.stream(Command.values())
				.filter(command -> commands.isInContextMenu(command, "a", true)))
				.isEmpty();
	}

	@Test
	public void contextMenuOfALiveItemLeavesOutCreateAndGoto() {
		pending("a");

		assertThat(commands.isInContextMenu(Command.START, "a", false)).isTrue();
		assertThat(commands.isInContextMenu(Command.CREATE_PENDING, "a", false)).isFalse();
		assertThat(commands.isInContextMenu(Command.GOTO, "a", false)).isFalse();
	}

	@Test
	public void startNewIsAvailableForAnyNodeAndEveryUnfinishedOrFinishedItem() {
		assertThat(commands.isAvailable(Command.START_NEW, "unknown")).isTrue();
		pending("a", "b", "c");
		work.start("a");
		work.block("b");
		work.finish("c");

		for (String nodeId : new String[] { "a", "b", "c" })
			assertThat(commands.isInContextMenu(Command.START_NEW, nodeId, false)).as(nodeId).isTrue();
	}

	@Test
	public void startNewIsNotOfferedOnRecords() {
		pending("a");
		work.start("a");
		work.stop("a");

		assertThat(commands.isInContextMenu(Command.START_NEW, "a", true)).isFalse();
	}

	@Test
	public void startNewStartsTheNewNodeAndLeavesTheParentAlone() {
		pending("parent");
		work.start("parent");

		commands.startNew("child");

		assertThat(items.activeNodeId()).contains("child");
		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("child", "parent");
		assertThat(status("child")).isEqualTo(org.freeplane.plugin.ijm.dailyassistant.model.Status.IN_PROGRESS);
		assertThat(status("parent")).isEqualTo(org.freeplane.plugin.ijm.dailyassistant.model.Status.IN_PROGRESS);
		assertThat(board.nodeEntries().isUrgent("child")).isFalse();
		assertThat(board.records().topList()).hasSize(1);
	}

	@Test
	public void startNewKeepsAPendingParentInPending() {
		pending("parent");

		commands.startNew("child");

		assertThat(items.in(Place.PENDING)).containsExactly("parent");
		assertThat(items.activeNodeId()).contains("child");
	}

	@Test
	public void startNewDoesNotMakeTheChildUrgentWhenTheParentIsUrgent() {
		urgent("parent");

		commands.startNew("child");

		assertThat(board.nodeEntries().isUrgent("child")).isFalse();
		assertThat(board.nodeEntries().isUrgent("parent")).isTrue();
	}

	@Test
	public void everyBoardChangingCommandCanBeExecuted() {
		for (Command command : Command.values()) {
			if (command == Command.GOTO || command == Command.PAUSE || command == Command.START_NEW
					|| command == Command.COMPLETE || command == Command.UNCOMPLETE)
				continue;
			ActionTestBase fresh = new ActionTestBase();
			Commands freshCommands = new Commands(fresh.board, fresh.clock, fresh.recordFactory);
			prepare(fresh, command);

			assertThat(freshCommands.isAvailable(command, "a")).as(command.name()).isTrue();
			freshCommands.execute(command, "a");
		}
	}

	private static void prepare(ActionTestBase fixture, Command command) {
		if (command == Command.REMOVE_BOOKMARK) {
			fixture.board.bookmarks().add("a");
			return;
		}
		if (command == Command.SET_INFORMATION || command.name().startsWith("CREATE") || command == Command.MARK_URGENT
				|| command == Command.BOOKMARK)
			return;
		if (command == Command.UNMARK_URGENT) {
			fixture.urgent("a");
			return;
		}
		fixture.pending("a");
		if (command == Command.RESUME) {
			fixture.work.start("a");
			fixture.work.pause("a", "Other", null);
		}
		else if (command == Command.STOP)
			fixture.work.start("a");
		else if (command == Command.UNBLOCK)
			fixture.work.block("a");
		else if (command == Command.REOPEN)
			fixture.work.finish("a");
		else if (command == Command.SET_TODO)
			fixture.work.undetermine("a");
	}

	@Test
	public void completeCommandsAreUnavailableWithoutACompletion() {
		assertThat(commands.isAvailable(Command.COMPLETE, "a")).isFalse();
		assertThat(commands.isAvailable(Command.UNCOMPLETE, "a")).isFalse();
	}

	@Test
	public void completedNodeOffersUncompleteOnItsRecord() {
		pending("a");
		work.start("a");
		work.finish("a");
		Completion completion = new Completion(board, clock, new CompletionTestTree("a", "root"));
		Commands withCompletion = new Commands(board, clock, recordFactory, completion);
		completion.markCompleted("a", "root");

		assertThat(Arrays.stream(Command.values())
				.filter(command -> withCompletion.isInContextMenu(command, "a", true)))
				.containsExactlyInAnyOrder(Command.REOPEN, Command.UNCOMPLETE);
	}
}

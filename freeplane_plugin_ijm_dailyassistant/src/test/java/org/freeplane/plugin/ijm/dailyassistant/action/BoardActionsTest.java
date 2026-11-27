package org.freeplane.plugin.ijm.dailyassistant.action;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;
import org.junit.Test;

public class BoardActionsTest extends ActionTestBase {

	@Test
	public void createSetsTodoAndKeepsAnExistingItem() {
		work.setInformation("a");

		assertThat(actions.create("a", CreateTarget.BACKLOG)).isTrue();
		assertThat(actions.create("a", CreateTarget.URGENT)).isFalse();

		assertThat(status("a")).isEqualTo(Status.TODO);
		assertThat(items.in(Place.BACKLOG)).containsExactly("a");
		assertThat(board.nodeEntries().isUrgent("a")).isFalse();
	}

	@Test
	public void createsAtTheChosenPosition() {
		pending("a");

		actions.create("b", Place.PENDING, 0);

		assertThat(items.in(Place.PENDING)).containsExactly("b", "a");
		assertThatThrownBy(() -> actions.create("c", Place.BOTTOM_LIST, 0))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	public void flaggedNodeGetsAnUrgentItemInTheChosenPlace() {
		actions.markUrgent("a");

		pending("a");

		assertThat(items.urgent()).containsExactly("a");
		assertThat(items.in(Place.PENDING)).containsExactly("a");
		assertThat(availability.isAvailable(BoardAction.MOVE, "a")).isFalse();
	}

	@Test
	public void interruptedItemCanBeSentBackKeepingItsStatus() {
		pending("a", "b");
		work.start("a");
		work.start("b");

		actions.move("a", Place.BACKLOG, 0);

		assertThat(items.in(Place.BACKLOG)).containsExactly("a");
		assertThat(status("a")).isEqualTo(Status.IN_PROGRESS);
		assertThat(availability.isAvailable(BoardAction.MOVE, "b")).isFalse();
	}

	@Test
	public void unmarkingMovesNeverStartedUrgentItemToTopOfPending() {
		pending("a");
		urgent("b");

		actions.unmarkUrgent("b");

		assertThat(items.in(Place.PENDING)).containsExactly("b", "a");
		assertThat(items.urgent()).isEmpty();
	}

	@Test
	public void unmarkingFinishedStartedItemShownOnlyInUrgentRemovesIt() {
		urgent("a");
		work.start("a");
		work.finish("a");

		actions.unmarkUrgent("a");

		assertThat(items.find("a")).isEmpty();
		assertThat(status("a")).isEqualTo(Status.DONE);
		assertThat(board.records().topList()).hasSize(1);
	}

	@Test
	public void unmarkingStartedItemRemovesOnlyTheFlag() {
		urgent("a");
		work.start("a");

		actions.unmarkUrgent("a");

		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("a");
		assertThat(board.nodeEntries().isUrgent("a")).isFalse();
	}

	@Test
	public void removedItemKeepsStatusAndFlag() {
		urgent("a");

		actions.remove("a");

		assertThat(items.find("a")).isEmpty();
		assertThat(status("a")).isEqualTo(Status.TODO);
		assertThat(board.nodeEntries().isUrgent("a")).isTrue();
	}
}

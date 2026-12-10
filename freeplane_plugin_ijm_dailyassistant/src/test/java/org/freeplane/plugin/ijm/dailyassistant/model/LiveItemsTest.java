package org.freeplane.plugin.ijm.dailyassistant.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;

import org.junit.Test;

public class LiveItemsTest {
	private final MutableClock clock = new MutableClock("2026-11-27T10:00:00Z");
	private final Board board = new Board(clock);
	private final LiveItems items = board.liveItems();

	private void addPending(String nodeId) {
		items.add(new LiveItem(nodeId, false, false), Place.PENDING, items.in(Place.PENDING).size());
	}

	@Test
	public void keepsUserOrder() {
		addPending("a");
		addPending("b");
		addPending("c");

		items.move("c", Place.PENDING, 0);
		items.move("a", Place.PENDING, 2);

		assertThat(items.in(Place.PENDING)).containsExactly("c", "b", "a");
	}

	private void addRecurring(String nodeId) {
		items.add(new LiveItem(nodeId, false, false), Place.RECURRING, items.in(Place.RECURRING).size());
	}

	@Test
	public void activatedRecurringItemHasTwoPlaces() {
		addRecurring("a");

		items.activate("a");

		assertThat(items.placesOf("a")).containsExactlyInAnyOrder(Place.RECURRING, Place.BOTTOM_LIST);
		assertThat(items.isRecurring("a")).isTrue();
		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("a");
	}

	@Test
	public void movingAStartedRecurringItemOutKeepsItsBottomListPlace() {
		addRecurring("a");
		items.activate("a");
		items.deactivate();

		items.move("a", Place.BACKLOG, 0);

		assertThat(items.placesOf("a")).containsExactlyInAnyOrder(Place.BACKLOG, Place.BOTTOM_LIST);
	}

	@Test
	public void movingAnItemIntoRecurringLeavesEveryOtherPlace() {
		addPending("a");
		items.activate("a");
		items.deactivate();

		items.move("a", Place.RECURRING, 0);

		assertThat(items.placesOf("a")).containsExactly(Place.RECURRING);
	}

	@Test
	public void leavingTheBottomListAndForgettingStartedKeepsRecurring() {
		addRecurring("a");
		items.activate("a");
		items.deactivate();

		items.leaveBottomList("a");
		items.forgetStarted("a");

		assertThat(items.placesOf("a")).containsExactly(Place.RECURRING);
		assertThat(items.find("a").get().isStarted()).isFalse();
	}

	@Test
	public void secondPlaceIsOnlyForRecurringItems() {
		addPending("a");

		assertThatThrownBy(() -> items.addBottomListPlaceOfRecurring("a", 0))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	public void movedItemHasOnlyTheNewPlace() {
		addPending("a");

		items.move("a", Place.BACKLOG, 0);

		assertThat(items.in(Place.PENDING)).isEmpty();
		assertThat(items.placeOf("a")).contains(Place.BACKLOG);
	}

	@Test
	public void rejectedMoveChangesNothing() {
		addPending("a");

		assertThatThrownBy(() -> items.move("a", Place.BACKLOG, 1)).isInstanceOf(IndexOutOfBoundsException.class);

		assertThat(items.in(Place.PENDING)).containsExactly("a");
	}

	@Test
	public void allowsOneItemPerNode() {
		addPending("a");

		assertThatThrownBy(() -> addPending("a")).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	public void activatedItemIsStartedAndFirstInBottomList() {
		addPending("a");
		addPending("b");

		items.activate("a");
		items.activate("b");

		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("b", "a");
		assertThat(items.in(Place.PENDING)).isEmpty();
		assertThat(items.activeNodeId()).contains("b");
		assertThat(items.find("a").get().isStarted()).isTrue();
	}

	@Test
	public void restartedItemReturnsToTheTop() {
		addPending("a");
		addPending("b");
		items.activate("a");
		items.activate("b");

		items.activate("a");

		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("a", "b");
	}

	@Test
	public void deactivationKeepsTheOrder() {
		addPending("a");
		items.activate("a");
		items.pause();

		items.deactivate();

		assertThat(items.activeNodeId()).isEmpty();
		assertThat(items.isPaused()).isFalse();
		assertThat(items.in(Place.BOTTOM_LIST)).containsExactly("a");
	}

	@Test
	public void activationEndsAPause() {
		addPending("a");
		addPending("b");
		items.activate("a");
		items.pause();

		items.activate("b");

		assertThat(items.isPaused()).isFalse();
	}

	@Test
	public void pauseNeedsAnActiveItem() {
		assertThatThrownBy(items::pause).isInstanceOf(IllegalStateException.class);
	}

	@Test
	public void activeItemCannotBeMovedOrRemoved() {
		addPending("a");
		items.activate("a");

		assertThatThrownBy(() -> items.move("a", Place.PENDING, 0)).isInstanceOf(IllegalStateException.class);
		assertThatThrownBy(() -> items.remove("a")).isInstanceOf(IllegalStateException.class);
	}

	@Test
	public void nothingGoesAboveTheActiveItem() {
		addPending("a");
		addPending("b");
		items.activate("a");

		assertThatThrownBy(() -> items.move("b", Place.BOTTOM_LIST, 0)).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	public void removedItemLeavesItsPlace() {
		addPending("a");

		items.remove("a");

		assertThat(items.find("a")).isEmpty();
		assertThat(items.in(Place.PENDING)).isEmpty();
	}

	@Test
	public void urgentListIsOrderedByTimeOfFlagging() {
		addPending("a");
		addPending("b");
		board.nodeEntries().markUrgent("b");
		clock.advance(Duration.ofMinutes(1));
		board.nodeEntries().markUrgent("a");

		assertThat(items.urgent()).containsExactly("b", "a");
		assertThat(items.in(Place.PENDING)).containsExactly("a", "b");
	}

	@Test
	public void flaggedNodeWithoutItemIsNotListedAsUrgent() {
		board.nodeEntries().markUrgent("a");

		assertThat(items.urgent()).isEmpty();
	}

	@Test
	public void onlyUrgentItemCanBeWithoutAPlace() {
		addPending("a");

		assertThatThrownBy(() -> items.leavePlace("a")).isInstanceOf(IllegalStateException.class);
		assertThatThrownBy(() -> items.addWithoutPlace(new LiveItem("b", false, true)))
				.isInstanceOf(IllegalStateException.class);
	}

	@Test
	public void urgentItemWithoutAPlaceKeepsItsFlag() {
		board.nodeEntries().markUrgent("a");
		items.addWithoutPlace(new LiveItem("a", false, true));

		assertThatThrownBy(() -> board.unmarkUrgent("a")).isInstanceOf(IllegalStateException.class);

		assertThat(items.urgent()).containsExactly("a");
		assertThat(items.placeOf("a")).isEmpty();
	}
}

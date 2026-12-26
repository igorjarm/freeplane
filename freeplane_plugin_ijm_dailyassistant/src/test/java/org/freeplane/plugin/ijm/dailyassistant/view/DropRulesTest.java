package org.freeplane.plugin.ijm.dailyassistant.view;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

public class DropRulesTest {
	@Test
	public void movesItemsOnlyIntoPendingAndBacklog() {
		assertThat(DropRules.forItem(Area.EXECUTION, Area.BACKLOG, true)).isEqualTo(DropRules.Effect.MOVE);
		assertThat(DropRules.forItem(Area.PENDING, Area.PENDING, false)).isEqualTo(DropRules.Effect.REJECT);
		assertThat(DropRules.forItem(Area.PENDING, Area.URGENT, true)).isEqualTo(DropRules.Effect.REJECT);
		assertThat(DropRules.forItem(Area.URGENT, Area.PENDING, true)).isEqualTo(DropRules.Effect.REJECT);
	}

	@Test
	public void recurringTakesPartInMovesAndCreates() {
		assertThat(DropRules.forItem(Area.PENDING, Area.RECURRING, true)).isEqualTo(DropRules.Effect.MOVE);
		assertThat(DropRules.forItem(Area.RECURRING, Area.BACKLOG, true)).isEqualTo(DropRules.Effect.MOVE);
		assertThat(DropRules.forItem(Area.RECURRING, Area.RECURRING, true)).isEqualTo(DropRules.Effect.MOVE);
		assertThat(DropRules.forItem(Area.EXECUTION, Area.RECURRING, true)).isEqualTo(DropRules.Effect.MOVE);
		assertThat(DropRules.forItem(Area.RECURRING, Area.EXECUTION, true)).isEqualTo(DropRules.Effect.REJECT);
		assertThat(DropRules.forItem(Area.RECURRING, Area.URGENT, true)).isEqualTo(DropRules.Effect.REJECT);
		assertThat(DropRules.forNode(Area.RECURRING, false)).isEqualTo(DropRules.Effect.CREATE);
		assertThat(DropRules.forNode(Area.RECURRING, true)).isEqualTo(DropRules.Effect.SELECT);
	}

	@Test
	public void createsFromANodeOrSelectsItsItem() {
		assertThat(DropRules.forNode(Area.URGENT, false)).isEqualTo(DropRules.Effect.CREATE);
		assertThat(DropRules.forNode(Area.PENDING, true)).isEqualTo(DropRules.Effect.SELECT);
		assertThat(DropRules.forNode(Area.EXECUTION, false)).isEqualTo(DropRules.Effect.REJECT);
	}

	@Test
	public void bookmarksTakeNodesAndReorderOnlyTheirOwnRows() {
		assertThat(DropRules.forNode(Area.BOOKMARKS, false, false)).isEqualTo(DropRules.Effect.BOOKMARK);
		assertThat(DropRules.forNode(Area.BOOKMARKS, true, false)).isEqualTo(DropRules.Effect.BOOKMARK);
		assertThat(DropRules.forNode(Area.BOOKMARKS, false, true)).isEqualTo(DropRules.Effect.SELECT);
		assertThat(DropRules.forNode(Area.PENDING, false, true)).isEqualTo(DropRules.Effect.CREATE);
		assertThat(DropRules.forItem(Area.BOOKMARKS, Area.BOOKMARKS, false)).isEqualTo(DropRules.Effect.REORDER_BOOKMARK);
	}

	@Test
	public void aBookmarkRowIsRejectedEverywhereElseAndNothingElseIsAcceptedOnBookmarks() {
		for (Area target : new Area[] { Area.PENDING, Area.RECURRING, Area.BACKLOG, Area.URGENT, Area.EXECUTION,
				Area.TOP_LIST, Area.HISTORY })
			assertThat(DropRules.forItem(Area.BOOKMARKS, target, true)).isEqualTo(DropRules.Effect.REJECT);
		for (Area source : new Area[] { Area.PENDING, Area.RECURRING, Area.BACKLOG, Area.URGENT, Area.EXECUTION,
				Area.TOP_LIST, Area.HISTORY })
			assertThat(DropRules.forItem(source, Area.BOOKMARKS, true)).isEqualTo(DropRules.Effect.REJECT);
	}

	@Test
	public void insertsBeforeTheShownItemEvenIfSomeAreNotShown() {
		assertThat(DropRules.insertionIndex(asList("a", "cut", "b"), asList("a", "b"), 1, "new")).isEqualTo(2);
		assertThat(DropRules.insertionIndex(asList("a", "b", "c"), asList("a", "b", "c"), 2, "a")).isEqualTo(1);
		assertThat(DropRules.insertionIndex(asList("a", "b"), asList("a", "b"), 0, "a")).isEqualTo(0);
		assertThat(DropRules.insertionIndex(asList("a"), asList("a"), 1, "new")).isEqualTo(1);
	}
}

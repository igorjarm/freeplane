package org.freeplane.plugin.ijm.dailyassistant.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;

import org.junit.Test;

public class BookmarksTest {
	private final Board board = new Board(Clock.systemUTC());
	private final Bookmarks bookmarks = board.bookmarks();

	@Test
	public void keepsTheOrderInWhichBookmarksWereAdded() {
		bookmarks.add("a");
		bookmarks.add("b");

		assertThat(bookmarks.all()).containsExactly("a", "b");
	}

	@Test
	public void aNodeHasAtMostOneBookmark() {
		assertThat(bookmarks.add("a")).isTrue();
		assertThat(bookmarks.add("a")).isFalse();
		assertThat(bookmarks.add("a", 0)).isFalse();

		assertThat(bookmarks.all()).containsExactly("a");
	}

	@Test
	public void addsAtAGivenPositionWithinTheList() {
		bookmarks.add("a");
		bookmarks.add("c");

		bookmarks.add("b", 1);
		bookmarks.add("first", -3);
		bookmarks.add("last", 99);

		assertThat(bookmarks.all()).containsExactly("first", "a", "b", "c", "last");
	}

	@Test
	public void movesABookmarkWithinTheList() {
		bookmarks.add("a");
		bookmarks.add("b");
		bookmarks.add("c");

		bookmarks.move("a", 2);
		assertThat(bookmarks.all()).containsExactly("b", "c", "a");

		bookmarks.move("a", 0);
		assertThat(bookmarks.all()).containsExactly("a", "b", "c");
	}

	@Test
	public void cannotMoveANodeThatIsNotBookmarked() {
		assertThatThrownBy(() -> bookmarks.move("a", 0)).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	public void removesABookmark() {
		bookmarks.add("a");

		assertThat(bookmarks.remove("a")).isTrue();
		assertThat(bookmarks.remove("a")).isFalse();
		assertThat(bookmarks.contains("a")).isFalse();
	}

	@Test
	public void forgettingANodeRemovesItsBookmark() {
		bookmarks.add("a");
		bookmarks.add("b");

		board.forgetNode("a");

		assertThat(bookmarks.all()).containsExactly("b");
	}

	@Test
	public void snapshotRestoresTheBookmarks() {
		bookmarks.add("a");
		BoardSnapshot before = board.snapshot();
		bookmarks.add("b");
		bookmarks.remove("a");

		board.restore(before);

		assertThat(bookmarks.all()).containsExactly("a");
	}

	@Test
	public void bookmarksAddNoHighlight() {
		bookmarks.add("a");

		assertThat(Highlights.of(board).contains("a")).isFalse();
	}

	@Test
	public void aBookmarkedNodeKeepsItsHighlightFromItsLiveItem() {
		bookmarks.add("a");
		board.liveItems().add(new LiveItem("a", false, false), Place.PENDING, 0);

		assertThat(Highlights.of(board).contains("a")).isTrue();
		bookmarks.remove("a");
		assertThat(Highlights.of(board).contains("a")).isTrue();
	}

	@Test
	public void newBoardStartsWithTheBookmarksPaneCollapsed() {
		assertThat(board.viewState().collapsedSections()).contains(Section.BOOKMARKS);
	}
}

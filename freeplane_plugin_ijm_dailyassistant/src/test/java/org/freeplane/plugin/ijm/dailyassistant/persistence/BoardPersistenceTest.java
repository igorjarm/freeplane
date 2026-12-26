package org.freeplane.plugin.ijm.dailyassistant.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Collections;

import org.freeplane.core.io.ReadManager;
import org.freeplane.core.io.UnknownElementWriter;
import org.freeplane.core.io.UnknownElements;
import org.freeplane.core.io.WriteManager;
import org.freeplane.core.resources.ResourceController;
import org.freeplane.features.map.MapController;
import org.freeplane.features.map.MapModel;
import org.freeplane.features.map.MapReader;
import org.freeplane.features.map.MapWriter;
import org.freeplane.features.map.MapWriter.Mode;
import org.freeplane.features.map.NodeModel;
import org.freeplane.features.map.clipboard.MapClipboardController.CopiedNodeSet;
import org.freeplane.features.mode.Controller;
import org.freeplane.features.mode.MapExtensions;
import org.freeplane.features.mode.ModeController;
import org.freeplane.n3.nanoxml.XMLException;
import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.LiveItem;
import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.model.Section;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;
import org.freeplane.plugin.ijm.dailyassistant.model.TimeLogEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class BoardPersistenceTest {
	private static final String PLAIN_MAP = "<map version=\"freeplane 1.12.0\">"
			+ "<node TEXT=\"root\" ID=\"ID_1\"><node TEXT=\"child\" ID=\"ID_2\"/></node></map>";
	private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-27T10:00:00Z"), ZoneOffset.UTC);
	private static final LocalDate YESTERDAY = LocalDate.of(2026, 11, 26);

	private final FreeplaneIO withAssistant = new FreeplaneIO(true);
	private final FreeplaneIO withoutAssistant = new FreeplaneIO(false);
	private Controller previousController;

	@Before
	public void setUp() {
		previousController = Controller.getCurrentController();
		Controller controller = mock(Controller.class);
		ResourceController resources = mock(ResourceController.class);
		when(controller.getResourceController()).thenReturn(resources);
		when(resources.getProperty(anyString())).thenReturn("never");
		Controller.setCurrentController(controller);
	}

	@After
	public void tearDown() {
		Controller.setCurrentController(previousController);
	}

	private static class FreeplaneIO {
		private final ReadManager readManager = new ReadManager();
		private final MapReader mapReader = new MapReader(readManager);
		private final MapWriter mapWriter;

		FreeplaneIO(boolean assistantInstalled) {
			WriteManager writeManager = new WriteManager();
			MapController mapController = mock(MapController.class);
			when(mapController.getWriteManager()).thenReturn(writeManager);
			when(mapController.getModeController()).thenReturn(mock(ModeController.class));
			mapWriter = new MapWriter(mapController);
			readManager.addElementHandler("map", mapReader);
			writeManager.addElementWriter("map", mapWriter);
			writeManager.addAttributeWriter("map", mapWriter);
			UnknownElementWriter unknownElementWriter = new UnknownElementWriter();
			writeManager.addExtensionAttributeWriter(UnknownElements.class, unknownElementWriter);
			writeManager.addExtensionElementWriter(UnknownElements.class, unknownElementWriter);
			if (assistantInstalled)
				new BoardPersistence(CLOCK).register(readManager, writeManager);
		}

		MapModel load(String xml) throws IOException, XMLException {
			MapModel map = new MapModel((source, targetMap, withChildren) -> null, null, null);
			mapReader.createNodeTreeFromXml(map, new StringReader(xml), Mode.FILE);
			return map;
		}

		String save(MapModel map) throws IOException {
			StringWriter xml = new StringWriter();
			mapWriter.writeMapAsXml(map, xml, Mode.FILE, CopiedNodeSet.ALL_NODES, false);
			return xml.toString();
		}
	}

	private static Board fullBoard() {
		Board board = new Board(CLOCK);
		board.completedNodes().add("ID_completed", "ID_parent");
		board.bookmarks().add("ID_concept");
		board.bookmarks().add("ID_active");
		board.bookmarks().add("ID_first_concept", 0);
		board.nodeEntries().setStatus("ID_active", Status.IN_PROGRESS);
		board.nodeEntries().setStatus("ID_blocked", Status.TODO);
		board.nodeEntries().setStatus("ID_blocked", Status.BLOCKED);
		board.nodeEntries().markUrgent("ID_urgent");
		board.liveItems().add(new LiveItem("ID_blocked", false, false), Place.BACKLOG, 0);
		board.liveItems().add(new LiveItem("ID_second", false, false), Place.PENDING, 0);
		board.liveItems().add(new LiveItem("ID_first", false, false), Place.PENDING, 0);
		board.liveItems().add(new LiveItem("ID_waiting", true, false), Place.BOTTOM_LIST, 0);
		board.liveItems().add(new LiveItem("ID_active", false, false), Place.PENDING, 0);
		board.liveItems().add(new LiveItem("ID_recurring", true, false), Place.RECURRING, 0);
		board.liveItems().add(new LiveItem("ID_recurring_idle", false, false), Place.RECURRING, 1);
		board.liveItems().activate("ID_active");
		board.liveItems().addBottomListPlaceOfRecurring("ID_recurring", 1);
		board.liveItems().pause();
		board.liveItems().addWithoutPlace(new LiveItem("ID_urgent", false, true));
		WorkRecord record = new WorkRecord("ID_active", "A <b> & \"c\" / äд", Status.IN_PROGRESS, true,
				Arrays.asList("stop-sign", "calendar"), "#ffff99", "#000000")
				.withSession(CLOCK.instant().minusSeconds(90), java.time.Duration.ofSeconds(75));
		WorkRecord plainRecord = new WorkRecord("ID_gone", "", Status.DONE, false, Collections.emptyList(), null, null)
				.withoutSession();
		board.records().addToTopList(record);
		board.records().addToTopList(plainRecord);
		board.records().addToHistory(YESTERDAY, plainRecord);
		board.records().addToHistory(YESTERDAY, record);
		board.addTimeLogEntry(TimeLogEntry.work("ID_active", CLOCK.instant().minusSeconds(60), CLOCK.instant()));
		board.addTimeLogEntry(TimeLogEntry.pause("ID_active", CLOCK.instant(), null, "Other",
				"two\nlines & <more>"));
		board.setLastActionDate(YESTERDAY);
		board.viewState().collapsedSections().add(Section.HISTORY);
		board.viewState().expandedYears().add(Year.of(2025));
		board.viewState().expandedMonths().add(YearMonth.of(2025, 12));
		board.viewState().expandedDates().add(YESTERDAY);
		return board;
	}

	private String mapWithBoard(Board board) throws Exception {
		MapModel map = withAssistant.load(PLAIN_MAP);
		map.getRootNode().addExtension(BoardExtension.of(board));
		return withAssistant.save(map);
	}

	private static Board boardOf(MapModel map) {
		return map.getRootNode().getExtension(BoardExtension.class).board().get();
	}

	private static String mapWithHook(String content) {
		return "<map version=\"freeplane 1.12.0\"><node TEXT=\"root\" ID=\"ID_1\"><hook NAME=\""
				+ BoardPersistence.HOOK_NAME + "\">" + content + "</hook></node></map>";
	}

	@Test
	public void readsEverythingItWrote() throws Exception {
		Board board = fullBoard();

		Board loaded = boardOf(withAssistant.load(mapWithBoard(board)));

		assertThat(loaded).usingRecursiveComparison().isEqualTo(board);
	}

	@Test
	public void readsAStartedRecurringItemWithBothPlaces() throws Exception {
		Board loaded = boardOf(withAssistant.load(mapWithBoard(fullBoard())));

		assertThat(loaded.liveItems().in(Place.RECURRING)).containsExactly("ID_recurring", "ID_recurring_idle");
		assertThat(loaded.liveItems().in(Place.BOTTOM_LIST)).containsExactly("ID_active", "ID_recurring", "ID_waiting");
		assertThat(loaded.liveItems().placesOf("ID_recurring")).containsExactlyInAnyOrder(Place.RECURRING,
				Place.BOTTOM_LIST);
	}

	@Test
	public void boardSavedBeforeRecurringReadsWithEmptyRecurring() throws Exception {
		String old = mapWithHook("<ijm_daily_assistant_board format_version=\"1\"><node_entries/>"
				+ "<backlog/><pending><live_item node_id=\"ID_2\" started=\"false\" created_as_urgent=\"false\"/></pending>"
				+ "<bottom_list/><without_place/><top_list/><history/><time_log/><view_state/>"
				+ "</ijm_daily_assistant_board>");

		Board loaded = boardOf(withAssistant.load(old));

		assertThat(loaded.liveItems().in(Place.RECURRING)).isEmpty();
		assertThat(loaded.liveItems().in(Place.PENDING)).containsExactly("ID_2");
	}

	@Test
	public void keepsTheOrderOfBookmarks() throws Exception {
		Board loaded = boardOf(withAssistant.load(mapWithBoard(fullBoard())));

		assertThat(loaded.bookmarks().all()).containsExactly("ID_first_concept", "ID_concept", "ID_active");
	}

	@Test
	public void boardSavedBeforeBookmarksReadsWithNoBookmarksAndTheirPaneCollapsed() throws Exception {
		String old = mapWithHook("<ijm_daily_assistant_board format_version=\"1\"><node_entries/>"
				+ "<backlog/><pending/><bottom_list/><without_place/><top_list/><history/><time_log/><view_state/>"
				+ "</ijm_daily_assistant_board>");

		Board loaded = boardOf(withAssistant.load(old));

		assertThat(loaded.bookmarks().all()).isEmpty();
		assertThat(loaded.viewState().collapsedSections()).containsExactly(Section.BOOKMARKS);
	}

	@Test
	public void rememberedExpandedBookmarksPaneStaysExpandedWithoutBookmarks() throws Exception {
		Board board = new Board(CLOCK);
		board.viewState().collapsedSections().remove(Section.BOOKMARKS);

		Board loaded = boardOf(withAssistant.load(mapWithBoard(board)));

		assertThat(loaded.viewState().collapsedSections()).containsExactly(Section.BACKLOG);
	}

	@Test
	public void saveWithoutTheAssistantKeepsTheBoard() throws Exception {
		Board board = fullBoard();
		String original = mapWithBoard(board);

		MapModel foreign = withoutAssistant.load(original);
		String resaved = withoutAssistant.save(foreign);

		assertThat(foreign.getRootNode().containsExtension(BoardExtension.class)).isFalse();
		assertThat(resaved).isEqualTo(original);
		assertThat(boardOf(withAssistant.load(resaved))).usingRecursiveComparison().isEqualTo(board);
	}

	@Test
	public void repeatedSaveDoesNotChangeTheMap() throws Exception {
		String first = mapWithBoard(fullBoard());

		assertThat(withAssistant.save(withAssistant.load(first))).isEqualTo(first);
	}

	@Test
	public void mapWithoutBoardIsNotModified() throws Exception {
		MapModel map = withAssistant.load(PLAIN_MAP);

		assertThat(map.getRootNode().containsExtension(BoardExtension.class)).isFalse();
		assertThat(withAssistant.save(map)).isEqualTo(withoutAssistant.save(withoutAssistant.load(PLAIN_MAP)));
	}

	@Test
	public void keepsBoardOfAnotherFormatVersion() throws Exception {
		String newer = mapWithHook("<ijm_daily_assistant_board format_version=\"2\"><news a=\"b\"/>"
				+ "</ijm_daily_assistant_board>");

		MapModel map = withAssistant.load(newer);

		assertThat(map.getRootNode().getExtension(BoardExtension.class).board()).isEmpty();
		assertThat(withAssistant.save(map)).contains("format_version=\"2\"", "<news a=\"b\"/>");
	}

	@Test
	public void keepsDamagedBoard() throws Exception {
		String damaged = mapWithHook("<ijm_daily_assistant_board format_version=\"1\" active=\"ID_9\"/>");

		MapModel map = withAssistant.load(damaged);

		assertThat(map.getRootNode().getExtension(BoardExtension.class).board()).isEmpty();
		assertThat(withAssistant.save(map)).contains("format_version=\"1\"", "active=\"ID_9\"");
	}

	@Test
	public void ignoresBoardOutsideTheRootNode() throws Exception {
		String xml = "<map version=\"freeplane 1.12.0\"><node TEXT=\"root\" ID=\"ID_1\"><node ID=\"ID_2\"><hook NAME=\""
				+ BoardPersistence.HOOK_NAME + "\"/></node></node></map>";

		MapModel map = withAssistant.load(xml);

		assertThat(map.getRootNode().getChildren().get(0).containsExtension(BoardExtension.class)).isFalse();
	}

	@Test
	public void boardIsNotCopiedWithTheRootNode() {
		assertThat(MapExtensions.isMapExtension(BoardExtension.class)).isTrue();
	}
}

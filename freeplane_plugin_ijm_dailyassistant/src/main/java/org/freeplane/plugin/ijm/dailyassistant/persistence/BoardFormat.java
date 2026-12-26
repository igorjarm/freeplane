package org.freeplane.plugin.ijm.dailyassistant.persistence;

final class BoardFormat {
	static final int VERSION = 1;

	static final String BOARD = "ijm_daily_assistant_board";
	static final String FORMAT_VERSION = "format_version";
	static final String LAST_ACTION_DATE = "last_action_date";
	static final String ACTIVE = "active";
	static final String PAUSED = "paused";

	static final String NODE_ENTRIES = "node_entries";
	static final String NODE_ENTRY = "node_entry";
	static final String NODE_ID = "node_id";
	static final String STATUS = "status";
	static final String STATUS_BEFORE_BLOCK = "status_before_block";
	static final String URGENT_SINCE = "urgent_since";

	static final String BACKLOG = "backlog";
	static final String PENDING = "pending";
	static final String RECURRING = "recurring";
	static final String BOTTOM_LIST = "bottom_list";
	static final String WITHOUT_PLACE = "without_place";
	static final String LIVE_ITEM = "live_item";
	static final String STARTED = "started";
	static final String CREATED_AS_URGENT = "created_as_urgent";

	static final String TOP_LIST = "top_list";
	static final String HISTORY = "history";
	static final String DAY = "day";
	static final String DATE = "date";
	static final String RECORD = "record";
	static final String TITLE = "title";
	static final String URGENT = "urgent";
	static final String BACKGROUND_COLOR = "background_color";
	static final String TEXT_COLOR = "text_color";
	static final String WITHOUT_SESSION = "without_session";
	static final String SESSION_START = "session_start";
	static final String WORK_SECONDS = "work_seconds";
	static final String ICON = "icon";
	static final String NAME = "name";

	static final String COMPLETED_NODES = "completed_nodes";
	static final String COMPLETED_NODE = "completed_node";
	static final String ORIGINAL_PARENT_ID = "original_parent_id";

	static final String BOOKMARKS = "bookmarks";
	static final String BOOKMARK = "bookmark";

	static final String TIME_LOG = "time_log";
	static final String WORK = "work";
	static final String PAUSE = "pause";
	static final String START = "start";
	static final String END = "end";
	static final String REASON = "reason";
	static final String NOTE = "note";

	static final String VIEW_STATE = "view_state";
	static final String COLLAPSED_SECTION = "collapsed_section";
	static final String EXPANDED_YEAR = "expanded_year";
	static final String EXPANDED_MONTH = "expanded_month";
	static final String EXPANDED_DATE = "expanded_date";
	static final String VALUE = "value";

	private BoardFormat() {
	}
}

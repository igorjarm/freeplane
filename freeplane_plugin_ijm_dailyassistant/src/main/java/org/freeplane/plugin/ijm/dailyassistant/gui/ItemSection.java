package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

import org.freeplane.plugin.ijm.dailyassistant.view.Area;
import org.freeplane.plugin.ijm.dailyassistant.view.ItemRef;
import org.freeplane.plugin.ijm.dailyassistant.view.ItemView;

class ItemSection extends JPanel {
	private static final long serialVersionUID = 1L;

	private final CollapsibleHeader header;
	private final RowPanel content = new RowPanel();
	private final transient Area area;
	private final transient RowRegistry rows;
	private TopList topList;

	ItemSection(String title, Area area, RowRegistry rows, PanelListener listener, Consumer<Boolean> onToggle) {
		this.area = area;
		this.rows = rows;
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setBorder(BorderFactory.createEmptyBorder(0, 8, 10, 8));
		setOpaque(false);
		header = new CollapsibleHeader(title, collapsed -> {
			content.setVisible(!collapsed);
			onToggle.accept(collapsed);
			revalidate();
		});
		header.setAlignmentX(CENTER_ALIGNMENT);
		content.setAlignmentX(CENTER_ALIGNMENT);
		add(header);
		add(content);
		if (area != Area.EXECUTION)
			DropArea.install(this, content, area, listener, content::showInsertionAt);
	}

	void setCollapsed(boolean collapsed) {
		header.setCollapsed(collapsed);
		content.setVisible(!collapsed);
	}

	void show(List<ItemView> items) {
		content.removeAll();
		items.forEach(item -> content.add(rows.row(ItemRef.live(area, item.nodeId()), item)));
		content.revalidate();
	}

	void show(List<ItemView> log, List<ItemView> items, boolean boardOpened) {
		content.removeAll();
		if (topList == null)
			topList = new TopList();
		topList.show(IntStream.range(0, log.size())
				.mapToObj(i -> rows.row(ItemRef.record(Area.TOP_LIST, log.get(i).nodeId(), i), log.get(i)))
				.collect(Collectors.toList()), boardOpened);
		if (!log.isEmpty())
			content.add(topList);
		items.forEach(item -> content.add(rows.row(ItemRef.live(area, item.nodeId()), item)));
		content.revalidate();
	}
}

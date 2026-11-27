package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

import org.freeplane.plugin.ijm.dailyassistant.view.ItemView;

class ItemSection extends JPanel {
	private static final long serialVersionUID = 1L;

	private final CollapsibleHeader header;
	private final JPanel content = new JPanel();

	ItemSection(String title, Consumer<Boolean> onToggle) {
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setBorder(BorderFactory.createEmptyBorder(0, 8, 10, 8));
		setOpaque(false);
		header = new CollapsibleHeader(title, collapsed -> {
			content.setVisible(!collapsed);
			onToggle.accept(collapsed);
			revalidate();
		});
		header.setAlignmentX(CENTER_ALIGNMENT);
		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setOpaque(false);
		content.setAlignmentX(CENTER_ALIGNMENT);
		add(header);
		add(content);
	}

	void setCollapsed(boolean collapsed) {
		header.setCollapsed(collapsed);
		content.setVisible(!collapsed);
	}

	void show(List<ItemView> items) {
		content.removeAll();
		items.forEach(item -> content.add(new ItemRow(item, false)));
		content.revalidate();
	}

	void show(List<ItemView> log, List<ItemView> items) {
		content.removeAll();
		if (!log.isEmpty()) {
			JPanel frame = new JPanel();
			frame.setLayout(new BoxLayout(frame, BoxLayout.Y_AXIS));
			frame.setBorder(BorderFactory.createLineBorder(Colors.text()));
			frame.setOpaque(false);
			log.forEach(item -> frame.add(new ItemRow(item, true)));
			content.add(frame);
		}
		items.forEach(item -> content.add(new ItemRow(item, false)));
		content.revalidate();
	}
}

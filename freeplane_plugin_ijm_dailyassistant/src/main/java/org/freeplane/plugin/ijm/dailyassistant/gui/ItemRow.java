package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.UIManager;

import org.freeplane.core.ui.components.UITools;
import org.freeplane.features.icon.MindIcon;
import org.freeplane.features.icon.factory.IconStoreFactory;
import org.freeplane.core.util.TextUtils;
import org.freeplane.plugin.ijm.dailyassistant.view.ItemView;
import org.freeplane.plugin.ijm.dailyassistant.view.SessionHint;
import org.freeplane.plugin.ijm.dailyassistant.view.ShortenedTitle;

class ItemRow extends JComponent {
	private static final long serialVersionUID = 1L;
	private static final int PADDING = (int) (3 * UITools.FONT_SCALE_FACTOR);
	private static final int ACTIVE_BORDER = (int) Math.max(2, 2 * UITools.FONT_SCALE_FACTOR);
	private static final Color OVERLAY = new Color(128, 128, 128, 70);

	private transient ItemView item;
	private transient List<Icon> icons = new ArrayList<>();
	private boolean grayedOut;
	private boolean selected;

	ItemRow() {
		setFont(UIManager.getFont("Tree.font"));
		setOpaque(true);
	}

	ItemRow(ItemView item, boolean grayedOut) {
		this();
		show(item, grayedOut);
	}

	void show(ItemView shown, boolean shownGrayedOut) {
		item = shown;
		grayedOut = shownGrayedOut;
		icons = new ArrayList<>();
		for (String name : shown.icons()) {
			MindIcon icon = IconStoreFactory.ICON_STORE.getMindIcon(name);
			if (icon.getIcon() != null)
				icons.add(icon.getIcon());
		}
		setToolTipText(shown.title());
		setBorder(shown.isActive() ? BorderFactory.createLineBorder(Color.RED, ACTIVE_BORDER)
				: BorderFactory.createEmptyBorder(ACTIVE_BORDER, ACTIVE_BORDER, ACTIVE_BORDER, ACTIVE_BORDER));
	}

	@Override
	public String getToolTipText(MouseEvent event) {
		return item == null ? null : tooltipOf(item);
	}

	private static String tooltipOf(ItemView shown) {
		if (!shown.currentHint().isPresent())
			return shown.title();
		SessionHint hint = shown.currentHint().get();
		String line = hint.isNoSession() ? TextUtils.getText("ijm.dailyassistant.hint.no_session") : hint.line();
		return "<html>" + escaped(shown.title()) + "<br>" + escaped(line) + "</html>";
	}

	private static String escaped(String text) {
		return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}

	void setSelected(boolean newSelected) {
		selected = newSelected;
		repaint();
	}

	int fullWidth() {
		return textStart() + getFontMetrics(getFont()).stringWidth(item.title()) + PADDING + ACTIVE_BORDER;
	}

	@Override
	public Dimension getPreferredSize() {
		int content = getFontMetrics(getFont()).getHeight();
		for (Icon icon : icons)
			content = Math.max(content, icon.getIconHeight());
		return new Dimension(fullWidth(), content + 2 * ACTIVE_BORDER + PADDING);
	}

	@Override
	public Dimension getMaximumSize() {
		return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
	}

	@Override
	protected void paintComponent(Graphics g) {
		g.setColor(Colors.of(item.backgroundColor(), Colors.background()));
		int width = paintedWidth();
		g.fillRect(0, 0, width, getHeight());
		int x = ACTIVE_BORDER + PADDING;
		for (Icon icon : icons) {
			icon.paintIcon(this, g, x, (getHeight() - icon.getIconHeight()) / 2);
			x += icon.getIconWidth() + PADDING;
		}
		g.setFont(getFont());
		g.setColor(Colors.of(item.textColor(),
				item.backgroundColor() == null ? Colors.text() : Color.BLACK));
		FontMetrics metrics = g.getFontMetrics();
		String title = ShortenedTitle.fromLeft(item.title(), width - x - PADDING - ACTIVE_BORDER,
				metrics::stringWidth);
		g.drawString(title, x, (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
		if (grayedOut) {
			g.setColor(OVERLAY);
			g.fillRect(0, 0, width, getHeight());
		}
		if (selected)
			paintSelection(g, width);
	}

	private void paintSelection(Graphics g, int width) {
		Color color = UIManager.getColor("List.selectionBackground");
		g.setColor(color == null ? Color.BLUE : color);
		int inset = item.isActive() ? ACTIVE_BORDER : 0;
		for (int line = inset; line < inset + ACTIVE_BORDER; line++)
			g.drawRect(line, line, width - 1 - 2 * line, getHeight() - 1 - 2 * line);
	}

	int paintedWidth() {
		return getWidth();
	}

	private int textStart() {
		int x = ACTIVE_BORDER + PADDING;
		for (Icon icon : icons)
			x += icon.getIconWidth() + PADDING;
		return x;
	}
}

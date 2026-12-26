package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.awt.Color;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.freeplane.core.util.ColorUtils;
import org.freeplane.features.icon.IconController;
import org.freeplane.features.icon.NamedIcon;
import org.freeplane.features.icon.factory.IconStoreFactory;
import org.freeplane.features.icon.mindmapmode.MIconController;
import org.freeplane.features.map.MapModel;
import org.freeplane.features.map.NodeModel;
import org.freeplane.features.mode.ModeController;
import org.freeplane.features.nodestyle.NodeStyleController;
import org.freeplane.features.nodestyle.NodeStyleModel;
import org.freeplane.features.nodestyle.mindmapmode.MNodeStyleController;
import org.freeplane.features.text.TextController;
import org.freeplane.plugin.ijm.dailyassistant.action.RecordFactory;
import org.freeplane.plugin.ijm.dailyassistant.appearance.Appearance;
import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.NodeEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;
import org.freeplane.plugin.ijm.dailyassistant.view.ItemView;

final class NodeLooks {
	private final ModeController modeController;
	private final Map<String, Snapshot> lastSeen = new HashMap<>();

	NodeLooks(ModeController modeController) {
		this.modeController = modeController;
	}

	RecordFactory recordFactory(MapModel map, Board board) {
		return (nodeId, status, urgent) -> {
			apply(map, board, nodeId);
			NodeModel node = map.getNodeForID(nodeId);
			Snapshot snapshot = node != null ? snapshotOf(node)
					: lastSeen.getOrDefault(nodeId, new Snapshot(nodeId, Collections.emptyList(), null, null));
			return new WorkRecord(nodeId, snapshot.title, status, urgent, snapshot.icons, snapshot.backgroundColor,
					snapshot.textColor);
		};
	}

	Optional<ItemView> itemOf(MapModel map, String nodeId) {
		NodeModel node = map.getNodeForID(nodeId);
		if (node == null)
			return Optional.empty();
		Snapshot snapshot = snapshotOf(node);
		return Optional.of(new ItemView(nodeId, snapshot.title, snapshot.icons, snapshot.backgroundColor,
				snapshot.textColor, false));
	}

	Optional<String> titleOf(MapModel map, String nodeId) {
		NodeModel node = map.getNodeForID(nodeId);
		if (node != null)
			return Optional.of(snapshotOf(node).title);
		return Optional.ofNullable(lastSeen.get(nodeId)).map(snapshot -> snapshot.title);
	}

	String pathOf(NodeModel node) {
		TextController texts = modeController.getExtension(TextController.class);
		if (node.getParentNode() == null)
			return texts.getPlainTransformedTextWithoutNodeNumber(node).trim();
		return NodeTitle.of(node, texts::getPlainTransformedTextWithoutNodeNumber);
	}

	void remember(NodeModel node) {
		if (node.getID() != null)
			lastSeen.put(node.getID(), snapshotOf(node));
	}

	void apply(MapModel map, Board board, String nodeId) {
		NodeModel node = map.getNodeForID(nodeId);
		if (node == null)
			return;
		appearanceOf(board, nodeId).ifPresent(appearance -> {
			MNodeStyleController styles = (MNodeStyleController) modeController.getExtension(NodeStyleController.class);
			appearance.backgroundColor().ifPresent(color -> styles.setBackgroundColor(node, Color.decode(color)));
			appearance.textColor().ifPresent(color -> styles.setColor(node, Color.decode(color)));
			applyBlockedIcon(node, appearance.isBlocked());
		});
	}

	void applyOnLoad(MapModel map, Board board) {
		for (NodeEntry entry : board.nodeEntries().all()) {
			NodeModel node = map.getNodeForID(entry.nodeId());
			if (node == null)
				continue;
			Appearance.of(entry).ifPresent(appearance -> {
				appearance.backgroundColor()
						.ifPresent(color -> NodeStyleModel.setBackgroundColor(node, Color.decode(color)));
				appearance.textColor().ifPresent(color -> NodeStyleModel.setColor(node, Color.decode(color)));
				if (appearance.isBlocked() && !hasBlockedIcon(node))
					node.addIcon(blockedIcon());
			});
		}
	}

	private Optional<Appearance> appearanceOf(Board board, String nodeId) {
		return board.nodeEntries().find(nodeId).flatMap(Appearance::of);
	}

	private void applyBlockedIcon(NodeModel node, boolean blocked) {
		MIconController icons = (MIconController) modeController.getExtension(IconController.class);
		if (blocked && !hasBlockedIcon(node))
			icons.addIcon(node, blockedIcon());
		else if (!blocked) {
			while (hasBlockedIcon(node))
				if (!icons.removeIcon(node, blockedIcon()))
					break;
		}
	}

	private static boolean hasBlockedIcon(NodeModel node) {
		return node.getIcons().stream().anyMatch(icon -> Appearance.BLOCKED_ICON.equals(icon.getName()));
	}

	private static NamedIcon blockedIcon() {
		return IconStoreFactory.ICON_STORE.getMindIcon(Appearance.BLOCKED_ICON);
	}

	private Snapshot snapshotOf(NodeModel node) {
		TextController texts = modeController.getExtension(TextController.class);
		List<String> icons = node.getIcons().stream().map(NamedIcon::getName).collect(Collectors.toList());
		return new Snapshot(NodeTitle.of(node, texts::getPlainTransformedTextWithoutNodeNumber), icons,
				toString(NodeStyleModel.getBackgroundColor(node)), toString(NodeStyleModel.getColor(node)));
	}

	private static String toString(Color color) {
		return color == null ? null : ColorUtils.colorToString(color);
	}

	private static final class Snapshot {
		private final String title;
		private final List<String> icons;
		private final String backgroundColor;
		private final String textColor;

		private Snapshot(String title, List<String> icons, String backgroundColor, String textColor) {
			this.title = title;
			this.icons = icons;
			this.backgroundColor = backgroundColor;
			this.textColor = textColor;
		}
	}
}

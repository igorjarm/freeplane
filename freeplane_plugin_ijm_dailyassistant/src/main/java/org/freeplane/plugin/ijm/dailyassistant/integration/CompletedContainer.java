package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.util.regex.Pattern;

import org.freeplane.features.map.NodeModel;

final class CompletedContainer {
	static final String TITLE = ">>> COMPLETED <<<";

	static final int FONT_SIZE = 8;
	static final String GREY = "#A4A4A4";

	private static final Pattern PERIOD_TITLE = Pattern.compile("\\d{4}(-\\d{2}(-\\d{2})?)?");

	private CompletedContainer() {
	}

	static boolean isContainer(NodeModel node) {
		return TITLE.equals(textOf(node));
	}

	static boolean isPeriod(NodeModel node) {
		return isPeriodTitle(textOf(node));
	}

	static boolean isPeriodTitle(String title) {
		return PERIOD_TITLE.matcher(title).matches();
	}

	static boolean isInside(NodeModel node) {
		for (NodeModel ancestor = node.getParentNode(); ancestor != null; ancestor = ancestor.getParentNode())
			if (isContainer(ancestor))
				return true;
		return false;
	}

	static String textOf(NodeModel node) {
		String text = node.getText();
		return text == null ? "" : text.trim();
	}
}

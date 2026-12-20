package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.util.regex.Pattern;

import org.freeplane.features.map.NodeModel;

final class CompletedContainer {
	static final int FONT_SIZE = 8;
	static final String GREY = "#A4A4A4";

	private static final Pattern PERIOD_TITLE = Pattern.compile("\\d{4}(-\\d{2}(-\\d{2})?)?");

	private CompletedContainer() {
	}

	static boolean isContainer(NodeModel node) {
		return CompletedTitle.isContainerTitle(textOf(node));
	}

	static boolean isDate(NodeModel node) {
		return CompletedTitle.isDateTitle(textOf(node));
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

	static int countCompleted(NodeModel container) {
		int count = 0;
		for (NodeModel year : container.getChildren())
			for (NodeModel month : year.getChildren())
				for (NodeModel day : month.getChildren())
					if (CompletedContainer.isDate(day))
						count += day.getChildCount();
		return count;
	}

	static String textOf(NodeModel node) {
		String text = node.getText();
		return text == null ? "" : text.trim();
	}
}

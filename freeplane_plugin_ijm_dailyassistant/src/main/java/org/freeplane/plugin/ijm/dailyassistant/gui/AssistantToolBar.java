package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JToolBar;

import org.freeplane.core.resources.ResourceController;
import org.freeplane.core.util.TextUtils;

class AssistantToolBar extends JToolBar {
	private static final long serialVersionUID = 1L;

	private final Map<ToolButton, JButton> buttons = new EnumMap<>(ToolButton.class);

	AssistantToolBar(Consumer<ToolButton> onUse) {
		setFloatable(false);
		for (ToolButton button : ToolButton.values()) {
			if (button == ToolButton.NEW_DAY || button == ToolButton.CREATE_PENDING)
				addSeparator();
			JButton component = new JButton();
			component.setFocusable(false);
			component.setEnabled(false);
			show(component, button.name().toLowerCase(Locale.ROOT));
			component.addActionListener(event -> onUse.accept(button));
			buttons.put(button, component);
			add(component);
		}
	}

	void show(Set<ToolButton> enabled, boolean paused) {
		buttons.forEach((button, component) -> component.setEnabled(enabled.contains(button)));
		show(buttons.get(ToolButton.PAUSE_RESUME), paused ? "resume" : "pause_resume");
	}

	private static void show(JButton component, String name) {
		Icon icon = ResourceController.getResourceController()
				.getIcon("/images/ijm_dailyassistant/" + name + ".svg?useAccentColor=true");
		component.setIcon(icon);
		component.setDisabledIcon(new DimmedIcon(icon));
		component.setToolTipText(TextUtils.getText("ijm.dailyassistant.tool." + name));
	}
}

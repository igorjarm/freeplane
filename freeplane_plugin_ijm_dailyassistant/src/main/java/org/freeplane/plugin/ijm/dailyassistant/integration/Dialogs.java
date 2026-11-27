package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.awt.Component;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Locale;
import java.util.Optional;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;

import org.freeplane.core.resources.ResourceController;
import org.freeplane.core.ui.components.UITools;
import org.freeplane.core.util.TextUtils;
import org.freeplane.plugin.ijm.dailyassistant.model.PauseReason;

class Dialogs {
	private static final String LAST_PAUSE_REASON = "ijm_dailyassistant.last_pause_reason";

	Optional<Pause> askPause() {
		JComboBox<PauseReason> reasons = new JComboBox<>(PauseReason.values());
		reasons.setRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected,
					boolean focused) {
				return super.getListCellRendererComponent(list, text("reason." + lowerCaseName((PauseReason) value)),
						index, selected, focused);
			}
		});
		reasons.setSelectedItem(lastPauseReason());
		JTextField note = new JTextField(30);
		Object[] content = { new JLabel(text("pause.reason")), reasons, new JLabel(text("pause.note")), note };
		if (!confirmed(content, "pause.title", JOptionPane.QUESTION_MESSAGE))
			return Optional.empty();
		PauseReason reason = (PauseReason) reasons.getSelectedItem();
		ResourceController.getResourceController().setProperty(LAST_PAUSE_REASON, reason.name());
		String trimmedNote = note.getText().trim();
		return Optional.of(new Pause(reason, trimmedNote.isEmpty() ? null : trimmedNote));
	}

	Optional<LocalDate> askNewDayDate(LocalDate proposedDate) {
		ZoneId zone = ZoneId.systemDefault();
		SpinnerDateModel model = new SpinnerDateModel();
		model.setValue(Date.from(proposedDate.atTime(12, 0).atZone(zone).toInstant()));
		JSpinner date = new JSpinner(model);
		date.setEditor(new JSpinner.DateEditor(date, "yyyy-MM-dd"));
		Object[] content = { new JLabel(text("new_day.date")), date };
		if (!confirmed(content, "new_day.title", JOptionPane.QUESTION_MESSAGE))
			return Optional.empty();
		return Optional.of(model.getDate().toInstant().atZone(zone).toLocalDate());
	}

	boolean askNewDayReminder() {
		return JOptionPane.showConfirmDialog(UITools.getCurrentRootComponent(), text("reminder.question"),
				text("new_day.title"), JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
	}

	boolean confirmDeletion() {
		return confirmed(text("delete.warning"), "delete.title", JOptionPane.WARNING_MESSAGE);
	}

	private boolean confirmed(Object content, String titleKey, int messageType) {
		return JOptionPane.showConfirmDialog(UITools.getCurrentRootComponent(), content, text(titleKey),
				JOptionPane.OK_CANCEL_OPTION, messageType) == JOptionPane.OK_OPTION;
	}

	private static PauseReason lastPauseReason() {
		String name = ResourceController.getResourceController().getProperty(LAST_PAUSE_REASON,
				PauseReason.LUNCH.name());
		for (PauseReason reason : PauseReason.values())
			if (reason.name().equals(name))
				return reason;
		return PauseReason.LUNCH;
	}

	private static String lowerCaseName(PauseReason reason) {
		return reason.name().toLowerCase(Locale.ROOT);
	}

	private static String text(String key) {
		return TextUtils.getText("ijm.dailyassistant." + key);
	}

	static final class Pause {
		final PauseReason reason;
		final String note;

		Pause(PauseReason reason, String note) {
			this.reason = reason;
			this.note = note;
		}
	}
}

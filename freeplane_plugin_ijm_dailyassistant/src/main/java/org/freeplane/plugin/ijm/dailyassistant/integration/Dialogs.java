package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Locale;
import java.util.function.Function;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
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
import org.freeplane.plugin.ijm.dailyassistant.action.HistoryDates;
import org.freeplane.plugin.ijm.dailyassistant.action.SubnodeName;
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

	Optional<String> askSubnodeName(String parentPath) {
		Window owner = UITools.getCurrentRootComponent() instanceof Window
				? (Window) UITools.getCurrentRootComponent()
				: null;
		JDialog dialog = new JDialog(owner, text("start_new.title"), Dialog.ModalityType.APPLICATION_MODAL);
		JTextField name = new JTextField(30);
		JButton ok = new JButton(UIManager.getString("OptionPane.okButtonText"));
		JButton cancel = new JButton(UIManager.getString("OptionPane.cancelButtonText"));
		ok.setEnabled(false);
		name.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				update();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				update();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				update();
			}

			private void update() {
				ok.setEnabled(SubnodeName.isValid(name.getText()));
			}
		});
		String[] result = new String[1];
		ok.addActionListener(event -> {
			if (ok.isEnabled()) {
				result[0] = name.getText();
				dialog.dispose();
			}
		});
		name.addActionListener(event -> ok.doClick());
		cancel.addActionListener(event -> dialog.dispose());
		dialog.getRootPane().registerKeyboardAction(event -> dialog.dispose(),
				KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
		dialog.getRootPane().setDefaultButton(ok);
		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		buttons.add(ok);
		buttons.add(cancel);
		JPanel content = new JPanel(new BorderLayout(0, 6));
		content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		JPanel fields = new JPanel(new BorderLayout(0, 6));
		fields.add(new JLabel(text("start_new.parent") + " " + parentPath), BorderLayout.NORTH);
		fields.add(name, BorderLayout.CENTER);
		content.add(fields, BorderLayout.CENTER);
		content.add(buttons, BorderLayout.SOUTH);
		dialog.setContentPane(content);
		dialog.pack();
		dialog.setLocationRelativeTo(owner);
		SwingUtilities.invokeLater(name::requestFocusInWindow);
		dialog.setVisible(true);
		return SubnodeName.of(result[0]);
	}

	Optional<LocalDate> askHistoryDate(LocalDate oldDate, Function<LocalDate, HistoryDates.Check> check) {
		ZoneId zone = ZoneId.systemDefault();
		SpinnerDateModel model = new SpinnerDateModel();
		model.setValue(Date.from(oldDate.atTime(12, 0).atZone(zone).toInstant()));
		JSpinner date = new JSpinner(model);
		date.setEditor(new JSpinner.DateEditor(date, "yyyy-MM-dd"));
		JLabel message = new JLabel(" ");
		message.setForeground(Color.RED);
		JOptionPane pane = new JOptionPane(new Object[] { new JLabel(text("rename_date.date")), date, message },
				JOptionPane.QUESTION_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
		JButton ok = new JButton(UIManager.getString("OptionPane.okButtonText"));
		JButton cancel = new JButton(UIManager.getString("OptionPane.cancelButtonText"));
		pane.setOptions(new Object[] { ok, cancel });
		pane.setInitialValue(cancel);
		JDialog dialog = pane.createDialog(UITools.getCurrentRootComponent(), text("rename_date.title"));
		Runnable update = () -> {
			HistoryDates.Check result = check.apply(chosen(model, zone));
			ok.setEnabled(result == HistoryDates.Check.OK);
			message.setText(result == HistoryDates.Check.OK ? " " : text("rename_date." + result.name().toLowerCase(Locale.ROOT)));
		};
		model.addChangeListener(event -> update.run());
		update.run();
		ok.addActionListener(event -> {
			pane.setValue(ok);
			dialog.dispose();
		});
		cancel.addActionListener(event -> {
			pane.setValue(cancel);
			dialog.dispose();
		});
		dialog.getRootPane().setDefaultButton(ok);
		dialog.setVisible(true);
		dialog.dispose();
		if (pane.getValue() != ok)
			return Optional.empty();
		return Optional.of(chosen(model, zone));
	}

	private static LocalDate chosen(SpinnerDateModel model, ZoneId zone) {
		return model.getDate().toInstant().atZone(zone).toLocalDate();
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

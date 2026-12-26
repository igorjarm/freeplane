package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.Optional;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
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
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;

import org.freeplane.core.resources.ResourceController;
import org.freeplane.core.ui.components.UITools;
import org.freeplane.core.util.TextUtils;
import org.freeplane.plugin.ijm.dailyassistant.action.HistoryDates;
import org.freeplane.plugin.ijm.dailyassistant.action.SubnodeName;
import org.freeplane.plugin.ijm.dailyassistant.model.PauseReasons;
import org.freeplane.plugin.ijm.dailyassistant.persistence.PauseReasonsFile;

class Dialogs {
	private static final String LAST_PAUSE_REASON = "ijm_dailyassistant.last_pause_reason";

	Optional<Pause> askPause() {
		List<String> configured = new PauseReasonsFile(Paths.get(
				ResourceController.getResourceController().getFreeplaneUserDirectory(), "ijm-dailyassistant",
				"pause-reasons.txt")).load();
		JComboBox<String> reasons = new JComboBox<>(configured.toArray(new String[0]));
		reasons.setSelectedItem(PauseReasons.preselected(configured,
				ResourceController.getResourceController().getProperty(LAST_PAUSE_REASON, null)));
		JTextField note = new JTextField(30);
		Object[] content = { new JLabel(text("pause.reason")), reasons, new JLabel(text("pause.note")), note };
		if (!confirmed(content, "pause.title", JOptionPane.QUESTION_MESSAGE))
			return Optional.empty();
		String reason = (String) reasons.getSelectedItem();
		ResourceController.getResourceController().setProperty(LAST_PAUSE_REASON, reason);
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

	void showSummary(LocalDate date, String summary) {
		Window owner = UITools.getCurrentRootComponent() instanceof Window
				? (Window) UITools.getCurrentRootComponent()
				: null;
		String list = date == null ? text("summary.today") : date.toString();
		JDialog dialog = new JDialog(owner, text("summary.title") + " - " + list, Dialog.ModalityType.APPLICATION_MODAL);
		JTextArea area = new JTextArea(summary, 10, 60);
		area.setCaretPosition(0);
		JButton copy = new JButton(text("summary.copy"));
		JButton close = new JButton(text("summary.close"));
		Runnable copyAndClose = () -> {
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(area.getText()), null);
			dialog.dispose();
		};
		copy.addActionListener(event -> copyAndClose.run());
		close.addActionListener(event -> dialog.dispose());
		area.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "copyAndClose");
		area.getActionMap().put("copyAndClose", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent event) {
				copyAndClose.run();
			}
		});
		dialog.getRootPane().registerKeyboardAction(event -> dialog.dispose(),
				KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
		dialog.getRootPane().setDefaultButton(copy);
		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		buttons.add(copy);
		buttons.add(close);
		JPanel content = new JPanel(new BorderLayout(0, 6));
		content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		content.add(new JScrollPane(area), BorderLayout.CENTER);
		content.add(buttons, BorderLayout.SOUTH);
		dialog.setContentPane(content);
		dialog.pack();
		dialog.setLocationRelativeTo(owner);
		SwingUtilities.invokeLater(area::requestFocusInWindow);
		dialog.setVisible(true);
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

	private static String text(String key) {
		return TextUtils.getText("ijm.dailyassistant." + key);
	}

	static final class Pause {
		final String reason;
		final String note;

		Pause(String reason, String note) {
			this.reason = reason;
			this.note = note;
		}
	}
}

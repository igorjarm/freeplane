package org.freeplane.plugin.ijm.dailyassistant.view;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;

public final class WorkSummary {
	public static final class RunningWork {
		private final String nodeId;
		private final String title;
		private final Duration workTime;
		private final boolean paused;

		public RunningWork(String nodeId, String title, Duration workTime, boolean paused) {
			this.nodeId = Objects.requireNonNull(nodeId);
			this.title = title;
			this.workTime = Objects.requireNonNull(workTime);
			this.paused = paused;
		}
	}

	private static final class Line {
		private String title;
		private Duration total = Duration.ZERO;
		private String marker = "";
	}

	private WorkSummary() {
	}

	public static String of(List<WorkRecord> records) {
		return of(records, Optional.empty());
	}

	public static String of(List<WorkRecord> records, Optional<RunningWork> running) {
		Map<String, Line> lines = new LinkedHashMap<>();
		for (WorkRecord record : records) {
			Line line = lines.computeIfAbsent(record.nodeId(), id -> new Line());
			line.title = record.title();
			line.total = line.total.plus(record.workTime().orElse(Duration.ZERO));
		}
		running.ifPresent(work -> addRunning(lines, work));
		List<String> text = new ArrayList<>();
		for (Line line : lines.values())
			text.add(line.title + " - " + DurationText.of(line.total) + line.marker);
		return text.stream().collect(Collectors.joining("\n"));
	}

	private static void addRunning(Map<String, Line> lines, RunningWork work) {
		Line line = lines.get(work.nodeId);
		if (line == null) {
			if (work.title == null)
				return;
			line = new Line();
			line.title = work.title;
			lines.put(work.nodeId, line);
		}
		line.total = line.total.plus(work.workTime);
		line.marker = work.paused ? " (paused)" : " (running)";
	}
}

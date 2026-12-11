package org.freeplane.plugin.ijm.dailyassistant.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.freeplane.core.util.LogUtils;
import org.freeplane.plugin.ijm.dailyassistant.model.PauseReasons;

public final class PauseReasonsFile {
	private final Path file;

	public PauseReasonsFile(Path file) {
		this.file = file;
	}

	public List<String> load() {
		try {
			if (!Files.exists(file))
				create();
			return PauseReasons.parse(Files.readAllLines(file, StandardCharsets.UTF_8));
		}
		catch (IOException | RuntimeException e) {
			LogUtils.warn("The daily assistant pause reasons can not be read, the defaults are used: " + file, e);
			return PauseReasons.DEFAULTS;
		}
	}

	private void create() throws IOException {
		Files.createDirectories(file.getParent());
		List<String> lines = new ArrayList<>();
		lines.add("# Reasons offered when pausing, one per line, in the order shown.");
		lines.add("# Blank lines and lines starting with # are ignored.");
		lines.addAll(PauseReasons.DEFAULTS);
		Files.write(file, lines, StandardCharsets.UTF_8);
	}
}

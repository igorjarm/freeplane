package org.freeplane.plugin.ijm.dailyassistant.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.freeplane.plugin.ijm.dailyassistant.model.PauseReasons;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class PauseReasonsFileTest {
	@Rule
	public TemporaryFolder folder = new TemporaryFolder();

	@Test
	public void missingFileIsCreatedWithTheDefaults() throws IOException {
		Path file = folder.getRoot().toPath().resolve("sub").resolve("pause-reasons.txt");

		assertThat(new PauseReasonsFile(file).load()).isEqualTo(PauseReasons.DEFAULTS);
		assertThat(Files.exists(file)).isTrue();
		assertThat(new PauseReasonsFile(file).load()).isEqualTo(PauseReasons.DEFAULTS);
	}

	@Test
	public void editsAreReadOnTheNextLoad() throws IOException {
		Path file = folder.newFile("pause-reasons.txt").toPath();
		PauseReasonsFile reasons = new PauseReasonsFile(file);
		Files.write(file, "Gym\n# x\nEnd of day\n".getBytes(StandardCharsets.UTF_8));
		assertThat(reasons.load()).containsExactly("Gym", "End of day");
		Files.write(file, "Walk\n".getBytes(StandardCharsets.UTF_8));
		assertThat(reasons.load()).containsExactly("Walk");
	}

	@Test
	public void emptyFileUsesTheDefaults() throws IOException {
		Path file = folder.newFile("pause-reasons.txt").toPath();

		assertThat(new PauseReasonsFile(file).load()).isEqualTo(PauseReasons.DEFAULTS);
	}

	@Test
	public void unreadableFileUsesTheDefaults() throws IOException {
		Path file = folder.newFolder("pause-reasons.txt").toPath();

		assertThat(new PauseReasonsFile(file).load()).isEqualTo(PauseReasons.DEFAULTS);
	}
}

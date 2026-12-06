package org.freeplane.plugin.ijm.dailyassistant.action;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

public class SubnodeNameTest {
	@Test
	public void emptyAndBlankNamesAreInvalid() {
		assertThat(SubnodeName.of(null)).isEmpty();
		assertThat(SubnodeName.of("")).isEmpty();
		assertThat(SubnodeName.of(" \t ")).isEmpty();
		assertThat(SubnodeName.isValid("  ")).isFalse();
	}

	@Test
	public void validNamesAreTrimmed() {
		assertThat(SubnodeName.of("  how to setup ")).contains("how to setup");
		assertThat(SubnodeName.isValid("x")).isTrue();
	}
}

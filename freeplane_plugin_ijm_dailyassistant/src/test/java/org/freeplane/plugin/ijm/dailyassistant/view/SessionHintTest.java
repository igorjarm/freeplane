package org.freeplane.plugin.ijm.dailyassistant.view;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collections;

import org.freeplane.plugin.ijm.dailyassistant.model.Status;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;
import org.junit.Test;

public class SessionHintTest {
	private static final LocalDate DAY = LocalDate.parse("2026-11-27");

	private static WorkRecord record() {
		return new WorkRecord("a", "title", Status.IN_PROGRESS, false, Collections.emptyList(), null, null);
	}

	@Test
	public void showsOnlyTheTimeWhenTheStartIsOnTheFiledDate() {
		WorkRecord record = record().withSession(Instant.parse("2026-11-27T09:32:10Z"),
				Duration.ofSeconds(2 * 86400 - 1));

		assertThat(SessionHint.of(record, DAY, ZoneOffset.UTC).get().line()).isEqualTo("09:32 : 1d 23h 59m 59s");
	}

	@Test
	public void addsTheDateWhenItDiffersFromTheFiledDate() {
		WorkRecord record = record().withSession(Instant.parse("2026-11-26T23:50:00Z"), Duration.ofMinutes(20));

		assertThat(SessionHint.of(record, DAY, ZoneOffset.UTC).get().line()).isEqualTo("2026-11-26 23:50 : 20m 0s");
	}

	@Test
	public void usesTheGivenTimeZone() {
		WorkRecord record = record().withSession(Instant.parse("2026-11-27T22:30:00Z"), Duration.ZERO);

		assertThat(SessionHint.of(record, DAY, ZoneOffset.ofHours(2)).get().line())
				.isEqualTo("2026-11-28 00:30 : 0s");
	}

	@Test
	public void recordWithoutSessionHasANoSessionHint() {
		assertThat(SessionHint.of(record().withoutSession(), DAY, ZoneOffset.UTC).get().isNoSession()).isTrue();
	}

	@Test
	public void olderRecordsHaveNoHint() {
		assertThat(SessionHint.of(record(), DAY, ZoneOffset.UTC)).isEmpty();
	}
}

package com.campusbook.auth.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import com.campusbook.auth.security.LoginProperties;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LoginAttemptsTests {

	private final Clock clock = mock(Clock.class);
	private final Duration window = Duration.ofMinutes(1);
	private final LoginAttempts attempts = new LoginAttempts(
			new LoginProperties("", "test", window, window, 5, window, Duration.ofSeconds(30)), clock);

	private int fail(String key) {
		try {
			return attempts.run(key, () -> {
				throw new BadCredentialsException("invalid");
			});
		}
		catch (BadCredentialsException invalid) {
			return 401;
		}
		catch (LoginAttempts.Blocked blocked) {
			return 429;
		}
	}

	@Test
	void windowAndBlockExpireAtBoundary() {
		when(clock.instant()).thenReturn(Instant.EPOCH);
		for (int i = 0; i < 4; i++) {
			assertThat(fail("a")).isEqualTo(401);
		}
		when(clock.instant()).thenReturn(Instant.EPOCH.plus(window));
		for (int i = 0; i < 5; i++) {
			assertThat(fail("a")).isEqualTo(401);
		}
		assertThatThrownBy(() -> attempts.run("a", () -> true))
				.isInstanceOfSatisfying(LoginAttempts.Blocked.class, e -> assertThat(e.retryAfter).isEqualTo(30));
		when(clock.instant()).thenReturn(Instant.EPOCH.plusSeconds(90).minusMillis(1));
		assertThat(fail("a")).isEqualTo(429);
		assertThat(attempts.run("b", () -> true)).isTrue();
		when(clock.instant()).thenReturn(Instant.EPOCH.plusSeconds(90));
		assertThat(attempts.run("a", () -> true)).isTrue();
	}

	@Test
	void concurrentRequestsCannotExceedThreshold() throws Exception {
		when(clock.instant()).thenReturn(Instant.EPOCH);
		var start = new CountDownLatch(1);
		try (var workers = Executors.newFixedThreadPool(12)) {
			var results = IntStream.range(0, 12).mapToObj(i -> workers.submit(() -> {
				start.await();
				return fail("same");
			})).toList();
			start.countDown();
			int denied = 0;
			for (var future : results) {
				int status = future.get(5, TimeUnit.SECONDS);
				assertThat(status).isIn(401, 429);
				if (status == 401) {
					denied++;
				}
			}
			assertThat(denied).isEqualTo(5);
		}
	}

	@Test
	void fullBucketPreservesBlocksAndRecovers() {
		when(clock.instant()).thenReturn(Instant.EPOCH);
		// Các tổ hợp "Aa" và "BB" cùng độ dài có cùng String.hashCode().
		for (int i = 0; i < 128; i++) {
			String key = Integer.toBinaryString(256 + i).replace("0", "Aa").replace("1", "BB");
			assertThat(fail(key)).isEqualTo(401);
		}
		String next = "BB".repeat(9);
		assertThat(fail(next)).isEqualTo(429);
		when(clock.instant()).thenReturn(Instant.EPOCH.plus(window));
		assertThat(fail(next)).isEqualTo(401);
	}
}

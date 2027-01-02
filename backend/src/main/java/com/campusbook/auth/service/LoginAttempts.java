package com.campusbook.auth.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;

import com.campusbook.auth.security.LoginProperties;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;

@Component
public class LoginAttempts {

	private static final int CAPACITY_PER_BUCKET = 128;
	private final LoginProperties settings;
	private final Clock clock;
	private final Bucket[] buckets = Stream.generate(Bucket::new).limit(256).toArray(Bucket[]::new);

	LoginAttempts(LoginProperties settings, Clock clock) {
		this.settings = settings;
		this.clock = clock;
	}

	// Giữ cùng khóa từ lúc kiểm tra đến khi giao dịch cấp phiên đã kết thúc.
	<T> T run(String email, Supplier<T> login) {
		var bucket = buckets[Math.floorMod(email.hashCode(), buckets.length)];
		synchronized (bucket) {
			var now = clock.instant();
			bucket.entries.values().removeIf(state -> !state.until().isAfter(now));
			var state = bucket.entries.get(email);
			if (state != null && state.failures() >= settings.maxAttempts()) {
				throw new Blocked(Duration.between(now, state.until()));
			}
			if (state == null && bucket.entries.size() >= CAPACITY_PER_BUCKET) {
				var earliest = bucket.entries.values().stream().map(State::until).min(Instant::compareTo).orElseThrow();
				throw new Blocked(Duration.between(now, earliest));
			}
			try {
				T result = login.get();
				bucket.entries.remove(email);
				return result;
			}
			catch (BadCredentialsException invalid) {
				var failedAt = clock.instant();
				if (state == null || !state.until().isAfter(failedAt)) {
					state = new State(0, failedAt.plus(settings.attemptWindow()));
				}
				int failures = state.failures() + 1;
				var until = failures >= settings.maxAttempts() ? failedAt.plus(settings.blockDuration()) : state.until();
				bucket.entries.put(email, new State(failures, until));
				throw invalid;
			}
		}
	}

	private static class Bucket {
		final Map<String, State> entries = new HashMap<>();
	}

	private record State(int failures, Instant until) {
	}

	public static class Blocked extends RuntimeException {
		public final long retryAfter;

		Blocked(Duration remaining) {
			this.retryAfter = remaining.toSeconds() + (remaining.getNano() == 0 ? 0 : 1);
		}
	}
}

package com.campusbook;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.fail;

class CiFailureVerificationTest {

	@Test
	void shouldProveThatCiDetectsFailures() {
		fail("Intentional failure for Issue #13 CI verification");
	}
}

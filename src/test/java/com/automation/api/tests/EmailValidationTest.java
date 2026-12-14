package com.automation.api.tests;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.automation.api.utils.Util;

/**
 * Unit tests for the email rule used by TC-201 ({@link Util#isValidEmail(String)}).
 * <p>
 * They call no API, so they run in milliseconds and pin the rule down: if the
 * pattern is ever loosened or broken, these cases fail before TC-201 can pass
 * on bad data or fail on good data. Each case comes from a data provider, so a
 * new address is one more row, not one more test.
 * <p>
 * Does not extend {@link BaseTest}: no managers or test data are needed.
 */
public class EmailValidationTest {

	/** Addresses the rule must accept, with the reason each one matters. */
	@DataProvider(name = "validEmails")
	public Object[][] validEmails() {
		return new Object[][] {
			{ "name@example.com", "plain address" },
			{ "Hayden@althea.biz", "mixed case, as in the JSONPlaceholder data" },
			{ "first.last+tag@mail.example.org", "dot and plus in the local part, sub-domain" },
			{ "o_neil@example.com", "underscore in the local part" },
			{ "name@my-site.co.uk", "hyphen in a label, two-part top-level domain" },
			{ "name@example.company", "7-letter top-level domain" },
			{ "name@example.photography", "11-letter top-level domain" },
		};
	}

	/** Addresses the rule must reject, with what is wrong with each one. */
	@DataProvider(name = "invalidEmails")
	public Object[][] invalidEmails() {
		return new Object[][] {
			{ null, "no value" },
			{ "", "empty string" },
			{ "name.example.com", "no @" },
			{ "@example.com", "empty local part" },
			{ "name@", "empty domain" },
			{ "name@example", "no top-level domain" },
			{ "name@example.c", "1-letter top-level domain" },
			{ "name@example..com", "empty label between two dots" },
			{ "name@.example.com", "domain starts with a dot" },
			{ "name@example.com.", "domain ends with a dot" },
			{ "name@exa mple.com", "space in the domain" },
			{ "name@@example.com", "two @ signs" },
			{ "name@example.c0m", "digit in the top-level domain" },
		};
	}

	@Test(dataProvider = "validEmails",
			description = "[TC-202] The email rule accepts well-formed addresses")
	public void tc202_acceptsValidEmails(String email, String reason) {
		assertTrue(Util.isValidEmail(email), "Should be valid (" + reason + "): " + email);
	}

	@Test(dataProvider = "invalidEmails",
			description = "[TC-203] The email rule rejects malformed addresses")
	public void tc203_rejectsInvalidEmails(String email, String reason) {
		assertFalse(Util.isValidEmail(email), "Should be invalid (" + reason + "): " + email);
	}
}

# Manual test cases

The test cases this framework automates, written as a tester would run it by hand (curl, Postman
or a browser). The TestNG method that covers it starts with its ID
(`tc201_validateEmailFormatOnComments`) and so does its description (`[TC-201] ...`), so a failure
in the report leads straight to the case below.

## Setup

- Base URL: <https://jsonplaceholder.typicode.com> (a public fake API).
- Test user: username `Samantha` (`src/test/resources/data.properties`).
- Valid e-mail: `^[A-Z0-9._%+-]+@(?:[A-Z0-9-]+\.)+[A-Z]{2,63}$`, case-insensitive, e.g. `name@example.com`:
  one or more domain labels each followed by a dot, then a top-level domain of 2-63 letters.

## Summary

| ID | Title | Priority | Automated by |
|---|---|---|---|
| TC-201 | Every e-mail in the comments on the user's posts is valid | High | `CommentTest.tc201_validateEmailFormatOnComments` |
| TC-202 | The e-mail rule accepts well-formed addresses | Medium | `EmailValidationTest.tc202_acceptsValidEmails` |
| TC-203 | The e-mail rule rejects malformed addresses | Medium | `EmailValidationTest.tc203_rejectsInvalidEmails` |

---

### TC-201 Every e-mail in the comments on the user's posts is valid

| # | Step | Expected result |
|---|---|---|
| 1 | `GET /users?username=Samantha` | `200`; one user; note the `id` (e.g. `3`) |
| 2 | `GET /posts?userId=<id>` | `200`; the user's posts |
| 3 | For each post `GET /comments?postId=<post id>` | `200` each; the comments |
| 4 | Check every comment's `email` against the pattern above | All valid. Note **every** invalid address with its comment id before failing the case |

---

### TC-202 The e-mail rule accepts well-formed addresses

No API call: check each address against the pattern in Setup (for example in a regex tester with
case-insensitive matching).

| # | Address | Expected result |
|---|---|---|
| 1 | `name@example.com`, `Hayden@althea.biz` | Valid |
| 2 | `first.last+tag@mail.example.org`, `o_neil@example.com` | Valid (dot, plus, underscore in the local part) |
| 3 | `name@my-site.co.uk` | Valid (hyphen in a label, two-part top-level domain) |
| 4 | `name@example.company`, `name@example.photography` | Valid (top-level domains longer than 6 letters) |

---

### TC-203 The e-mail rule rejects malformed addresses

| # | Address | Expected result |
|---|---|---|
| 1 | empty, `name.example.com`, `@example.com`, `name@`, `name@@example.com` | Invalid (missing or extra parts) |
| 2 | `name@example`, `name@example.c`, `name@example.c0m` | Invalid (no, too short or non-letter top-level domain) |
| 3 | `name@example..com`, `name@.example.com`, `name@example.com.` | Invalid (empty domain label) |
| 4 | `name@exa mple.com` | Invalid (space) |

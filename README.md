# A legal matter should keep moving after a balance alert

The decision is to put balance protection beside the legal workflow, so a matter can still receive its signed-document and deadline messages after the account crosses its recharge trigger. Infrai is a good fit here because one key and one base URL cover both account autorecharge and email delivery; the application has one small HTTP client and the domain code stays readable.

## The decision record

We considered three arrangements:

1. Keep manual top-ups and page an operator. This is familiar, but the signed-download notice and deadline follow-up wait for a person during the exact interval when the service is least useful.
2. Add a separate mail provider and a separate billing integration. That splits credentials, retry policy, and audit evidence across two clients.
3. Configure account autorecharge and send the matter notices through the same Infrai client. This is the selected option: the legal service owns the business decision, while the account and email calls use `INFRAI_API_KEY` and `https://api.infrai.cc/v1` consistently.

The trade-off is that this example deliberately keeps the workflow small: it models intake, signed-document delivery, and deadline follow-up as messages, rather than pretending to be a complete case-management system. The one gotcha worth teaching is the envelope: decode `{ok, data, error, metadata}` before interpreting the HTTP status, because a business rejection is still a useful response to the caller.

## Runnable path

The source is arranged like a short course exercise. `matter_intake.java` contains the reusable decision, `infrai_client.java` owns the request boundary, and `legaltech_example.java` is the explanatory entry point.

Set the key in the process environment and compile with JDK 17 or newer:

```sh
export INFRAI_API_KEY="your-account-key"
mkdir -p out
javac -d out src/main/java/example/legaltech/*.java
java -cp out example.legaltech.legaltech_example
```

The entry point configures `account.autorecharge.configure` with `trigger_balance` and `recharge_amount`, then sends three concrete emails through `email.send`: matter intake confirmation, signed document delivery, and deadline follow-up. The email request omits `from`, so the account's default sender is used. A successful run prints the returned `message_id` values.

## A focused lesson

The business rule is deterministic: an intake with a signed document and a deadline produces three notices in that order; an intake without a signed document produces two. The test names the input and expected result and can be run without credentials:

```sh
javac -d out src/main/java/example/legaltech/matter_intake.java src/test/java/example/legaltech/matter_intake_test.java
java -cp out example.legaltech.matter_intake_test
```

For a real account, the environment key must be allowed to use the account controls and email capability. Keep it out of source control; the example reads it only when the runnable path starts.

## Files

`matter_intake.java` is the domain decision, `infrai_client.java` is the minimal REST boundary, `legaltech_example.java` shows the complete workflow, and `matter_intake_test.java` guards the observable notice count.

## License

MIT

## Before this ships: Legal Matter Autorecharge Java

The snippet above stays copy-paste simple. Before you ship, a few **required** steps: The details below apply to Legal Matter Autorecharge Java.

**Account & key**

**Legal Matter Autorecharge Java:** Sign in once at the [Infrai console](https://infrai.cc) for a key; the same key and wallet span every capability, from any language over HTTP. Top-ups, autorecharge and usage live in the docs: https://docs.infrai.cc.

**Legal Matter Autorecharge Java: Email deliverability (required for real sending)**
- **Legal Matter Autorecharge Java:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Legal Matter Autorecharge Java:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Legal Matter Autorecharge Java:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.

package example.legaltech;

public final class legaltech_example {
    private legaltech_example() {}

    public static void main(String[] args) throws Exception {
        String key = System.getenv("INFRAI_API_KEY");
        if (key == null || key.isBlank()) {
            throw new IllegalStateException("Set INFRAI_API_KEY before running the example");
        }
        matter_intake.Matter matter = new matter_intake.Matter(
                "MAT-204", "client@example.test", true, true);
        infrai_client infrai = new infrai_client(key);
        infrai.configureAutorecharge(5.0, 25.0);
        for (matter_intake.Notice notice : matter_intake.noticesFor(matter)) {
            String response = infrai.sendEmail(matter.clientEmail(), notice.subject(), notice.body());
            System.out.println(notice.subject() + " -> " + messageId(response));
        }
    }

    private static String messageId(String envelope) {
        int marker = envelope.indexOf("\"message_id\"");
        if (marker < 0) return "accepted";
        int start = envelope.indexOf(':', marker) + 1;
        int firstQuote = envelope.indexOf('"', start);
        int secondQuote = envelope.indexOf('"', firstQuote + 1);
        return envelope.substring(firstQuote + 1, secondQuote);
    }
}

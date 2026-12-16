package example.legaltech;

import java.util.ArrayList;
import java.util.List;

public final class matter_intake {
    public record Matter(String matterId, String clientEmail, boolean signedDocument, boolean deadlinePending) {}
    public record Notice(String subject, String body) {}

    private matter_intake() {}

    public static List<Notice> noticesFor(Matter matter) {
        List<Notice> notices = new ArrayList<>();
        notices.add(new Notice("Matter received: " + matter.matterId(),
                "Your legal matter was received and is ready for review."));
        if (matter.signedDocument()) {
            notices.add(new Notice("Signed document: " + matter.matterId(),
                    "The signed document is ready for secure delivery."));
        }
        if (matter.deadlinePending()) {
            notices.add(new Notice("Deadline follow-up: " + matter.matterId(),
                    "A legal deadline needs your attention."));
        }
        return List.copyOf(notices);
    }
}

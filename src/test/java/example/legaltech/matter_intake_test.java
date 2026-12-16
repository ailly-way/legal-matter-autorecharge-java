package example.legaltech;

public final class matter_intake_test {
    public static void main(String[] args) {
        matter_intake.Matter input = new matter_intake.Matter(
                "MAT-204", "client@example.test", true, true);
        int expected = 3;
        int actual = matter_intake.noticesFor(input).size();
        if (actual != expected) {
            throw new AssertionError("expected " + expected + " notices, got " + actual);
        }
        System.out.println("matter decision passed: signed document plus deadline yields three notices");
    }
}

package tests;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * כלי בדיקה פשוט בלי ספריות חיצוניות. [ניתן]
 * כל בדיקה היא בלוק קוד; אם נזרקת בו חריגה (כולל AssertionError) – הבדיקה נכשלה.
 */
public class TestKit {

    public interface TestBody {
        void run() throws Exception;
    }

    public interface ThrowingCode {
        void run() throws Exception;
    }

    /** בדיקה שרצה יותר מזה נחשבת כושלת (למשל לולאה אינסופית). */
    public static final long TIMEOUT_MS = 10000;

    private static int passed = 0;
    private static int failed = 0;
    private static String currentSection = "";
    private static int sectionPassed = 0;
    private static int sectionTotal = 0;
    private static final StringBuilder sectionReport = new StringBuilder();

    public static void test(String name, TestBody body) {
        final Throwable[] error = new Throwable[1];
        Thread worker = new Thread(() -> {
            try {
                body.run();
            } catch (Throwable e) {
                error[0] = e;
            }
        });
        worker.setDaemon(true);
        worker.start();
        try {
            worker.join(TIMEOUT_MS);
        } catch (InterruptedException e) {
            error[0] = e;
        }
        sectionTotal++;
        if (worker.isAlive()) {
            failed++;
            System.out.println("  FAIL  " + name + "  -> took more than " + TIMEOUT_MS / 1000 + " seconds (infinite loop?)");
        } else if (error[0] == null) {
            passed++;
            sectionPassed++;
            System.out.println("  PASS  " + name);
        } else if (error[0] instanceof UnsupportedOperationException) {
            failed++;
            System.out.println("  FAIL  " + name + "  -> not implemented yet");
        } else {
            failed++;
            System.out.println("  FAIL  " + name + "  -> " + error[0]);
        }
    }

    public static void section(String title) {
        closeSection();
        currentSection = title;
        System.out.println();
        System.out.println("== " + title + " ==");
    }

    private static void closeSection() {
        if (sectionTotal > 0) {
            sectionReport.append(String.format("  %-34s %d/%d%n", currentSection, sectionPassed, sectionTotal));
        }
        sectionPassed = 0;
        sectionTotal = 0;
    }

    /** מדפיס סיכום (לפי חלקים ובסך הכול) ומחזיר את מספר הבדיקות שנכשלו. */
    public static int summary() {
        closeSection();
        System.out.println();
        System.out.println("Summary by part:");
        System.out.print(sectionReport);
        System.out.println("Passed: " + passed + ", Failed: " + failed + ", Total: " + (passed + failed));
        return failed;
    }

    public static void assertTrue(boolean condition, String what) {
        if (!condition) {
            throw new AssertionError(what);
        }
    }

    public static void assertEquals(Object expected, Object actual) {
        boolean same = expected == null ? actual == null : expected.equals(actual);
        if (!same) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    /** בודק שהקוד זורק חריגה מהסוג הנתון, ומחזיר אותה. */
    public static <T extends Throwable> T assertThrows(Class<T> type, ThrowingCode code) {
        try {
            code.run();
        } catch (Throwable e) {
            if (type.isInstance(e)) {
                return type.cast(e);
            }
            if (e instanceof UnsupportedOperationException) {
                throw (UnsupportedOperationException) e;
            }
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + e);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }

    /** יוצר קובץ זמני עם התוכן הנתון ומחזיר את הנתיב שלו. */
    public static String tempFile(String content) throws IOException {
        File f = File.createTempFile("empire", ".txt");
        f.deleteOnExit();
        try (FileWriter w = new FileWriter(f)) {
            w.write(content);
        }
        return f.getPath();
    }
}

/*
 * H9PinTest.java
 *
 * Test for https://github.com/lucvannier/opengotha/issues/15
 * ("EGD PINs not exported anymore" in the h9 file for the EGD).
 *
 * By default (preference h9pin not set) and with h9pin = true, every player
 * row of the h9 export ends with " |" followed by the player's 8-digit EGD
 * PIN (the same format Pairgoth uses). Players without an 8-digit PIN get
 * nothing added. With h9pin = false, no PINs are written.
 *
 * Uses the real sample tournament
 *   distribution/tournamentfiles/48th Paris International Tournament 2021.xml
 * (176 players, 150 with EGD PINs). The h9 export only lists players who
 * played, so a tournament with games is needed.
 *
 * The test changes the h9pin preference temporarily and restores it at the end.
 *
 * No test framework needed. From the project root:
 *   javac -nowarn -encoding UTF-8 -cp lib/jhall.jar -d build $(find src test -name '*.java')
 *   java -Djava.awt.headless=true -cp build:lib/jhall.jar info.vannier.gotha.H9PinTest
 * Prints PASS/FAIL per check; exit code 0 only if everything passed.
 */
package info.vannier.gotha;

import java.io.File;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.prefs.Preferences;

public class H9PinTest {

    static final File SAMPLE = new File("distribution/tournamentfiles/48th Paris International Tournament 2021.xml");

    static int failures = 0;

    static void check(boolean ok, String what) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + what);
        if (!ok) {
            failures++;
        }
    }

    /** The player rows of the h9 file (everything except ';' comment lines and blank lines). */
    static List<String> export(TournamentInterface t, File f) throws Exception {
        ExternalDocument.generateH9File(t, f, true, false);
        List<String> rows = new ArrayList<>();
        for (String l : Files.readAllLines(f.toPath(), Charset.forName("ISO-8859-15"))) { // h9 encoding
            if (!l.trim().isEmpty() && !l.startsWith(";")) {
                rows.add(l);
            }
        }
        return rows;
    }

    public static void main(String[] args) {
        Preferences prefs = Preferences.userRoot().node(Gotha.strPreferences);
        String original = prefs.get("h9pin", null);
        File dir = null;
        try {
            dir = Files.createTempDirectory("opengotha-h9pin-test").toFile();
            File f = new File(dir, "t.h9");
            TournamentInterface t = Gotha.getTournamentFromFile(SAMPLE);

            // The PINs we expect: players who played and have an 8-digit PIN
            Set<String> expectedPins = new HashSet<>();
            int playedWithoutPin = 0;
            for (Player p : t.playersList()) {
                if (!t.isPlayerImplied(p)) {
                    continue;
                }
                if (p.getEgfPin().length() == 8) {
                    expectedPins.add(p.getEgfPin());
                } else {
                    playedWithoutPin++;
                }
            }
            check(expectedPins.size() > 100, "(setup) sample tournament loaded, "
                    + expectedPins.size() + " players with PINs who played");

            // h9pin = false -> no PINs (this export is the reference for the others)
            prefs.put("h9pin", "false");
            List<String> off = export(t, f);
            check(off.size() == expectedPins.size() + playedWithoutPin,
                    "h9 has one row per player who played (" + off.size() + ")");
            int withBar = 0;
            for (String r : off) {
                if (r.contains("|")) {
                    withBar++;
                }
            }
            check(withBar == 0, "h9pin false: no PINs written");

            // Not set (the default) and "true" -> PINs
            for (String value : new String[]{null, "true"}) {
                String label = value == null ? "h9pin not set (default)" : "h9pin true";
                if (value == null) {
                    prefs.remove("h9pin");
                } else {
                    prefs.put("h9pin", value);
                }
                List<String> on = export(t, f);
                check(on.size() == off.size(), label + ": same number of rows");
                Set<String> written = new HashSet<>();
                boolean restUnchanged = true;
                int rowsWithPin = 0;
                for (int i = 0; i < on.size() && i < off.size(); i++) {
                    String r = on.get(i);
                    int bar = r.indexOf(" |");
                    if (bar >= 0) {
                        rowsWithPin++;
                        written.add(r.substring(bar + 2));
                        restUnchanged &= r.substring(0, bar).equals(off.get(i));
                    } else {
                        restUnchanged &= r.equals(off.get(i));
                    }
                }
                check(rowsWithPin == expectedPins.size(), label + ": " + rowsWithPin + " rows end with a PIN (expected "
                        + expectedPins.size() + ")");
                check(written.equals(expectedPins), label + ": exactly the players' own 8-digit PINs are written");
                check(restUnchanged, label + ": only \" |PIN\" is added, rest of every row unchanged");
            }
        } catch (Throwable e) {
            e.printStackTrace();
            check(false, "test crashed: " + e);
        } finally {
            if (original == null) {
                prefs.remove("h9pin");
            } else {
                prefs.put("h9pin", original);
            }
            try {
                prefs.flush();
            } catch (Exception ignored) {
            }
            if (dir != null) {
                File[] files = dir.listFiles();
                if (files != null) {
                    for (File x : files) {
                        x.delete();
                    }
                }
                dir.delete();
            }
        }

        System.out.println(failures == 0 ? "ALL PASSED" : failures + " CHECK(S) FAILED");
        System.exit(failures == 0 ? 0 : 1); // Tournament is an RMI object: exit explicitly
    }
}

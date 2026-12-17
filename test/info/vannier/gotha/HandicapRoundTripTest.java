/*
 * HandicapRoundTripTest.java
 *
 * Regression test for https://github.com/lucvannier/opengotha/issues/14
 * ("Handicap based on: Rank" lost after save and reopen).
 * Sets each "Handicap based on" choice, saves the tournament, reopens it with
 * the same routine as Tournament > Open, and checks the choice survived.
 * Also checks that files from older versions (yes/no attribute hdBasedOnMMS)
 * still open with the right choice.
 *
 * No test framework needed. From the project root:
 *   javac -nowarn -encoding UTF-8 -cp lib/jhall.jar -d build $(find src test -name '*.java')
 *   java -Djava.awt.headless=true -cp build:lib/jhall.jar info.vannier.gotha.HandicapRoundTripTest
 * Prints PASS/FAIL per check; exit code 0 only if everything passed.
 */
package info.vannier.gotha;

import java.io.File;
import java.nio.file.Files;

public class HandicapRoundTripTest {

    static int failures = 0;

    static void check(boolean ok, String what) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + what);
        if (!ok) {
            failures++;
        }
    }

    static String name(int hdBase) {
        switch (hdBase) {
            case HandicapParameterSet.HD_BASED_ON_RANK: return "RANK";
            case HandicapParameterSet.HD_BASED_ON_MMS: return "MMS";
            case HandicapParameterSet.HD_BASED_ON_BZS: return "BZS";
            default: return "?" + hdBase;
        }
    }

    static int hdBaseOf(TournamentInterface t) throws Exception {
        return t.getTournamentParameterSet().getHandicapParameterSet().getHdBase();
    }

    public static void main(String[] args) throws Exception {
        File dir = Files.createTempDirectory("opengotha-handicap-test").toFile();
        try {
            int[] bases = {HandicapParameterSet.HD_BASED_ON_RANK,
                HandicapParameterSet.HD_BASED_ON_MMS, HandicapParameterSet.HD_BASED_ON_BZS};
            File rankFile = null;
            for (int base : bases) {
                // Set the choice the same way the Handicap tab does (updHdBase)
                Tournament t = new Tournament();
                t.setShortName("Hd" + name(base));
                TournamentParameterSet tps = t.getTournamentParameterSet();
                HandicapParameterSet hps = tps.getHandicapParameterSet();
                hps.setHdBase(base);
                tps.setHandicapParameterSet(hps);
                t.setTournamentParameterSet(tps);
                check(hdBaseOf(t) == base, "before saving, handicap based on " + name(base));

                File f = new File(dir, "hd_" + name(base) + ".xml");
                ExternalDocument.generateXMLFile(t, f);
                String xml = new String(Files.readAllBytes(f.toPath()), "UTF-8");
                check(xml.contains("hdBase=\"" + name(base) + "\""), "file contains hdBase=\"" + name(base) + "\"");

                // Reopen exactly as Tournament > Open does
                TournamentInterface t2 = Gotha.getTournamentFromFile(f);
                check(hdBaseOf(t2) == base, "after save and reopen, still based on " + name(base)
                        + " (got " + name(hdBaseOf(t2)) + ")");
                if (base == HandicapParameterSet.HD_BASED_ON_RANK) {
                    rankFile = f;
                }
            }

            // Files from versions <= 3.51 have hdBasedOnMMS="true"/"false" and no hdBase
            String xml = new String(Files.readAllBytes(rankFile.toPath()), "UTF-8");
            for (String old : new String[]{"false", "true"}) {
                File legacy = new File(dir, "legacy_" + old + ".xml");
                Files.write(legacy.toPath(),
                        xml.replace("hdBase=\"RANK\"", "hdBasedOnMMS=\"" + old + "\"").getBytes("UTF-8"));
                int expected = old.equals("true") ? HandicapParameterSet.HD_BASED_ON_MMS
                        : HandicapParameterSet.HD_BASED_ON_RANK;
                int got = hdBaseOf(Gotha.getTournamentFromFile(legacy));
                check(got == expected, "old file with hdBasedOnMMS=\"" + old + "\" opens as " + name(expected)
                        + " (got " + name(got) + ")");
            }
        } finally {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    f.delete();
                }
            }
            dir.delete();
        }

        System.out.println(failures == 0 ? "ALL PASSED" : failures + " CHECK(S) FAILED");
        System.exit(failures == 0 ? 0 : 1); // Tournament is an RMI object: exit explicitly
    }
}

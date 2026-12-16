/*
 * SaveErrorTest.java
 *
 * Regression test: a failed tournament save must be reported, never silent.
 * (Before this fix, ExternalDocument.generateXMLFile only logged write errors,
 * and OpenGotha then marked the tournament as saved. See issue #13 on
 * https://github.com/lucvannier/opengotha/issues/13)
 *
 * No test framework needed. From the project root:
 *   javac -nowarn -encoding UTF-8 -cp lib/jhall.jar -d build $(find src test -name '*.java')
 *   java -Djava.awt.headless=true -cp build:lib/jhall.jar info.vannier.gotha.SaveErrorTest
 * Prints PASS/FAIL per check; exit code 0 only if everything passed.
 */
package info.vannier.gotha;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class SaveErrorTest {

    static int failures = 0;

    static void check(boolean ok, String what) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + what);
        if (!ok) {
            failures++;
        }
    }

    public static void main(String[] args) throws Exception {
        File dir = Files.createTempDirectory("opengotha-save-test").toFile();
        File readOnlyDir = new File(dir, "readonly");
        File readOnlyFile = new File(dir, "protected.xml");
        try {
            Tournament t = new Tournament();
            t.setShortName("SaveTest");

            // 1. Normal save works and can be read back
            File ok = new File(dir, "ok.xml");
            boolean threw = false;
            try {
                ExternalDocument.generateXMLFile(t, ok);
            } catch (IOException ex) {
                threw = true;
            }
            check(!threw && ok.length() > 0, "normal save writes a non-empty file");
            Tournament t2 = new Tournament();
            ExternalDocument.importTournamentFromXMLFile(ok, t2, true, true, true, true, true);
            check("SaveTest".equals(t2.getShortName()), "saved file reads back (short name kept)");

            // 2. Saving into a write-protected folder is reported
            readOnlyDir.mkdir();
            readOnlyDir.setWritable(false, false);
            File inRo = new File(readOnlyDir, "t.xml");
            IOException err = null;
            try {
                ExternalDocument.generateXMLFile(t, inRo);
            } catch (IOException ex) {
                err = ex;
            }
            check(err != null, "save into write-protected folder throws IOException");
            check(!inRo.exists(), "no file created in write-protected folder");

            // 3. Overwriting a write-protected file is reported, old content kept
            Files.write(readOnlyFile.toPath(), "OLD CONTENT".getBytes("UTF-8"));
            readOnlyFile.setWritable(false, false);
            IOException err2 = null;
            try {
                ExternalDocument.generateXMLFile(t, readOnlyFile);
            } catch (IOException ex) {
                err2 = ex;
            }
            check(err2 != null, "overwriting write-protected file throws IOException");
            check("OLD CONTENT".equals(new String(Files.readAllBytes(readOnlyFile.toPath()), "UTF-8")),
                    "write-protected file left untouched");

            // 4. The message shown to the user names the file and the real reason
            if (err != null) {
                String msg = JFrGotha.saveErrorMessage(inRo, err);
                check(msg.contains("NOT be saved"), "error message says it was not saved");
                check(msg.contains(inRo.getPath()), "error message contains the file path");
                check(msg.contains("Permission denied"), "error message contains the reason (Permission denied)");
            } else {
                check(false, "error message checks (skipped: no error to describe)");
            }
        } finally {
            readOnlyDir.setWritable(true, false);
            readOnlyFile.setWritable(true, false);
            deleteRecursively(dir);
        }

        System.out.println(failures == 0 ? "ALL PASSED" : failures + " CHECK(S) FAILED");
        System.exit(failures == 0 ? 0 : 1); // Tournament is an RMI object: exit explicitly
    }

    static void deleteRecursively(File f) {
        File[] children = f.listFiles();
        if (children != null) {
            for (File c : children) {
                deleteRecursively(c);
            }
        }
        f.delete();
    }
}

/*
 * InstallDirectoryTest.java
 *
 * Tests how OpenGotha finds and checks its own folder at startup
 * (InstallDirectory). A folder with permissions removed stands in for a
 * folder that macOS privacy settings block for Java.
 *
 * No test framework needed. From the project root:
 *   javac -nowarn -encoding UTF-8 -cp lib/jhall.jar -d build $(find src test -name '*.java')
 *   java -Djava.awt.headless=true -cp build:lib/jhall.jar info.vannier.gotha.InstallDirectoryTest
 * Prints PASS/FAIL per check; exit code 0 only if everything passed.
 */
package info.vannier.gotha;

import java.io.File;
import java.nio.file.Files;

public class InstallDirectoryTest {

    static int failures = 0;

    static void check(boolean ok, String what) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + what);
        if (!ok) {
            failures++;
        }
    }

    public static void main(String[] args) throws Exception {
        File root = Files.createTempDirectory("opengotha-install-test").toFile();
        File install = new File(root, "OpenGotha");
        File tf = new File(install, "tournamentfiles");
        File blocked = new File(root, "Blocked");
        File notInstall = new File(root, "SomethingElse");
        try {
            tf.mkdirs();
            notInstall.mkdirs();
            new File(blocked, "tournamentfiles").mkdirs();

            // jar location -> folder
            File jar = new File(install, "opengotha.jar");
            check(install.equals(InstallDirectory.jarDirectory(jar.toURI().toURL())),
                    "folder of opengotha.jar is found from the jar location");
            check(InstallDirectory.jarDirectory(install.toURI().toURL()) == null,
                    "not running from a jar (classes folder) gives null");
            check(InstallDirectory.jarDirectory((java.net.URL) null) == null,
                    "unknown location gives null");

            // recognising the install folder
            check(InstallDirectory.looksLikeInstall(install), "folder with tournamentfiles is recognised");
            check(!InstallDirectory.looksLikeInstall(notInstall), "folder without tournamentfiles is not");
            check(!InstallDirectory.looksLikeInstall(null), "null is not an install folder");

            // normal folder: no messages
            check(InstallDirectory.unreadableMessage(install) == null, "readable folder: no error");
            check(InstallDirectory.unwritableMessage(install) == null, "writable folder: no warning");

            // blocked folder (no permissions at all)
            blocked.setReadable(false, false);
            blocked.setExecutable(false, false);
            check(!InstallDirectory.looksLikeInstall(blocked), "blocked folder is not recognised");
            String msg = InstallDirectory.unreadableMessage(blocked);
            check(msg != null, "blocked folder gives an error message");
            check(msg != null && msg.contains(blocked.getPath()), "error message names the folder");
            check(InstallDirectory.unreadableMessage(null) == null, "null folder gives no error (nothing to explain)");

            // The way macOS actually blocks a folder for Java: its contents can be
            // seen to exist, but the folder can't be listed and files can't be opened.
            // A folder with "enter" permission but no "read" permission behaves the same.
            blocked.setExecutable(true, false);
            check(new File(blocked, "tournamentfiles").isDirectory(),
                    "(setup) visible-but-unlistable folder: tournamentfiles seen to exist");
            check(!InstallDirectory.looksLikeInstall(blocked),
                    "visible-but-unlistable folder is not accepted as OpenGotha's folder");
            check(InstallDirectory.unreadableMessage(blocked) != null,
                    "visible-but-unlistable folder gives an error message");

            // readable but tournamentfiles write-protected
            tf.setWritable(false, false);
            String warn = InstallDirectory.unwritableMessage(install);
            check(warn != null, "write-protected tournamentfiles gives a warning");
            check(warn != null && warn.contains(tf.getPath()), "warning names the tournamentfiles folder");
            check(InstallDirectory.unreadableMessage(install) == null, "write-protected folder is still readable");
        } finally {
            blocked.setReadable(true, false);
            blocked.setExecutable(true, false);
            tf.setWritable(true, false);
            deleteRecursively(root);
        }

        System.out.println(failures == 0 ? "ALL PASSED" : failures + " CHECK(S) FAILED");
        System.exit(failures == 0 ? 0 : 1);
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

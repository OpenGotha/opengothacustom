/*
 * InstallDirectory.java
 *
 * Finds and checks OpenGotha's own folder (the one containing tournamentfiles,
 * gothahelp, resources...) at startup.
 *
 * Before, OpenGotha only searched from the folder Java was started in, and if
 * it could not read its folder (e.g. macOS privacy settings blocking Java from
 * Downloads, Documents or Desktop) it failed to start without any message.
 *
 * No user interface here, so it can be tested without a screen.
 */
package info.vannier.gotha;

import java.io.File;
import java.net.URL;
import java.nio.file.Files;

final class InstallDirectory {

    static final String MARKER = "tournamentfiles";

    private InstallDirectory() {
    }

    /** The folder containing the jar that class c was loaded from, or null. */
    static File jarDirectory(Class<?> c) {
        try {
            java.security.CodeSource cs = c.getProtectionDomain().getCodeSource();
            return (cs == null) ? null : jarDirectory(cs.getLocation());
        } catch (SecurityException ex) {
            return null;
        }
    }

    /**
     * The folder containing opengotha.jar, or null if not running from a jar.
     * @param codeSourceLocation e.g. JFrGothaStart.class.getProtectionDomain().getCodeSource().getLocation()
     */
    static File jarDirectory(URL codeSourceLocation) {
        if (codeSourceLocation == null) {
            return null;
        }
        try {
            File f = new File(codeSourceLocation.toURI());
            // don't test f.isFile(): when macOS blocks the folder even that fails
            if (!f.getName().toLowerCase().endsWith(".jar")) {
                return null;
            }
            return f.getParentFile();
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * True if dir is a usable OpenGotha folder: contains tournamentfiles AND can be read.
     * (When macOS blocks a folder for Java, its contents can still be seen to exist,
     * but listing and opening files fail, so existence alone is not enough.)
     */
    static boolean looksLikeInstall(File dir) {
        return dir != null && new File(dir, MARKER).isDirectory() && dir.listFiles() != null;
    }

    /**
     * @return a message for the user if dir cannot be read at all, otherwise null
     */
    static String unreadableMessage(File dir) {
        if (dir == null || dir.listFiles() != null) {
            return null;
        }
        String msg = "OpenGotha cannot read its own folder:\n" + dir + "\n\n";
        if (isMac()) {
            msg += "macOS is probably blocking Java from this folder\n"
                    + "(Downloads, Documents and Desktop are protected).\n\n"
                    + "Either:\n"
                    + " - allow Java in System Settings > Privacy & Security > Files and Folders, or\n"
                    + " - move the OpenGotha folder somewhere else, e.g. your home folder,\n"
                    + "   and start it from there.";
        } else {
            msg += "Check that you have permission to read this folder,\n"
                    + "or move the OpenGotha folder somewhere else and start it from there.";
        }
        return msg;
    }

    /**
     * @return a warning if dir/tournamentfiles exists but cannot be written, otherwise null
     */
    static String unwritableMessage(File dir) {
        if (dir == null) {
            return null;
        }
        File tf = new File(dir, MARKER);
        if (!tf.isDirectory() || Files.isWritable(tf.toPath())) {
            return null;
        }
        return "OpenGotha can read but not write its tournament folder:\n" + tf + "\n\n"
                + "Saving there will fail. Use Save As and choose another folder,\n"
                + "or move the OpenGotha folder to a place where you can write.";
    }

    private static boolean isMac() {
        return System.getProperty("os.name", "").toLowerCase().startsWith("mac");
    }
}

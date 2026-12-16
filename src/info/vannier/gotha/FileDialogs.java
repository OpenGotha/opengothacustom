/*
 * FileDialogs.java
 *
 * Native file dialogs on macOS.
 *
 * OpenGotha's own Swing file chooser (JFileChooser) cannot see inside folders
 * that macOS privacy settings block for Java (Downloads, Documents, Desktop...):
 * such folders look empty and files saved there seem to disappear
 * (see https://github.com/lucvannier/opengotha/issues/13).
 * The native macOS dialog is run by the system, which grants access to the
 * file the user picks, so it works even in those folders.
 *
 * On other systems these methods are not used and the Swing chooser is kept.
 */
package info.vannier.gotha;

import java.awt.Component;
import java.awt.Dialog;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.Window;
import java.io.File;
import javax.swing.SwingUtilities;

public final class FileDialogs {

    private FileDialogs() {
    }

    /** True when the native dialog should be used instead of JFileChooser. */
    public static boolean useNativeDialogs() {
        return System.getProperty("os.name", "").toLowerCase().startsWith("mac");
    }

    /**
     * Native "Save" dialog.
     * @param parent window or component the dialog belongs to (may be null)
     * @param defaultFile proposed folder and file name
     * @return the chosen file, or null if the user cancelled
     */
    public static File chooseSaveFile(Component parent, File defaultFile) {
        FileDialog fd = createDialog(parent, "Save", FileDialog.SAVE);
        File dir = defaultFile.getParentFile();
        if (dir != null) {
            fd.setDirectory(dir.getPath());
        }
        fd.setFile(defaultFile.getName());
        return show(fd);
    }

    /**
     * Native "Open" dialog showing only files with the given extension.
     * @param parent window or component the dialog belongs to (may be null)
     * @param directory folder to start in
     * @param extension extension without dot, e.g. "xml"; null or empty shows all files
     * @return the chosen file, or null if the user cancelled
     */
    public static File chooseOpenFile(Component parent, File directory, String extension) {
        FileDialog fd = createDialog(parent, "Open", FileDialog.LOAD);
        if (directory != null) {
            fd.setDirectory(directory.getPath());
        }
        if (extension != null && !extension.isEmpty()) {
            final String suffix = "." + extension.toLowerCase();
            fd.setFilenameFilter((dir, name) -> name.toLowerCase().endsWith(suffix));
        }
        return show(fd);
    }

    private static FileDialog createDialog(Component parent, String title, int mode) {
        Window w = null;
        if (parent instanceof Window) {
            w = (Window) parent;
        } else if (parent != null) {
            w = SwingUtilities.getWindowAncestor(parent);
        }
        if (w instanceof Dialog) {
            return new FileDialog((Dialog) w, title, mode);
        }
        return new FileDialog(w instanceof Frame ? (Frame) w : (Frame) null, title, mode);
    }

    private static File show(FileDialog fd) {
        fd.setVisible(true); // blocks until the user closes the dialog
        if (fd.getFile() == null) {
            return null;
        }
        return new File(fd.getDirectory(), fd.getFile());
    }
}

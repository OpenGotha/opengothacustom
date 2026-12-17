/*
 * MacSupport.java
 *
 * Makes Cmd-Q and the macOS "Quit" menu go through OpenGotha's own exit
 * procedure (which asks "Do you want to save current tournament?").
 *
 * Without this, Java handles Quit by simply ending the program, so unsaved
 * changes were lost without any question on macOS.
 *
 * Uses java.awt.desktop.QuitHandler (Java 9+) through reflection, so that the
 * project still compiles for Java 8. On Java 8 or other systems nothing happens.
 */
package info.vannier.gotha;

import java.awt.Desktop;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;

public final class MacSupport {

    private MacSupport() {
    }

    /**
     * On macOS, routes Cmd-Q / Quit to onQuit instead of ending the program.
     * onQuit runs on the Swing thread and decides itself whether to exit
     * (e.g. it may ask to save first, or stay open if the user cancels).
     * @return true if the handler was installed
     */
    public static boolean installQuitHandler(final Runnable onQuit) {
        if (!FileDialogs.useNativeDialogs()) {
            return false; // not macOS
        }
        try {
            final Class<?> handlerType = Class.forName("java.awt.desktop.QuitHandler");
            final Class<?> responseType = Class.forName("java.awt.desktop.QuitResponse");
            final Method cancelQuit = responseType.getMethod("cancelQuit");

            InvocationHandler ih = new InvocationHandler() {
                @Override
                public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                    if (method.getDeclaringClass() == Object.class) {
                        // equals, hashCode, toString of the proxy itself
                        if (method.getName().equals("equals")) {
                            return proxy == args[0];
                        }
                        if (method.getName().equals("hashCode")) {
                            return System.identityHashCode(proxy);
                        }
                        return "OpenGotha quit handler";
                    }
                    if (method.getName().equals("handleQuitRequestWith")) {
                        // Tell macOS not to end the program by itself;
                        // OpenGotha's exit procedure calls System.exit when appropriate.
                        cancelQuit.invoke(args[1]);
                        SwingUtilities.invokeLater(onQuit);
                    }
                    return null;
                }
            };
            Object handler = Proxy.newProxyInstance(handlerType.getClassLoader(),
                    new Class<?>[]{handlerType}, ih);
            Desktop.class.getMethod("setQuitHandler", handlerType).invoke(Desktop.getDesktop(), handler);
            return true;
        } catch (ClassNotFoundException ex) {
            return false; // Java 8: no java.awt.desktop, keep the default behaviour
        } catch (Exception ex) {
            Logger.getLogger(MacSupport.class.getName()).log(Level.WARNING,
                    "Could not install the macOS quit handler", ex);
            return false;
        }
    }
}

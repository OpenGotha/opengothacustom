/*
 * AgaTdList.java
 *
 * Finds the current download address of the AGA (American Go Association)
 * rating list ("TD list").
 *
 * The AGA's stable address, https://www.usgo.org/TDListA (also TDListB,
 * TDListN), is a web page whose JavaScript sends the browser on to a cloud
 * server with a generated name, e.g.
 *   https://aga-membership-functions-....azurewebsites.net/api/GenerateTDListA
 * That server name changes from time to time, so any address written into
 * OpenGotha stops working (as aga-functions.azurewebsites.net did).
 * Java cannot run the JavaScript, so we read the page and pick out the
 * address ourselves.
 *
 * The usgo.org page answers 403 to anything that does not look like a web
 * browser, hence the browser User-Agent for that one request. The list
 * itself is then downloaded normally.
 */
package info.vannier.gotha;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class AgaTdList {

    /** The AGA's stable address for list A (tab separated, chapter codes). */
    static final String STABLE_URL_A = "https://www.usgo.org/TDListA";

    private static final Pattern STABLE_PAGE = Pattern.compile(
            "^https?://(www\\.)?usgo\\.org/tdlist[abn]/?$", Pattern.CASE_INSENSITIVE);

    private static final Pattern REDIRECT_TARGET = Pattern.compile(
            "window\\.location\\.href\\s*=\\s*['\"](https://[^'\"\\s]+\\.azurewebsites\\.net/[^'\"\\s]+)['\"]");

    private static final String BROWSER_USER_AGENT =
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 14_0) AppleWebKit/605.1.15 "
            + "(KHTML, like Gecko) Version/17.0 Safari/605.1.15";

    private AgaTdList() {
    }

    /** True if url is one of the AGA's stable redirect pages (usgo.org/TDListA, B or N). */
    static boolean isStablePage(String url) {
        return url != null && STABLE_PAGE.matcher(url.trim()).matches();
    }

    /** The address the redirect page sends the browser to, or null if not found. */
    static String extractTarget(String html) {
        if (html == null) {
            return null;
        }
        Matcher m = REDIRECT_TARGET.matcher(html);
        return m.find() ? m.group(1) : null;
    }

    /**
     * If url is the AGA's stable page, returns the current real download address;
     * any other url is returned unchanged.
     * @throws IOException with an explanation if the current address can't be found
     */
    static String resolve(String url) throws IOException {
        if (!isStablePage(url)) {
            return url;
        }
        String html;
        try {
            html = fetchPage(url.trim());
        } catch (IOException ex) {
            throw new IOException(howToFixByHand(url, "the page could not be read (" + ex.getMessage() + ")"), ex);
        }
        String target = extractTarget(html);
        if (target == null) {
            throw new IOException(howToFixByHand(url, "the page did not contain the list's address"));
        }
        return target;
    }

    private static String howToFixByHand(String url, String reason) {
        return "Could not find the current AGA rating list address: " + reason + ".\n"
                + "Open " + url + " in a web browser, copy the address it ends up at,\n"
                + "and put it in the preference ratingListAGA.";
    }

    private static String fetchPage(String url) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestProperty("User-Agent", BROWSER_USER_AGENT);
        c.setConnectTimeout(30000);
        c.setReadTimeout(30000);
        c.setInstanceFollowRedirects(true);
        try (InputStream in = c.getInputStream()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            return new String(out.toByteArray(), "UTF-8");
        } finally {
            c.disconnect();
        }
    }
}

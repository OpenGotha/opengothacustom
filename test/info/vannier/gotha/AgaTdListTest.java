/*
 * AgaTdListTest.java
 *
 * Tests AgaTdList: recognising the AGA's stable TD list addresses and picking
 * the current download address out of the usgo.org redirect page.
 * Works offline: the page below is a trimmed copy of the real one
 * (https://www.usgo.org/TDListA, December 2026).
 *
 * No test framework needed. From the project root:
 *   javac -nowarn -encoding UTF-8 -cp lib/jhall.jar -d build $(find src test -name '*.java')
 *   java -Djava.awt.headless=true -cp build:lib/jhall.jar info.vannier.gotha.AgaTdListTest
 * Prints PASS/FAIL per check; exit code 0 only if everything passed.
 */
package info.vannier.gotha;

public class AgaTdListTest {

    static int failures = 0;

    static void check(boolean ok, String what) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + what);
        if (!ok) {
            failures++;
        }
    }

    static final String TARGET =
            "https://aga-membership-functions-fmgchkbxa3hxd8h0.westus-01.azurewebsites.net/api/GenerateTDListA";

    static final String PAGE =
            "<html><head><title>TDListA Redirect - American Go Association</title></head><body>\n"
            + "<script>\n"
            + "$(document).ready(function() {\n"
            + "if ($('#page_editor_wrapper').length) {\n"
            + "\n"
            + "}\n"
            + "else {\n"
            + "window.location.href='" + TARGET + "';\n"
            + "}\n"
            + "});\n"
            + "</script>\n"
            + "<script>\n"
            + "$(document).ready(function() {\n"
            + "if ((window.location.href.indexOf(\"?page_id=230&club_id=454497\") >= 0)){\n"
            + "}\n"
            + "if ((window.location.href.indexOf(\"?club_id=454497&page_id=230\") >= 0)){\n"
            + "}\n"
            + "});\n"
            + "</script></body></html>\n";

    public static void main(String[] args) throws Exception {
        // Which addresses are the AGA's stable redirect pages
        check(AgaTdList.isStablePage("https://www.usgo.org/TDListA"), "https://www.usgo.org/TDListA is the stable page");
        check(AgaTdList.isStablePage("http://usgo.org/tdlistb"), "http, no www, lower case, list B also recognised");
        check(AgaTdList.isStablePage(" https://www.usgo.org/TDListN/ "), "list N with spaces and trailing slash recognised");
        check(!AgaTdList.isStablePage("https://www.usgo.org/mm/tdlista.txt"), "old tdlista.txt address is not the stable page");
        check(!AgaTdList.isStablePage(TARGET), "the Azure address itself is not the stable page");
        check(!AgaTdList.isStablePage("https://europeangodatabase.eu/EGD/EGD_2_0/downloads/allworld_lp.html"),
                "EGF address is not the stable page");
        check(!AgaTdList.isStablePage(null), "null is not the stable page");

        // Picking the address out of the page
        check(TARGET.equals(AgaTdList.extractTarget(PAGE)), "current address found in the redirect page");
        check(AgaTdList.extractTarget("<html>no redirect here</html>") == null, "page without redirect gives null");
        check(AgaTdList.extractTarget(null) == null, "no page gives null");

        // Other addresses pass through untouched (no network used)
        String egf = "https://europeangodatabase.eu/EGD/EGD_2_0/downloads/allworld_lp.html";
        check(egf.equals(AgaTdList.resolve(egf)), "resolve leaves non-AGA addresses unchanged");
        check(TARGET.equals(AgaTdList.resolve(TARGET)), "resolve leaves an explicit Azure address unchanged");

        System.out.println(failures == 0 ? "ALL PASSED" : failures + " CHECK(S) FAILED");
        System.exit(failures == 0 ? 0 : 1);
    }
}

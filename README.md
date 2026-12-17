# Open Gotha Custom

Open Gotha Custom is free software for running Go tournaments: registering players, pairing rounds (McMahon, Swiss, Swiss with handicaps, Cup, team tournaments and more), entering results, and publishing standings and results for the European Go Database, the AGA, the FFG and others.

It continues **OpenGotha**, the program created by Luc Vannier.

Runs on Windows, macOS and Linux with Java 8 or newer. The latest version and its changes are on the [Open Gotha Custom page](https://ranking.go.art.pl/opengothacustom/index.html); the full change history is in [documents/development_custom.txt](documents/development_custom.txt).

*In memory of Luc Vannier, who created OpenGotha.*

## Download and start

1. Install Java 8 or newer, if you don't have it (for example [Temurin](https://adoptium.net)).
2. Download the latest full version (the `.zip` file) from the [Open Gotha Custom page](https://ranking.go.art.pl/opengothacustom/index.html) and unzip it. If you already have OpenGotha installed, you can instead replace its `opengotha.jar` with the new one from the same page.
3. Start OpenGotha by double-clicking `opengotha.jar`, or from a terminal in the unzipped folder:

   ```
   java -jar opengotha.jar
   ```

Keep `opengotha.jar` together with the other files and folders it came with (`lib`, `tournamentfiles`, `ratinglists` and so on): OpenGotha keeps its tournaments and settings there.

**On macOS:** macOS may stop Java from reading the Downloads, Desktop and Documents folders. If OpenGotha can't start or save there, either move the OpenGotha folder somewhere else (for example your home folder), or allow Java in System Settings › Privacy & Security › Files and Folders.

The built-in help (Help menu) explains how to use the program.

## What's new compared with OpenGotha 3.5x

Open Gotha Custom 4.00 (September 2025) and later add, among other things:

- import of tournaments from MacMahon 3.9, and better import from h9 files (including EGD PINs);
- a GoR rating simulator;
- a new pairing system: Swiss with handicaps;
- two more McMahon groups, and no more McMahon floor/bar limits;
- many new preferences (Options › Preferences), for example `h9pin` (EGD PINs in the h9 file), `handicapAlternative`, `printGrade` and `pageSizeDefault`;
- fixes to rating list downloads.

The full list of changes is in [documents/development_custom.txt](documents/development_custom.txt), and OpenGotha's own history up to 3.52 in [documents/development.txt](documents/development.txt).

## Reporting problems

Please report bugs and suggestions in this repository's [Issues](../../issues). Tell us your operating system, your Java version (`java -version`), and if possible attach the tournament file.

The open issues in Luc Vannier's original repository ([lucvannier/opengotha](https://github.com/lucvannier/opengotha/issues)) have been reviewed: several are already solved in Open Gotha Custom.

## Credits

**OpenGotha** was designed and written by **Luc Vannier**, with precious help from many people. His original website is [vannier.info](http://vannier.info/jeux/gotournaments/opengotha.htm), and his source code is at [github.com/lucvannier/opengotha](https://github.com/lucvannier/opengotha). In his own words, from the program's About box:

> The maximum matching algorithm is a development by the UCSB JICOS project of an O(n³) implementation of Edmonds' algorithm, as presented by Harold N. Gabow. Jean-François Bocquet adapted the algorithm to 64 bits. The Direct Confrontation algorithm has been designed and written by Matthieu Walraet.
>
> Other contributors are Alan Abramson, Paul Baratou, Jonathan M Bresler, Claude Brisson, Claude Burvenich, Barkın Çelebican, Laurent Coquelet, Loïc Cuvillon, Ian Davis, Tilo Dickopp, Olivier Dulac, André Engels, Krzysztof Grabowski, Bart Jacob, Marc Krauth, Roland Lezuo, Guillaume Largounez, Loïc Lefebvre, Fabien Lips, Richard Mullens, François Mizessyn, Konstantin Pelepelin, Sylvain Ravera, Wandrille Sacquépée, Grzegorz Sobański, Tuomo Salo, Rémi Vannier, Rory Wales and many others.

**Open Gotha Custom** is developed and maintained by **Krzysztof Bozek** ([kamyszyn](https://github.com/kamyszyn)) since version 4.00 (2025).

macOS fixes and testing by Mikael Merenparras ([tasseli](https://github.com/tasseli)), with code written by Claude (AI) and tested and reviewed by him.

## For developers

The source is a NetBeans project, written for Java 8. To build from the command line, from the project folder:

```
javac -nowarn --release 8 -encoding UTF-8 -cp lib/jhall.jar -d build $(find src test -name '*.java')
```

The tests in `test/` are small programs that need no test framework. Each file explains how to run it, for example:

```
java -Djava.awt.headless=true -cp build:lib/jhall.jar info.vannier.gotha.SaveErrorTest
```

(On Windows, use `;` instead of `:` in `-cp`.)

Some source files use Windows line endings (CRLF). Please keep them as they are, so that changes stay small.

Changes are welcome as pull requests. The maintainer reviews and merges them.

## Licence

Open Gotha Custom, like OpenGotha, is free software under the GNU General Public License, version 2. The full text is in [LICENSE](LICENSE) (also in `documents/gpl.txt`).

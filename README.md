# Campus Lost and Found System (Java)

A program for campus staff: record found items, take lost-item reports, search and suggest matches, queue claims (first in, first out), return an item only after the owner is verified, and report the unresolved items. Data is saved in a SQLite database. The window has five pages.

## Team members:

- Mohamed Mabrouk - [25102402]
- Abdullah Ibrahim - [25102335]
- Jana Ibrahim - [25102376]
- Rodina Ayman - [25102337]
- Youssef Nasr - [25102386]
- Farah Tawfik - [25100243]

## Requirements

A JDK, Java 8 or newer (`javac -version`).

## Setup (one time): the database driver

The database is SQLite through JDBC. Download `sqlite-jdbc-3.36.0.3.jar` from
https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.36.0.3/sqlite-jdbc-3.36.0.3.jar
and save it as `lib/sqlite-jdbc.jar`.
Without the jar the program still runs, but the window says "Database: NOT connected (memory only)" and nothing is saved.

## Build and run

```
./build.sh                          # Linux / Mac    (Windows: build.bat)
java -cp "out:lib/*" Main           # start the window    (Windows: java -cp "out;lib/*" Main)
java -cp "out:lib/*" Main --plain   # the plain one-page window instead
java -cp "out:lib/*" Main --nodb    # start without the database (memory only)
```

There are two windows with the same functions:
- the default one (colored menu on the left and five pages: Dashboard, Found items, Lost reports, Claims, Reports);
- the plain one-page window: `java -cp "out:lib/*" Main --plain`.

Newer Java versions print a warning about "restricted method" when SQLite loads; it is harmless. Add `--enable-native-access=ALL-UNNAMED` after `java` to hide it.

## Using the window

Type your name at the bottom of the left menu (it is saved in the history). The line at the bottom of the page shows a green message when something worked and a red one when it did not.

- Dashboard: how many items are STORED, CLAIMED, DISPOSED and RETURNED, and the claims waiting for review.
- Found items: add an item on the left. On the right search by category, date, location or word; select an item to see its history or mark it STORED or DISPOSED.
- Lost reports: save a student's report on the left; select a report and press "Find possible matches" (suggestions only); select a match and press "Start a claim" to open the Claims page with the item number filled in.
- Claims: add a claim with the item number. The first row of the pending list is reviewed next: "Owner verified: return item" marks the item RETURNED, "Reject claim" sends it back to STORED. Both ask for confirmation.
- Reports: unresolved items sorted by date (oldest first) or by category, with the count per status.

Screenshots: `docs/screenshots/window_*.png` (default window) and `plain_one_page_window.png`.

## Database

File `data/lostfound.db`, created at the first run (do not commit it). Tables: `items`, `claims`, `missing_reports`, `status_events`. To look inside: DB Browser for SQLite, or `sqlite3 data/lostfound.db`. Optional sample data (50 items, 18 claims, 15 lost reports, 101 history events); close the program first, it deletes the old data:
```
sqlite3 data/lostfound.db < data/sample_data.sql
```

## Tests

```
java -cp "out:lib/*" BSTTest         # Abdullah
java -cp "out:lib/*" QueueTest       # Jana
java -cp "out:lib/*" HistoryTest     # Rodina
java -cp "out:lib/*" SortReportTest  # Youssef
java -cp "out:lib/*" SearchTest      # Farah
java -cp "out:lib/*" DatabaseTest    # Mohamed (needs lib/sqlite-jdbc.jar, otherwise it skips)
java -cp "out:lib/*" EndToEndTest    # Mohamed, whole workflow in memory and after a restart
```
Each test prints PASS or FAIL with the expected and the actual value. Results: `docs/test_evidence.md`.

## Project structure

```
src/Main.java                 starts the window (--plain for the one-page window, --nodb for no database)
src/model/                    Item, Claim, MissingReport, StatusEvent, ItemStatus, ClaimStatus
src/structures/               MyList, ItemBST (BST), ClaimQueue (queue), HistoryList (linked list), Sorter (insertion sort)
src/service/                  LostFoundSystem (the one class the window uses) and one service per part
src/database/                 DatabaseManager and one DAO per table (all SQL is here)
src/gui/                      MainWindow (menu + pages), Page (base class), Style (colors and helpers),
                              DashboardPage, ItemsPage, LostReportsPage, ClaimsPage, ReportsPage,
                              OnePageWindow (the plain one-page alternative)
tests/                        one test program per part
docs/                         description, rubric, specification, design package, test evidence,
                              traces, report sections, verification report
```

## Rules of the project

No built-in data structures or algorithms for the required parts (no `ArrayList`, `LinkedList`, `Queue`, `Stack`, `HashMap`, `TreeMap`, `Collections.sort`, `Arrays.sort`); services do not print and contain no SQL or Swing; dates are `yyyy-MM-dd` Strings; IDs are `int`. Details: `docs/project_specification.md`.

## References

- SQLite JDBC driver (Xerial), Apache License 2.0: https://github.com/xerial/sqlite-jdbc
- Add any other source used by the team.

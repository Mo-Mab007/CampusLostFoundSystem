/*
 * Campus Lost and Found System
 * Team members:
 *   - Mohamed Mabrouk - [25102402]
 *   - Abdullah Ibrahim - [25102335]
 *   - Jana Ibrahim - [25102376]
 *   - Rodina Ayman - [25102337]
 *   - Youssef Nasr - [25102386]
 *   - Farah Tawfik - [25100243]
 *
 * Developed by: Farah (SearchService / MissingReportService). Console test. Prints TEST ID, expected, actual, PASS/FAIL.
 */
import model.Item;
import model.MissingReport;
import service.ItemService;
import service.MissingReportService;
import service.SearchService;
import structures.MyList;

public class SearchTest {
    static int pass = 0, fail = 0;

    static void check(String name, String expected, String actual) {
        boolean ok = expected.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "PASS " : "FAIL ") + name + " | expected: " + expected + " | actual: " + actual);
    }

    static String ids(MyList<Item> l) {
        String s = "[";
        for (int i = 0; i < l.size(); i++) s += (i > 0 ? ", " : "") + l.get(i).getItemId();
        return s + "]";
    }

    public static void main(String[] args) {
        ItemService items = new ItemService();
        items.addItem("Blue backpack with Nike logo", "Bags", "2026-03-05", "Library");   // 1
        items.addItem("Black phone with cracked screen", "Electronics", "2026-03-06", "Lab 3"); // 2
        items.addItem("Red backpack", "Bags", "2026-02-01", "Cafeteria");                  // 3
        items.addItem("Silver keys", "Keys", "2026-03-05", "Library Hall");               // 4
        SearchService search = new SearchService(items);

        // R1: search
        check("R1a category only", "[1, 3]", ids(search.search("Bags", "", "", "")));
        check("R1b category is not case-sensitive", "[1, 3]", ids(search.search("bAgS", null, null, null)));
        check("R1c category + keyword", "[1]", ids(search.search("Bags", "", "", "blue")));
        check("R1d keyword matches nothing -> empty list", "[]", ids(search.search("", "", "", "laptop")));
        check("R1e date only", "[1, 4]", ids(search.search("", "2026-03-05", "", "")));
        check("R1f location (part of the word)", "[1, 4]", ids(search.search("", "", "library", "")));
        check("R1g everything empty -> all items", "[1, 2, 3, 4]", ids(search.search("", "", "", "")));
        check("R1h all four filters together", "[1]", ids(search.search("Bags", "2026-03-05", "Library", "nike")));
        check("R1i empty system -> empty list, not null", "[]", ids(new SearchService(new ItemService()).search("Bags", "", "", "")));

        // R2: possible matches
        MissingReportService reports = new MissingReportService();
        MissingReport r = reports.addReport("Sara", "010", "blue backpack", "Bags", "2026-03-01", "Library", "Nike logo");
        MyList<Item> m = search.getPossibleMatches(r);
        check("R2a blue backpack ranks first", "1", String.valueOf(m.get(0).getItemId()));
        check("R2b stored blue backpack ranks above the black phone", "true",
                String.valueOf(indexOf(m, 1) >= 0 && (indexOf(m, 2) < 0 || indexOf(m, 1) < indexOf(m, 2))));
        check("R2c full order (score: 1=6, 3=4, 4=2, 2=1)", "[1, 3, 4, 2]", ids(m));
        check("R2d nothing is changed by matching", "STORED", String.valueOf(items.findById(1).getStatus()));
        MissingReport none = reports.addReport("Ali", "011", "zzz", "Other", "2027-01-01", "Moon", "");
        check("R2e no match -> empty list", "[]", ids(search.getPossibleMatches(none)));
        check("R2f null report -> empty list", "[]", ids(search.getPossibleMatches(null)));

        // R3: reports
        check("R3a IDs start at 1 and count up", "1 2", r.getReportId() + " " + none.getReportId());
        check("R3b list keeps the order added", "2", String.valueOf(reports.listReports().size()));
        check("R3c find by ID / missing ID", "Sara null", reports.findReportById(1).getOwnerName() + " " + reports.findReportById(99));
        MissingReportService loaded = new MissingReportService();
        loaded.addLoadedReport(new MissingReport(5, "Nour", "012", "wallet", "Wallets", "2026-01-01", "Gym", ""));
        loaded.addLoadedReport(new MissingReport(5, "Dup", "012", "wallet", "Wallets", "2026-01-01", "Gym", ""));
        check("R3d loaded report keeps its ID, duplicate ignored, numbering continues", "1 6",
                loaded.listReports().size() + " " + loaded.getNextId());

        System.out.println("\nPassed " + pass + ", Failed " + fail);
    }

    static int indexOf(MyList<Item> l, int id) {
        for (int i = 0; i < l.size(); i++) if (l.get(i).getItemId() == id) return i;
        return -1;
    }
}

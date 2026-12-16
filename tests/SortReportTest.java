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
 * Developed by: Youssef. Console test for Sorter / ReportService.
 */
import model.Item;
import model.ItemStatus;
import service.ItemService;
import service.ReportService;
import structures.MyList;
import structures.Sorter;

public class SortReportTest {
    static int pass = 0, fail = 0;

    static Item mk(int id, String cat, String date, ItemStatus st) {
        return new Item(id, "item" + id, cat, date, "Library", st);
    }

    static String ids(MyList<Item> l) {
        String s = "[";
        for (int i = 0; i < l.size(); i++) s += (i > 0 ? ", " : "") + l.get(i).getItemId();
        return s + "]";
    }

    static void check(String name, String expected, String actual) {
        boolean ok = expected.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "PASS " : "FAIL ") + name + " | expected: " + expected + " | actual: " + actual);
    }

    static MyList<Item> six() {
        MyList<Item> l = new MyList<Item>();
        l.add(mk(1, "Bags",        "2026-03-05", ItemStatus.STORED));
        l.add(mk(2, "Electronics", "2026-01-20", ItemStatus.STORED));
        l.add(mk(3, "Books",       "2026-03-05", ItemStatus.STORED)); // same date as item 1
        l.add(mk(4, "Keys",        "2026-02-11", ItemStatus.STORED));
        l.add(mk(5, "Bags",        "2026-01-02", ItemStatus.STORED));
        l.add(mk(6, "Electronics", "2026-04-01", ItemStatus.STORED));
        return l;
    }

    static MyList<Item> five() {
        MyList<Item> l = new MyList<Item>();
        l.add(mk(1, "Keys",   "2026-03-01", ItemStatus.STORED));
        l.add(mk(2, "Bags",   "2026-02-01", ItemStatus.CLAIMED));
        l.add(mk(3, "Books",  "2026-01-01", ItemStatus.RETURNED));
        l.add(mk(4, "Cards",  "2026-01-15", ItemStatus.DISPOSED));
        l.add(mk(5, "Phones", "2026-01-10", ItemStatus.STORED));
        return l;
    }

    public static void main(String[] args) {
        MyList<Item> original = six();
        MyList<Item> byDate = Sorter.sortByDate(original);
        MyList<Item> byCat = Sorter.sortByCategory(original);
        check("S1 sort 6 items by date (equal dates keep order)", "[5, 2, 4, 1, 3, 6]", ids(byDate));
        check("S2 sort 6 items by category, ties by date", "[5, 1, 3, 2, 6, 4]", ids(byCat));
        check("S3 original list unchanged after both sorts", "[1, 2, 3, 4, 5, 6]", ids(original));
        check("S4 sort returns a new list object", "true true", (byDate != original) + " " + (byCat != original));

        ReportService rs = new ReportService(new ItemService());
        MyList<Item> five = five();
        check("S5 report by date shows only 3 unresolved", "3 [5, 2, 1]", rs.getUnresolvedByDate(five).size() + " " + ids(rs.getUnresolvedByDate(five)));
        check("S6 report by category", "[2, 1, 5]", ids(rs.getUnresolvedByCategory(five)));
        check("S7 report input list unchanged", "[1, 2, 3, 4, 5]", ids(five));
        check("S8 getUnresolved(\"CATEGORY\") / unknown / null", "[2, 1, 5] [5, 2, 1] [5, 2, 1]",
                ids(rs.getUnresolved(five, "CATEGORY")) + " " + ids(rs.getUnresolved(five, "xyz")) + " " + ids(rs.getUnresolved(five, null)));
        check("S9 count per status", "2 1 1 1", rs.countByStatus(five, ItemStatus.STORED) + " " + rs.countByStatus(five, ItemStatus.CLAIMED)
                + " " + rs.countByStatus(five, ItemStatus.DISPOSED) + " " + rs.countByStatus(five, ItemStatus.RETURNED));
        int[] c = rs.getStatusCounts(five);
        check("S10 getStatusCounts array (STORED, CLAIMED, DISPOSED, RETURNED)", "[2, 1, 1, 1]", "[" + c[0] + ", " + c[1] + ", " + c[2] + ", " + c[3] + "]");

        MyList<Item> empty = new MyList<Item>();
        MyList<Item> one = new MyList<Item>(); one.add(mk(9, "Bags", "2026-01-01", ItemStatus.STORED));
        check("S11 empty / single / null input", "[] [9] []", ids(Sorter.sortByDate(empty)) + " " + ids(Sorter.sortByCategory(one)) + " " + ids(Sorter.sortByDate(null)));
        check("S12 report on empty / null list", "[] [] 0", ids(rs.getUnresolvedByDate(empty)) + " " + ids(rs.getUnresolvedByCategory(null)) + " " + rs.countByStatus(null, ItemStatus.STORED));

        MyList<Item> mixed = new MyList<Item>();
        mixed.add(mk(1, "bags",  "2026-01-01", ItemStatus.STORED));
        mixed.add(mk(2, "Apple", "2026-01-01", ItemStatus.STORED));
        check("S13 category sort ignores upper/lower case", "[2, 1]", ids(Sorter.sortByCategory(mixed)));

        MyList<Item> big = new MyList<Item>();
        for (int i = 0; i < 500; i++) {
            String d = "2026-" + (((i * 5) % 12) + 1 < 10 ? "0" : "") + (((i * 5) % 12) + 1) + "-" + (((i * 7) % 28) + 1 < 10 ? "0" : "") + (((i * 7) % 28) + 1);
            big.add(mk(i, "Bags", d, ItemStatus.STORED));
        }
        MyList<Item> sorted = Sorter.sortByDate(big);
        boolean ok = sorted.size() == 500;
        for (int i = 1; i < sorted.size() && ok; i++)
            if (sorted.get(i - 1).getDateFound().compareTo(sorted.get(i).getDateFound()) > 0) ok = false;
        check("S14 500 items sorted ascending by date", "true 500", ok + " " + sorted.size());

        System.out.println("\nPassed " + pass + ", Failed " + fail);
    }
}
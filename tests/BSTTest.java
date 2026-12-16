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
 * Developed by: Abdullah. Console test for ItemBST / ItemService.
 */
import model.Item;
import model.ItemStatus;
import service.ItemService;
import structures.ItemBST;
import structures.MyList;

public class BSTTest {
    static int pass = 0, fail = 0;

    static Item mk(int id) { return new Item(id, "item" + id, "Bags", "2026-01-01", "Library", ItemStatus.STORED); }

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

    static ItemBST sevenTree() {
        ItemBST t = new ItemBST();
        int[] a = {50, 30, 70, 20, 40, 60, 80};
        for (int i = 0; i < a.length; i++) t.insert(mk(a[i]));
        return t;
    }

    public static void main(String[] args) {
        ItemBST t = sevenTree();
        check("T1 inOrder after 7 inserts", "[20, 30, 40, 50, 60, 70, 80]", ids(t.inOrder()));
        check("T2 search 60 found", "60", String.valueOf(t.search(60).getItemId()));
        check("T3 search 99 not found", "null", String.valueOf(t.search(99)));
        check("T4 duplicate ID rejected", "false size=7", t.insert(mk(40)) + " size=" + t.size());

        t.delete(50);
        check("T5 delete 50 (two children) sorted", "[20, 30, 40, 60, 70, 80]", ids(t.inOrder()));
        check("T6 50 gone, 60 still found", "null/60", t.search(50) + "/" + t.search(60).getItemId());

        t = sevenTree(); t.delete(20);
        check("T7 delete leaf 20", "[30, 40, 50, 60, 70, 80]", ids(t.inOrder()));
        t.delete(30); // 30 now has one child (40)
        check("T8 delete one-child node 30", "[40, 50, 60, 70, 80]", ids(t.inOrder()));
        check("T9 delete missing ID", "false size=5", t.delete(99) + " size=" + t.size());

        ItemBST one = new ItemBST(); one.insert(mk(5)); one.delete(5);
        check("T10 delete only node -> empty", "true []", one.isEmpty() + " " + ids(one.inOrder()));
        check("T11 empty tree search/inOrder", "null []", new ItemBST().search(1) + " " + ids(new ItemBST().inOrder()));

        ItemBST sk = new ItemBST();
        for (int i = 1; i <= 2000; i++) sk.insert(mk(i));
        check("T12 2000 ascending inserts (skewed)", "2000 1 2000", sk.size() + " " + sk.search(1).getItemId() + " " + sk.search(2000).getItemId());

        ItemService s = new ItemService();
        Item a = s.addItem("black phone", "Electronics", "2026-03-01", "Lab");
        Item b = s.addItem("blue backpack", "Bags", "2026-03-02", "Library");
        check("T13 addItem IDs + STORED", "1,2,STORED", a.getItemId() + "," + b.getItemId() + "," + a.getStatus());
        check("T14 changeStatus + findById", "true CLAIMED", s.changeStatus(1, ItemStatus.CLAIMED) + " " + s.findById(1).getStatus());
        check("T15 changeStatus missing", "false", String.valueOf(s.changeStatus(99, ItemStatus.RETURNED)));

        ItemService r = new ItemService();
        r.addLoadedItem(mk(7)); r.addLoadedItem(mk(3)); r.setNextId(8);
        r.addItem("x", "y", "2026-01-01", "w");
        check("T16 reload keeps IDs, numbering continues", "[3, 7, 8] next=9", ids(r.getAllItems()) + " next=" + r.getNextId());
        check("T17 loaded duplicate rejected", "false", String.valueOf(r.addLoadedItem(mk(7))));

        ItemService nm = new ItemService();
        nm.addItem("Blue Backpack", "Bags", "2026-03-01", "Library");
        check("T18 blank description rejected, no ID used", "null null next=2", nm.addItem("   ", "c", "2026-01-01", "l") + " " + nm.addItem(null, "c", "2026-01-01", "l") + " next=" + nm.getNextId());

        System.out.println("\nPassed " + pass + ", Failed " + fail);
    }
}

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
 * Developed by: Rodina (HistoryList / HistoryService). Console test. Prints TEST ID, expected, actual, PASS/FAIL.
 */
import model.Claim;
import model.ClaimStatus;
import model.Item;
import model.ItemStatus;
import model.StatusEvent;
import service.HistoryService;
import structures.HistoryList;
import structures.MyList;

public class HistoryTest {
    static int pass = 0, fail = 0;

    static void check(String name, String expected, String actual) {
        boolean ok = expected.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "PASS " : "FAIL ") + name + " | expected: " + expected + " | actual: " + actual);
    }

    static String actions(MyList<StatusEvent> l) {
        String s = "[";
        for (int i = 0; i < l.size(); i++) s += (i > 0 ? ", " : "") + l.get(i).getAction();
        return s + "]";
    }

    static String ids(MyList<StatusEvent> l) {
        String s = "[";
        for (int i = 0; i < l.size(); i++) s += (i > 0 ? ", " : "") + l.get(i).getEventId();
        return s + "]";
    }

    static StatusEvent ev(int id, int item, String action) {
        return new StatusEvent(id, item, "2026-01-01 10:00:00", "staff", action, "", "", "");
    }

    public static void main(String[] args) {
        // H1: 5 events for 2 items -> getByItemId returns only the right ones, in order
        HistoryList list = new HistoryList();
        list.addEvent(ev(1, 1, "ITEM_ADDED"));
        list.addEvent(ev(2, 2, "ITEM_ADDED"));
        list.addEvent(ev(3, 1, "CLAIM_SUBMITTED"));
        list.addEvent(ev(4, 2, "STATUS_CHANGED"));
        list.addEvent(ev(5, 1, "STATUS_CHANGED"));
        check("H1a item 1 events, in order", "[1, 3, 5]", ids(list.getByItemId(1)));
        check("H1b item 2 events, in order", "[2, 4]", ids(list.getByItemId(2)));
        check("H1c item without events -> empty list", "[]", ids(list.getByItemId(99)));
        check("H1d size and getAll keep the order added", "5 [1, 2, 3, 4, 5]", list.size() + " " + ids(list.getAll()));
        check("H1e getAllEvents = getAll", "[1, 2, 3, 4, 5]", ids(list.getAllEvents()));
        check("H1f empty list", "0 []", new HistoryList().size() + " " + ids(new HistoryList().getAll()));

        // H2: full story of one item through HistoryService
        HistoryService hs = new HistoryService();
        Item item = new Item(7, "Blue backpack", "Bags", "2026-03-01", "Library", ItemStatus.STORED);
        Claim c1 = new Claim(1, 7, "Sara", "010", "Nike logo", "2026-03-02", ClaimStatus.PENDING);
        Claim c2 = new Claim(2, 7, "Omar", "011", "red zip", "2026-03-03", ClaimStatus.PENDING);
        hs.recordItemAdded(item, "Mohamed");
        hs.recordClaimAction(c1, "CLAIM_SUBMITTED", "Sara");
        hs.recordStatusChange(7, ItemStatus.STORED, ItemStatus.CLAIMED, "Sara", "claimed");
        c1.setStatus(ClaimStatus.REJECTED);
        hs.recordClaimAction(c1, "CLAIM_REJECTED", "Mohamed");
        hs.recordStatusChange(7, ItemStatus.CLAIMED, ItemStatus.STORED, "Mohamed", "rejected");
        hs.recordClaimAction(c2, "CLAIM_SUBMITTED", "Omar");
        c2.setStatus(ClaimStatus.VERIFIED);
        hs.recordClaimAction(c2, "CLAIM_VERIFIED", "Mohamed");
        hs.recordStatusChange(7, ItemStatus.CLAIMED, ItemStatus.RETURNED, "Mohamed", "verified");
        MyList<StatusEvent> story = hs.getHistoryForItem(7);
        check("H2a story of item 7, oldest first",
                "[ITEM_ADDED, CLAIM_SUBMITTED, STATUS_CHANGED, CLAIM_REJECTED, STATUS_CHANGED, CLAIM_SUBMITTED, CLAIM_VERIFIED, STATUS_CHANGED]",
                actions(story));
        check("H2b event IDs are 1..8 with no gaps", "[1, 2, 3, 4, 5, 6, 7, 8]", ids(story));
        check("H2c last event ends with RETURNED", "RETURNED", story.get(story.size() - 1).getNewStatus());
        check("H2d first event: no old status, new STORED", "'' STORED", "'" + story.get(0).getOldStatus() + "' " + story.get(0).getNewStatus());
        check("H2e next event ID", "9", String.valueOf(hs.getNextEventId()));

        // H3: loading events from the database keeps their IDs
        HistoryService loaded = new HistoryService();
        loaded.addLoadedEvent(ev(10, 3, "ITEM_ADDED"));
        loaded.addLoadedEvent(ev(4, 3, "STATUS_CHANGED"));
        check("H3a next ID continues after the highest loaded ID", "11", String.valueOf(loaded.getNextEventId()));
        loaded.recordStatusChange(3, ItemStatus.STORED, ItemStatus.DISPOSED, "staff", "old");
        check("H3b new event gets ID 11, loaded events untouched", "[10, 4, 11]", ids(loaded.getAllEvents()));

        System.out.println("\nPassed " + pass + ", Failed " + fail);
    }
}

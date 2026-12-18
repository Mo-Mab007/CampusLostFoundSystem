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
 * Developed by: Mohamed. 
 * Tests of the database package (needs lib/sqlite-jdbc.jar).
 * Run: java -cp "out:lib/*" DatabaseTest
 * Output per test: 
 *              - ID
 *              - what is tested
 *              - expected
 *              - actual
 *              - PASS/FAIL
 */
import database.ClaimDao;
import database.DatabaseManager;
import database.EventDao;
import database.ItemDao;
import database.MissingReportDao;
import java.io.File;
import model.Claim;
import model.ClaimStatus;
import model.Item;
import model.ItemStatus;
import model.MissingReport;
import model.StatusEvent;
import structures.MyList;

public class DatabaseTest {
        private static int failures = 0;

        public static void main(String[] args) {
        String path = "data/test_db.db";
        new File(path).delete();

        DatabaseManager db = new DatabaseManager(path);
        if (!db.isConnected()) {
                System.out.println("DatabaseTest SKIPPED: " + db.getLastError());
                System.out.println("(download sqlite-jdbc.jar into the lib folder, then run again)");
        return;
        }

        // D1: save 3 items, close, open again, load them back
        ItemDao items = new ItemDao(db);
        boolean saved = items.saveItem(new Item(1, "Blue backpack", "Bags", "2026-11-01", "Library", ItemStatus.STORED))
                & items.saveItem(new Item(2, "Black phone", "Electronics", "2026-11-02", "Cafeteria", ItemStatus.STORED))
                & items.saveItem(new Item(3, "Silver keys", "Keys", "2026-11-03", "Lab 4", ItemStatus.STORED));
        check("D1a", "3 items are saved", "true", String.valueOf(saved), saved);
        db.close();

        db = new DatabaseManager(path);
        items = new ItemDao(db);
        MyList<Item> loaded = items.loadAllItems();
        check("D1b", "after reopening, 3 items load back", "3", String.valueOf(loaded.size()), loaded.size() == 3);
        boolean sameData = loaded.size() == 3
                && loaded.get(0).getItemId() == 1 && loaded.get(0).getDescription().equals("Blue backpack")
                && loaded.get(1).getCategory().equals("Electronics")
                && loaded.get(2).getLocation().equals("Lab 4");
        check("D1c", "loaded items have the same data, ordered by ID", "same", sameData ? "same" : "different", sameData);

        // D2: update a status, reload
        Item phone = loaded.get(1);
        phone.setStatus(ItemStatus.CLAIMED);
        boolean updated = items.updateItem(phone);
        MyList<Item> again = items.loadAllItems();
        check("D2", "updated status is stored", "CLAIMED",
                String.valueOf(again.get(1).getStatus()), updated && again.get(1).getStatus() == ItemStatus.CLAIMED);

        // D3: claim (with review), missing report, event
        ClaimDao claims = new ClaimDao(db);
        Claim c = new Claim(1, 2, "Sara", "sara@uni.edu", "Cracked screen, red case", "2026-11-04", ClaimStatus.PENDING);
        boolean claimSaved = claims.saveClaim(c);
        MyList<Claim> pending = claims.loadAllClaims();
        check("D3a", "pending claim loads back with empty review fields", "PENDING, null",
                pending.get(0).getStatus() + ", " + pending.get(0).getReviewedBy(),
                claimSaved && pending.get(0).getStatus() == ClaimStatus.PENDING && pending.get(0).getReviewedBy() == null);
        c.setStatus(ClaimStatus.VERIFIED);
        c.setReviewedBy("Mona");
        c.setDateReviewed("2026-11-05");
        claims.updateClaim(c);
        Claim reviewed = claims.loadAllClaims().get(0);
        check("D3b", "reviewed claim is stored", "VERIFIED by Mona",
                reviewed.getStatus() + " by " + reviewed.getReviewedBy(),
                reviewed.getStatus() == ClaimStatus.VERIFIED && "Mona".equals(reviewed.getReviewedBy()));

        MissingReportDao reports = new MissingReportDao(db);
        boolean reportSaved = reports.saveReport(new MissingReport(1, "Omar", "0100", "Blue bag", "Bags", "2026-11-01", "Library", "Nike logo"));
        MyList<MissingReport> reportList = reports.loadAllReports();
        check("D3c", "missing report loads back", "Omar",
                reportList.size() == 1 ? reportList.get(0).getOwnerName() : "none",
                reportSaved && reportList.size() == 1 && reportList.get(0).getOwnerName().equals("Omar"));

        EventDao events = new EventDao(db);
        boolean eventSaved = events.saveEvent(new StatusEvent(1, 2, "2026-11-04 10:00:00", "Mona", "CLAIM_SUBMITTED", "STORED", "CLAIMED", "note"));
        MyList<StatusEvent> eventList = events.loadAllEvents();
        check("D3d", "history event loads back", "CLAIM_SUBMITTED STORED->CLAIMED",
                eventList.size() == 1 ? eventList.get(0).getAction() + " " + eventList.get(0).getOldStatus() + "->" + eventList.get(0).getNewStatus() : "none",
                eventSaved && eventList.size() == 1 && eventList.get(0).getNewStatus().equals("CLAIMED"));

        // D4: duplicate ID is refused and does not crash
        boolean duplicate = items.saveItem(new Item(1, "Copy", "Bags", "2026-11-09", "X", ItemStatus.STORED));
        check("D4", "saving an existing ID is refused (no crash)", "false", String.valueOf(duplicate), !duplicate);

        db.close();
        new File(path).delete();
        System.out.println();
        System.out.println(failures == 0 ? "ALL DATABASE TESTS PASSED" : failures + " DATABASE TEST(S) FAILED");
        if (failures > 0) System.exit(1);
}

        private static void check(String id, String what, String expected, String actual, boolean ok) {
                System.out.println((ok ? "PASS " : "FAIL ") + id + " | " + what + " | expected: " + expected + " | actual: " + actual);
                if (!ok) failures++;
        }
}

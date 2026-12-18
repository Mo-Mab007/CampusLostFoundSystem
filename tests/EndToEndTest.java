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
 * The whole workflow through LostFoundSystem, using everybody's classes.
 * Run: java -cp "out:lib/*" EndToEndTest
 * The test only passes when all team members'parts work together.
 * The last part (restart) needs lib/sqlite-jdbc.jar and is skipped without it.
 */
import java.io.File;
import model.Claim;
import model.ClaimStatus;
import model.Item;
import model.ItemStatus;
import model.MissingReport;
import model.StatusEvent;
import service.LostFoundSystem;
import structures.MyList;

public class EndToEndTest {
        private static int failures = 0;

public static void main(String[] args) {
        System.out.println("*** Part 1: workflow in memory ***");
        LostFoundSystem s = new LostFoundSystem(null);
        String today = LostFoundSystem.today();

        Item bag = s.addItem("Blue Nike backpack with a keychain", "Bags", "2026-11-01", "Library", "Mona");
        if (bag == null) {
                System.out.println("FAIL E0 | add an item | an Item | null (" + s.getLastError() + ")");
                System.out.println("Is ItemService / ItemBST implemented yet? The rest of the test needs it.");
                System.exit(1);
        }
        Item phone = s.addItem("Black phone with red case", "Electronics", "2026-11-03", "Cafeteria", "Mona");
        Item keys = s.addItem("Silver keys on a green ribbon", "Keys", "2026-10-28", "Lab 4", "Mona");
        check("E1", "three items get different IDs, status STORED", "3 different IDs",
                bag.getItemId() + "," + phone.getItemId() + "," + keys.getItemId(),
                phone != null && keys != null && bag.getItemId() != phone.getItemId() && phone.getItemId() != keys.getItemId()
                        && bag.getStatus() == ItemStatus.STORED);
        check("E2", "an item is found by its ID (BST)", "the backpack",
                String.valueOf(s.findItemById(bag.getItemId())), s.findItemById(bag.getItemId()) == bag);

        MissingReport report = s.addMissingReport("Omar", "0100000000", "Blue backpack with Nike logo", "Bags",
                "2026-11-01", "Library", "Keychain shaped like a star");
        check("E3", "a lost-item report is saved", "a report", String.valueOf(report), report != null);

        MyList<Item> found = s.searchItems("Bags", "", "", "");
        check("E4", "search by category finds the backpack only", "1 item",
                found.size() + " item(s)", found.size() == 1 && found.get(0) == bag);
        MyList<Item> none = s.searchItems("", "", "", "zebra");
        check("E5", "search with no match returns an empty list", "0 items", none.size() + " items", none.size() == 0);
        MyList<Item> matches = report == null ? new MyList<Item>() : s.getPossibleMatches(report);
        check("E6", "possible matches rank the backpack first", "backpack first",
                matches.size() == 0 ? "no matches" : matches.get(0).getDescription(),
                matches.size() > 0 && matches.get(0) == bag);

        Claim c1 = s.submitClaim(bag.getItemId(), "Omar", "0100000000", "Star keychain, Nike logo");
        check("E7", "a claim is queued and the item becomes CLAIMED", "1 pending, CLAIMED",
                s.getPendingClaims().size() + " pending, " + bag.getStatus(),
                c1 != null && s.getPendingClaims().size() == 1 && bag.getStatus() == ItemStatus.CLAIMED);
        Claim dup = s.submitClaim(bag.getItemId(), "Someone else", "0111", "Blue bag");
        check("E8", "a second claim on a CLAIMED item is refused", "null", String.valueOf(dup), dup == null);
        check("E9", "RETURNED cannot be set by hand", "false",
                String.valueOf(s.updateItemStatus(bag.getItemId(), ItemStatus.RETURNED, "Mona")), !s.updateItemStatus(bag.getItemId(), ItemStatus.RETURNED, "Mona"));

        Claim rejected = s.reviewNextClaim(false, "Mona");
        check("E10", "rejecting a claim: REJECTED and item back to STORED", "REJECTED, STORED",
                (rejected == null ? "null" : rejected.getStatus()) + ", " + bag.getStatus(),
                rejected != null && rejected.getStatus() == ClaimStatus.REJECTED && bag.getStatus() == ItemStatus.STORED);

        // FIFO: two claims on two items, the oldest must be reviewed first
        Claim first = s.submitClaim(bag.getItemId(), "Omar", "0100000000", "Star keychain");
        Claim second = s.submitClaim(phone.getItemId(), "Sara", "0122", "Red case, cracked screen");
        Claim reviewedFirst = s.reviewNextClaim(true, "Mona");
        check("E11", "FIFO: the oldest claim is reviewed first", "claim " + (first == null ? "?" : first.getClaimId()),
                "claim " + (reviewedFirst == null ? "null" : reviewedFirst.getClaimId()),
                first != null && second != null && reviewedFirst == first);
        check("E12", "a verified claim marks the item RETURNED", "VERIFIED, RETURNED",
                (reviewedFirst == null ? "null" : reviewedFirst.getStatus()) + ", " + bag.getStatus(),
                reviewedFirst != null && reviewedFirst.getStatus() == ClaimStatus.VERIFIED && bag.getStatus() == ItemStatus.RETURNED);
        check("E13", "the second claim is still pending", "1 pending",
                s.getPendingClaims().size() + " pending", s.getPendingClaims().size() == 1);
        check("E14", "all claims are listed (3 so far)", "3", String.valueOf(s.getAllClaims().size()), s.getAllClaims().size() == 3);

        MyList<StatusEvent> history = s.getItemHistory(bag.getItemId());
        boolean ordered = history.size() >= 5;
        for (int i = 1; i < history.size(); i++)
        if (history.get(i - 1).getTimestamp().compareTo(history.get(i).getTimestamp()) > 0) ordered = false;
        check("E15", "history of the backpack has 5+ events in time order", ">= 5, ordered",
                history.size() + " events", ordered);

        MyList<Item> open = s.getUnresolvedItems("date");
        boolean onlyOpen = open.size() == 2;
        for (int i = 0; i < open.size(); i++)
        if (open.get(i) == bag) onlyOpen = false;
        check("E16", "unresolved report excludes the returned backpack", "2 items",
                open.size() + " items", onlyOpen);
        check("E17", "unresolved report is sorted by date (oldest first)", "keys first",
                open.size() > 0 ? open.get(0).getDescription() : "empty", open.size() == 2 && open.get(0) == keys);

        boolean disposed = s.updateItemStatus(keys.getItemId(), ItemStatus.DISPOSED, "Mona");
        check("E18", "an unclaimed item can be marked DISPOSED", "true, 1 left",
                disposed + ", " + s.getUnresolvedItems("category").size() + " left", disposed && s.getUnresolvedItems("category").size() == 1);

        // Part 2: restart with the database
        System.out.println();
        System.out.println("*** Part 2: restart with the database ***");
        String path = "data/e2e_test.db";
        new File(path).delete();
        LostFoundSystem a = new LostFoundSystem(path);
        if (!a.isDatabaseConnected()) {
                System.out.println("SKIPPED: " + a.getDatabaseMessage());
        } else {
                Item i1 = a.addItem("Green umbrella", "Other", today, "Gate 2", "Mona");
                Item i2 = a.addItem("Grey hoodie", "Clothing", today, "Gym", "Mona");
                a.submitClaim(i1.getItemId(), "Omar", "0100", "Wooden handle");
                a.submitClaim(i2.getItemId(), "Sara", "0122", "Torn pocket");
                a.reviewNextClaim(true, "Mona");          // umbrella returned, hoodie claim stays pending
                int eventsBefore = a.getAllEvents().size();
                a.addMissingReport("Omar", "0100", "Umbrella", "Other", today, "Gate 2", "Wooden handle");
                a.close();

                LostFoundSystem b = new LostFoundSystem(path);
                Item r1 = b.findItemById(i1.getItemId());
                Item r2 = b.findItemById(i2.getItemId());
                check("E19", "items come back after a restart (status kept)", "RETURNED, CLAIMED",
                        (r1 == null ? "null" : r1.getStatus()) + ", " + (r2 == null ? "null" : r2.getStatus()),
                        r1 != null && r2 != null && r1.getStatus() == ItemStatus.RETURNED && r2.getStatus() == ItemStatus.CLAIMED);
                check("E20", "only the pending claim is back in the queue", "1 pending, 2 claims in total",
                        b.getPendingClaims().size() + " pending, " + b.getAllClaims().size() + " in total",
                        b.getPendingClaims().size() == 1 && b.getAllClaims().size() == 2);
                check("E21", "history and reports come back", eventsBefore + " events, 1 report",
                        b.getAllEvents().size() + " events, " + b.listMissingReports().size() + " report(s)",
                        b.getAllEvents().size() == eventsBefore && b.listMissingReports().size() == 1);
                Item i3 = b.addItem("Red scarf", "Clothing", today, "Library", "Mona");
                check("E22", "numbering continues after the restart", "ID " + (i2.getItemId() + 1),
                        "ID " + (i3 == null ? "null" : String.valueOf(i3.getItemId())), i3 != null && i3.getItemId() == i2.getItemId() + 1);
                Claim next = b.reviewNextClaim(false, "Mona");
                check("E23", "the reloaded pending claim can be reviewed", "REJECTED",
                        String.valueOf(next == null ? "null" : next.getStatus()), next != null && next.getStatus() == ClaimStatus.REJECTED);
                b.close();
        new File(path).delete();
}

        System.out.println();
        System.out.println(failures == 0 ? "END-TO-END TEST PASSED" : failures + " CHECK(S) FAILED");
        if (failures > 0) System.exit(1);
}

        private static void check(String id, String what, String expected, String actual, boolean ok) {
        System.out.println((ok ? "PASS " : "FAIL ") + id + " | " + what + " | expected: " + expected + " | actual: " + actual);
        if (!ok) failures++;
}
}

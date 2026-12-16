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
 * Developed by: Jana (ClaimQueue / ClaimService). Console test. Prints TEST ID, expected, actual, PASS/FAIL.
 */
import model.Claim;
import model.ClaimStatus;
import model.Item;
import model.ItemStatus;
import service.ClaimService;
import service.HistoryService;
import service.ItemService;
import structures.ClaimQueue;
import structures.MyList;

public class QueueTest {
    static int pass = 0, fail = 0;

    static void check(String name, String expected, String actual) {
        boolean ok = expected.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "PASS " : "FAIL ") + name + " | expected: " + expected + " | actual: " + actual);
    }

    static Claim claim(int id, int item, String name) {
        return new Claim(id, item, name, "010", "details", "2026-01-01", ClaimStatus.PENDING);
    }

    static String names(MyList<Claim> l) {
        String s = "[";
        for (int i = 0; i < l.size(); i++) s += (i > 0 ? ", " : "") + l.get(i).getClaimantName();
        return s + "]";
    }

    public static void main(String[] args) {
        // ---- ClaimQueue ----
        ClaimQueue queue = new ClaimQueue();
        check("Q1a new queue is empty, peek/dequeue give null", "true null null 0",
                queue.isEmpty() + " " + queue.peek() + " " + queue.dequeue() + " " + queue.size());
        Claim a = claim(1, 101, "A"), b = claim(2, 102, "B"), c = claim(3, 103, "C");
        queue.enqueue(a);
        queue.enqueue(b);
        queue.enqueue(c);
        check("Q2 size after 3 enqueues, peek = oldest, peek does not remove", "3 A 3", queue.size() + " " + queue.peek().getClaimantName() + " " + queue.size());
        check("Q3 toList front to rear, queue unchanged", "[A, B, C] 3", names(queue.toList()) + " " + queue.size());
        boolean order = queue.dequeue() == a && queue.dequeue() == b && queue.dequeue() == c;
        check("Q4 dequeue order is first in, first out", "true", String.valueOf(order));
        check("Q5 empty again; dequeue on empty -> null", "true null", queue.isEmpty() + " " + queue.dequeue());
        queue.enqueue(a);
        check("Q6 queue works again after it was emptied", "A 1", queue.peek().getClaimantName() + " " + queue.size());

        // ---- ClaimService ----
        ItemService items = new ItemService();
        HistoryService history = new HistoryService();
        ClaimService cs = new ClaimService(items, history);
        Item bag = items.addItem("Blue backpack", "Bags", "2026-03-01", "Library");   // 1
        Item phone = items.addItem("Black phone", "Electronics", "2026-03-02", "Lab"); // 2

        Claim c1 = cs.submitClaim(1, "Sara", "010", "Nike logo");
        check("Q7a submit: claim PENDING, item CLAIMED", "PENDING CLAIMED", c1.getStatus() + " " + bag.getStatus());
        check("Q7b same item cannot be claimed twice", "null", String.valueOf(cs.submitClaim(1, "Omar", "011", "x")));
        check("Q7c missing item cannot be claimed", "null", String.valueOf(cs.submitClaim(99, "Omar", "011", "x")));
        Claim c2 = cs.submitClaim(2, "Omar", "011", "cracked screen");
        check("Q8 pending claims, oldest first", "[Sara, Omar]", names(cs.getPendingClaims()));
        check("Q9 viewNextClaim is the oldest and does not remove it", "Sara 2", cs.viewNextClaim().getClaimantName() + " " + cs.getPendingClaims().size());

        Claim reviewed = cs.reviewNextClaim(false, "Mohamed");
        check("Q10 rejected: claim REJECTED, item back to STORED", "REJECTED STORED", reviewed.getStatus() + " " + bag.getStatus());
        check("Q11 next claim to review is now Omar", "Omar", cs.viewNextClaim().getClaimantName());
        Claim reviewed2 = cs.reviewNextClaim(true, "Mohamed");
        check("Q12 verified: claim VERIFIED, item RETURNED, reviewer saved", "VERIFIED RETURNED Mohamed",
                reviewed2.getStatus() + " " + phone.getStatus() + " " + reviewed2.getReviewedBy());
        check("Q13 queue empty: review returns null", "null 0", cs.reviewNextClaim(true, "Mohamed") + " " + cs.getPendingClaims().size());
        check("Q14 RETURNED item cannot be claimed", "null", String.valueOf(cs.submitClaim(2, "Late", "012", "x")));
        check("Q15 history of item 2 has claim and status events", "true",
                String.valueOf(history.getHistoryForItem(2).size() >= 3));

        // ---- loading at startup ----
        ClaimService loaded = new ClaimService(items, history);
        loaded.addLoadedClaim(claim(7, 1, "Old"));
        loaded.addLoadedClaim(new Claim(8, 1, "Done", "1", "d", "2026-01-01", ClaimStatus.VERIFIED));
        loaded.setNextId(9);
        check("Q16 only PENDING loaded claims enter the queue, IDs unchanged", "[Old] 9", names(loaded.getPendingClaims()) + " " + loaded.getNextId());

        System.out.println("\nPassed " + pass + ", Failed " + fail);
    }
}

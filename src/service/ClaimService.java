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
 * Developed by: Jana. Claim process: submit, review (oldest first), pending list.
 */
package service;

import model.Claim;
import model.ClaimStatus;
import model.Item;
import model.ItemStatus;
import structures.ClaimQueue;
import structures.MyList;

public class ClaimService {
    private final ClaimQueue queue = new ClaimQueue();
    private final ItemService itemService;
    private final HistoryService historyService;
    private int nextId = 1;

    public ClaimService(ItemService itemService, HistoryService historyService) {
        this.itemService = itemService;
        this.historyService = historyService;
    }

    /**
     * Check the item exists and is STORED, create a PENDING claim, enqueue it,
     * set the item to CLAIMED, record history. Return the claim, or null if not allowed.
     */
    public Claim submitClaim(int itemId, String claimantName, String contact, String identifyingDetails) {
        Item item = itemService.findById(itemId);
        if (item == null || item.getStatus() != ItemStatus.STORED) {
            return null;
        }
        Claim claim = new Claim(nextId, itemId, claimantName, contact, identifyingDetails,
                java.time.LocalDate.now().toString(), ClaimStatus.PENDING);
        nextId++;
        queue.enqueue(claim);
        itemService.changeStatus(itemId, ItemStatus.CLAIMED);
        historyService.recordClaimAction(claim, "CLAIM_SUBMITTED", claimantName);
        return claim;
    }

    /** The oldest pending claim, WITHOUT removing it (so staff can compare it with the item). Null if none. */
    public Claim viewNextClaim() {
        return queue.peek();
    }

    /**
     * Dequeue the OLDEST claim. If ownershipVerified: claim VERIFIED, item RETURNED.
     * Otherwise: claim REJECTED, item back to STORED. Record history. Return the reviewed claim, or null if none.
     */
    public Claim reviewNextClaim(boolean ownershipVerified, String staffName) {
        Claim claim = queue.dequeue();
        if (claim == null) {
            return null;
        }
        ItemStatus newStatus;
        String action;
        if (ownershipVerified) {
            claim.setStatus(ClaimStatus.VERIFIED);
            newStatus = ItemStatus.RETURNED;
            action = "CLAIM_VERIFIED";
        } else {
            claim.setStatus(ClaimStatus.REJECTED);
            newStatus = ItemStatus.STORED;
            action = "CLAIM_REJECTED";
        }
        claim.setReviewedBy(staffName);
        claim.setDateReviewed(java.time.LocalDate.now().toString());
        itemService.changeStatus(claim.getItemId(), newStatus);
        historyService.recordClaimAction(claim, action, staffName);
        historyService.recordStatusChange(claim.getItemId(), ItemStatus.CLAIMED,
                newStatus, staffName, ownershipVerified ? "Ownership verified" : "Claim rejected");
        return claim;
    }

    /** All pending claims, oldest first, without removing them. */
    public MyList<Claim> getPendingClaims() {
        return queue.toList();
    }

    /** Used by Mohamed at startup: enqueue a claim that already has an ID (do not change its ID). */
    public void addLoadedClaim(Claim claim) {
        if (claim != null && claim.getStatus() == ClaimStatus.PENDING) {
            queue.enqueue(claim);
        }
    }

    public int getNextId() { return nextId; }

    public void setNextId(int nextId) { this.nextId = nextId; }
}

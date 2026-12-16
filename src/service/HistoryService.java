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
 * Developed by: Rodina. Builds StatusEvent objects and stores them in the HistoryList.
 */
package service;

import model.Claim;
import model.Item;
import model.ItemStatus;
import model.StatusEvent;
import structures.HistoryList;
import structures.MyList;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HistoryService {
    private final HistoryList list = new HistoryList();
    private int nextEventId = 1;

    /** Event ITEM_ADDED for a new item. */
    public void recordItemAdded(Item item, String staffName) {
        String timestamp = LocalDateTime.now().format(
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
);

StatusEvent event = new StatusEvent(
    nextEventId++,
    item.getItemId(),
    timestamp,
    staffName,
    "ITEM_ADDED",
    "",
    item.getStatus().name(),
    item.getDescription()
);

list.addEvent(event);
    }

    /** Event STATUS_CHANGED with old and new status, who did it, and a note. */
    public void recordStatusChange(int itemId, ItemStatus oldStatus, ItemStatus newStatus,
                                   String actor, String note) {
        String timestamp = LocalDateTime.now().format(
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
);

StatusEvent event = new StatusEvent(
    nextEventId++,
    itemId,
    timestamp,
    actor,
    "STATUS_CHANGED",
    oldStatus.name(),
    newStatus.name(),
    note
);

list.addEvent(event);
    }

    /** Event for a claim action, e.g. action = "CLAIM_SUBMITTED", "CLAIM_VERIFIED", "CLAIM_REJECTED". */
    public void recordClaimAction(Claim claim, String action, String actor) {
        String timestamp = LocalDateTime.now().format(
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
);

String note = "Claim #" + claim.getClaimId()
        + " by " + claim.getClaimantName()
        + ": " + claim.getIdentifyingDetails();

StatusEvent event = new StatusEvent(
    nextEventId++,
    claim.getItemId(),
    timestamp,
    actor,
    action,
    "",
    claim.getStatus().name(),
    note
);

 list.addEvent(event);
    }

    /** History of one item, oldest first. */
    public MyList<StatusEvent> getHistoryForItem(int itemId) {
        
    return list.getByItemId(itemId);

    }

    /** Every event in the order they were recorded. */
    public MyList<StatusEvent> getAllEvents() {
    return list.getAllEvents();
}
        
    

    /** Used by Mohamed at startup: add an event that already has an ID (do not change it). */
    public void addLoadedEvent(StatusEvent event) {
        list.addEvent(event);
        if(event.getEventId()>=nextEventId){
            nextEventId=event.getEventId()+1;
    }}


    public int getNextEventId() { return nextEventId; }

    public void setNextEventId(int nextEventId) { this.nextEventId = nextEventId; }
}

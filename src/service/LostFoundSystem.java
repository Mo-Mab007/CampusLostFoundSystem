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
 * Developed by: Mohamed. The ONLY class the GUI talks to.
 *
 * What it does:
 *  1. creates all services (the members' classes) and connects them,
 *  2. at startup loads the saved data from the database back into the members' structures
 *     (items -> BST, pending claims -> queue, events -> history list, reports),
 *  3. after every change saves it to the database,
 *  4. checks the workflow rules (an item becomes RETURNED only by verifying a claim).
 *
 * If the database is not available the system keeps working in memory only.
 */
package service;

import database.ClaimDao;
import database.DatabaseManager;
import database.EventDao;
import database.ItemDao;
import database.MissingReportDao;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import model.Claim;
import model.ClaimStatus;
import model.Item;
import model.ItemStatus;
import model.MissingReport;
import model.StatusEvent;
import structures.MyList;

public class LostFoundSystem {
    private final ItemService itemService = new ItemService();
    private final HistoryService historyService = new HistoryService();
    private final ClaimService claimService = new ClaimService(itemService, historyService);
    private final ReportService reportService = new ReportService(itemService);
    private final MissingReportService missingReportService = new MissingReportService();
    private final SearchService searchService = new SearchService(itemService);

    private final DatabaseManager db;
    private final ItemDao itemDao;
    private final ClaimDao claimDao;
    private final MissingReportDao reportDao;
    private final EventDao eventDao;

    /** Every claim ever submitted (the queue only keeps the pending ones). */
    private final MyList<Claim> allClaims = new MyList<Claim>();
    /** How many history events are already saved in the database. */
    private int savedEventCount = 0;
    private String lastError = "";

    /** Normal start: uses the database file data/lostfound.db. */
    public LostFoundSystem() {
        this("data/lostfound.db");
    }

    /** dbPath = null means memory only (used by tests). */
    public LostFoundSystem(String dbPath) {
        if (dbPath == null) {
            db = null;
            itemDao = null;
            claimDao = null;
            reportDao = null;
            eventDao = null;
        } else {
            db = new DatabaseManager(dbPath);
            itemDao = new ItemDao(db);
            claimDao = new ClaimDao(db);
            reportDao = new MissingReportDao(db);
            eventDao = new EventDao(db);
            if (db.isConnected()) loadFromDatabase();
        }
    }

    // =====================================================================
    // Startup: database -> members' structures
    // =====================================================================

    private void loadFromDatabase() {
        // 1. items -> BST (Abdullah). Numbering continues after the largest ID.
        int maxItem = 0;
        MyList<Item> items = itemDao.loadAllItems();
        for (int i = 0; i < items.size(); i++) {
            Item it = items.get(i);
            itemService.addLoadedItem(it);
            if (it.getItemId() > maxItem) maxItem = it.getItemId();
        }
        itemService.setNextId(maxItem + 1);

        // 2. missing reports (Farah)
        int maxReport = 0;
        MyList<MissingReport> reports = reportDao.loadAllReports();
        for (int i = 0; i < reports.size(); i++) {
            MissingReport r = reports.get(i);
            missingReportService.addLoadedReport(r);
            if (r.getReportId() > maxReport) maxReport = r.getReportId();
        }
        missingReportService.setNextId(maxReport + 1);

        // 3. history events -> linked list (Rodina)
        int maxEvent = 0;
        MyList<StatusEvent> events = eventDao.loadAllEvents();
        for (int i = 0; i < events.size(); i++) {
            StatusEvent e = events.get(i);
            historyService.addLoadedEvent(e);
            if (e.getEventId() > maxEvent) maxEvent = e.getEventId();
        }
        historyService.setNextEventId(maxEvent + 1);
        savedEventCount = historyService.getAllEvents().size();

        // 4. claims: only PENDING ones go back into the queue (Jana), oldest first (ordered by ID)
        int maxClaim = 0;
        MyList<Claim> claims = claimDao.loadAllClaims();
        for (int i = 0; i < claims.size(); i++) {
            Claim c = claims.get(i);
            allClaims.add(c);
            if (c.getStatus() == ClaimStatus.PENDING) claimService.addLoadedClaim(c);
            if (c.getClaimId() > maxClaim) maxClaim = c.getClaimId();
        }
        claimService.setNextId(maxClaim + 1);
    }

    // =====================================================================
    // Items
    // =====================================================================

    /** Add a found item. Returns null (see getLastError) when the input is not valid. */
    public Item addItem(String description, String category, String dateFound, String location, String staffName) {
        if (isBlank(description)) return fail("Please describe the item.");
        if (isBlank(category)) return fail("Please choose a category.");
        if (!isValidDate(dateFound)) return fail("Date found must look like 2026-11-27.");
        if (isBlank(location)) return fail("Please say where the item was found.");
        Item item = itemService.addItem(description.trim(), category.trim(), dateFound.trim(), location.trim());
        if (item == null) return fail("The item could not be stored.");
        historyService.recordItemAdded(item, cleanName(staffName));
        if (db != null) itemDao.saveItem(item);
        persistNewEvents();
        return item;
    }

    public Item findItemById(int itemId) { return itemService.findById(itemId); }

    public MyList<Item> getAllItems() { return itemService.getAllItems(); }

    /**
     * Manual status change by staff. Allowed: STORED <-> DISPOSED only.
     * CLAIMED is set by submitting a claim and RETURNED only by verifying a claim.
     */
    public boolean updateItemStatus(int itemId, ItemStatus newStatus, String staffName) {
        Item item = itemService.findById(itemId);
        if (item == null) return failBool("Item #" + itemId + " does not exist.");
        if (newStatus == ItemStatus.RETURNED)
            return failBool("An item can only be marked RETURNED by verifying a claim.");
        if (newStatus == ItemStatus.CLAIMED)
            return failBool("An item becomes CLAIMED when a claim is submitted for it.");
        ItemStatus old = item.getStatus();
        if (old == ItemStatus.CLAIMED)
            return failBool("Item #" + itemId + " has a pending claim. Review the claim first.");
        if (old == ItemStatus.RETURNED)
            return failBool("Item #" + itemId + " was already returned to its owner.");
        if (old == newStatus)
            return failBool("Item #" + itemId + " is already " + newStatus + ".");
        if (!itemService.changeStatus(itemId, newStatus)) return failBool("The status could not be changed.");
        historyService.recordStatusChange(itemId, old, newStatus, cleanName(staffName), "Changed by staff");
        if (db != null) itemDao.updateItem(item);
        persistNewEvents();
        return true;
    }

    // =====================================================================
    // Search and matching (Farah)
    // =====================================================================

    public MyList<Item> searchItems(String category, String date, String location, String keyword) {
        return searchService.search(nz(category), nz(date), nz(location), nz(keyword));
    }

    public MyList<Item> getPossibleMatches(MissingReport report) {
        return searchService.getPossibleMatches(report);
    }

    // =====================================================================
    // Missing reports
    // =====================================================================

    public MissingReport addMissingReport(String ownerName, String contact, String description,
                                          String category, String approxDate, String location,
                                          String identifyingDetails) {
        if (isBlank(ownerName)) return failReport("Please enter the owner's name.");
        if (isBlank(contact)) return failReport("Please enter a phone number or email.");
        if (isBlank(description)) return failReport("Please describe the lost item.");
        if (isBlank(category)) return failReport("Please choose a category.");
        if (!isValidDate(approxDate)) return failReport("Date lost must look like 2026-11-27.");
        String place = isBlank(location) ? "Unknown" : location.trim();
        MissingReport r = missingReportService.addReport(ownerName.trim(), contact.trim(), description.trim(),
                category.trim(), approxDate.trim(), place, nz(identifyingDetails).trim());
        if (r == null) return failReport("The report could not be saved.");
        if (db != null) reportDao.saveReport(r);
        return r;
    }

    public MyList<MissingReport> listMissingReports() { return missingReportService.listReports(); }

    public MissingReport findMissingReport(int reportId) { return missingReportService.findReportById(reportId); }

    // =====================================================================
    // Claims (Jana)
    // =====================================================================

    /** Submit a claim for a STORED item. Returns null (see getLastError) when it is not allowed. */
    public Claim submitClaim(int itemId, String claimantName, String contact, String identifyingDetails) {
        Item item = itemService.findById(itemId);
        if (item == null) { lastError = "Item #" + itemId + " does not exist."; return null; }
        if (item.getStatus() != ItemStatus.STORED) {
            lastError = "Item #" + itemId + " is " + item.getStatus() + " and cannot be claimed now.";
            return null;
        }
        if (isBlank(claimantName)) { lastError = "Please enter the claimant's name."; return null; }
        if (isBlank(contact)) { lastError = "Please enter the claimant's phone or email."; return null; }
        if (isBlank(identifyingDetails)) {
            lastError = "Please write the identifying details the claimant gave (needed for verification).";
            return null;
        }
        Claim c = claimService.submitClaim(itemId, claimantName.trim(), contact.trim(), identifyingDetails.trim());
        if (c == null) { lastError = "The claim could not be submitted."; return null; }
        allClaims.add(c);
        if (db != null) {
            claimDao.saveClaim(c);
            itemDao.updateItem(item);   // the item is now CLAIMED
        }
        persistNewEvents();
        return c;
    }

    /** The oldest pending claim, without removing it. Null if the queue is empty. */
    public Claim viewNextClaim() { return claimService.viewNextClaim(); }

    /**
     * Review the OLDEST pending claim (first in, first out).
     * verified = true: claim VERIFIED and item RETURNED. verified = false: claim REJECTED, item back to STORED.
     */
    public Claim reviewNextClaim(boolean ownershipVerified, String staffName) {
        if (claimService.viewNextClaim() == null) { lastError = "There are no pending claims."; return null; }
        Claim c = claimService.reviewNextClaim(ownershipVerified, cleanName(staffName));
        if (c == null) { lastError = "The claim could not be reviewed."; return null; }
        if (db != null) {
            claimDao.updateClaim(c);
            Item item = itemService.findById(c.getItemId());
            if (item != null) itemDao.updateItem(item);
        }
        persistNewEvents();
        return c;
    }

    public MyList<Claim> getPendingClaims() { return claimService.getPendingClaims(); }

    /** Every claim (pending, verified, rejected), oldest first. */
    public MyList<Claim> getAllClaims() { return allClaims; }

    // =====================================================================
    // History and reports
    // =====================================================================

    public MyList<StatusEvent> getItemHistory(int itemId) { return historyService.getHistoryForItem(itemId); }

    public MyList<StatusEvent> getAllEvents() { return historyService.getAllEvents(); }

    /** sortBy = "date" or "category". */
    public MyList<Item> getUnresolvedItems(String sortBy) { return reportService.getUnresolvedItems(sortBy); }

    /** Index = ItemStatus.ordinal(): STORED, CLAIMED, DISPOSED, RETURNED. */
    public int[] countByStatus() { return reportService.countByStatus(); }

    // =====================================================================
    // Database information
    // =====================================================================

    public boolean isDatabaseConnected() { return db != null && db.isConnected(); }

    /** Short text for the status line of the GUI. */
    public String getDatabaseMessage() {
        if (db == null) return "Memory only (no database)";
        if (db.isConnected()) return "Database: " + db.getDbPath();
        return "Memory only. " + db.getLastError();
    }

    public String getLastError() { return lastError; }

    public void close() { if (db != null) db.close(); }

    // =====================================================================
    // Helpers
    // =====================================================================

    /** Today as yyyy-MM-dd. */
    public static String today() { return LocalDate.now().toString(); }

    /** True when the text is a real date in the format yyyy-MM-dd. */
    public static boolean isValidDate(String text) {
        if (text == null || text.trim().length() != 10) return false;
        try {
            LocalDate.parse(text.trim());
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /** Save the history events that are not in the database yet (they are always added at the end). */
    private void persistNewEvents() {
        MyList<StatusEvent> all = historyService.getAllEvents();
        if (db != null) {
            for (int i = savedEventCount; i < all.size(); i++) eventDao.saveEvent(all.get(i));
        }
        savedEventCount = all.size();
    }

    private Item fail(String message) { lastError = message; return null; }

    private boolean failBool(String message) { lastError = message; return false; }

    private MissingReport failReport(String message) { lastError = message; return null; }

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }

    private static String nz(String s) { return s == null ? "" : s; }

    private static String cleanName(String staffName) { return isBlank(staffName) ? "Staff" : staffName.trim(); }
}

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
 * Developed by: Mohamed. Table: claims.
 */
package database;

import model.Claim;
import model.ClaimStatus;
import structures.MyList;

public class ClaimDao {
    private final DatabaseManager db;

    public ClaimDao(DatabaseManager db) { 
        this.db = db; 
    }

    /** Insert a new claim row. Return true on success. */
    public boolean saveClaim(Claim claim) {
        return db.executeUpdate("INSERT INTO claims (claim_id, item_id, claimant_name, contact, identifying_details, date_submitted, status, reviewed_by, date_reviewed) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                claim.getClaimId(), claim.getItemId(), claim.getClaimantName(), claim.getContact(),
                claim.getIdentifyingDetails(), claim.getDateSubmitted(), statusName(claim.getStatus()),
                claim.getReviewedBy(), claim.getDateReviewed()) > 0;
    }

    /** Update status, reviewedBy and dateReviewed of an existing claim. Return true on success. */
    public boolean updateClaim(Claim claim) {
        return db.executeUpdate("UPDATE claims SET status = ?, reviewed_by = ?, date_reviewed = ? WHERE claim_id = ?",
                statusName(claim.getStatus()), claim.getReviewedBy(), claim.getDateReviewed(),
                claim.getClaimId()) > 0;
    }

    /** All claims, ordered by claimId (so the oldest comes first). Empty list when none. */
    public MyList<Claim> loadAllClaims() {
        return db.query("SELECT claim_id, item_id, claimant_name, contact, identifying_details, date_submitted, status, reviewed_by, date_reviewed FROM claims ORDER BY claim_id",
                rs -> {
                    Claim c = new Claim(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4),
                            rs.getString(5), rs.getString(6), parseStatus(rs.getString(7)));
                    c.setReviewedBy(rs.getString(8));
                    c.setDateReviewed(rs.getString(9));
                    return c;
                });
    }

    private static String statusName(ClaimStatus s) { 
        return s == null ? ClaimStatus.PENDING.name() : s.name(); 
    }

    private static ClaimStatus parseStatus(String s) {
        try { 
            return ClaimStatus.valueOf(s); 
        } 
        catch (Exception e) { 
            return ClaimStatus.PENDING; 
        }
    }
}

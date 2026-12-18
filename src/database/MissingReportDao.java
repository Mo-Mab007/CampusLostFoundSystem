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
 * Developed by: Mohamed. Table: missing_reports.
 */
package database;

import model.MissingReport;
import structures.MyList;

public class MissingReportDao {
    private final DatabaseManager db;

    public MissingReportDao(DatabaseManager db) { 
        this.db = db; 
    }

    /** Insert a new missing-report row. Return true on success. */
    public boolean saveReport(MissingReport r) {
        return db.executeUpdate("INSERT INTO missing_reports (report_id, owner_name, contact, description, category, approx_date, location, identifying_details) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                r.getReportId(), r.getOwnerName(), r.getContact(), r.getDescription(), r.getCategory(),
                r.getApproxDate(), r.getLocation(), r.getIdentifyingDetails()) > 0;
    }

    /** All reports, ordered by reportId. Empty list when none. */
    public MyList<MissingReport> loadAllReports() {
        return db.query("SELECT report_id, owner_name, contact, description, category, approx_date, location, identifying_details FROM missing_reports ORDER BY report_id",
                rs -> new MissingReport(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8)));
    }
}

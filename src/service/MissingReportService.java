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
 * Developed by: Farah. Lost-item reports are kept in a MyList (no ArrayList).
 */
package service;

import model.MissingReport;
import structures.MyList;

public class MissingReportService {
    private final MyList<MissingReport> reports = new MyList<MissingReport>();
    private int nextId = 1;

    /** Create a report with the next ID, store it, return it. */
    public MissingReport addReport(String ownerName, String contact, String description,
                                   String category, String approxDate, String location,
                                   String identifyingDetails) {
        MissingReport report = new MissingReport(nextId, ownerName, contact, description,
                category, approxDate, location, identifyingDetails);
        nextId++;
        reports.add(report);
        return report;
    }

    /** All reports in the order they were added. */
    public MyList<MissingReport> listReports() { return reports; }

    /** The report with this ID, or null. */
    public MissingReport findReportById(int reportId) {
        for (int i = 0; i < reports.size(); i++) {
            if (reports.get(i).getReportId() == reportId) return reports.get(i);
        }
        return null;
    }

    /** Used at startup: store a report that already has an ID (the ID is not changed). */
    public void addLoadedReport(MissingReport report) {
        if (report == null || findReportById(report.getReportId()) != null) return;
        reports.add(report);
        if (report.getReportId() >= nextId) nextId = report.getReportId() + 1;
    }

    public int getNextId() { return nextId; }

    public void setNextId(int nextId) { this.nextId = nextId; }
}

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
 * Developed by: Mohamed (GUI bonus). Lost reports: record what a student lost and see possible matches (suggestions only).
 */
package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Item;
import model.ItemStatus;
import model.MissingReport;
import service.LostFoundSystem;
import structures.MyList;

public class LostReportsPage extends Page implements ActionListener {
    private final JTextField owner = Style.field();
    private final JTextField contact = Style.field();
    private final JTextField description = Style.field();
    private final JComboBox<String> category = Style.categoryBox();
    private final JTextField date = Style.field();
    private final JTextField place = Style.field();
    private final JTextField details = Style.field();

    private final DefaultTableModel reportModel = Style.model("ID", "Student", "Lost item", "Category", "Lost on", "Place");
    private final JTable reportTable = Style.table(reportModel);
    private MyList<MissingReport> reports = new MyList<MissingReport>();

    private final DefaultTableModel matchModel = Style.model("Rank", "ID", "Description", "Category", "Found", "Location", "Status");
    private final JTable matchTable = Style.table(matchModel);
    private MyList<Item> matches = new MyList<Item>();

    public LostReportsPage(MainWindow window) {
        super(window, "Lost reports", "A student describes what was lost. Staff compare it with what was found.");
        date.setText(LostFoundSystem.today());

        JPanel form = Style.card();
        form.add(Style.heading("Report a lost item"), BorderLayout.NORTH);
        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.add(Style.labeled("Student name", owner));
        fields.add(Style.labeled("Phone or email", contact));
        fields.add(Style.labeled("What was lost?", description));
        fields.add(Style.labeled("Category", category));
        fields.add(Style.labeled("About when? (yyyy-MM-dd)", date));
        fields.add(Style.labeled("Where?", place));
        fields.add(Style.labeled("Identifying details", details));
        form.add(fields, BorderLayout.CENTER);
        JPanel saveRow = new JPanel(new BorderLayout());
        saveRow.setOpaque(false);
        saveRow.add(Style.button("Save report", Style.PRIMARY, this, "save"), BorderLayout.CENTER);
        form.add(saveRow, BorderLayout.SOUTH);
        form.setPreferredSize(new java.awt.Dimension(300, 100));

        JPanel reportsCard = Style.card();
        reportsCard.add(Style.heading("Lost reports (select one)"), BorderLayout.NORTH);
        reportsCard.add(Style.scroll(reportTable), BorderLayout.CENTER);
        JPanel reportButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        reportButtons.setOpaque(false);
        reportButtons.add(Style.button("Find possible matches", Style.PRIMARY, this, "find"));
        reportsCard.add(reportButtons, BorderLayout.SOUTH);

        JPanel matchCard = Style.card();
        matchCard.add(Style.heading("Possible matches, best first (only suggestions)"), BorderLayout.NORTH);
        matchCard.add(Style.scroll(matchTable), BorderLayout.CENTER);
        JPanel matchButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        matchButtons.setOpaque(false);
        matchButtons.add(Style.button("Start a claim for the selected match", Style.GREEN, this, "claim"));
        matchCard.add(matchButtons, BorderLayout.SOUTH);

        JPanel right = new JPanel(new GridLayout(2, 1, 0, 18));
        right.setOpaque(false);
        right.add(reportsCard);
        right.add(matchCard);

        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);
        body.add(form, BorderLayout.WEST);
        body.add(right, BorderLayout.CENTER);
        setBody(body);
        Style.widths(reportTable, 40, 120, 180, 100, 100, 100);
        Style.widths(matchTable, 50, 40, 190, 100, 100, 90, 100);
    }

    public void actionPerformed(ActionEvent e) {
        String c = e.getActionCommand();
        if (c.equals("save")) save();
        else if (c.equals("find")) findMatches();
        else if (c.equals("claim")) startClaim();
    }

    private void save() {
        Object chosen = category.getSelectedItem();
        MissingReport r = system.addMissingReport(owner.getText(), contact.getText(), description.getText(),
                chosen == null ? "" : chosen.toString(), date.getText(), place.getText(), details.getText());
        if (r == null) {
            window.say(system.getLastError(), false);
            return;
        }
        owner.setText("");
        contact.setText("");
        description.setText("");
        place.setText("");
        details.setText("");
        window.say("Lost report #" + r.getReportId() + " was saved.", true);
        window.refreshAll();
    }

    private void findMatches() {
        int row = reportTable.getSelectedRow();
        if (row < 0 || row >= reports.size()) {
            window.say("Select a lost report first.", false);
            return;
        }
        matches = system.getPossibleMatches(reports.get(row));
        matchModel.setRowCount(0);
        for (int i = 0; i < matches.size(); i++) {
            Item it = matches.get(i);
            matchModel.addRow(new Object[]{i + 1, it.getItemId(), it.getDescription(), it.getCategory(),
                    it.getDateFound(), it.getLocation(), it.getStatus().name()});
        }
        window.say(matches.size() == 0 ? "Nothing similar has been found yet." : matches.size() + " possible match(es) found.", true);
    }

    private void startClaim() {
        int row = matchTable.getSelectedRow();
        if (row < 0 || row >= matches.size()) {
            window.say("Select a match first.", false);
            return;
        }
        Item item = matches.get(row);
        if (item.getStatus() != ItemStatus.STORED) {
            window.say("Item #" + item.getItemId() + " is " + item.getStatus() + " and cannot be claimed now.", false);
            return;
        }
        window.startClaim(item.getItemId());
    }

    public void refresh() {
        reports = system.listMissingReports();
        reportModel.setRowCount(0);
        for (int i = 0; i < reports.size(); i++) {
            MissingReport r = reports.get(i);
            reportModel.addRow(new Object[]{r.getReportId(), r.getOwnerName(), r.getDescription(), r.getCategory(),
                    r.getApproxDate(), r.getLocation()});
        }
    }
}

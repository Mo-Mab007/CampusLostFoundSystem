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
 * Developed by: Mohamed (GUI).
 * This is the first Version of the GUI. It is a single window with all functions of the project. 
 * every function of the project on one screen.
 * It calls ONLY service.LostFoundSystem. No logic and no SQL here.
 */
package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Claim;
import model.Item;
import model.ItemStatus;
import model.MissingReport;
import model.StatusEvent;
import service.LostFoundSystem;
import structures.MyList;

public class OnePageWindow extends JFrame implements ActionListener {
    private static final String[] CATEGORIES = {"", "Bags", "Electronics", "Keys", "Books", "Wallets", "IDs", "Clothes", "Other"};

    private final LostFoundSystem system;

    private final JTextField staff = new JTextField("Front Desk", 14);

    // add item
    private final JTextField itemDesc = new JTextField(14);
    private final JComboBox<String> itemCat = new JComboBox<String>(CATEGORIES);
    private final JTextField itemDate = new JTextField(LostFoundSystem.today(), 14);
    private final JTextField itemPlace = new JTextField(14);

    // lost report
    private final JTextField repOwner = new JTextField(14);
    private final JTextField repContact = new JTextField(14);
    private final JTextField repDesc = new JTextField(14);
    private final JComboBox<String> repCat = new JComboBox<String>(CATEGORIES);
    private final JTextField repDate = new JTextField(LostFoundSystem.today(), 14);
    private final JTextField repPlace = new JTextField(14);
    private final JTextField repDetails = new JTextField(14);

    // claim
    private final JTextField claimItem = new JTextField(14);
    private final JTextField claimName = new JTextField(14);
    private final JTextField claimContact = new JTextField(14);
    private final JTextField claimDetails = new JTextField(14);

    // search
    private final JComboBox<String> sCat = new JComboBox<String>(CATEGORIES);
    private final JTextField sDate = new JTextField(9);
    private final JTextField sPlace = new JTextField(9);
    private final JTextField sWord = new JTextField(9);

    // tables
    private final DefaultTableModel itemModel = model("ID", "Description", "Category", "Date found", "Location", "Status");
    private final JTable itemTable = new JTable(itemModel);
    private final DefaultTableModel claimModel = model("Claim", "Item", "Claimant", "Contact", "Details", "Submitted");
    private final JTable claimTable = new JTable(claimModel);
    private final DefaultTableModel repModel = model("ID", "Owner", "Lost item", "Category", "Lost on", "Place");
    private final JTable repTable = new JTable(repModel);

    private MyList<Item> shownItems = new MyList<Item>();
    private MyList<MissingReport> shownReports = new MyList<MissingReport>();

    private final JLabel message = new JLabel(" ");
    private final JTextArea log = new JTextArea(9, 80);

    public OnePageWindow(LostFoundSystem system) {
        super("Campus Lost and Found");
        this.system = system;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { 
                OnePageWindow.this.system.close(); 
            }
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Staff name:"));
        top.add(staff);
        top.add(new JLabel("     " + (system.isDatabaseConnected() ? "Database: saving" : "Database: NOT connected (memory only)")));

        JPanel forms = new JPanel(new GridLayout(1, 3, 8, 0));
        forms.add(box("1. Add a found item", form(
                "Description", itemDesc, "Category", itemCat, "Date found", itemDate, "Location", itemPlace),
                button("Add item", "addItem")));
        forms.add(box("2. Report a lost item", form(
                "Student name", repOwner, "Phone / email", repContact, "What was lost", repDesc, "Category", repCat,
                "Lost around (date)", repDate, "Where", repPlace, "Details", repDetails),
                button("Save report", "addReport")));
        forms.add(box("3. Submit a claim", form(
                "Item number", claimItem, "Claimant name", claimName, "Phone / email", claimContact, "Details given", claimDetails),
                button("Add claim to queue", "submitClaim")));

        // found items + search
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        searchRow.add(new JLabel("Category"));
        searchRow.add(sCat);
        searchRow.add(new JLabel("Date"));
        searchRow.add(sDate);
        searchRow.add(new JLabel("Location"));
        searchRow.add(sPlace);
        searchRow.add(new JLabel("Word"));
        searchRow.add(sWord);
        searchRow.add(button("Search", "search"));
        JPanel itemButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        itemButtons.add(button("Show all items", "showAllItems"));
        itemButtons.add(button("History of selected item", "showHistory"));
        itemButtons.add(button("Mark STORED", "markStored"));
        itemButtons.add(button("Mark DISPOSED", "markDisposed"));
        JPanel itemsPanel = new JPanel(new BorderLayout());
        itemsPanel.setBorder(BorderFactory.createTitledBorder("Found items (select one)"));
        itemsPanel.add(searchRow, BorderLayout.NORTH);
        itemsPanel.add(new JScrollPane(itemTable), BorderLayout.CENTER);
        itemsPanel.add(itemButtons, BorderLayout.SOUTH);

        // claims queue
        JPanel claimButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        claimButtons.add(button("Verify owner: return item", "verify"));
        claimButtons.add(button("Reject claim", "reject"));
        JPanel claimsPanel = new JPanel(new BorderLayout());
        claimsPanel.setBorder(BorderFactory.createTitledBorder("Pending claims (first in, first out: the first row is reviewed next)"));
        claimsPanel.add(new JScrollPane(claimTable), BorderLayout.CENTER);
        claimsPanel.add(claimButtons, BorderLayout.SOUTH);

        // lost reports
        JPanel repButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        repButtons.add(button("Find possible matches", "findMatches"));
        JPanel repsPanel = new JPanel(new BorderLayout());
        repsPanel.setBorder(BorderFactory.createTitledBorder("Lost reports (select one)"));
        repsPanel.add(new JScrollPane(repTable), BorderLayout.CENTER);
        repsPanel.add(repButtons, BorderLayout.SOUTH);

        JPanel right = new JPanel(new GridLayout(2, 1, 0, 8));
        right.add(claimsPanel);
        right.add(repsPanel);

        JPanel middle = new JPanel(new GridLayout(1, 2, 8, 0));
        middle.add(itemsPanel);
        middle.add(right);

        // reports + output
        JPanel reportButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        reportButtons.add(new JLabel("Reports:"));
        reportButtons.add(button("Unresolved items by date", "reportDate"));
        reportButtons.add(button("Unresolved items by category", "reportCategory"));
        reportButtons.add(button("Count per status", "counts"));
        reportButtons.add(button("Clear output", "clear"));
        log.setEditable(false);
        log.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 12));
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createTitledBorder("Output"));
        JPanel bottomTop = new JPanel(new BorderLayout());
        bottomTop.add(reportButtons, BorderLayout.WEST);
        bottomTop.add(message, BorderLayout.CENTER);
        bottom.add(bottomTop, BorderLayout.NORTH);
        bottom.add(new JScrollPane(log), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.add(forms, BorderLayout.NORTH);
        center.add(middle, BorderLayout.CENTER);
        center.add(bottom, BorderLayout.SOUTH);
        center.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        setSize(1400, 900);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        itemTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        itemTable.getColumnModel().getColumn(1).setPreferredWidth(260);
        claimTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        claimTable.getColumnModel().getColumn(1).setPreferredWidth(50);
        repTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        repTable.getColumnModel().getColumn(2).setPreferredWidth(180);
        refresh();
    }

    // small builders 

    private static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    /** Every button sends its command name to actionPerformed (one listener for the whole window). */
    private JButton button(String text, String command) {
        JButton b = new JButton(text);
        b.setActionCommand(command);
        b.addActionListener(this);
        return b;
    }

    public void actionPerformed(ActionEvent e) {
        String c = e.getActionCommand();
        if (c.equals("addItem")) addItem();
        else if (c.equals("addReport")) addReport();
        else if (c.equals("submitClaim")) submitClaim();
        else if (c.equals("search")) search();
        else if (c.equals("showAllItems")) showAllItems();
        else if (c.equals("showHistory")) showHistory();
        else if (c.equals("markStored")) setStatus(ItemStatus.STORED);
        else if (c.equals("markDisposed")) setStatus(ItemStatus.DISPOSED);
        else if (c.equals("verify")) review(true);
        else if (c.equals("reject")) review(false);
        else if (c.equals("findMatches")) findMatches();
        else if (c.equals("reportDate")) report("date");
        else if (c.equals("reportCategory")) report("category");
        else if (c.equals("counts")) counts();
        else if (c.equals("clear")) log.setText("");
    }

    /** Label + field pairs, one pair per row. */
    private static JPanel form(Object... pairs) {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 4, 2, 4);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < pairs.length; i += 2) {
            c.gridy = i / 2;
            c.gridx = 0;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            p.add(new JLabel((String) pairs[i]), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            p.add((java.awt.Component) pairs[i + 1], c);
        }
        return p;
    }

    private static JPanel box(String title, JPanel form, JButton action) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(form, BorderLayout.NORTH);
        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        south.add(action);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private static String text(JComboBox<String> box) {
        Object o = box.getSelectedItem();
        return o == null ? "" : o.toString();
    }

    private String staffName() { 
        return staff.getText().trim(); 
    }

    private void say(String msg) { 
        message.setText("  " + msg); 
    }

    private void print(String line) { 
        log.append(line + "\n"); 
        log.setCaretPosition(log.getDocument().getLength()); 
    }

    // refresh

    private void refresh() {
        showItems(system.getAllItems());
        claimModel.setRowCount(0);
        MyList<Claim> pending = system.getPendingClaims();
        for (int i = 0; i < pending.size(); i++) {
            Claim c = pending.get(i);
            claimModel.addRow(new Object[]{c.getClaimId(), c.getItemId(), c.getClaimantName(), c.getContact(),
                    c.getIdentifyingDetails(), c.getDateSubmitted()});
        }
        repModel.setRowCount(0);
        shownReports = system.listMissingReports();
        for (int i = 0; i < shownReports.size(); i++) {
            MissingReport r = shownReports.get(i);
            repModel.addRow(new Object[]{r.getReportId(), r.getOwnerName(), r.getDescription(), r.getCategory(),
                    r.getApproxDate(), r.getLocation()});
        }
    }

    private void showItems(MyList<Item> items) {
        shownItems = items;
        itemModel.setRowCount(0);
        for (int i = 0; i < items.size(); i++) {
            Item it = items.get(i);
            itemModel.addRow(new Object[]{it.getItemId(), it.getDescription(), it.getCategory(), it.getDateFound(),
                    it.getLocation(), it.getStatus()});
        }
    }

    private Item selectedItem() {
        int row = itemTable.getSelectedRow();
        if (row < 0 || row >= shownItems.size()) {
            say("Select an item in the table first.");
            return null;
        }
        return shownItems.get(row);
    }

    // actions

    private void addItem() {
        Item it = system.addItem(itemDesc.getText(), text(itemCat), itemDate.getText(), itemPlace.getText(), staffName());
        if (it == null) { 
            say(system.getLastError()); return; 
        }
        say("Item #" + it.getItemId() + " was added.");
        itemDesc.setText("");
        itemPlace.setText("");
        refresh();
    }

    private void addReport() {
        MissingReport r = system.addMissingReport(repOwner.getText(), repContact.getText(), repDesc.getText(), text(repCat),
                repDate.getText(), repPlace.getText(), repDetails.getText());
        if (r == null) { 
            say(system.getLastError()); return; 
        }
        say("Lost report #" + r.getReportId() + " was saved.");
        repOwner.setText("");
        repContact.setText("");
        repDesc.setText("");
        repPlace.setText("");
        repDetails.setText("");
        refresh();
    }

    private void submitClaim() {
        int id;
        try {
            id = Integer.parseInt(claimItem.getText().trim());
        } catch (NumberFormatException e) {
            say("Item number must be a whole number.");
            return;
        }
        Claim c = system.submitClaim(id, claimName.getText(), claimContact.getText(), claimDetails.getText());
        if (c == null) { say(system.getLastError()); return; }
        say("Claim #" + c.getClaimId() + " is in the queue.");
        claimItem.setText("");
        claimName.setText("");
        claimContact.setText("");
        claimDetails.setText("");
        refresh();
    }

    private void search() {
        MyList<Item> found = system.searchItems(text(sCat), sDate.getText(), sPlace.getText(), sWord.getText());
        showItems(found);
        say(found.size() + " item(s) found.");
    }

    private void showAllItems() {
        sCat.setSelectedIndex(0);
        sDate.setText("");
        sPlace.setText("");
        sWord.setText("");
        showItems(system.getAllItems());
        say("All items are shown.");
    }

    private void setStatus(ItemStatus status) {
        Item it = selectedItem();
        if (it == null) return;
        if (!system.updateItemStatus(it.getItemId(), status, staffName())) { say(system.getLastError()); return; }
        say("Item #" + it.getItemId() + " is now " + status + ".");
        refresh();
    }

    private void showHistory() {
        Item it = selectedItem();
        if (it == null) return;
        MyList<StatusEvent> events = system.getItemHistory(it.getItemId());
        print("--- History of item #" + it.getItemId() + " (" + it.getDescription() + ") ---");
        if (events.isEmpty()) print("(no events)");
        for (int i = 0; i < events.size(); i++) print(events.get(i).toString());
    }

    private void review(boolean verified) {
        Claim next = system.viewNextClaim();
        
        if (next == null) { 
            say("There are no pending claims."); return; 
        }
        
        Item it = system.findItemById(next.getItemId());
        String q = "Oldest claim #" + next.getClaimId() + " by " + next.getClaimantName() + "\n"
                + "Says: " + next.getIdentifyingDetails() + "\n"
                + "Item #" + next.getItemId() + ": " + (it == null ? "?" : it.getDescription()) + "\n\n"
                + (verified ? "Did you check that this person is the owner?\nThe item will be RETURNED."
                            : "Reject this claim? The item goes back to STORED.");
        
        if (JOptionPane.showConfirmDialog(this, q, verified ? "Verify owner" : "Reject claim",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Claim done = system.reviewNextClaim(verified, staffName());
        
        if (done == null) { 
            say(system.getLastError()); return; 
        }
        say("Claim #" + done.getClaimId() + " is " + done.getStatus() + ".");
        refresh();
    }

    private void findMatches() {
        int row = repTable.getSelectedRow();
        if (row < 0 || row >= shownReports.size()) { 
            say("Select a lost report first."); return; 
        }
        MissingReport r = shownReports.get(row);
        MyList<Item> matches = system.getPossibleMatches(r);
        print("--- Possible matches for lost report #" + r.getReportId() + " (" + r.getDescription() + "), best first ---");
        if (matches.isEmpty()) print("(nothing similar found)");
        for (int i = 0; i < matches.size(); i++) print((i + 1) + ". " + matches.get(i));
    }

    private void report(String sortBy) {
        MyList<Item> list = system.getUnresolvedItems(sortBy);
        print("--- Unresolved items (STORED or CLAIMED), sorted by " + sortBy + " ---");
        if (list.isEmpty()) print("(none)");
        for (int i = 0; i < list.size(); i++) print(list.get(i).toString());
    }

    private void counts() {
        int[] n = system.countByStatus();
        ItemStatus[] all = ItemStatus.values();
        String s = "--- Items per status:";
        for (int i = 0; i < all.length; i++) s += "  " + all[i] + " = " + n[all[i].ordinal()];
        print(s);
    }
}

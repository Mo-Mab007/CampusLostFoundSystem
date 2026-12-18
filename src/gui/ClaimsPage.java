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
 * Claims: 
 *        - submit a claim 
 *        - review the oldest pending claim first (first in, first out).
 */
package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BoxLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Claim;
import model.Item;
import structures.MyList;

public class ClaimsPage extends Page implements ActionListener {
    private final JTextField itemNumber = Style.field();
    private final JTextField name = Style.field();
    private final JTextField contact = Style.field();
    private final JTextField details = Style.field();
    private final DefaultTableModel model = Style.model("Claim", "Item", "Claimant", "Contact", "Details given", "Submitted");
    private final JTable table = Style.table(model);

    public ClaimsPage(MainWindow window) {
        super(window, "Claims", "People who say an item is theirs. The oldest claim is reviewed first.");

        JPanel form = Style.card();
        form.add(Style.heading("New claim"), BorderLayout.NORTH);
        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.add(Style.labeled("Item number", itemNumber));
        fields.add(Style.labeled("Claimant name", name));
        fields.add(Style.labeled("Phone or email", contact));
        fields.add(Style.labeled("What did the person say about it?", details));
        form.add(fields, BorderLayout.CENTER);
        JPanel addRow = new JPanel(new BorderLayout());
        addRow.setOpaque(false);
        addRow.add(Style.button("Add claim to the queue", Style.PRIMARY, this, "submit"), BorderLayout.CENTER);
        form.add(addRow, BorderLayout.SOUTH);
        form.setPreferredSize(new java.awt.Dimension(300, 100));

        JPanel queue = Style.card();
        queue.add(Style.heading("Pending claims (the first row is reviewed next)"), BorderLayout.NORTH);
        queue.add(Style.scroll(table), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(Style.button("Owner verified: return item", Style.GREEN, this, "verify"));
        buttons.add(Style.button("Reject claim", Style.RED, this, "reject"));
        queue.add(buttons, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);
        body.add(form, BorderLayout.WEST);
        body.add(queue, BorderLayout.CENTER);
        setBody(body);
        Style.widths(table, 50, 50, 120, 120, 200, 100);
    }

    public void actionPerformed(ActionEvent e) {
        String c = e.getActionCommand();
        if (c.equals("submit")) submit();
        else if (c.equals("verify")) review(true);
        else if (c.equals("reject")) review(false);
    }

    private void submit() {
        int id;
        try {
            id = Integer.parseInt(itemNumber.getText().trim());
        } catch (NumberFormatException ex) {
            window.say("The item number must be a whole number.", false);
            return;
        }
        Claim claim = system.submitClaim(id, name.getText(), contact.getText(), details.getText());
        if (claim == null) {
            window.say(system.getLastError(), false);
            return;
        }
        itemNumber.setText("");
        name.setText("");
        contact.setText("");
        details.setText("");
        window.say("Claim #" + claim.getClaimId() + " is in the queue.", true);
        window.refreshAll();
    }

    private void review(boolean verified) {
        Claim next = system.viewNextClaim();
        if (next == null) {
            window.say("There are no pending claims.", false);
            return;
        }
        Item item = system.findItemById(next.getItemId());
        String question = "Oldest claim #" + next.getClaimId() + " by " + next.getClaimantName() + "\n"
                + "Says: " + next.getIdentifyingDetails() + "\n"
                + "Item #" + next.getItemId() + ": " + (item == null ? "?" : item.getDescription()) + "\n\n"
                + (verified ? "Did you check that this person is the owner?\nThe item will be RETURNED."
                            : "Reject this claim? The item goes back to STORED.");
        if (JOptionPane.showConfirmDialog(this, question, verified ? "Verify owner" : "Reject claim",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Claim done = system.reviewNextClaim(verified, window.staffName());
        if (done == null) {
            window.say(system.getLastError(), false);
            return;
        }
        window.say("Claim #" + done.getClaimId() + " is " + done.getStatus() + ".", true);
        window.refreshAll();
    }

    /** Called when another page wants a claim started for this item. */
    public void setItemNumber(int id) {
        itemNumber.setText(String.valueOf(id));
    }

    public void refresh() {
        model.setRowCount(0);
        MyList<Claim> pending = system.getPendingClaims();
        for (int i = 0; i < pending.size(); i++) {
            Claim c = pending.get(i);
            model.addRow(new Object[]{c.getClaimId(), c.getItemId(), c.getClaimantName(), c.getContact(),
                    c.getIdentifyingDetails(), c.getDateSubmitted()});
        }
    }
}

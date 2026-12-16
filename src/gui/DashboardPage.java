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
 * Developed by: Mohamed (GUI bonus). Start page: how many items are in each status and which claims wait for review.
 */
package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Claim;
import model.ItemStatus;
import structures.MyList;

public class DashboardPage extends Page implements ActionListener {
    private final JLabel[] numbers = new JLabel[4];
    private final DefaultTableModel claimModel = Style.model("Claim", "Item", "Claimant", "Submitted");

    public DashboardPage(MainWindow window) {
        super(window, "Dashboard", "What is on the shelf and what needs a decision.");

        // four colored number boxes, in the order of ItemStatus (STORED, CLAIMED, DISPOSED, RETURNED)
        JPanel counts = new JPanel(new GridLayout(1, 4, 16, 0));
        counts.setOpaque(false);
        ItemStatus[] all = ItemStatus.values();
        for (int i = 0; i < all.length; i++) {
            JPanel box = new JPanel(new BorderLayout());
            box.setBackground(Style.statusColor(all[i].name()));
            box.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
            numbers[i] = new JLabel("0");
            numbers[i].setFont(Style.BIG);
            numbers[i].setForeground(Color.WHITE);
            JLabel caption = new JLabel(all[i].name());
            caption.setFont(Style.BOLD);
            caption.setForeground(Color.WHITE);
            box.add(numbers[i], BorderLayout.CENTER);
            box.add(caption, BorderLayout.SOUTH);
            counts.add(box);
        }

        JPanel claims = Style.card();
        claims.add(Style.heading("Claims waiting for review (the first one is reviewed next)"), BorderLayout.NORTH);
        JTable claimTable = Style.table(claimModel);
        Style.widths(claimTable, 60, 60, 250, 120);
        claims.add(Style.scroll(claimTable), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(Style.button("Review claims", Style.PRIMARY, this, "claims"));
        claims.add(buttons, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(counts, BorderLayout.NORTH);
        body.add(claims, BorderLayout.CENTER);
        setBody(body);
    }

    public void actionPerformed(ActionEvent e) {
        window.showPage("claims");
    }

    public void refresh() {
        int[] n = system.countByStatus();
        for (int i = 0; i < numbers.length; i++) numbers[i].setText(String.valueOf(n[i]));
        claimModel.setRowCount(0);
        MyList<Claim> pending = system.getPendingClaims();
        for (int i = 0; i < pending.size(); i++) {
            Claim c = pending.get(i);
            claimModel.addRow(new Object[]{c.getClaimId(), c.getItemId(), c.getClaimantName(), c.getDateSubmitted()});
        }
    }
}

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
 * Reports: unresolved items sorted by date or category, and the count per status.
 */
package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Item;
import model.ItemStatus;
import structures.MyList;

public class ReportsPage extends Page implements ActionListener {
    private String sortBy = "date";
    private final JButton dateButton = Style.button("Oldest first", Style.PRIMARY, this, "date");
    private final JButton categoryButton = Style.button("By category", Style.GRAY, this, "category");
    private final JLabel[] counts = new JLabel[4];
    private final DefaultTableModel model = Style.model("ID", "Description", "Category", "Found", "Location", "Status");

    public ReportsPage(MainWindow window) {
        super(window, "Reports", "Items that are still waiting for their owner (STORED or CLAIMED).");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.setOpaque(false);
        top.add(new JLabel("Sort:"));
        top.add(dateButton);
        top.add(categoryButton);
        top.add(new JLabel("      "));
        ItemStatus[] all = ItemStatus.values();
        
        for (int i = 0; i < all.length; i++) {
            counts[i] = new JLabel(all[i].name() + ": 0");
            counts[i].setFont(Style.BOLD);
            counts[i].setForeground(Style.statusColor(all[i].name()));
            top.add(counts[i]);
        }

        JPanel card = Style.card();
        card.add(top, BorderLayout.NORTH);
        JTable table = Style.table(model);
        Style.widths(table, 40, 280, 110, 110, 130, 100);
        card.add(Style.scroll(table), BorderLayout.CENTER);
        setBody(card);
    }

    public void actionPerformed(ActionEvent e) {
        sortBy = e.getActionCommand();
        refresh();
    }

    public void refresh() {
        Style.setButtonColor(dateButton, sortBy.equals("date") ? Style.PRIMARY : Style.GRAY);
        Style.setButtonColor(categoryButton, sortBy.equals("category") ? Style.PRIMARY : Style.GRAY);
        int[] n = system.countByStatus();
        ItemStatus[] all = ItemStatus.values();
        
        for (int i = 0; i < counts.length; i++) counts[i].setText(all[i].name() + ": " + n[i]);
        model.setRowCount(0);
        MyList<Item> list = system.getUnresolvedItems(sortBy);
        
        for (int i = 0; i < list.size(); i++) {
            Item it = list.get(i);
            model.addRow(new Object[]{it.getItemId(), it.getDescription(), it.getCategory(), it.getDateFound(),
                    it.getLocation(), it.getStatus().name()});
        }
    }
}

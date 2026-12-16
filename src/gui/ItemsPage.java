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
 * Developed by: Mohamed (GUI bonus). Found items: add, search, see the history, mark STORED or DISPOSED.
 */
package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Item;
import model.ItemStatus;
import model.StatusEvent;
import service.LostFoundSystem;
import structures.MyList;

public class ItemsPage extends Page implements ActionListener {
    // add form
    private final JTextField description = Style.field();
    private final JComboBox<String> category = Style.categoryBox();
    private final JTextField date = Style.field();
    private final JTextField place = Style.field();
    // search
    private final JComboBox<String> searchCategory = Style.categoryBox();
    private final JTextField searchDate = Style.field();
    private final JTextField searchPlace = Style.field();
    private final JTextField searchWord = Style.field();
    // table
    private final DefaultTableModel model = Style.model("ID", "Description", "Category", "Found", "Location", "Status");
    private final JTable table = Style.table(model);
    private MyList<Item> shown = new MyList<Item>();

    public ItemsPage(MainWindow window) {
        super(window, "Found items", "Record what was found, and look for it later.");
        date.setText(LostFoundSystem.today());

        JPanel form = Style.card();
        form.add(Style.heading("Add a found item"), BorderLayout.NORTH);
        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.add(Style.labeled("Description", description));
        fields.add(Style.labeled("Category", category));
        fields.add(Style.labeled("Date found (yyyy-MM-dd)", date));
        fields.add(Style.labeled("Location", place));
        form.add(fields, BorderLayout.CENTER);
        JPanel addRow = new JPanel(new BorderLayout());
        addRow.setOpaque(false);
        addRow.add(Style.button("Add item", Style.PRIMARY, this, "add"), BorderLayout.CENTER);
        form.add(addRow, BorderLayout.SOUTH);
        form.setPreferredSize(new java.awt.Dimension(300, 100));

        JPanel search = new JPanel(new GridLayout(1, 4, 10, 0));
        search.setOpaque(false);
        search.add(Style.labeled("Category", searchCategory));
        search.add(Style.labeled("Date", searchDate));
        search.add(Style.labeled("Location", searchPlace));
        search.add(Style.labeled("Word in description", searchWord));
        JPanel searchButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchButtons.setOpaque(false);
        searchButtons.add(Style.button("Search", Style.PRIMARY, this, "search"));
        searchButtons.add(Style.button("Show all", Style.GRAY, this, "all"));
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(search, BorderLayout.CENTER);
        top.add(searchButtons, BorderLayout.SOUTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(Style.button("History of selected item", Style.PRIMARY, this, "history"));
        actions.add(Style.button("Mark STORED", Style.GRAY, this, "stored"));
        actions.add(Style.button("Mark DISPOSED", Style.RED, this, "disposed"));

        JPanel list = Style.card();
        list.add(top, BorderLayout.NORTH);
        list.add(Style.scroll(table), BorderLayout.CENTER);
        list.add(actions, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);
        body.add(form, BorderLayout.WEST);
        body.add(list, BorderLayout.CENTER);
        setBody(body);
        Style.widths(table, 40, 230, 100, 100, 100, 100);
    }

    public void actionPerformed(ActionEvent e) {
        String c = e.getActionCommand();
        if (c.equals("add")) addItem();
        else if (c.equals("search")) show(system.searchItems(text(searchCategory), searchDate.getText(), searchPlace.getText(), searchWord.getText()));
        else if (c.equals("all")) showAll();
        else if (c.equals("history")) showHistory();
        else if (c.equals("stored")) setStatus(ItemStatus.STORED);
        else if (c.equals("disposed")) setStatus(ItemStatus.DISPOSED);
    }

    private static String text(JComboBox<String> box) {
        return box.getSelectedItem() == null ? "" : box.getSelectedItem().toString();
    }

    private void addItem() {
        Item item = system.addItem(description.getText(), text(category), date.getText(), place.getText(), window.staffName());
        if (item == null) {
            window.say(system.getLastError(), false);
            return;
        }
        description.setText("");
        place.setText("");
        window.say("Item #" + item.getItemId() + " was added.", true);
        window.refreshAll();
    }

    private void showAll() {
        searchCategory.setSelectedIndex(0);
        searchDate.setText("");
        searchPlace.setText("");
        searchWord.setText("");
        show(system.getAllItems());
    }

    private void show(MyList<Item> items) {
        shown = items;
        model.setRowCount(0);
        for (int i = 0; i < items.size(); i++) {
            Item it = items.get(i);
            model.addRow(new Object[]{it.getItemId(), it.getDescription(), it.getCategory(), it.getDateFound(),
                    it.getLocation(), it.getStatus().name()});
        }
    }

    private Item selected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) {
            window.say("Select an item in the table first.", false);
            return null;
        }
        return shown.get(row);
    }

    private void setStatus(ItemStatus status) {
        Item item = selected();
        if (item == null) return;
        if (!system.updateItemStatus(item.getItemId(), status, window.staffName())) {
            window.say(system.getLastError(), false);
            return;
        }
        window.say("Item #" + item.getItemId() + " is now " + status + ".", true);
        window.refreshAll();
    }

    private void showHistory() {
        Item item = selected();
        if (item == null) return;
        MyList<StatusEvent> events = system.getItemHistory(item.getItemId());
        String text = "";
        for (int i = 0; i < events.size(); i++) text += events.get(i) + "\n";
        if (events.isEmpty()) text = "(no events)";
        JTextArea area = new JTextArea(text, 12, 70);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "History of item #" + item.getItemId(), JOptionPane.PLAIN_MESSAGE);
    }

    /** Show the list again with the same filter the user had. */
    public void refresh() {
        boolean filtered = text(searchCategory).length() > 0 || searchDate.getText().length() > 0
                || searchPlace.getText().length() > 0 || searchWord.getText().length() > 0;
        if (filtered) show(system.searchItems(text(searchCategory), searchDate.getText(), searchPlace.getText(), searchWord.getText()));
        else show(system.getAllItems());
    }
}

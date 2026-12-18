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
 * Developed by: Mohamed. Table: items. Storage only (searching by ID Using BST).
 */
package database;

import model.Item;
import model.ItemStatus;
import structures.MyList;

public class ItemDao {
    private final DatabaseManager db;

    public ItemDao(DatabaseManager db) { 
        this.db = db; 
    }

    /** Insert a new item row. Return true on success. */
    public boolean saveItem(Item item) {
        return db.executeUpdate("INSERT INTO items (item_id, description, category, date_found, location, status) VALUES (?, ?, ?, ?, ?, ?)",
                item.getItemId(), item.getDescription(), item.getCategory(), item.getDateFound(),
                item.getLocation(), statusName(item.getStatus())) > 0;
    }

    /** Update the row of an existing item (status, description, ...). Return true on success. */
    public boolean updateItem(Item item) {
        return db.executeUpdate("UPDATE items SET description = ?, category = ?, date_found = ?, location = ?, status = ? WHERE item_id = ?",
                item.getDescription(), item.getCategory(), item.getDateFound(), item.getLocation(),
                statusName(item.getStatus()), item.getItemId()) > 0;
    }

    /** Delete the row with this ID. Return true on success. */
    public boolean deleteItem(int itemId) {
        return db.executeUpdate("DELETE FROM items WHERE item_id = ?", itemId) > 0;
    }

    /** All items, ordered by itemId. Empty list (never null) when there are none. */
    public MyList<Item> loadAllItems() {
        return db.query("SELECT item_id, description, category, date_found, location, status FROM items ORDER BY item_id",
                rs -> new Item(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getString(5), parseStatus(rs.getString(6))));
    }

    private static String statusName(ItemStatus s) { 
        return s == null ? ItemStatus.STORED.name() : s.name(); 
    }

    private static ItemStatus parseStatus(String s) {
        try { 
            return ItemStatus.valueOf(s); 
        } 
        catch (Exception e) { 
            return ItemStatus.STORED; 
        }
    }
}

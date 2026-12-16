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
 * Developed by: Abdullah. Item creation, lookup (through the BST) and status changes.
 */
package service;

import model.Item;
import model.ItemStatus;
import structures.ItemBST;
import structures.MyList;

public class ItemService {

    private final ItemBST tree = new ItemBST();
    private int nextId = 1;

    /** Create a new item with the next ID and status STORED, insert it in the tree, return it. */
    public Item addItem(String description, String category, String dateFound, String location) {
        if (description == null || description.trim().length() == 0) return null;
        Item item = new Item(nextId, description.trim(), category, dateFound, location, ItemStatus.STORED);
        tree.insert(item);
        nextId++;
        return item;
    }

    /** Return the item or null (uses the BST). */
    public Item findById(int itemId) { return tree.search(itemId); }

    /** Change the status of an item. Return false if the item does not exist. */
    public boolean changeStatus(int itemId, ItemStatus newStatus) {
        Item item = tree.search(itemId);
        if (item == null || newStatus == null) return false;
        item.setStatus(newStatus);
        return true;
    }

    /** All items sorted by ID (BST in-order). */
    public MyList<Item> getAllItems() { return tree.inOrder(); }

    /** Used at startup: insert an item that already has an ID (the ID is not changed). */
    public boolean addLoadedItem(Item item) {
        boolean ok = tree.insert(item);
        if (ok && item.getItemId() >= nextId) nextId = item.getItemId() + 1;
        return ok;
    }

    public int getNextId() { return nextId; }

    public void setNextId(int nextId) { this.nextId = nextId; }
}

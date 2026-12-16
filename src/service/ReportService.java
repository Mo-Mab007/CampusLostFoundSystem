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
 * Developed by: Youssef. Unresolved-items report (STORED or CLAIMED) and counts per status.
 */
package service;

import model.Item;
import model.ItemStatus;
import structures.MyList;
import structures.Sorter;

public class ReportService {

    private final ItemService itemService;

    public ReportService(ItemService itemService) { this.itemService = itemService; }

    /** Contract: unresolved items of the system, sortBy = "date" or "category". */
    public MyList<Item> getUnresolvedItems(String sortBy) {
        return getUnresolved(itemService.getAllItems(), sortBy);
    }

    /** Contract: number of items per status (index = ItemStatus.ordinal()). */
    public int[] countByStatus() { return getStatusCounts(itemService.getAllItems()); }

    public MyList<Item> getUnresolvedByDate(MyList<Item> allItems) {
        return Sorter.sortByDate(filterUnresolved(allItems));
    }

    public MyList<Item> getUnresolvedByCategory(MyList<Item> allItems) {
        return Sorter.sortByCategory(filterUnresolved(allItems));
    }

    public MyList<Item> getUnresolved(MyList<Item> allItems, String sortBy) {
        if (sortBy != null && sortBy.trim().equalsIgnoreCase("category")) return getUnresolvedByCategory(allItems);
        return getUnresolvedByDate(allItems);
    }

    public int countByStatus(MyList<Item> allItems, ItemStatus status) {
        int count = 0;
        if (allItems == null) return 0;
        for (int i = 0; i < allItems.size(); i++) {
            if (allItems.get(i).getStatus() == status) count++;
        }
        return count;
    }

    public int[] getStatusCounts(MyList<Item> allItems) {
        ItemStatus[] all = ItemStatus.values();
        int[] counts = new int[all.length];
        if (allItems == null) return counts;
        for (int i = 0; i < allItems.size(); i++) {
            ItemStatus s = allItems.get(i).getStatus();
            for (int k = 0; k < all.length; k++) {
                if (all[k] == s) counts[k]++;
            }
        }
        return counts;
    }

    private MyList<Item> filterUnresolved(MyList<Item> allItems) {
        MyList<Item> result = new MyList<Item>();
        if (allItems == null) return result;
        for (int i = 0; i < allItems.size(); i++) {
            Item it = allItems.get(i);
            if (it.getStatus() == ItemStatus.STORED || it.getStatus() == ItemStatus.CLAIMED) result.add(it);
        }
        return result;
    }
}
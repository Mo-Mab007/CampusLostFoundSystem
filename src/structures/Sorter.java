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
 * Developed by: Youssef (Sorting). Own insertion sort . It is stable: items with equal keys
 * keep their order. Time O(n^2) worst case, O(n) when the list is already sorted, extra space O(n)
 * for the copy (the sort itself works in place on the copy). The original list is never changed.
 */
package structures;

import model.Item;

public class Sorter {

    private static final int BY_DATE = 0;
    private static final int BY_CATEGORY = 1;

    /** New list sorted by date found, oldest first (equal dates keep their order). */
    public static MyList<Item> sortByDate(MyList<Item> items) {
        return sort(items, BY_DATE);
    }

    /** New list sorted by category (alphabetical, not case-sensitive); equal categories are ordered by date. */
    public static MyList<Item> sortByCategory(MyList<Item> items) {
        return sort(items, BY_CATEGORY);
    }

    private static MyList<Item> sort(MyList<Item> items, int mode) {
        MyList<Item> result = new MyList<Item>();
        if (items == null || items.size() == 0) return result;
        int n = items.size();
        Item[] a = new Item[n];                         // copy, so the original list is untouched
        for (int i = 0; i < n; i++) a[i] = items.get(i);

        // insertion sort: take a[i] and move it left past every larger element
        for (int i = 1; i < n; i++) {
            Item key = a[i];
            int j = i - 1;
            while (j >= 0 && compare(a[j], key, mode) > 0) {   // > 0 (not >= 0) keeps equal items in order
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
        }

        for (int i = 0; i < n; i++) result.add(a[i]);
        return result;
    }

    /** Negative if x goes before y, 0 if they are equal for this mode, positive if x goes after y. */
    private static int compare(Item x, Item y, int mode) {
        if (mode == BY_CATEGORY) {
            int c = text(x.getCategory()).compareToIgnoreCase(text(y.getCategory()));
            if (c != 0) return c;
        }
        return text(x.getDateFound()).compareTo(text(y.getDateFound())); // yyyy-MM-dd sorts correctly as text
    }

    private static String text(String s) { return s == null ? "" : s; }
}

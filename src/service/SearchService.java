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
 * Developed by: Farah. Search and possible matches. Uses ItemService.getAllItems(); own sorting (insertion sort).
 */
package service;

import model.Item;
import model.MissingReport;
import structures.MyList;

public class SearchService {
    private final ItemService itemService;

    public SearchService(ItemService itemService) {
        this.itemService = itemService;
    }

    /**
     * Search stored items. Any argument that is null or empty is ignored.
     * Not case-sensitive. The keyword is looked for inside the description.
     * Returns an empty list (never null) when nothing matches.
     */
    public MyList<Item> search(String category, String date, String location, String keyword) {
        MyList<Item> result = new MyList<Item>();
        MyList<Item> all = itemService.getAllItems();
        for (int i = 0; i < all.size(); i++) {
            Item it = all.get(i);
            if (!isEmpty(category) && !same(it.getCategory(), category)) continue;
            if (!isEmpty(date) && !same(it.getDateFound(), date)) continue;
            if (!isEmpty(location) && !contains(it.getLocation(), location)) continue;
            if (!isEmpty(keyword) && !contains(it.getDescription(), keyword)) continue;
            result.add(it);
        }
        return result;
    }

    /**
     * Possible matches for staff to review (NOT automatic matching, nothing is changed).
     * Score: +2 same category, +1 similar location word, +1 per shared keyword in the
     * descriptions, +1 if found on or after the lost date. Return items with score > 0, highest first.
     * Equal scores keep the item-ID order.
     */
    public MyList<Item> getPossibleMatches(MissingReport report) {
        MyList<Item> result = new MyList<Item>();
        if (report == null) return result;
        MyList<Item> all = itemService.getAllItems();
        int n = all.size();
        Item[] items = new Item[n];
        int[] scores = new int[n];
        int count = 0;

        String[] reportWords = words(report.getDescription());
        String[] reportPlace = words(report.getLocation());
        for (int i = 0; i < n; i++) {
            Item it = all.get(i);
            int score = 0;
            if (!isEmpty(report.getCategory()) && same(it.getCategory(), report.getCategory())) score += 2;
            for (int w = 0; w < reportPlace.length; w++) {
                if (contains(it.getLocation(), reportPlace[w])) { score += 1; break; }   // one point for the location
            }
            for (int w = 0; w < reportWords.length; w++) {
                if (contains(it.getDescription(), reportWords[w])) score += 1;
            }
            if (!isEmpty(report.getApproxDate()) && it.getDateFound() != null
                    && it.getDateFound().compareTo(report.getApproxDate()) >= 0) score += 1;
            if (score > 0) {
                items[count] = it;
                scores[count] = score;
                count++;
            }
        }

        // insertion sort, highest score first (stable: equal scores stay in ID order)
        for (int i = 1; i < count; i++) {
            Item item = items[i];
            int score = scores[i];
            int j = i - 1;
            while (j >= 0 && scores[j] < score) {
                items[j + 1] = items[j];
                scores[j + 1] = scores[j];
                j--;
            }
            items[j + 1] = item;
            scores[j + 1] = score;
        }
        for (int i = 0; i < count; i++) result.add(items[i]);
        return result;
    }

    // ---------- small helpers ----------

    private static boolean isEmpty(String s) { return s == null || s.trim().length() == 0; }

    private static boolean same(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
    }

    private static boolean contains(String text, String part) {
        if (text == null || part == null) return false;
        return text.toLowerCase().indexOf(part.trim().toLowerCase()) >= 0;
    }

    /** Words of 3 or more letters, lower case (short words like "a", "of" are ignored). */
    private static String[] words(String text) {
        if (isEmpty(text)) return new String[0];
        String[] parts = text.toLowerCase().trim().split("[^a-z0-9]+");
        int keep = 0;
        for (int i = 0; i < parts.length; i++) if (parts[i].length() >= 3) keep++;
        String[] result = new String[keep];
        int k = 0;
        for (int i = 0; i < parts.length; i++) if (parts[i].length() >= 3) result[k++] = parts[i];
        return result;
    }
}

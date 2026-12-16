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
 * Developed by: Rodina (Linked list). Singly linked list of history events with head and tail pointers.
 */
package structures;

import model.StatusEvent;

public class HistoryList {

    private class HistoryNode {
        StatusEvent event;
        HistoryNode next;

        HistoryNode(StatusEvent event) {
            this.event = event;
            this.next = null;
        }
    }

    private HistoryNode head;
    private HistoryNode tail;
    private int size = 0;

    public void addEvent(StatusEvent event) {
        HistoryNode newNode = new HistoryNode(event);

        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }

        size++;
    }

    /**
     * All events of one item, oldest first.
     * Empty list if no events match.
     */
    public MyList<StatusEvent> getByItemId(int itemId) {
        MyList<StatusEvent> result = new MyList<>();

        HistoryNode current = head;

        while (current != null) {
            if (current.event.getItemId() == itemId) {
                result.add(current.event);
            }

            current = current.next;
        }

        return result;
    }

    /**
     * All events in the order they were added.
     */
    public MyList<StatusEvent> getAll() {
        MyList<StatusEvent> result = new MyList<>();

        HistoryNode current = head;

        while (current != null) {
            result.add(current.event);
            current = current.next;
        }

        return result;
    }

    public int size() {
        return size;
    }

    public MyList<StatusEvent> getAllEvents() {
        return getAll();
    }
}
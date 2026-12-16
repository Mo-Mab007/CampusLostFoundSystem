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
 * Developed by: Jana (Queue). FIFO queue of claims built from linked nodes (front and rear pointers).
 */
package structures;
import model.Claim;

public class ClaimQueue {
    private static class QueueNode {
        private final Claim claim;
        private QueueNode next;

        private QueueNode(Claim claim) {
            this.claim = claim;
        }
    }

    private QueueNode front;
    private QueueNode rear;
    private int size = 0;


   
    public void enqueue(Claim claim) {
        QueueNode node = new QueueNode(claim);
        if (isEmpty()) {
            front = node;
        } else {
            rear.next = node;
        }
        rear = node;
        size++;
    }

    /** Remove and return the oldest claim (front), or null if the queue is empty. */
    public Claim dequeue() {
        if (isEmpty()) {
            return null;
        }
        Claim claim = front.claim;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return claim;
    }

    /** Return the oldest claim without removing it, or null if empty. */
    public Claim peek() {
        if (isEmpty()) {
            return null;
        }
        return front.claim;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int size() {
        return size;
    }

    /** All claims from front to rear, WITHOUT removing them (for the GUI). */
    public MyList<Claim> toList() {
        MyList<Claim> list = new MyList<Claim>();
        QueueNode current = front;
        while (current != null) {
            list.add(current.claim);
            current = current.next;
        }
        return list;
    }
}

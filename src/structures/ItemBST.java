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
 * Developed by: Abdullah (BST). Binary search tree of items ordered by item ID.
 */
package structures;

import model.Item;

public class ItemBST {


    private static class BSTNode {
        Item item;
        BSTNode left, right;
        BSTNode(Item item) { this.item = item; }
    }

    private BSTNode root;
    private int size;


    public boolean insert(Item item) {
        if (item == null) return false;
        int id = item.getItemId();
        if (root == null) { root = new BSTNode(item); size++; return true; }
        BSTNode cur = root;
        while (true) {
            if (id == cur.item.getItemId()) return false;
            if (id < cur.item.getItemId()) {
                if (cur.left == null)  { cur.left = new BSTNode(item);  size++; return true; }
                cur = cur.left;
            } else {
                if (cur.right == null) { cur.right = new BSTNode(item); size++; return true; }
                cur = cur.right;
            }
        }
    }


    public Item search(int id) {
        BSTNode cur = root;
        while (cur != null) {
            int c = cur.item.getItemId();
            if (id == c) return cur.item;
            cur = (id < c) ? cur.left : cur.right;
        }
        return null;
    }


    public MyList<Item> inOrder() {
        MyList<Item> result = new MyList<Item>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(BSTNode node, MyList<Item> out) {
        if (node == null) return;
        inOrder(node.left, out);
        out.add(node.item);
        inOrder(node.right, out);
    }


    public boolean delete(int id) {
        if (search(id) == null) return false;
        root = delete(root, id);
        size--;
        return true;
    }

    private BSTNode delete(BSTNode node, int id) {
        if (node == null) return null;
        int c = node.item.getItemId();
        if (id < c)      { node.left  = delete(node.left, id);  return node; }
        if (id > c)      { node.right = delete(node.right, id); return node; }


        if (node.left == null)  return node.right;
        if (node.right == null) return node.left;

        BSTNode succ = node.right;
        while (succ.left != null) succ = succ.left;
        node.item = succ.item;
        node.right = delete(node.right, succ.item.getItemId());
        return node;
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }
}

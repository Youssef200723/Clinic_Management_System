package clinic.ds;

import model.Person;

/**
 * Binary search tree keyed by Person id. Assumes Person has int getId().
 * @param <T> a Person subtype (e.g. Patient)
 */
public class BST<T extends Person> {

    private static class Node<T> {
        T data;
        Node<T> left, right;
        Node(T data) { this.data = data; }
    }

    private Node<T> root;
    private int size;

    /** Creates an empty tree. */
    public BST() {
        root = null;
        size = 0;
    }

    /**
     * Inserts a person. Reject duplicate ids (return false).
     * @param value person
     * @return true if inserted
     */
    public boolean insert(T value) {
        if (value == null) return false;

        boolean[] inserted = { false };
        root = insertRec(root, value, inserted);

        if (inserted[0]) {
            size++;
        }
        return inserted[0];
    }

    private Node<T> insertRec(Node<T> node, T value, boolean[] inserted) {
        if (node == null) {
            inserted[0] = true;
            return new Node<>(value);
        }

        int cmp = Integer.compare(value.getId(), node.data.getId());

        if (cmp < 0) {
            node.left = insertRec(node.left, value, inserted);
        } else if (cmp > 0) {
            node.right = insertRec(node.right, value, inserted);
        } else {
            // duplicate id
            inserted[0] = false;
        }

        return node;
    }

    /**
     * @param id person id
     * @return the person or null
     */
    public T search(int id) {
        Node<T> current = root;

        while (current != null) {
            int cmp = Integer.compare(id, current.data.getId());

            if (cmp == 0) {
                return current.data;
            } else if (cmp < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        return null;
    }

    /**
     * Deletes the person with this id.
     * @param id person id
     * @return true if removed
     */
    public boolean delete(int id) {
        boolean[] removed = { false };
        root = deleteRec(root, id, removed);

        if (removed[0]) {
            size--;
        }
        return removed[0];
    }

    private Node<T> deleteRec(Node<T> node, int id, boolean[] removed) {
        if (node == null) {
            return null;
        }

        int cmp = Integer.compare(id, node.data.getId());

        if (cmp < 0) {
            node.left = deleteRec(node.left, id, removed);
            return node;
        } else if (cmp > 0) {
            node.right = deleteRec(node.right, id, removed);
            return node;
        }

        // Found the node to delete
        removed[0] = true;

        // Case 1 & 2: no child or one child
        if (node.left == null) {
            return node.right;
        }
        if (node.right == null) {
            return node.left;
        }

        // Case 3: two children
        Node<T> successor = minNode(node.right);

        // Copy successor data into current node
        node.data = successor.data;

        // Delete the successor from the right subtree
        node.right = deleteRec(node.right, successor.data.getId(), removed);

        return node;
    }

    private Node<T> minNode(Node<T> node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }


    public ds.DynamicArray<T> inorder() {
        ds.DynamicArray<T> result = new ds.DynamicArray<>();
        inorderRec(root, result);
        return result;
    }

    private void inorderRec(Node<T> node, ds.DynamicArray<T> out) {
        if (node == null) return;

        inorderRec(node.left, out);
        out.add(node.data);
        inorderRec(node.right, out);
    }


    public int height() {
        return heightRec(root);
    }

    private int heightRec(Node<T> node) {
        if (node == null) return 0;

        return 1 + Math.max(heightRec(node.left), heightRec(node.right));
    }


    public int size() {
        return size;
    }
}
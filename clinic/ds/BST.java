package clinic.ds;

import clinic.model.Person;

/** AVL tree (self-balancing BST) keyed by Person id. */
public class BST<T extends Person> {

    private static class Node<T> {
        T data;
        Node<T> left, right;
        int height = 1;
        Node(T data) { this.data = data; }
    }

    private Node<T> root;
    private int size;

    /** يرفض null، و id مش متولد (<= 0)، و id مكرر. */
    public boolean insert(T value) {
        if (value == null || value.getId() <= 0 || search(value.getId()) != null) return false;
        root = insertRec(root, value);
        size++;
        return true;
    }

    private Node<T> insertRec(Node<T> node, T value) {
        if (node == null) return new Node<>(value);
        if (value.getId() < node.data.getId()) node.left = insertRec(node.left, value);
        else node.right = insertRec(node.right, value);
        return balance(node);
    }

    public T search(int id) {
        Node<T> current = root;
        while (current != null) {
            int cmp = Integer.compare(id, current.data.getId());
            if (cmp == 0) return current.data;
            current = cmp < 0 ? current.left : current.right;
        }
        return null;
    }

    public boolean delete(int id) {
        if (search(id) == null) return false;
        root = deleteRec(root, id);
        size--;
        return true;
    }

    private Node<T> deleteRec(Node<T> node, int id) {
        int cmp = Integer.compare(id, node.data.getId());
        if (cmp < 0) node.left = deleteRec(node.left, id);
        else if (cmp > 0) node.right = deleteRec(node.right, id);
        else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            Node<T> successor = node.right;
            while (successor.left != null) successor = successor.left;
            node.data = successor.data;
            node.right = deleteRec(node.right, successor.data.getId());
        }
        return balance(node);
    }

    // ---------- AVL ----------
    private int h(Node<T> n) { return n == null ? 0 : n.height; }

    private void update(Node<T> n) { n.height = 1 + Math.max(h(n.left), h(n.right)); }

    private Node<T> rotateRight(Node<T> n) {
        Node<T> l = n.left;
        n.left = l.right;
        l.right = n;
        update(n);
        update(l);
        return l;
    }

    private Node<T> rotateLeft(Node<T> n) {
        Node<T> r = n.right;
        n.right = r.left;
        r.left = n;
        update(n);
        update(r);
        return r;
    }

    private Node<T> balance(Node<T> n) {
        update(n);
        int diff = h(n.left) - h(n.right);
        if (diff > 1) {                                  // تقيلة شمال
            if (h(n.left.left) < h(n.left.right)) n.left = rotateLeft(n.left);   // Left-Right
            return rotateRight(n);
        }
        if (diff < -1) {                                 // تقيلة يمين
            if (h(n.right.right) < h(n.right.left)) n.right = rotateRight(n.right); // Right-Left
            return rotateLeft(n);
        }
        return n;
    }

    /** كل العناصر مرتبة بالـ id. */
    public DynamicArray<T> inOrder() {
        DynamicArray<T> result = new DynamicArray<>();
        inOrderRec(root, result);
        return result;
    }

    private void inOrderRec(Node<T> node, DynamicArray<T> out) {
        if (node == null) return;
        inOrderRec(node.left, out);
        out.add(node.data);
        inOrderRec(node.right, out);
    }

    public int height() { return h(root); }

    public int size() { return size; }
}

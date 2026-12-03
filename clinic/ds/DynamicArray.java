package clinic.ds;

/**
 * Resizable array replacing ArrayList. Uses a plain Object[] internally.
 * @param <T> element type
 */
public class DynamicArray<T> {
    private Object[] data;
    private int size;

    /** Creates an empty array with initial capacity 10. */
    public DynamicArray() {
        data = new Object[10];
        size = 0;
    }

    /**
     * Doubles the capacity when full.
     */
    private void resize() {
        Object[] newData = new Object[data.length * 2];
        for (int i = 0; i < size; i++) {
            newData[i] = data[i];
        }
        data = newData;
    }

    /**
     * @param index position, 0-based
     * @return element at index
     */
    @SuppressWarnings("unchecked")
    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        return (T) data[index];
    }

    /**
     * Replaces the element at index.
     * @param index position, 0-based
     * @param value new value
     */
    public void set(int index, T value) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        data[index] = value;
    }

    /**
     * Appends to the end.
     * @param value element to add
     */
    public void add(T value) {
        if (size == data.length) {
            resize();
        }
        data[size++] = value;
    }

    /**
     * Removes the element at index and shifts the rest left.
     * @param index position, 0-based
     * @return the removed element
     */
    @SuppressWarnings("unchecked")
    public T removeAt(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        T removed = (T) data[index];
        for (int i = index; i < size - 1; i++) {
            data[i] = data[i + 1];
        }
        data[--size] = null; // help GC
        return removed;
    }

    /** @return number of elements. */
    public int size() {
        return size;
    }

    /**
     * @return iterator over elements in index order.
     */
    public MyIterator<T> iterator() {
        return new MyIterator<T>() {
            private int cursor = 0;

            @Override
            public boolean hasNext() {
                return cursor < size;
            }

            @Override
            @SuppressWarnings("unchecked")
            public T next() {
                if (!hasNext()) {
                    throw new RuntimeException("no more elements");
                }
                return (T) data[cursor++];
            }
        };
    }
}
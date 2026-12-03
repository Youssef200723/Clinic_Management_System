package clinic.ds;

/**
 * Hash table with separate chaining. Replaces HashMap.
 * @param <K> key type (must implement equals/hashCode)
 * @param <V> value type
 */
public class ClinicMap<K, V> {

    private static class Entry<K, V> {
        K key;
        V value;
        Entry<K, V> next;
        Entry(K key, V value) { this.key = key; this.value = value; }
    }

    private Entry<K, V>[] buckets;
    private int size;

    /** Creates an empty map with 16 buckets. */
    @SuppressWarnings("unchecked")
    public ClinicMap() {
        buckets = (Entry<K, V>[]) new Entry[16];
        size = 0;
    }

    /**
     * Index of a key's bucket.
     */
    private int indexFor(K key) {
        return (key.hashCode() & 0x7fffffff) % buckets.length;
    }

    /**
     * Inserts or updates.
     * @param key key
     * @param value value
     */
    public void put(K key, V value) {
        int idx = indexFor(key);
        Entry<K, V> current = buckets[idx];

        // البحث عن مفتاح موجود لتحديث قيمته
        while (current != null) {
            if (current.key.equals(key)) {
                current.value = value;
                return;
            }
            current = current.next;
        }

        // مفتاح جديد: نضيفه في رأس السلسلة
        Entry<K, V> entry = new Entry<>(key, value);
        entry.next = buckets[idx];
        buckets[idx] = entry;
        size++;

        // فحص عامل التحميل (load factor)
        if (size > buckets.length * 0.75) {
            resize();
        }
    }

    /**
     * @param key key
     * @return value or null if absent
     */
    public V get(K key) {
        int idx = indexFor(key);
        Entry<K, V> current = buckets[idx];

        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    /**
     * Removes a key.
     * @param key key
     * @return removed value or null
     */
    public V remove(K key) {
        int idx = indexFor(key);
        Entry<K, V> current = buckets[idx];
        Entry<K, V> prev = null;

        while (current != null) {
            if (current.key.equals(key)) {
                V removedValue = current.value;

                if (prev == null) {
                    // الحذف من رأس السلسلة
                    buckets[idx] = current.next;
                } else {
                    prev.next = current.next;
                }

                size--;
                return removedValue;
            }
            prev = current;
            current = current.next;
        }
        return null;
    }

    /** @return number of entries. */
    public int size() {
        return size;
    }

    /** Doubles the bucket array and rehashes every entry. */
    @SuppressWarnings("unchecked")
    private void resize() {
        Entry<K, V>[] old = buckets;

        // مضاعفة حجم المصفوفة
        buckets = (Entry<K, V>[]) new Entry[old.length * 2];

        // إعادة توزيع كل العقد
        for (Entry<K, V> head : old) {
            Entry<K, V> e = head;
            while (e != null) {
                Entry<K, V> next = e.next;      // احفظ next قبل التغيير
                int newIdx = indexFor(e.key);   // index جديد حسب الحجم الجديد
                e.next = buckets[newIdx];       // اربط بأول السلسلة الجديدة
                buckets[newIdx] = e;            // ضعها في الرأس
                e = next;
            }
        }
        // size لا تتغير (نفس عدد العناصر)
    }
}
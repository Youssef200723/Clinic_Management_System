package clinic.ds;

/**
 * Set built on top of ClinicMap (value is always Boolean.TRUE).
 * @param <T> element type
 */
public class ClinicSet<T> {
    private ClinicMap<T, Boolean> map;

    /** Creates an empty set. */
    public ClinicSet() {
        map = new ClinicMap<>();
    }

    /**
     * @param value element
     * @return true if it was newly added
     */
    public boolean add(T value) {
        if (contains(value)) {
            return false;
        }
        map.put(value, Boolean.TRUE);
        return true;
    }

    /** @return true if present. */
    public boolean contains(T value) {
        return map.get(value) != null;
    }

    /** @return true if it was present and removed. */
    public boolean remove(T value) {
        return map.remove(value) != null;
    }

    /** @return number of elements. */
    public int size() {
        return map.size();
    }
}
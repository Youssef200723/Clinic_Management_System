package clinic.ds;

/**
 * Minimal iterator interface so we do not use java.util.Iterator.
 * @param <T> element type
 */
public interface MyIterator<T> {
    /** @return true if there is another element to return. */
    boolean hasNext();

    /** @return the next element and advance. Throw RuntimeException if none left. */
    T next();
}

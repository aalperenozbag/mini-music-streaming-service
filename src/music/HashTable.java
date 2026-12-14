package music;

final class HashTable<K, V> {
    @FunctionalInterface
    interface ValueVisitor<V, E extends Exception> {
        void visit(V value) throws E;
    }

    private static final class Entry<K, V> {
        private final K key;
        private final V value;
        private Entry<K, V> next;

        private Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry<K, V>[] buckets = newBuckets(16);
    private int size;

    int size() {
        return size;
    }

    <E extends Exception> void forEachValue(ValueVisitor<V, E> visitor) throws E {
        for (Entry<K, V> head : buckets) {
            for (Entry<K, V> entry = head; entry != null; entry = entry.next) {
                visitor.visit(entry.value);
            }
        }
    }

    V get(K key) {
        for (Entry<K, V> entry = buckets[bucket(key, buckets.length)];
                entry != null; entry = entry.next) {
            if (entry.key.equals(key)) {
                return entry.value;
            }
        }
        return null;
    }

    // The caller checks that the key is absent before inserting.
    void insert(K key, V value) {
        if (size == buckets.length - buckets.length / 4) {
            grow();
        }
        int index = bucket(key, buckets.length);
        buckets[index] = new Entry<>(key, value, buckets[index]);
        size++;
    }

    V remove(K key) {
        int index = bucket(key, buckets.length);
        Entry<K, V> previous = null;
        for (Entry<K, V> entry = buckets[index]; entry != null; entry = entry.next) {
            if (entry.key.equals(key)) {
                if (previous == null) {
                    buckets[index] = entry.next;
                } else {
                    previous.next = entry.next;
                }
                size--;
                return entry.value;
            }
            previous = entry;
        }
        return null;
    }

    private void grow() {
        Entry<K, V>[] larger = newBuckets(buckets.length * 2);
        for (Entry<K, V> head : buckets) {
            Entry<K, V> entry = head;
            while (entry != null) {
                Entry<K, V> next = entry.next;
                int index = bucket(entry.key, larger.length);
                entry.next = larger[index];
                larger[index] = entry;
                entry = next;
            }
        }
        buckets = larger;
    }

    private static int bucket(Object key, int capacity) {
        int hash = key.hashCode() * 0x9E3779B9;
        hash ^= hash >>> 16;
        return hash & (capacity - 1);
    }

    @SuppressWarnings("unchecked")
    private static <K, V> Entry<K, V>[] newBuckets(int capacity) {
        return (Entry<K, V>[]) new Entry<?, ?>[capacity];
    }
}

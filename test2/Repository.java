package test2;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Repository<K, T extends Identifiable<K>> {
    private final Map<K, T> items = new HashMap<>();

    public void add(T item) {
        if (item == null || item.getId() == null) {
            throw new IllegalArgumentException("Item and its ID cannot be null");
        }
        if (items.containsKey(item.getId())) {
            throw new IllegalArgumentException("Duplicate identifier: " + item.getId());
        }
        items.put(item.getId(), item);
    }


    public Optional<T> findById(K id) {
        if (id == null) throw new IllegalArgumentException("ID cannot be null");
        return Optional.ofNullable(items.get(id));
    }

    public boolean removeById(K id) {
        if (id == null) throw new IllegalArgumentException("ID cannot be null");
        return items.remove(id) != null;
    }

    public List<T> findAll() {
        return List.copyOf(items.values());
    }

    public int size() {
        return items.size();
    }

}
package lms.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

public class Repository<T> {
    private final Map<String, T> items = new LinkedHashMap<>();
    private final Function<T, String> idOf;

    public Repository(Function<T, String> idOf) {
        this.idOf = idOf;
    }

    public void add(T item) {
        String id = idOf.apply(item);
        if (items.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate ID: " + id);
        }
        items.put(id, item);
    }

    public Optional<T> findById(String id) {
        return Optional.ofNullable(items.get(id));
    }

    public boolean exists(String id) {
        return items.containsKey(id);
    }

    public List<T> findAll() {
        return new ArrayList<>(items.values());
    }

    public List<T> search(Predicate<T> predicate) {
        return items.values().stream()
                .filter(predicate)
                .toList();
    }

    public int size() {
        return items.size();
    }
}
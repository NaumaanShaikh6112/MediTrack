package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.MedicalEntity;
import com.airtribe.meditrack.exception.InvalidDataException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Generic in-memory repository backed by ArrayList and HashMap.
 */
public class DataStore<T extends MedicalEntity> {

    private final List<T> items = new ArrayList<>();
    private final Map<String, T> indexById = new HashMap<>();

    public void add(T item) throws InvalidDataException {
        Validator.validateNotNull(item, "Entity");
        if (indexById.containsKey(item.getId())) {
            throw new InvalidDataException("Duplicate ID in store: " + item.getId());
        }
        items.add(item);
        indexById.put(item.getId(), item);
    }

    public Optional<T> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(indexById.get(id.trim()));
    }

    public List<T> getAll() {
        return Collections.unmodifiableList(items);
    }

    public List<T> filter(Predicate<T> predicate) {
        List<T> result = new ArrayList<>();
        for (T item : items) {
            if (predicate.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    public boolean removeById(String id) {
        if (id == null || !indexById.containsKey(id.trim())) {
            return false;
        }
        String key = id.trim();
        indexById.remove(key);
        Iterator<T> iterator = items.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getId().equals(key)) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    public void clear() {
        items.clear();
        indexById.clear();
    }

    public int size() {
        return items.size();
    }
}

package com.example.order_service.base;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class InMemoryRepository<T, ID> implements BaseRepository<T, ID> {
    private final Map<ID, T> store = new ConcurrentHashMap<>();
    private final Function<T, ID> idFn;

    public InMemoryRepository(Function<T, ID> idFn) { this.idFn = idFn; }

    @Override public T save(T e){ store.put(idFn.apply(e), e); return e; }
    @Override public Optional<T> findById(ID id){ return Optional.ofNullable(store.get(id)); }
    @Override public List<T> findAll(){ return new ArrayList<>(store.values()); }
    @Override public void deleteById(ID id){ store.remove(id); }
}
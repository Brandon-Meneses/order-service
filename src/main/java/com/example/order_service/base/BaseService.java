package com.example.order_service.base;

import java.util.*;

public class BaseService<T, ID> {
    protected final BaseRepository<T, ID> repo;
    public BaseService(BaseRepository<T, ID> repo){ this.repo = repo; }

    public T save(T e){ return repo.save(e); }
    public Optional<T> findById(ID id){ return repo.findById(id); }
    public List<T> findAll(){ return repo.findAll(); }
    public void delete(ID id){ repo.deleteById(id); }
}
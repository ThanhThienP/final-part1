package com.atelier.studio.infrastructure;

import com.atelier.studio.domain.CommissionRepository;
import com.atelier.studio.domain.GarmentCommission;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryCommissionRepository implements CommissionRepository {

    private final ConcurrentHashMap<String, GarmentCommission> store = new ConcurrentHashMap<>();

    @Override
    public GarmentCommission save(GarmentCommission commission) {
        store.put(commission.getId(), commission);
        return commission;
    }

    @Override
    public Optional<GarmentCommission> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<GarmentCommission> findAll() {
        return new ArrayList<>(store.values());
    }

    public void clear() {
        store.clear();
    }
}

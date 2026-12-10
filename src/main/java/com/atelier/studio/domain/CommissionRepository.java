package com.atelier.studio.domain;

import java.util.List;
import java.util.Optional;

public interface CommissionRepository {
    GarmentCommission save(GarmentCommission commission);
    Optional<GarmentCommission> findById(String id);
    List<GarmentCommission> findAll();
}

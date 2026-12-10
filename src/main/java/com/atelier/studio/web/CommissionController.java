package com.atelier.studio.web;

import com.atelier.studio.application.CommissionFacade;
import com.atelier.studio.domain.GarmentCommission;
import com.atelier.studio.domain.SewingGuide;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commissions")
public class CommissionController {

    private final CommissionFacade facade;

    public CommissionController(CommissionFacade facade) {
        this.facade = facade;
    }

    @PostMapping
    public ResponseEntity<GarmentCommission> createCommission(@RequestBody CreateCommissionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(facade.createCommission(request));
    }

    @PatchMapping("/{id}/stage")
    public ResponseEntity<GarmentCommission> transitionStage(
            @PathVariable String id,
            @RequestBody StageTransitionRequest request) {
        String target = request == null ? null : request.getTargetStage();
        return ResponseEntity.ok(facade.transitionStage(id, target));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GarmentCommission> getCommission(@PathVariable String id) {
        return ResponseEntity.ok(facade.getCommission(id));
    }

    @GetMapping("/{id}/guide")
    public ResponseEntity<SewingGuide> getSewingGuide(@PathVariable String id) {
        return ResponseEntity.ok(facade.getSewingGuide(id));
    }

    @GetMapping
    public ResponseEntity<List<GarmentCommission>> listCommissions(
            @RequestParam(required = false) String stage,
            @RequestParam(required = false) String garmentType) {
        return ResponseEntity.ok(facade.listCommissions(stage, garmentType));
    }
}

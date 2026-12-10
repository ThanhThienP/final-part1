package com.atelier.studio.application;

import com.atelier.studio.domain.*;
import com.atelier.studio.web.CreateCommissionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;

@Service
public class CommissionService {

    private static final Logger log = LoggerFactory.getLogger(CommissionService.class);

    private final CommissionRepository repository;

    public CommissionService(CommissionRepository repository) {
        this.repository = repository;
    }

    public GarmentCommission createCommission(CreateCommissionRequest request) {
        if (request == null || request.getClientName() == null || request.getClientName().isBlank()) {
            throw new InvalidCommissionException("Client name must not be blank");
        }
        if (request.getFabric() == null || request.getFabric().isBlank()) {
            throw new InvalidCommissionException("Fabric must not be blank");
        }
        if (request.getMeasurements() == null) {
            throw new InvalidCommissionException("Measurements are required");
        }
        Measurements m = request.getMeasurements();
        if (m.getBustCm() <= 0 || m.getWaistCm() <= 0 || m.getHipCm() <= 0 || m.getLengthCm() <= 0) {
            throw new InvalidCommissionException("All body measurements must be greater than 0");
        }

        String garmentType = request.getGarmentType() == null ? "" : request.getGarmentType().trim().toUpperCase();
        BigDecimal basePrice;
        double baseHours;
        if (garmentType.equals("SKIRT")) {
            basePrice = new BigDecimal("85.00");
            baseHours = 4.0;
        } else if (garmentType.equals("DRESS")) {
            basePrice = new BigDecimal("160.00");
            baseHours = 8.0;
        } else if (garmentType.equals("JACKET")) {
            basePrice = new BigDecimal("220.00");
            baseHours = 12.0;
        } else if (garmentType.equals("GOWN")) {
            basePrice = new BigDecimal("380.00");
            baseHours = 20.0;
        } else {
            throw new InvalidCommissionException("Unknown garmentType: " + request.getGarmentType());
        }

        List<String> embellishments = request.getEmbellishments() == null
                ? List.of()
                : request.getEmbellishments();

        BigDecimal embellishmentTotal = BigDecimal.ZERO;
        double embellishmentHours = 0.0;
        List<String> normalizedEmbellishments = new ArrayList<>();
        for (String rawEmb : embellishments) {
            String emb = rawEmb == null ? "" : rawEmb.trim().toUpperCase();
            if (emb.equals("SILK_LINING")) {
                embellishmentTotal = embellishmentTotal.add(new BigDecimal("45.00"));
                embellishmentHours += 2.0;
            } else if (emb.equals("LACE_TRIM")) {
                embellishmentTotal = embellishmentTotal.add(new BigDecimal("30.00"));
                embellishmentHours += 1.5;
            } else if (emb.equals("HAND_EMBROIDERY")) {
                embellishmentTotal = embellishmentTotal.add(new BigDecimal("75.00"));
                embellishmentHours += 4.0;
            } else if (emb.equals("HIDDEN_POCKETS")) {
                embellishmentTotal = embellishmentTotal.add(new BigDecimal("20.00"));
                embellishmentHours += 1.0;
            } else {
                throw new InvalidCommissionException("Unknown embellishment: " + rawEmb);
            }
            normalizedEmbellishments.add(emb);
        }

        BigDecimal subtotal = basePrice.add(embellishmentTotal).setScale(2, RoundingMode.HALF_UP);

        String pricingTier = request.getPricingTier() == null ? "" : request.getPricingTier().trim().toUpperCase();
        BigDecimal multiplier;
        if (pricingTier.equals("STANDARD")) {
            multiplier = new BigDecimal("1.00");
        } else if (pricingTier.equals("RUSH")) {
            multiplier = new BigDecimal("1.25");
        } else if (pricingTier.equals("APPRENTICE_WORKSHOP")) {
            multiplier = new BigDecimal("0.85");
        } else {
            throw new InvalidCommissionException("Unknown pricingTier: " + request.getPricingTier());
        }

        BigDecimal finalTotal = subtotal.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);

        GarmentCommission commission = new GarmentCommission();
        commission.setId(UUID.randomUUID().toString());
        commission.setClientName(request.getClientName().trim());
        commission.setGarmentType(garmentType);
        commission.setFabric(request.getFabric().trim());
        commission.setMeasurements(m);
        commission.setEmbellishments(normalizedEmbellishments);
        commission.setBasePrice(basePrice.setScale(2, RoundingMode.HALF_UP));
        commission.setEmbellishmentTotal(embellishmentTotal.setScale(2, RoundingMode.HALF_UP));
        commission.setSubtotal(subtotal);
        commission.setPricingTier(pricingTier);
        commission.setFinalTotal(finalTotal);
        commission.setEstimatedHours(baseHours + embellishmentHours);
        commission.setStage("DRAFTED");
        commission.setCreatedAt(Instant.now());

        return repository.save(commission);
    }

    public GarmentCommission transitionStage(String id, String rawTargetStage) {
        GarmentCommission commission = repository.findById(id)
                .orElseThrow(() -> new CommissionNotFoundException("Commission not found: " + id));

        String targetStage = rawTargetStage == null ? "" : rawTargetStage.trim().toUpperCase();
        String currentStage = commission.getStage();

        boolean valid = switch (currentStage) {
            case "DRAFTED" -> targetStage.equals("CUTTING") || targetStage.equals("CANCELLED");
            case "CUTTING" -> targetStage.equals("SEWING") || targetStage.equals("CANCELLED");
            case "SEWING" -> targetStage.equals("FITTING") || targetStage.equals("CANCELLED");
            case "FITTING" -> targetStage.equals("COMPLETED");
            case "COMPLETED", "CANCELLED" -> false;
            default -> false;
        };

        if (!valid) {
            throw new IllegalStageTransitionException(
                    "Cannot transition commission " + id + " from " + currentStage + " to " + targetStage);
        }

        commission.setStage(targetStage);
        repository.save(commission);

        log.info("[Workbench] Commission {} for {} moved {} -> {}",
                commission.getId(), commission.getClientName(), currentStage, targetStage);
        if (targetStage.equals("FITTING") || targetStage.equals("COMPLETED")) {
            log.info("[ClientAlert] Notify {}: garment is ready for {}",
                    commission.getClientName(), targetStage);
        }

        return commission;
    }

    public GarmentCommission getCommission(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new CommissionNotFoundException("Commission not found: " + id));
    }

    public SewingGuide getSewingGuide(String id) {
        GarmentCommission c = getCommission(id);
        double yardage;
        int seamAllowance;
        if (c.getGarmentType().equals("SKIRT")) {
            yardage = 1.8;
            seamAllowance = 15;
        } else if (c.getGarmentType().equals("DRESS")) {
            yardage = 3.0;
            seamAllowance = 15;
        } else if (c.getGarmentType().equals("JACKET")) {
            yardage = 2.5;
            seamAllowance = 15;
        } else {
            yardage = 5.0;
            seamAllowance = 20;
        }

        List<SewingStep> steps = new ArrayList<>();
        int step = 1;
        Measurements m = c.getMeasurements();

        steps.add(new SewingStep(step++, "MEASURE", "Verify Client Measurements", "Basting",
                "Verify bust=" + m.getBustCm() + "cm, waist=" + m.getWaistCm()
                        + "cm, hip=" + m.getHipCm() + "cm, length=" + m.getLengthCm() + "cm."));
        steps.add(new SewingStep(step++, "PREWASH_LAYOUT", "Pre-wash & Pattern Layout", "None",
                "Pre-wash " + c.getFabric() + ", press flat, and lay pattern pieces over " + yardage + "m grainline."));
        steps.add(new SewingStep(step++, "CUT", "Cut Pattern Pieces", "Tracing Wheel",
                "Cut pieces with " + seamAllowance + "mm seam allowance."));

        String constructInstr = "Sew primary seams for " + c.getGarmentType() + " using ";
        if (c.getGarmentType().equals("DRESS")) {
            constructInstr += "bust darts and invisible back zipper.";
        } else if (c.getGarmentType().equals("SKIRT")) {
            constructInstr += "waistband facing and side seam zipper.";
        } else if (c.getGarmentType().equals("JACKET")) {
            constructInstr += "set-in sleeves, notched collar, and princess seams.";
        } else {
            constructInstr += "boned bodice channels and multi-panel skirt seams.";
        }
        steps.add(new SewingStep(step++, "CONSTRUCT", "Garment Construction & Stitches", "Lockstitch", constructInstr));

        if (c.getEmbellishments().isEmpty()) {
            steps.add(new SewingStep(step++, "EMBELLISH", "Standard Seam Finishing", "Overlock",
                    "Finish interior seam edges cleanly."));
        } else {
            for (String emb : c.getEmbellishments()) {
                if (emb.equals("SILK_LINING")) {
                    steps.add(new SewingStep(step++, "EMBELLISH", "Attach Silk Lining", "Slip Stitch",
                            "Assemble silk lining and anchor to facings and hem."));
                } else if (emb.equals("LACE_TRIM")) {
                    steps.add(new SewingStep(step++, "EMBELLISH", "Apply Lace Trim", "Zigzag / Whipstitch",
                            "Pin and stitch lace trim along neckline and hem edges."));
                } else if (emb.equals("HAND_EMBROIDERY")) {
                    steps.add(new SewingStep(step++, "EMBELLISH", "Hand Embroidery Motifs", "Satin & Stem Stitch",
                            "Transfer floral motif and complete hand embroidery."));
                } else if (emb.equals("HIDDEN_POCKETS")) {
                    steps.add(new SewingStep(step++, "EMBELLISH", "Insert Hidden In-Seam Pockets", "Reinforced Straight Stitch",
                            "Attach pocket bags along side seams before closing skirt/bodice."));
                }
            }
        }

        steps.add(new SewingStep(step, "PRESS_FIT", "Final Press & Fitting Check", "Blind Hem",
                "Steam press all seams and hem garment to " + m.getLengthCm() + "cm."));

        return new SewingGuide(c.getId(), c.getGarmentType(), c.getFabric(), yardage, seamAllowance, steps);
    }

    public List<GarmentCommission> listCommissions(String stage, String garmentType) {
        return repository.findAll().stream()
                .filter(c -> stage == null || stage.isBlank() || c.getStage().equalsIgnoreCase(stage.trim()))
                .filter(c -> garmentType == null || garmentType.isBlank()
                        || c.getGarmentType().equalsIgnoreCase(garmentType.trim()))
                .sorted(Comparator.comparing(GarmentCommission::getCreatedAt).reversed())
                .toList();
    }
}

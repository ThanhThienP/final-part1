package com.atelier.studio.application;

import com.atelier.studio.domain.*;
import com.atelier.studio.web.CreateCommissionRequest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class CommissionFacade {

    private final GarmentFactory garmentFactory;
    private final Map<PricingTier, PricingStrategy> pricingStrategies;
    private final CommissionRepository repository;
    private final ApplicationEventPublisher eventPublisher;

    public CommissionFacade(GarmentFactory garmentFactory,
                            Map<PricingTier, PricingStrategy> pricingStrategies,
                            CommissionRepository repository,
                            ApplicationEventPublisher eventPublisher) {
        this.garmentFactory = garmentFactory;
        this.pricingStrategies = pricingStrategies;
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    public GarmentCommission createCommission(CreateCommissionRequest request) {
        if (request == null) {
            throw new InvalidCommissionException("Request body is required");
        }
        GarmentType garmentType = GarmentType.fromString(request.getGarmentType());
        PricingTier pricingTier = PricingTier.fromString(request.getPricingTier());
        List<EmbellishmentType> embellishments = request.getEmbellishments() == null
                ? List.of()
                : request.getEmbellishments().stream().map(EmbellishmentType::fromString).toList();

        Garment decoratedGarment = garmentFactory.createDecoratedGarment(garmentType, embellishments);

        PricingStrategy strategy = pricingStrategies.get(pricingTier);
        if (strategy == null) {
            throw new InvalidCommissionException("Unsupported pricingTier: " + pricingTier);
        }
        BigDecimal finalTotal = strategy.calculateFinalTotal(decoratedGarment.getTotalPrice());

        String commissionId = UUID.randomUUID().toString();
        SewingGuideTemplate guideTemplate = garmentFactory.createGuideTemplate(garmentType);

        // Validate measurements early via Builder before or alongside guide generation
        Measurements m = request.getMeasurements();
        if (m == null || m.getBustCm() <= 0 || m.getWaistCm() <= 0
                || m.getHipCm() <= 0 || m.getLengthCm() <= 0) {
            throw new InvalidCommissionException("All body measurements must be greater than 0");
        }
        SewingGuide guide = guideTemplate.generateGuide(
                commissionId, decoratedGarment, request.getFabric(), m);

        GarmentCommission commission = GarmentCommission.builder()
                .id(commissionId)
                .clientName(request.getClientName())
                .fabric(request.getFabric())
                .measurements(m)
                .embellishments(embellishments)
                .decoratedGarment(decoratedGarment)
                .pricing(pricingTier, finalTotal)
                .sewingGuide(guide)
                .build();

        return repository.save(commission);
    }

    public GarmentCommission transitionStage(String id, String rawTargetStage) {
        GarmentCommission commission = getCommission(id);
        CommissionStage targetStage = CommissionStage.fromString(rawTargetStage);
        CommissionStageChangedEvent event = commission.transitionTo(targetStage);
        repository.save(commission);
        eventPublisher.publishEvent(event);
        return commission;
    }

    public GarmentCommission getCommission(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new CommissionNotFoundException("Commission not found: " + id));
    }

    public SewingGuide getSewingGuide(String id) {
        return getCommission(id).getSewingGuide();
    }

    public List<GarmentCommission> listCommissions(String rawStage, String rawGarmentType) {
        CommissionStage stageFilter = (rawStage == null || rawStage.isBlank())
                ? null
                : CommissionStage.fromString(rawStage);
        GarmentType typeFilter = (rawGarmentType == null || rawGarmentType.isBlank())
                ? null
                : GarmentType.fromString(rawGarmentType);

        return repository.findAll().stream()
                .filter(c -> stageFilter == null || c.getStage() == stageFilter)
                .filter(c -> typeFilter == null || c.getGarmentType() == typeFilter)
                .sorted(Comparator.comparing(GarmentCommission::getCreatedAt).reversed())
                .toList();
    }
}

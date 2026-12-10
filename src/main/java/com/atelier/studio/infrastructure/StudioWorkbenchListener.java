package com.atelier.studio.infrastructure;

import com.atelier.studio.domain.CommissionStageChangedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class StudioWorkbenchListener {

    private static final Logger log = LoggerFactory.getLogger(StudioWorkbenchListener.class);
    private final List<CommissionStageChangedEvent> recordedEvents = new CopyOnWriteArrayList<>();

    @EventListener
    public void onStageChanged(CommissionStageChangedEvent event) {
        recordedEvents.add(event);
        log.info("[StudioWorkbench] Commission {} ({}) transitioned {} -> {}",
                event.commissionId(), event.garmentType(), event.previousStage(), event.newStage());
    }

    public List<CommissionStageChangedEvent> getRecordedEvents() {
        return List.copyOf(recordedEvents);
    }

    public void clear() {
        recordedEvents.clear();
    }
}

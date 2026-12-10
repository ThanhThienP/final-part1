package com.atelier.studio.infrastructure;

import com.atelier.studio.domain.CommissionStage;
import com.atelier.studio.domain.CommissionStageChangedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class ClientFittingAlertListener {

    private static final Logger log = LoggerFactory.getLogger(ClientFittingAlertListener.class);
    private final List<String> sentAlerts = new CopyOnWriteArrayList<>();

    @EventListener
    public void onStageChanged(CommissionStageChangedEvent event) {
        String message = "Client " + event.clientName() + ": commission " + event.commissionId()
                + " is now " + event.newStage();
        sentAlerts.add(message);
        if (event.newStage() == CommissionStage.FITTING || event.newStage() == CommissionStage.COMPLETED) {
            log.info("[ClientFittingAlert] ACTION REQUIRED — {}", message);
        } else {
            log.debug("[ClientFittingAlert] Logged status update — {}", message);
        }
    }

    public List<String> getSentAlerts() {
        return List.copyOf(sentAlerts);
    }

    public void clear() {
        sentAlerts.clear();
    }
}

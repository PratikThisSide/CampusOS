package com.campus.erp.timetable.ai;

import com.campus.erp.ai.agent.AiAutonomyLevel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TimetableAiConfigService {

    private final TimetableAiConfigRepository configRepository;

    public TimetableAiConfigService(TimetableAiConfigRepository configRepository) {
        this.configRepository = configRepository;
    }

    @Transactional(readOnly = true)
    public TimetableAiConfig getConfig() {
        return configRepository.findAll().stream().findFirst()
                .orElseGet(() -> {
                    TimetableAiConfig def = new TimetableAiConfig();
                    return configRepository.save(def);
                });
    }

    @Transactional(readOnly = true)
    public TimetableAiConfigDTO getConfigDTO() {
        return TimetableAiConfigDTO.fromEntity(getConfig());
    }

    @Transactional
    public TimetableAiConfigDTO updateConfig(TimetableAiConfigDTO dto, String user) {
        TimetableAiConfig config = getConfig();
        config.setAutomationEnabled(dto.automationEnabled());
        if (dto.autonomyLevel() != null) config.setAutonomyLevel(dto.autonomyLevel());
        if (dto.minConfidenceThreshold() != null) config.setMinConfidenceThreshold(dto.minConfidenceThreshold());
        if (dto.requireApprovalFor() != null) config.setRequireApprovalFor(dto.requireApprovalFor());
        config.setUpdatedBy(user != null ? user : "ADMIN");
        return TimetableAiConfigDTO.fromEntity(configRepository.save(config));
    }

    public boolean isAutomationPermitted(AiAutonomyLevel requestedLevel, double confidence) {
        TimetableAiConfig cfg = getConfig();
        if (!cfg.isAutomationEnabled()) return false;
        if (confidence < cfg.getMinConfidenceThreshold()) return false;

        return cfg.getAutonomyLevel() == AiAutonomyLevel.AUTO_EXECUTE_LOW_RISK
                || cfg.getAutonomyLevel() == AiAutonomyLevel.AUTONOMOUS;
    }
}

package com.ping.envpromotion.service;

import com.ping.envpromotion.model.PromotionPlan;
import org.springframework.stereotype.Service;

@Service
public class PromotionPlanServiceImpl implements PromotionPlanService {

    private final SnapshotService snapshotService;
    private final VariableSubstitutionService variableSubstitutionService;
    private final EntitySimilarityScorer entitySimilarityScorer;

    public PromotionPlanServiceImpl(SnapshotService snapshotService,
                                    VariableSubstitutionService variableSubstitutionService,
                                    EntitySimilarityScorer entitySimilarityScorer) {
        this.snapshotService = snapshotService;
        this.variableSubstitutionService = variableSubstitutionService;
        this.entitySimilarityScorer = entitySimilarityScorer;
    }

    @Override
    public PromotionPlan buildPromotionPlan(String sourceEnvironmentId, String targetEnvironmentId) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}

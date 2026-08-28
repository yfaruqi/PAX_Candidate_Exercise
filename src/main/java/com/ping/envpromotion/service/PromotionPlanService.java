package com.ping.envpromotion.service;

import com.ping.envpromotion.model.PromotionPlan;

public interface PromotionPlanService {

    /**
     * Builds a plan of ordered operations that, when applied to the target environment,
     * will make its configuration identical to the source environment.
     *
     * <p>Variable references ({@code ${variableName}}) in source entity fields are resolved
     * with the target environment's variables before comparison, so that environment-specific
     * values do not generate spurious UPDATE operations.
     *
     * <p>Each UPDATE operation carries a similarity score reflecting how closely the source
     * and target entities match, weighted by attribute importance.
     *
     * @param sourceEnvironmentId the environment to promote from
     * @param targetEnvironmentId the environment to promote into
     * @return an ordered promotion plan
     * @throws IllegalArgumentException if either environment does not exist
     */
    PromotionPlan buildPromotionPlan(String sourceEnvironmentId, String targetEnvironmentId);
}

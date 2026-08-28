package com.ping.envpromotion.model;

import java.util.List;

public class PromotionPlan {

    private String sourceEnvironmentId;
    private String targetEnvironmentId;
    private List<PromotionOperation> operations;

    public PromotionPlan() {}

    public PromotionPlan(String sourceEnvironmentId, String targetEnvironmentId, List<PromotionOperation> operations) {
        this.sourceEnvironmentId = sourceEnvironmentId;
        this.targetEnvironmentId = targetEnvironmentId;
        this.operations = operations;
    }

    public String getSourceEnvironmentId() { return sourceEnvironmentId; }
    public void setSourceEnvironmentId(String sourceEnvironmentId) { this.sourceEnvironmentId = sourceEnvironmentId; }

    public String getTargetEnvironmentId() { return targetEnvironmentId; }
    public void setTargetEnvironmentId(String targetEnvironmentId) { this.targetEnvironmentId = targetEnvironmentId; }

    public List<PromotionOperation> getOperations() { return operations; }
    public void setOperations(List<PromotionOperation> operations) { this.operations = operations; }
}

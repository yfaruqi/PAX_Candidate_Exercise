package com.ping.envpromotion.model;

public class PromotionRequest {

    private String sourceEnvironmentId;
    private String targetEnvironmentId;

    public String getSourceEnvironmentId() { return sourceEnvironmentId; }
    public void setSourceEnvironmentId(String sourceEnvironmentId) { this.sourceEnvironmentId = sourceEnvironmentId; }

    public String getTargetEnvironmentId() { return targetEnvironmentId; }
    public void setTargetEnvironmentId(String targetEnvironmentId) { this.targetEnvironmentId = targetEnvironmentId; }
}

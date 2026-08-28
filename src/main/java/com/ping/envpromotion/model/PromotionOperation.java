package com.ping.envpromotion.model;

public class PromotionOperation {

    private OperationType operationType;
    private EntityType entityType;
    private String entityId;
    private Object payload;
    private Double similarityScore;

    public PromotionOperation() {}

    public PromotionOperation(OperationType operationType, EntityType entityType, String entityId, Object payload) {
        this.operationType = operationType;
        this.entityType = entityType;
        this.entityId = entityId;
        this.payload = payload;
    }

    public OperationType getOperationType() { return operationType; }
    public void setOperationType(OperationType operationType) { this.operationType = operationType; }

    public EntityType getEntityType() { return entityType; }
    public void setEntityType(EntityType entityType) { this.entityType = entityType; }

    public String getEntityId() { return entityId; }
    public void setEntityId(String entityId) { this.entityId = entityId; }

    public Object getPayload() { return payload; }
    public void setPayload(Object payload) { this.payload = payload; }

    public Double getSimilarityScore() { return similarityScore; }
    public void setSimilarityScore(Double similarityScore) { this.similarityScore = similarityScore; }

    @Override
    public String toString() {
        return "PromotionOperation{operationType=" + operationType + ", entityType=" + entityType
                + ", entityId='" + entityId + "', similarityScore=" + similarityScore + "}";
    }
}

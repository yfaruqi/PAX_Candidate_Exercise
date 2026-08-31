package com.ping.envpromotion.service;

import com.ping.envpromotion.model.Application;
import com.ping.envpromotion.model.AuthenticationPolicy;
import com.ping.envpromotion.model.Connection;
import com.ping.envpromotion.model.EntityType;
import com.ping.envpromotion.model.Flow;
import com.ping.envpromotion.model.OperationType;
import com.ping.envpromotion.model.PromotionOperation;
import com.ping.envpromotion.model.PromotionPlan;
import com.ping.envpromotion.model.Snapshot;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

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
        Snapshot source = snapshotService.snapshot(sourceEnvironmentId);
        Snapshot target = snapshotService.snapshot(targetEnvironmentId);
        List<PromotionOperation> operations = new ArrayList<>();

        // Creates and updates must establish independent entities before dependents.
        addCreatesAndUpdates(source.getApplications(), target.getApplications(), target.getVariables(),
                EntityType.APPLICATION, Application::getId,
                variableSubstitutionService::resolve, entitySimilarityScorer::score, operations);
        addCreatesAndUpdates(source.getConnections(), target.getConnections(), target.getVariables(),
                EntityType.CONNECTION, Connection::getId,
                variableSubstitutionService::resolve, entitySimilarityScorer::score, operations);
        addCreatesAndUpdates(source.getAuthenticationPolicies(), target.getAuthenticationPolicies(), target.getVariables(),
                EntityType.AUTHENTICATION_POLICY, AuthenticationPolicy::getId,
                variableSubstitutionService::resolve, entitySimilarityScorer::score, operations);
        addCreatesAndUpdates(source.getFlows(), target.getFlows(), target.getVariables(),
                EntityType.FLOW, Flow::getId,
                variableSubstitutionService::resolve, entitySimilarityScorer::score, operations);

        // Deletes reverse the dependency order so references are removed first.
        addDeletes(source.getAuthenticationPolicies(), target.getAuthenticationPolicies(),
                EntityType.AUTHENTICATION_POLICY, AuthenticationPolicy::getId, operations);
        addDeletes(source.getFlows(), target.getFlows(), EntityType.FLOW, Flow::getId, operations);
        addDeletes(source.getApplications(), target.getApplications(),
                EntityType.APPLICATION, Application::getId, operations);
        addDeletes(source.getConnections(), target.getConnections(),
                EntityType.CONNECTION, Connection::getId, operations);

        return new PromotionPlan(sourceEnvironmentId, targetEnvironmentId, operations);
    }

    private <T> void addCreatesAndUpdates(List<T> sourceEntities, List<T> targetEntities,
                                           Map<String, String> targetVariables, EntityType entityType,
                                           Function<T, String> idExtractor,
                                           BiFunction<T, Map<String, String>, T> resolver,
                                           BiFunction<T, T, Double> similarityScorer,
                                           List<PromotionOperation> operations) {
        Map<String, T> targetsById = entitiesById(targetEntities, idExtractor);

        for (T sourceEntity : sourceEntities) {
            T resolvedSource = resolver.apply(sourceEntity, targetVariables);
            String entityId = idExtractor.apply(resolvedSource);
            T targetEntity = targetsById.get(entityId);

            if (targetEntity == null) {
                operations.add(new PromotionOperation(OperationType.CREATE, entityType, entityId, resolvedSource));
            } else if (!resolvedSource.equals(targetEntity)) {
                PromotionOperation operation = new PromotionOperation(
                        OperationType.UPDATE, entityType, entityId, resolvedSource);
                operation.setSimilarityScore(similarityScorer.apply(resolvedSource, targetEntity));
                operations.add(operation);
            }
        }
    }

    private <T> void addDeletes(List<T> sourceEntities, List<T> targetEntities, EntityType entityType,
                                Function<T, String> idExtractor, List<PromotionOperation> operations) {
        Map<String, T> sourcesById = entitiesById(sourceEntities, idExtractor);

        for (T targetEntity : targetEntities) {
            String entityId = idExtractor.apply(targetEntity);
            if (!sourcesById.containsKey(entityId)) {
                operations.add(new PromotionOperation(OperationType.DELETE, entityType, entityId, null));
            }
        }
    }

    private <T> Map<String, T> entitiesById(List<T> entities, Function<T, String> idExtractor) {
        Map<String, T> entitiesById = new HashMap<>();
        for (T entity : entities) {
            entitiesById.put(idExtractor.apply(entity), entity);
        }
        return entitiesById;
    }
}

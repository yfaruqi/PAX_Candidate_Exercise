package com.ping.envpromotion.service;

import com.ping.envpromotion.model.Application;
import com.ping.envpromotion.model.AuthenticationPolicy;
import com.ping.envpromotion.model.Connection;
import com.ping.envpromotion.model.Flow;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class EntitySimilarityScorerImpl implements EntitySimilarityScorer {

    @Override
    public double score(Application source, Application target) {
        int matchedWeight = 0;
        if (Objects.equals(source.getName(), target.getName())) {
            matchedWeight += 3;
        }
        if (Objects.equals(source.getType(), target.getType())) {
            matchedWeight += 2;
        }
        if (Objects.equals(source.getProtocol(), target.getProtocol())) {
            matchedWeight += 1;
        }
        return matchedWeight / 6.0;
    }

    @Override
    public double score(Connection source, Connection target) {
        int matchedWeight = 0;
        if (Objects.equals(source.getName(), target.getName())) {
            matchedWeight += 3;
        }
        if (Objects.equals(source.getConnectorId(), target.getConnectorId())) {
            matchedWeight += 1;
        }
        return matchedWeight / 4.0;
    }

    @Override
    public double score(AuthenticationPolicy source, AuthenticationPolicy target) {
        int matchedWeight = 0;
        if (Objects.equals(source.getName(), target.getName())) {
            matchedWeight += 3;
        }
        if (Objects.equals(source.getApplicationIds(), target.getApplicationIds())) {
            matchedWeight += 1;
        }
        return matchedWeight / 4.0;
    }

    @Override
    public double score(Flow source, Flow target) {
        int matchedWeight = 0;
        if (Objects.equals(source.getName(), target.getName())) {
            matchedWeight += 3;
        }
        //do explicit deep equals instead
        if (Objects.equals(source.getConnectionIds(), target.getConnectionIds())) {
            matchedWeight += 1;
        }
        return matchedWeight / 4.0;
    }
}

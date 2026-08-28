package com.ping.envpromotion.service;

import com.ping.envpromotion.model.Application;
import com.ping.envpromotion.model.AuthenticationPolicy;
import com.ping.envpromotion.model.Connection;
import com.ping.envpromotion.model.Flow;
import org.springframework.stereotype.Service;

@Service
public class EntitySimilarityScorerImpl implements EntitySimilarityScorer {

    @Override
    public double score(Application source, Application target) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public double score(Connection source, Connection target) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public double score(AuthenticationPolicy source, AuthenticationPolicy target) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public double score(Flow source, Flow target) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}

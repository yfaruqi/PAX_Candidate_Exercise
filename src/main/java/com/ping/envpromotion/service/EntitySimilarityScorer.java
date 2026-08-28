package com.ping.envpromotion.service;

import com.ping.envpromotion.model.Application;
import com.ping.envpromotion.model.AuthenticationPolicy;
import com.ping.envpromotion.model.Connection;
import com.ping.envpromotion.model.Flow;

/**
 * Computes a weighted similarity score between two versions of the same entity.
 *
 * <p>The score is a value in [0.0, 1.0] where 1.0 means all attributes are identical
 * and 0.0 means no attributes match. Scores drive two decisions in the promotion plan:
 * <ol>
 *   <li>They are stored on UPDATE operations so operators can gauge change magnitude.</li>
 *   <li>Attributes with a higher weight (e.g. {@code name}) influence the score more than
 *       lower-weight attributes, reflecting that a name mismatch is a stronger signal of
 *       difference than, say, a protocol change.</li>
 * </ol>
 *
 * <p>Entities are always matched by {@code id} before scoring; the id field itself is
 * excluded from the score calculation.
 */
public interface EntitySimilarityScorer {

    double score(Application source, Application target);

    double score(Connection source, Connection target);

    double score(AuthenticationPolicy source, AuthenticationPolicy target);

    double score(Flow source, Flow target);
}

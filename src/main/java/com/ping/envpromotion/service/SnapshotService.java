package com.ping.envpromotion.service;

import com.ping.envpromotion.model.Snapshot;

public interface SnapshotService {

    /**
     * Captures a snapshot of the current configuration for the given environment.
     *
     * @param environmentId the environment to snapshot
     * @return a snapshot containing all entities and variables for the environment
     * @throws IllegalArgumentException if the environment does not exist
     */
    Snapshot snapshot(String environmentId);
}

package com.ping.envpromotion.repository;

import com.ping.envpromotion.model.Environment;

public interface EnvironmentRepository {

    Environment findById(String environmentId);

    boolean exists(String environmentId);
}

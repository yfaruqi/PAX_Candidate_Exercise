package com.ping.envpromotion.controller;

import com.ping.envpromotion.model.Snapshot;
import com.ping.envpromotion.model.SnapshotRequest;
import com.ping.envpromotion.service.SnapshotService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SnapshotController {

    private static final Logger LOGGER = LoggerFactory.getLogger(SnapshotController.class);

    private final SnapshotService snapshotService;

    public SnapshotController(SnapshotService snapshotService) {
        this.snapshotService = snapshotService;
    }

    @PostMapping("/snapshot")
    public ResponseEntity<Snapshot> snapshot(@RequestBody SnapshotRequest request) {
        LOGGER.info("Snapshotting environment '{}'", request.getEnvironmentId());
        Snapshot snapshot = snapshotService.snapshot(request.getEnvironmentId());
        return ResponseEntity.ok(snapshot);
    }
}

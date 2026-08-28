package com.ping.envpromotion.controller;

import com.ping.envpromotion.model.PromotionPlan;
import com.ping.envpromotion.model.PromotionRequest;
import com.ping.envpromotion.service.PromotionPlanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PromotionController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PromotionController.class);

    private final PromotionPlanService promotionPlanService;

    public PromotionController(PromotionPlanService promotionPlanService) {
        this.promotionPlanService = promotionPlanService;
    }

    @PostMapping("/promote")
    public ResponseEntity<PromotionPlan> promote(@RequestBody PromotionRequest request) {
        LOGGER.info("Building promotion plan from '{}' to '{}'",
                request.getSourceEnvironmentId(), request.getTargetEnvironmentId());
        PromotionPlan plan = promotionPlanService.buildPromotionPlan(
                request.getSourceEnvironmentId(), request.getTargetEnvironmentId());
        return ResponseEntity.ok(plan);
    }
}

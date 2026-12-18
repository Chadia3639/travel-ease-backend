package com.travel_ease.travel_ease.controller;

import com.travel_ease.travel_ease.entity.TripPlan;
import com.travel_ease.travel_ease.service.Services;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TripPlanControllerTest {
    @Test
    void pageBuildsPageableFromRequestParameters() {
        TripPlanController controller = new TripPlanController();
        RecordingTripPlanService service = new RecordingTripPlanService();
        controller.svc = service;

        Page<TripPlan> result = controller.page(0, 5, "departureDate,desc");

        assertEquals(0, service.pageable.getPageNumber());
        assertEquals(5, service.pageable.getPageSize());
        assertEquals(Sort.Direction.DESC, service.pageable.getSort().getOrderFor("departureDate").getDirection());
        assertTrue(result.isEmpty());
    }

    private static class RecordingTripPlanService extends Services.TripPlanService {
        private Pageable pageable;

        @Override
        public Page<TripPlan> findPage(Pageable pageable) {
            this.pageable = pageable;
            return Page.empty(pageable);
        }
    }
}

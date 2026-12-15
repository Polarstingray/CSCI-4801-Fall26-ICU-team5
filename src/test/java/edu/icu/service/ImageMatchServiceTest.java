package edu.icu.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

// Area 3: Image matching and threshold (ImageMatchService)
class ImageMatchServiceTest {

    // Major: SPEC-AO-02-01 flags results below the threshold, not equal to it.
    @Test
    void scoreEqualToThresholdIsAccepted() {
        ImageMatchService service = new ImageMatchService();

        assertTrue(service.isMatchPassed(ImageMatchService.MATCH_THRESHOLD),
                "A score equal to the configured threshold must be accepted (SPEC-AO-02-01).");
    }
}

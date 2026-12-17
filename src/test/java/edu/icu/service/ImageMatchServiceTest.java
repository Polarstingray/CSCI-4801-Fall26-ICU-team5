package edu.icu.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

// Area 3: Image matching and threshold (ImageMatchService)
class ImageMatchServiceTest {

    private final ImageMatchService matchService = new ImageMatchService();

    // Minor: Threshold Boundary Issue (SPEC-AO-02-01)
    // Only results below the threshold are flagged, so a score equal to it passes.
    @Test
    void scoreEqualToThresholdIsAccepted() {
        assertTrue(matchService.isMatchPassed(ImageMatchService.MATCH_THRESHOLD));
    }
}

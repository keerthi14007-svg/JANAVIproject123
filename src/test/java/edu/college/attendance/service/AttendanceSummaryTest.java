package edu.college.attendance.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AttendanceSummaryTest {
    @Test
    void calculatesExactlyHowManyFutureClassesReachTheThreshold() {
        assertEquals(6, AttendanceSummary.calculateClassesNeeded(10, 6, 75));
        assertEquals(2, AttendanceSummary.calculateClassesNeeded(10, 7, 75));
        assertEquals(0, AttendanceSummary.calculateClassesNeeded(10, 8, 75));
    }

    @Test
    void roundsUpAndHandlesNoClasses() {
        assertEquals(1, AttendanceSummary.calculateClassesNeeded(3, 2, 75));
        assertEquals(0, AttendanceSummary.calculateClassesNeeded(0, 0, 75));
    }
}

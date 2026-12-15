package com.nordicftms.app;

import static org.junit.Assert.assertEquals;

import com.ifit.glassos.WorkoutState;
import org.junit.Test;

public class WorkoutControlPolicyTest {
    @Test
    public void pausedResumes() {
        assertEquals(WorkoutControlPolicy.StartAction.RESUME,
                WorkoutControlPolicy.decideStartAction(WorkoutState.WORKOUT_STATE_PAUSED));
    }

    @Test
    public void runningIsIdempotent() {
        assertEquals(WorkoutControlPolicy.StartAction.ALREADY_RUNNING,
                WorkoutControlPolicy.decideStartAction(WorkoutState.WORKOUT_STATE_RUNNING));
    }

    @Test
    public void idleAndResultsStartNewWorkout() {
        assertEquals(WorkoutControlPolicy.StartAction.START_NEW,
                WorkoutControlPolicy.decideStartAction(WorkoutState.WORKOUT_STATE_IDLE));
        assertEquals(WorkoutControlPolicy.StartAction.START_NEW,
                WorkoutControlPolicy.decideStartAction(WorkoutState.WORKOUT_STATE_RESULTS));
    }

    @Test
    public void unknownDmkAndNullFailClosed() {
        assertEquals(WorkoutControlPolicy.StartAction.REJECT,
                WorkoutControlPolicy.decideStartAction(WorkoutState.WORKOUT_STATE_UNKNOWN));
        assertEquals(WorkoutControlPolicy.StartAction.REJECT,
                WorkoutControlPolicy.decideStartAction(WorkoutState.WORKOUT_STATE_DMK));
        assertEquals(WorkoutControlPolicy.StartAction.REJECT,
                WorkoutControlPolicy.decideStartAction(WorkoutState.UNRECOGNIZED));
        assertEquals(WorkoutControlPolicy.StartAction.REJECT,
                WorkoutControlPolicy.decideStartAction(null));
    }

    @Test
    public void parsesStopPauseParameter() {
        assertEquals(WorkoutControlPolicy.StopPauseAction.STOP,
                WorkoutControlPolicy.parseStopPause(new byte[]{0x08, 0x01}));
        assertEquals(WorkoutControlPolicy.StopPauseAction.PAUSE,
                WorkoutControlPolicy.parseStopPause(new byte[]{0x08, 0x02}));
    }

    @Test
    public void rejectsMissingOrInvalidStopPauseParameter() {
        assertEquals(WorkoutControlPolicy.StopPauseAction.INVALID,
                WorkoutControlPolicy.parseStopPause(null));
        assertEquals(WorkoutControlPolicy.StopPauseAction.INVALID,
                WorkoutControlPolicy.parseStopPause(new byte[]{0x08}));
        assertEquals(WorkoutControlPolicy.StopPauseAction.INVALID,
                WorkoutControlPolicy.parseStopPause(new byte[]{0x08, 0x00}));
        assertEquals(WorkoutControlPolicy.StopPauseAction.INVALID,
                WorkoutControlPolicy.parseStopPause(new byte[]{0x08, 0x03}));
        assertEquals(WorkoutControlPolicy.StopPauseAction.INVALID,
                WorkoutControlPolicy.parseStopPause(new byte[]{0x08, 0x01, 0x01}));
    }
}

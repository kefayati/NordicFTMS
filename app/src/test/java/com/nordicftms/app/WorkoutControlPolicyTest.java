package com.nordicftms.app;

import static org.junit.Assert.assertEquals;

import com.ifit.glassos.ConsoleState;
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
    public void safetyKeyRemovedBlocksStart() {
        assertEquals(WorkoutControlPolicy.SafetyKeyCheck.KEY_REMOVED,
                WorkoutControlPolicy.checkSafetyKey(ConsoleState.SAFETY_KEY_REMOVED));
    }

    @Test
    public void operableConsoleStatesAllowStart() {
        for (ConsoleState state : new ConsoleState[]{
                ConsoleState.IDLE, ConsoleState.WORKOUT, ConsoleState.PAUSED,
                ConsoleState.WORKOUT_RESULTS, ConsoleState.WARM_UP,
                ConsoleState.COOL_DOWN, ConsoleState.RESUME}) {
            assertEquals(state.name(), WorkoutControlPolicy.SafetyKeyCheck.ALLOWED,
                    WorkoutControlPolicy.checkSafetyKey(state));
        }
    }

    @Test
    public void unknownAndNotReadyConsoleStatesFailClosed() {
        for (ConsoleState state : new ConsoleState[]{
                ConsoleState.DISCONNECTED, ConsoleState.CONSOLE_STATE_UNKNOWN,
                ConsoleState.LOCKED, ConsoleState.DEMO, ConsoleState.SLEEP,
                ConsoleState.ERROR, ConsoleState.UNRECOGNIZED}) {
            assertEquals(state.name(), WorkoutControlPolicy.SafetyKeyCheck.NOT_READY,
                    WorkoutControlPolicy.checkSafetyKey(state));
        }
        assertEquals(WorkoutControlPolicy.SafetyKeyCheck.NOT_READY,
                WorkoutControlPolicy.checkSafetyKey(null));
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

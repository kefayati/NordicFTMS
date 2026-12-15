package com.nordicftms.app;

import com.ifit.glassos.ConsoleState;
import com.ifit.glassos.WorkoutState;

/**
 * Pure decision logic for remote workout start/stop commands. Contains no Android or gRPC calls
 * so it can be unit-tested directly.
 */
final class WorkoutControlPolicy {
    enum StartAction {
        /** Workout is paused: resume it. */
        RESUME,
        /** No workout is active: start a new one. */
        START_NEW,
        /** Workout is already running: report success without sending anything. */
        ALREADY_RUNNING,
        /** State is unknown or not safe to start from: fail closed. */
        REJECT
    }

    enum SafetyKeyCheck {
        /** Console reports a state that implies the safety key is in place. */
        ALLOWED,
        /** Console explicitly reports the safety key removed. */
        KEY_REMOVED,
        /** Console state unknown or not ready (locked, sleep, error, ...): fail closed. */
        NOT_READY
    }

    enum StopPauseAction {
        STOP,
        PAUSE,
        INVALID
    }

    static final byte STOP_PAUSE_PARAM_STOP = 0x01;
    static final byte STOP_PAUSE_PARAM_PAUSE = 0x02;

    private WorkoutControlPolicy() {
    }

    static StartAction decideStartAction(WorkoutState state) {
        if (state == null) return StartAction.REJECT;
        switch (state) {
            case WORKOUT_STATE_PAUSED:
                return StartAction.RESUME;
            case WORKOUT_STATE_RUNNING:
                return StartAction.ALREADY_RUNNING;
            case WORKOUT_STATE_IDLE:
            case WORKOUT_STATE_RESULTS:
                return StartAction.START_NEW;
            default:
                // UNKNOWN, DMK, UNRECOGNIZED and anything added later.
                return StartAction.REJECT;
        }
    }

    /**
     * Safety-key pre-check for remote Start/Resume, from a freshly read console state.
     * GlassOS exposes no direct "key present" boolean; SAFETY_KEY_REMOVED is the explicit
     * key-absent signal, and states that imply an operable console allow the start.
     * Anything else fails closed. Stop/Pause never consults this check.
     */
    static SafetyKeyCheck checkSafetyKey(ConsoleState state) {
        if (state == null) return SafetyKeyCheck.NOT_READY;
        switch (state) {
            case SAFETY_KEY_REMOVED:
                return SafetyKeyCheck.KEY_REMOVED;
            case IDLE:
            case WORKOUT:
            case PAUSED:
            case WORKOUT_RESULTS:
            case WARM_UP:
            case COOL_DOWN:
            case RESUME:
                return SafetyKeyCheck.ALLOWED;
            default:
                // DISCONNECTED, CONSOLE_STATE_UNKNOWN, LOCKED, DEMO, SLEEP, ERROR,
                // UNRECOGNIZED and anything added later.
                return SafetyKeyCheck.NOT_READY;
        }
    }

    /** Parses an FTMS Stop/Pause control point write ({@code [0x08, param]}). */
    static StopPauseAction parseStopPause(byte[] value) {
        if (value == null || value.length != 2) return StopPauseAction.INVALID;
        if (value[1] == STOP_PAUSE_PARAM_STOP) return StopPauseAction.STOP;
        if (value[1] == STOP_PAUSE_PARAM_PAUSE) return StopPauseAction.PAUSE;
        return StopPauseAction.INVALID;
    }
}

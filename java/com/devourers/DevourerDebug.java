package com.devourers;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Writes a dedicated, human-readable trace of everything the devourers do.
 * The file is created next to the game process working directory as
 * {@code devourers-debug.log}.
 */
public final class DevourerDebug {
    /**
     * Off by default: the gait trace is extremely verbose (a fight used to produce
     * hundreds of megabytes in one session). Enable it when debugging movement:
     * {@code -Ddevourers.debug=true}.
     */
    public static final boolean ENABLED = Boolean.getBoolean("devourers.debug");

    /** Log walking state every N ticks (2 = ten times per second). */
    public static final int WALK_LOG_INTERVAL = 2;

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private static PrintWriter writer;
    private static boolean broken;

    private DevourerDebug() {
    }

    public static synchronized void log(String category, String message) {
        if (!ENABLED || broken) {
            return;
        }
        try {
            if (writer == null) {
                writer = new PrintWriter(new BufferedWriter(new FileWriter("devourers-debug.log", true)), true);
            }
            writer.println("[" + LocalTime.now().format(TIME) + "] [" + category + "] " + message);
        } catch (IOException exception) {
            broken = true;
        }
    }
}

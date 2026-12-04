package org.dynamisengine.worldengine.runtime.subsystem;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.dynamisengine.core.lifecycle.DynamisInitException;
import org.dynamisengine.core.lifecycle.DynamisShutdownException;
import org.dynamisengine.core.lifecycle.DynamisSubsystem;
import org.dynamisengine.core.lifecycle.DynamisTickException;
import org.dynamisengine.core.lifecycle.InitContext;
import org.dynamisengine.core.lifecycle.SubsystemHealth;
import org.dynamisengine.core.lifecycle.SubsystemTelemetry;
import org.dynamisengine.core.lifecycle.TickContext;

/**
 * Coordinates lifecycle and telemetry across registered subsystems.
 *
 * Drives the deterministic lifecycle sequence:
 * {@code initializeAll → startAll → tickAll (per frame) → stopAll → shutdownAll}
 *
 * All operations respect dependency ordering from the registry.
 * Failure policy:
 * <ul>
 *   <li>Init failure: subsystem marked FAULTED, exception propagates → engine FAULTED</li>
 *   <li>Recoverable tick failure: logged, subsystem continues</li>
 *   <li>Non-recoverable tick failure: subsystem marked FAULTED, exception propagates</li>
 *   <li>Shutdown failure: logged, shutdown continues for remaining subsystems</li>
 * </ul>
 */
public final class SubsystemCoordinator {

    private static final System.Logger LOG =
            System.getLogger(SubsystemCoordinator.class.getName());

    private final SubsystemRegistry registry;
    private List<DynamisSubsystem> initOrder;
    private List<DynamisSubsystem> shutdownOrder;

    public SubsystemCoordinator(SubsystemRegistry registry) {
        this.registry = registry;
    }

    /**
     * Initialize all subsystems in dependency order.
     * Throws DynamisInitException if any subsystem fails.
     */
    public void initializeAll(InitContext context) throws DynamisInitException {
        initOrder = registry.ordered();
        shutdownOrder = registry.reverseOrdered();

        for (DynamisSubsystem sub : initOrder) {
            LOG.log(System.Logger.Level.INFO, "Initializing subsystem: {0}", sub.subsystemName());
            sub.initialize(context);
        }
    }

    /**
     * Start all subsystems (after initialization) in dependency order.
     */
    public void startAll() throws DynamisInitException {
        for (DynamisSubsystem sub : initOrder) {
            LOG.log(System.Logger.Level.DEBUG, "Starting subsystem: {0}", sub.subsystemName());
            sub.start();
        }
    }

    // Per-system timing — reused across frames to avoid allocation
    private final Map<String, Double> lastSystemTimings = new LinkedHashMap<>();
    private double lastFrameTotalMs;
    private String lastDominantSystem = "";
    private double lastDominantTimeMs;

    /**
     * Tick all subsystems in dependency order with per-system timing capture.
     * Recoverable exceptions are logged; non-recoverable propagate.
     */
    public void tickAll(TickContext context) throws DynamisTickException {
        lastSystemTimings.clear();
        double frameTotal = 0;
        double maxTime = 0;
        String dominant = "";

        for (DynamisSubsystem sub : initOrder) {
            long sysStart = System.nanoTime();
            try {
                sub.tick(context);
            } catch (DynamisTickException e) {
                if (e.isRecoverable()) {
                    LOG.log(System.Logger.Level.WARNING,
                            "Recoverable tick error in {0}: {1}", sub.subsystemName(), e.getMessage());
                } else {
                    throw e;
                }
            } finally {
                double sysMs = (System.nanoTime() - sysStart) / 1_000_000.0;
                lastSystemTimings.put(sub.subsystemName(), sysMs);
                frameTotal += sysMs;
                if (sysMs > maxTime) {
                    maxTime = sysMs;
                    dominant = sub.subsystemName();
                }
            }
        }

        lastFrameTotalMs = frameTotal;
        lastDominantSystem = dominant;
        lastDominantTimeMs = maxTime;
    }

    /**
     * Per-system timing from the most recent tick.
     * Keys are system names, values are execution time in ms.
     */
    public Map<String, Double> lastSystemTimings() {
        return Collections.unmodifiableMap(lastSystemTimings);
    }

    /** Total ECS frame time in ms from the most recent tick. */
    public double lastFrameTotalMs() { return lastFrameTotalMs; }

    /** Name of the dominant (slowest) system from the most recent tick. */
    public String lastDominantSystem() { return lastDominantSystem; }

    /** Execution time of the dominant system in ms. */
    public double lastDominantTimeMs() { return lastDominantTimeMs; }

    /** Number of systems that executed in the most recent tick. */
    public int systemCount() { return initOrder.size(); }

    /**
     * Stop all subsystems in reverse dependency order.
     * Errors are logged but don't prevent other subsystems from stopping.
     */
    public void stopAll() {
        for (DynamisSubsystem sub : shutdownOrder) {
            try {
                LOG.log(System.Logger.Level.DEBUG, "Stopping subsystem: {0}", sub.subsystemName());
                sub.stop();
            } catch (DynamisShutdownException e) {
                LOG.log(System.Logger.Level.WARNING,
                        "Error stopping {0}: {1}", sub.subsystemName(), e.getMessage());
            } catch (Throwable t) {
                LOG.log(System.Logger.Level.WARNING,
                        "Unexpected error stopping " + sub.subsystemName() + ": " + t.getMessage(), t);
            }
        }
    }

    /**
     * Shutdown all subsystems in reverse dependency order.
     * Errors are logged but don't prevent other subsystems from shutting down.
     */
    public void shutdownAll() {
        for (DynamisSubsystem sub : shutdownOrder) {
            try {
                LOG.log(System.Logger.Level.DEBUG, "Shutting down subsystem: {0}", sub.subsystemName());
                sub.shutdown();
            } catch (DynamisShutdownException e) {
                LOG.log(System.Logger.Level.WARNING,
                        "Error shutting down {0}: {1}", sub.subsystemName(), e.getMessage());
            } catch (Throwable t) {
                LOG.log(System.Logger.Level.WARNING,
                        "Unexpected error shutting down " + sub.subsystemName() + ": " + t.getMessage(), t);
            }
        }
    }

    /**
     * Capture health + telemetry from all subsystems.
     * Returns a map suitable for WorldTelemetrySnapshot.
     */
    public Map<String, SubsystemTelemetry> telemetrySnapshot() {
        Map<String, SubsystemTelemetry> result = new LinkedHashMap<>();
        for (DynamisSubsystem sub : initOrder != null ? initOrder : List.<DynamisSubsystem>of()) {
            SubsystemHealth health = sub.health();
            Object detail = sub.captureTelemetry().orElse(null);
            result.put(sub.subsystemName(), SubsystemTelemetry.of(health, detail));
        }
        return result;
    }
}

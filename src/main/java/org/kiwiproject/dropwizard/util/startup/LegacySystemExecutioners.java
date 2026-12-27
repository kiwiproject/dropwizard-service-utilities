package org.kiwiproject.dropwizard.util.startup;

import static org.kiwiproject.base.KiwiPreconditions.requireNotNull;

import lombok.experimental.UtilityClass;
import org.kiwiproject.base.KiwiDeprecated;

/**
 * Adapts the deprecated {@link SystemExecutioner} to the kiwi {@code SystemExecutioner} that replaces it.
 *
 * @deprecated only exists to support the migration to the kiwi type, and will be removed in 6.0.0
 */
@Deprecated(since = "5.4.0", forRemoval = true)
@KiwiDeprecated(since = "5.4.0", removeAt = "6.0.0", reference = "#732")
@SuppressWarnings({ "removal", "java:S1133" })
@UtilityClass
public class LegacySystemExecutioners {

    /**
     * Wraps a deprecated {@link SystemExecutioner} in a kiwi {@code SystemExecutioner}.
     * <p>
     * The exit code given to the returned object is <em>ignored</em>. The wrapped executioner exits
     * using whatever its own {@link ExecutionStrategy} does.
     *
     * @param executioner the executioner to wrap
     * @return a kiwi executioner that delegates to the given one
     */
    public static org.kiwiproject.base.system.SystemExecutioner toKiwi(SystemExecutioner executioner) {
        requireNotNull(executioner, "executioner must not be null");
        return new org.kiwiproject.base.system.SystemExecutioner(exitCode -> executioner.exit());
    }
}

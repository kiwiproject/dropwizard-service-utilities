package org.kiwiproject.dropwizard.util.startup.listener;

import static org.kiwiproject.base.KiwiPreconditions.requireNotNull;

import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.util.component.LifeCycle;
import org.kiwiproject.base.KiwiDeprecated;
import org.kiwiproject.base.system.SystemExecutioner;
import org.kiwiproject.dropwizard.util.startup.LegacySystemExecutioners;

/**
 * A Jetty {@link LifeCycle.Listener} that shuts down the system in the case of
 * a lifecycle failure.
 */
@Slf4j
public class StartupJettyLifeCycleListener implements LifeCycle.Listener {

    private final SystemExecutioner executioner;

    /**
     * Creates a new listener.
     *
     * @param executioner the executioner used to exit the JVM
     * @deprecated use {@link #StartupJettyLifeCycleListener(SystemExecutioner)} with the kiwi type
     */
    @Deprecated(since = "5.4.0", forRemoval = true)
    @KiwiDeprecated(since = "5.4.0", removeAt = "6.0.0", replacedBy = "StartupJettyLifeCycleListener(org.kiwiproject.base.system.SystemExecutioner)", reference = "#732")
    @SuppressWarnings({ "removal", "java:S1133" })
    public StartupJettyLifeCycleListener(org.kiwiproject.dropwizard.util.startup.SystemExecutioner executioner) {
        this(LegacySystemExecutioners.toKiwi(executioner));
    }

    /**
     * Creates a new listener.
     *
     * @param executioner the executioner used to exit the JVM
     */
    public StartupJettyLifeCycleListener(SystemExecutioner executioner) {
        this.executioner = requireNotNull(executioner);
    }

    @Override
    public void lifeCycleFailure(LifeCycle event, Throwable cause) {
        LOG.error("Jetty LifeCycleFailure with event [{}]. Exiting the JVM!", event, cause);
        executioner.exit(1);
    }
}

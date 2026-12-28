package org.kiwiproject.dropwizard.util.startup.listener;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.kiwiproject.base.system.SystemExecutioner;

@DisplayName("StartupJettyLifeCycleListener")
class StartupJettyLifeCycleListenerTest {

    @Test
    @SuppressWarnings("removal")  // tests the deprecated API until it is removed
    void testLifeCycleFailure() {
        var executioner = mock(org.kiwiproject.dropwizard.util.startup.SystemExecutioner.class);
        var listener = new StartupJettyLifeCycleListener(executioner);

        listener.lifeCycleFailure(null, new Exception("ARGHHH!"));
        verify(executioner).exit();
    }

    @Test
    void shouldExitWithCodeOne_UsingKiwiExecutioner() {
        var executioner = mock(SystemExecutioner.class);
        var listener = new StartupJettyLifeCycleListener(executioner);

        listener.lifeCycleFailure(null, new Exception("ARGHHH!"));
        verify(executioner).exit(1);
    }
}

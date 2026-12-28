package org.kiwiproject.dropwizard.util.bundle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import io.dropwizard.testing.ConfigOverride;
import io.dropwizard.testing.junit5.DropwizardAppExtension;
import io.dropwizard.testing.junit5.DropwizardExtensionsSupport;
import io.dropwizard.util.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kiwiproject.curator.config.CuratorConfig;
import org.kiwiproject.dropwizard.util.startup.PortAssigner;
import org.kiwiproject.dropwizard.util.startup.StartupLockInfo;
import org.kiwiproject.dropwizard.util.startup.SystemExecutioner;
import org.mockito.ArgumentCaptor;

import java.net.InetAddress;
import java.net.UnknownHostException;

@DisplayName("StartupLockBundle")
@ExtendWith(DropwizardExtensionsSupport.class)
class StartupLockBundleTest {

    static final DropwizardAppExtension<MyStartupLockConfig> APP =
            new DropwizardAppExtension<>(MyStartupLockApp.class, null /* no config file */, ConfigOverride.randomPorts());

    @Test
    void shouldLockAndUnlock() throws UnknownHostException {
        var application = (MyStartupLockApp) APP.getApplication();
        var startupLockerMock = application.getStartupLocker();

        var expectedLockPath = "/kiwi/service/startup-locks/" + InetAddress.getLocalHost().getHostAddress();

        var inOrder = inOrder(startupLockerMock);

        inOrder.verify(startupLockerMock).acquireStartupLock(
            eq(expectedLockPath),
            eq(Duration.minutes(1)),
            eq(PortAssigner.PortAssignment.DYNAMIC),
            any(CuratorConfig.class),
            same(APP.getEnvironment())
        );

        var startupLockInfoCaptor1 = ArgumentCaptor.forClass(StartupLockInfo.class);
        inOrder.verify(startupLockerMock)
                .addFallbackJettyStartupLifeCycleListener(startupLockInfoCaptor1.capture(), same(APP.getEnvironment()));

        var startupLockInfoCaptor2 = ArgumentCaptor.forClass(StartupLockInfo.class);
        inOrder.verify(startupLockerMock)
                .releaseStartupLockIfPresent(startupLockInfoCaptor2.capture());

        assertThat(startupLockInfoCaptor1.getValue())
                .describedAs("same StartupLockInfo should be used in fallback listenr and release")
                .isSameAs(startupLockInfoCaptor2.getValue());

        verifyNoMoreInteractions(startupLockerMock);
    }

    @Test
    void shouldBuildStartupLocker() {
        var startupLockBundle = new StartupLockBundle<MyStartupLockConfig>() {
            @Override
            public StartupLockConfiguration getStartupLockConfiguration(MyStartupLockConfig configuration) {
                return StartupLockConfiguration.builder()
                        .useDynamicPorts(configuration.isUseDynamicPorts())
                        .zkStartupLockPath(configuration.getZkStartupLockPath())
                        .build();
            }
        };

        var startupLocker = startupLockBundle.buildStartupLocker();
        assertThat(startupLocker).isNotNull();
    }

    @Test
    @SuppressWarnings("removal")  // tests the deprecated API until it is removed
    void shouldProvideDefaultSystemExecutioner() {
        var startupLockBundle = new StartupLockBundle<MyStartupLockConfig>() {
            @Override
            public StartupLockConfiguration getStartupLockConfiguration(MyStartupLockConfig configuration) {
                return StartupLockConfiguration.builder()
                        .useDynamicPorts(configuration.isUseDynamicPorts())
                        .zkStartupLockPath(configuration.getZkStartupLockPath())
                        .build();
            }
        };

        assertThat(startupLockBundle.getExecutioner())
                .isInstanceOf(SystemExecutioner.class)
                .extracting(SystemExecutioner::getExecutionStrategy)
                .isInstanceOf(org.kiwiproject.dropwizard.util.startup.ExecutionStrategies.SystemExitExecutionStrategy.class);
    }

    @Test
    @SuppressWarnings("removal")  // tests the deprecated API until it is removed
    void shouldUseOverriddenDeprecatedExecutioner() {
        var executioner = mock(SystemExecutioner.class);
        var bundle = new TestStartupLockBundle() {
            @Override
            public SystemExecutioner getExecutioner() {
                return executioner;
            }
        };

        bundle.getSystemExecutioner().exit(1);

        verify(executioner).exit();
    }

    @Test
    void shouldPreferOverriddenSystemExecutioner() {
        var executioner = mock(org.kiwiproject.base.system.SystemExecutioner.class);
        var bundle = new TestStartupLockBundle() {
            @Override
            public org.kiwiproject.base.system.SystemExecutioner getSystemExecutioner() {
                return executioner;
            }
        };

        var startupLocker = bundle.buildStartupLocker();

        assertThat(startupLocker)
                .extracting("executioner")
                .isSameAs(executioner);
    }

    @Test
    void shouldProvideDefaultKiwiSystemExecutioner() {
        var bundle = new TestStartupLockBundle();

        assertThat(bundle.getSystemExecutioner()).isNotNull();
    }

    @Test
    @SuppressWarnings("removal")  // tests the deprecated API until it is removed
    void shouldProvideDefaultKiwiSystemExecutioner_WhenDeprecatedExecutionerIsNull() {
        var bundle = new TestStartupLockBundle() {
            @Override
            public SystemExecutioner getExecutioner() {
                return null;
            }
        };

        assertThat(bundle.getSystemExecutioner()).isNotNull();
    }

    private static class TestStartupLockBundle extends StartupLockBundle<MyStartupLockConfig> {
        @Override
        public StartupLockConfiguration getStartupLockConfiguration(MyStartupLockConfig configuration) {
            return StartupLockConfiguration.builder().build();
        }
    }
}

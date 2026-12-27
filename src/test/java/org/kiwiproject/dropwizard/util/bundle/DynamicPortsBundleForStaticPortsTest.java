package org.kiwiproject.dropwizard.util.bundle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import io.dropwizard.core.server.DefaultServerFactory;
import io.dropwizard.jetty.ConnectorFactory;
import io.dropwizard.jetty.HttpConnectorFactory;
import io.dropwizard.testing.junit5.DropwizardAppExtension;
import io.dropwizard.testing.junit5.DropwizardExtensionsSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.ServerSocket;

@DisplayName("DynamicPortsBundle (when using static ports)")
@ExtendWith(DropwizardExtensionsSupport.class)
class DynamicPortsBundleForStaticPortsTest {

    private static final int APPLICATION_PORT;
    private static final int ADMIN_PORT;

    static {
        // Both sockets are open at the same time, so the two ports are different
        try (var applicationSocket = new ServerSocket(0); var adminSocket = new ServerSocket(0)) {
            APPLICATION_PORT = applicationSocket.getLocalPort();
            ADMIN_PORT = adminSocket.getLocalPort();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static final DropwizardAppExtension<MyDynamicPortsConfig> APP = new DropwizardAppExtension<>(
        MyDynamicPortsApp.class,
        newStaticPortsConfig());

    private static MyDynamicPortsConfig newStaticPortsConfig() {
        var config = new MyDynamicPortsConfig().withUseDynamicPorts(false);
        var serverFactory = (DefaultServerFactory) config.getServerFactory();
        setPort(serverFactory.getApplicationConnectors().get(0), APPLICATION_PORT);
        setPort(serverFactory.getAdminConnectors().get(0), ADMIN_PORT);
        return config;
    }

    private static void setPort(ConnectorFactory connectorFactory, int port) {
        ((HttpConnectorFactory) connectorFactory).setPort(port);
    }

    @Test
    void shouldUseStaticPorts() {
        assertAll(
            () -> assertThat(APP.getLocalPort()).isEqualTo(APPLICATION_PORT),
            () -> assertThat(APP.getAdminPort()).isEqualTo(ADMIN_PORT)
        );
    }
}

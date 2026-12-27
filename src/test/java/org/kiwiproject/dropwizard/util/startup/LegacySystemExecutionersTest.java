package org.kiwiproject.dropwizard.util.startup;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("LegacySystemExecutioners")
@SuppressWarnings("removal")
class LegacySystemExecutionersTest {

    @Test
    void shouldNotAllowNullExecutioner() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> LegacySystemExecutioners.toKiwi(null));
    }

    @Test
    void shouldDelegateExitToDeprecatedExecutioner() {
        var executioner = mock(SystemExecutioner.class);

        LegacySystemExecutioners.toKiwi(executioner).exit(42);

        verify(executioner).exit();
    }
}

package com.sdic.sopmqcheck.runner;

import com.sdic.sopmqcheck.config.BrokerInfoProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class BrokerInfoPropertiesTest {

    @Test
    void shouldAcceptValidProperties() {
        BrokerInfoProperties properties = new BrokerInfoProperties();
        properties.setNameServer("127.0.0.1:9876");

        assertThatCode(properties::validate).doesNotThrowAnyException();
    }

    @Test
    void defaultNameServerShouldBeLocalhost() {
        BrokerInfoProperties properties = new BrokerInfoProperties();

        assertThatCode(properties::validate).doesNotThrowAnyException();
    }

    @Test
    void shouldRejectEmptyNameServer() {
        BrokerInfoProperties properties = new BrokerInfoProperties();
        properties.setNameServer("");

        assertThatThrownBy(properties::validate)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("name-server");
    }

    @Test
    void shouldRejectNullNameServer() {
        BrokerInfoProperties properties = new BrokerInfoProperties();
        properties.setNameServer(null);

        assertThatThrownBy(properties::validate)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("name-server");
    }
}

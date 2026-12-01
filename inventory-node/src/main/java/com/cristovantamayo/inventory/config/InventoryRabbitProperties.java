package com.cristovantamayo.inventory.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "rabbitmq")
public class InventoryRabbitProperties {

    private QueueProperties queue = new QueueProperties();
    private ExchangeProperties exchange = new ExchangeProperties();
    private RoutingProperties routing = new RoutingProperties();

    @Getter
    @Setter
    public static class QueueProperties {
        private String name;
    }
    @Getter
    @Setter
    public static class ExchangeProperties {
        private String name;
    }
    @Getter
    @Setter
    public static class RoutingProperties {
        private String key;
    }
}

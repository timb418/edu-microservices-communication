package com.example.ecommerce.gateway.config;

import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * Static service registry — no Eureka/Consul needed.
 *
 * Registers fixed addresses for each service so Spring Cloud LoadBalancer
 * can resolve lb://service-name URIs in the gateway routes.
 *
 * NOTE: order-service traffic goes to Nginx (:8090), which distributes to
 * the two order-service instances (8081/8082). This is where Task 6 matters.
 */
@Configuration
public class ServiceInstanceConfig {

    @Bean
    public ServiceInstanceListSupplier orderServiceInstanceSupplier() {
        return fixedSupplier("order-service",
                instance("order-service", "localhost", 8090));  // Nginx in front of 2 instances
    }

    @Bean
    public ServiceInstanceListSupplier inventoryServiceInstanceSupplier() {
        return fixedSupplier("inventory-service",
                instance("inventory-service", "localhost", 8083));
    }

    @Bean
    public ServiceInstanceListSupplier paymentServiceInstanceSupplier() {
        return fixedSupplier("payment-service",
                instance("payment-service", "localhost", 8084));
    }

    @Bean
    public ServiceInstanceListSupplier userServiceInstanceSupplier() {
        return fixedSupplier("user-service",
                instance("user-service", "localhost", 8086));
    }

    // -------------------------------------------------------------------------

    private static ServiceInstance instance(String serviceId, String host, int port) {
        return new DefaultServiceInstance(serviceId + "-1", serviceId, host, port, false);
    }

    private static ServiceInstanceListSupplier fixedSupplier(String serviceId,
                                                              ServiceInstance... instances) {
        return new ServiceInstanceListSupplier() {
            @Override
            public String getServiceId() {
                return serviceId;
            }

            @Override
            public Flux<List<ServiceInstance>> get() {
                return Flux.just(List.of(instances));
            }
        };
    }
}

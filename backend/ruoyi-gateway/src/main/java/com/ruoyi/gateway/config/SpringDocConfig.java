package com.ruoyi.gateway.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.gateway.config.properties.IgnoreWhiteProperties;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springdoc.core.properties.AbstractSwaggerUiConfigProperties;
import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.discovery.event.HeartbeatEvent;
import org.springframework.cloud.gateway.event.RefreshRoutesEvent;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionWriter;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(value = "springdoc.api-docs.enabled", matchIfMissing = true)
public class SpringDocConfig implements InitializingBean
{
    private static final Logger log = LoggerFactory.getLogger(SpringDocConfig.class);

    @Autowired
    private SwaggerUiConfigProperties swaggerUiConfigProperties;

    @Autowired
    private DiscoveryClient discoveryClient;

    @Autowired(required = false)
    private RouteDefinitionWriter routeDefinitionWriter;

    @Autowired
    private IgnoreWhiteProperties ignoreWhiteProperties;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final WebClient webClient = WebClient.builder().build();

    private volatile boolean swaggerUrlsSet = false;
    private final Set<String> registeredServices = ConcurrentHashMap.newKeySet();

    private static final Set<String> SKIP_SERVICES = Set.of("ruoyi-gateway", "ruoyi-file", "ruoyi-monitor");

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
            .components(new Components()
                .addSecuritySchemes("bearerAuth", new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")));
    }

    @Override
    public void afterPropertiesSet()
    {
        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "swagger-urls-refresher");
            t.setDaemon(true);
            return t;
        });
        executor.schedule(this::refreshSwaggerUrls, 15, TimeUnit.SECONDS);
        executor.schedule(this::refreshSwaggerUrls, 30, TimeUnit.SECONDS);
        executor.schedule(this::refreshSwaggerUrls, 60, TimeUnit.SECONDS);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady()
    {
        refreshSwaggerUrls();
    }

    @EventListener
    public void onHeartbeat(HeartbeatEvent event)
    {
        if (!swaggerUrlsSet || hasUnregisteredApiServices()) {
            refreshSwaggerUrls();
        }
    }

    private boolean hasUnregisteredApiServices()
    {
        return discoveryClient.getServices().stream()
            .filter(serviceId -> !SKIP_SERVICES.contains(serviceId))
            .filter(serviceId -> !registeredServices.contains(serviceId))
            .anyMatch(serviceId -> !discoveryClient.getInstances(serviceId).isEmpty());
    }

    private synchronized void refreshSwaggerUrls()
    {
        try {
            Set<AbstractSwaggerUiConfigProperties.SwaggerUrl> swaggerUrlSet = discoveryClient.getServices()
                .stream()
                .flatMap(serviceId -> discoveryClient.getInstances(serviceId).stream())
                .filter(instance -> !StringUtils.equalsAnyIgnoreCase(instance.getServiceId(), SKIP_SERVICES.toArray(new String[0])))
                .map(instance -> {
                    AbstractSwaggerUiConfigProperties.SwaggerUrl swaggerUrl = new AbstractSwaggerUiConfigProperties.SwaggerUrl();
                    swaggerUrl.setName(instance.getServiceId());
                    swaggerUrl.setUrl(String.format("/%s/v3/api-docs", instance.getServiceId()));
                    return swaggerUrl;
                })
                .collect(Collectors.toSet());

            if (!swaggerUrlSet.isEmpty())
            {
                swaggerUiConfigProperties.setUrls(swaggerUrlSet);
                swaggerUrlsSet = true;
                log.info("Swagger聚合URL已刷新: {}", swaggerUrlSet.stream().map(u -> u.getName()).collect(Collectors.joining(", ")));
            }

            // register routes for services not yet processed
            List<String> unregistered = discoveryClient.getServices().stream()
                .filter(s -> !registeredServices.contains(s) && !SKIP_SERVICES.contains(s))
                .collect(Collectors.toList());
            if (!unregistered.isEmpty()) {
                registerApiRoutes(unregistered);
            }
        } catch (Exception e) {
            log.warn("刷新Swagger聚合URL失败: {}", e.getMessage());
        }
    }

    private void registerApiRoutes(List<String> services)
    {
        if (routeDefinitionWriter == null) {
            log.warn("RouteDefinitionWriter not available, skipping API route registration");
            return;
        }

        Set<String> registered = new HashSet<>();

        for (String serviceId : services) {
            List<ServiceInstance> instances = discoveryClient.getInstances(serviceId);
            if (instances.isEmpty()) continue;

            ServiceInstance instance = instances.get(0);
            String specUrl = String.format("http://%s:%d/v3/api-docs", instance.getHost(), instance.getPort());

            try {
                String specJson = webClient.get()
                    .uri(specUrl)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block(java.time.Duration.ofSeconds(5));

                if (specJson == null) continue;

                JsonNode root = objectMapper.readTree(specJson);
                JsonNode pathsNode = root.get("paths");
                if (pathsNode == null) continue;

                List<String> pathNames = new ArrayList<>();
                pathsNode.fieldNames().forEachRemaining(pathNames::add);
                pathNames.sort(Comparator.comparingInt(String::length));

                for (String path : pathNames) {
                    registerRoute(serviceId, path);
                }

                registered.add(serviceId);
                log.info("已注册 {} 个路由 -> 服务 {}", pathNames.size(), serviceId);
            } catch (Exception e) {
                log.warn("注册服务 {} API路由失败: {}", serviceId, e.getMessage());
            }
        }

        if (!registered.isEmpty()) {
            registeredServices.addAll(registered);
            eventPublisher.publishEvent(new RefreshRoutesEvent(this));
            log.info("路由刷新事件已发送");
        }
    }

    private void registerRoute(String serviceId, String path)
    {
        String routeId = serviceId + "-direct-" + path.replace("/", "_").replace("{", "").replace("}", "");
        if (routeId.endsWith("_")) routeId = routeId.substring(0, routeId.length() - 1);

        RouteDefinition route = new RouteDefinition();
        route.setId(routeId);
        route.setOrder(-1);
        route.setUri(URI.create("lb://" + serviceId));

        org.springframework.cloud.gateway.handler.predicate.PredicateDefinition predicate =
            new org.springframework.cloud.gateway.handler.predicate.PredicateDefinition();
        predicate.setName("Path");

        // convert {id} style path params to * (single segment)
        String pathPattern = path.replaceAll("\\{[^}]+\\}", "*");
        predicate.addArg("pattern", pathPattern);

        route.setPredicates(List.of(predicate));
        routeDefinitionWriter.save(Mono.just(route)).subscribe();
    }
}

package com.ruoyi.cook.operation.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Prints a safe OSS configuration summary without exposing credentials.
 */
@Component
public class CookMediaConfigLogger implements ApplicationRunner
{
    private static final Logger log = LoggerFactory.getLogger(CookMediaConfigLogger.class);

    private final CookMediaProperties mediaProperties;

    public CookMediaConfigLogger(CookMediaProperties mediaProperties)
    {
        this.mediaProperties = mediaProperties;
    }

    @Override
    public void run(ApplicationArguments args)
    {
        log.info("Cook OSS media config loaded: endpoint={}, bucket={}, accessKeyId={}, accessKeySecret={}, stsRoleArn={}, publicBaseUrl={}",
                hasText(mediaProperties.getEndpoint()),
                hasText(mediaProperties.getBucket()),
                hasText(mediaProperties.getAccessKeyId()),
                hasText(mediaProperties.getAccessKeySecret()),
                hasText(mediaProperties.getStsRoleArn()),
                hasText(mediaProperties.getPublicBaseUrl()));
    }

    private boolean hasText(String value)
    {
        return StringUtils.hasText(value);
    }
}

package com.easylive.common.entity.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AppConfig {

    @Value("${es.index.video.name:easylive_video}")
    private String esIndexVideoName;

    @Value("${es.host.port:127.0.0.1:9200}")
    private String esHostPort;

    public String getEsIndexVideoName() {
        return esIndexVideoName;
    }

    public String getEsHostPort() {
        return esHostPort;
    }
}

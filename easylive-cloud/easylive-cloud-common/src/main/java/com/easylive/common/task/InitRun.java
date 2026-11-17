package com.easylive.common.task;

import com.easylive.common.component.EsSearchComponent;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

@Component
public class InitRun {
    @Resource
    private EsSearchComponent esSearchComponent;

    @PostConstruct
    public void initEsIndex() {
        esSearchComponent.initIndex();
    }
}

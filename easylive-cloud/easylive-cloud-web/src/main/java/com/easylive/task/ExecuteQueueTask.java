package com.easylive.task;

import com.easylive.component.RedisComponent;
import com.easylive.entity.dto.VideoPlayInfoDto;
import com.easylive.service.VideoInfoService;
import com.easylive.service.VideoPlayHistoryService;
import com.easylive.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 队列消费任务：启动时开一个线程，持续消费视频播放队列（播放量、播放历史）
 */
@Slf4j
@Component
public class ExecuteQueueTask {

    /**
     * 没有任务时的等待时间（毫秒）
     */
    private static final long WAIT_MILLISECOND = 1500L;

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private VideoInfoService videoInfoService;

    @Resource
    private VideoPlayHistoryService videoPlayHistoryService;

    @PostConstruct
    public void consumeVideoPlayQueue() {
        ExecutorService executorService = Executors.newFixedThreadPool(1);
        executorService.execute(() -> {
            while (true) {
                VideoPlayInfoDto videoPlayInfoDto = null;
                try {
                    // 从播放队列取一条任务（rpop，同一任务只会被一个线程拿到）
                    videoPlayInfoDto = redisComponent.getVideoPlayFromQueue();
                    if (videoPlayInfoDto == null) {
                        if (!sleep()) {
                            return;
                        }
                        continue;
                    }
                    // 1、数据库层面 x=x+1 更新播放量（限制视频ID，正式表还没有该视频时更新0行，不影响后续处理）
                    videoInfoService.updatePlayCount(videoPlayInfoDto.getVideoId());
                    // 2、登录用户保存播放历史（用户ID、视频ID、分P索引），上次播放时间为当前时间
                    if (!StringTools.isEmpty(videoPlayInfoDto.getUserId())) {
                        videoPlayHistoryService.saveHistory(videoPlayInfoDto.getUserId(), videoPlayInfoDto.getVideoId(),
                                videoPlayInfoDto.getPartIndex());
                    }
                } catch (Exception e) {
                    // 单条任务异常不影响轮询线程
                    log.error("处理视频播放信息失败，videoPlayInfoDto:{}", videoPlayInfoDto, e);
                    if (!sleep()) {
                        return;
                    }
                }
            }
        });
    }

    /**
     * 在线人数过期设备清理任务：启动时开一个线程，每1500毫秒清理一次
     * 最近被播放过的分P中最后播放时间超过8秒的设备
     */
    @PostConstruct
    public void cleanVideoPlayCount() {
        ExecutorService executorService = Executors.newFixedThreadPool(1);
        executorService.execute(() -> {
            while (true) {
                try {
                    Set<String> partIdSet = redisComponent.getVideoPlayPartIdList();
                    for (String partId : partIdSet) {
                        try {
                            // 删除 score 小于 当前时间-8秒 的设备
                            redisComponent.removeExpiredVideoPlayCount(partId);
                        } catch (Exception e) {
                            // 单个分P异常不影响其它分P的清理
                            log.error("清理分P在线人数过期设备失败，partId:{}", partId, e);
                        }
                    }
                } catch (Exception e) {
                    log.error("清理视频在线人数过期设备失败", e);
                }
                if (!sleep()) {
                    return;
                }
            }
        });
    }

    /**
     * 线程等待，被中断时返回 false 以结束轮询
     */
    private boolean sleep() {
        try {
            Thread.sleep(WAIT_MILLISECOND);
            return true;
        } catch (InterruptedException e) {
            log.error("播放队列轮询线程睡眠被中断", e);
            Thread.currentThread().interrupt();
            return false;
        }
    }
}


package com.easylive.task;

import com.easylive.component.TransferFileComponent;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.po.VideoPartInfoPost;
import com.easylive.redis.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 转码队列消费任务：启动时开一个线程，持续轮询转码队列
 */
@Slf4j
@Component
public class ExecuteQueueTask {

    /**
     * 没有任务时的等待时间（毫秒）
     */
    private static final long WAIT_MILLISECOND = 1500L;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private TransferFileComponent transferFileComponent;

    @PostConstruct
    public void init() {
        ExecutorService executorService = Executors.newFixedThreadPool(1);
        executorService.execute(() -> {
            while (true) {
                VideoPartInfoPost updateFilePost = null;
                try {
                    // 获取并删除一个转码任务（rpop，同一任务只会被一个线程拿到）
                    updateFilePost = (VideoPartInfoPost) redisUtils.rpop(Constants.REDIS_KEY_VIDEO_PART_TRANSFER_QUEUE);
                    if (updateFilePost == null) {
                        if (!sleep()) {
                            return;
                        }
                        continue;
                    }
                    // 返回 false 说明没有转码好的任务（分片还没上传完成），等一会儿再继续轮询
                    if (!transferFileComponent.transferVideoPart(updateFilePost)) {
                        if (!sleep()) {
                            return;
                        }
                    }
                } catch (Exception e) {
                    // 单个任务异常不影响轮询线程
                    log.error("处理转码任务失败，updateFilePost:{}", updateFilePost, e);
                    if (!sleep()) {
                        return;
                    }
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
            log.error("转码队列轮询线程睡眠被中断", e);
            Thread.currentThread().interrupt();
            return false;
        }
    }
}


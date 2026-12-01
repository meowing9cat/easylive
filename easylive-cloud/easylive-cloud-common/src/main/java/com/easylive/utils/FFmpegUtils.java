package com.easylive.utils;

import com.easylive.entity.constants.Constants;
import com.easylive.entity.config.AppConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.math.BigDecimal;

@Component
public class FFmpegUtils {

    private static final Logger log = LoggerFactory.getLogger(FFmpegUtils.class);

    @Resource
    private AppConfig appConfig;

    /** 启动时解析好的绝对路径 */
    private String ffmpeg;
    private String ffprobe;

    @PostConstruct
    public void init() {
        this.ffmpeg = resolve(appConfig.getFFmpegAddress(), "ffmpeg");
        this.ffprobe = sibling(this.ffmpeg, "ffprobe");
        log.info("FFmpegUtils 初始化 ffmpeg=[{}] ffprobe=[{}]", ffmpeg, ffprobe);
    }

    /**
     * 生成图片缩略图
     */
    public void createImageThumbnail(String filePath) {
        String cmd = String.format(ffmpeg + " -i \"%s\" -vf scale=200:-1 \"%s\"",
                filePath, filePath + Constants.IMAGE_THUMBNAIL_SUFFIX);
        ProcessUtils.executeCommand(cmd, appConfig.getShowFFmpegLog());
    }

    /**
     * 获取视频编码
     */
    public String getVideoCodec(String videoFilePath) {
        String cmd = String.format(ffprobe + " -v error -select_streams v:0 -show_entries stream=codec_name \"%s\"", videoFilePath);
        String result = ProcessUtils.executeCommand(cmd, appConfig.getShowFFmpegLog());
        result = result.replace("\n", "");
        result = result.substring(result.indexOf("=") + 1);
        String codec = result.substring(0, result.indexOf("["));
        return codec;
    }

    public void convertHevc2Mp4(String fromFilePath, String toFilePath) {
        String cmd = String.format(ffmpeg + " -i \"%s\" -c:v libx264 -crf 20 \"%s\"", fromFilePath, toFilePath);
        ProcessUtils.executeCommand(cmd, appConfig.getShowFFmpegLog());
    }

    public void convertVideo2Ts(File tsFolder, String videoFilePath) {
        String tsPath = tsFolder + "/" + Constants.TS;
        // 生成.ts
        String cmd = String.format(ffmpeg + " -y -i \"%s\"  -vcodec copy -acodec copy -bsf:v h264_mp4toannexb \"%s\"", videoFilePath, tsPath);
        ProcessUtils.executeCommand(cmd, appConfig.getShowFFmpegLog());
        // 生成索引文件.m3u8 和切片.ts
        cmd = String.format(ffmpeg + " -i \"%s\" -c copy -map 0 -f segment -segment_list \"%s\" -segment_time 10 %s/%%4d.ts",
                tsPath, tsFolder.getPath() + "/" + Constants.M3U8, tsFolder.getPath());
        ProcessUtils.executeCommand(cmd, appConfig.getShowFFmpegLog());
        // 删除index.ts
        new File(tsPath).delete();
    }

    public Integer getVideoInfoDuration(String completeVideo) {
        String cmd = String.format(ffprobe + " -v error -show_entries format=duration -of default=noprint_wrappers=1:nokey=1 \"%s\"", completeVideo);
        String result = ProcessUtils.executeCommand(cmd, appConfig.getShowFFmpegLog());
        if (StringTools.isEmpty(result)) {
            return 0;
        }
        result = result.replace("\n", "");
        return new BigDecimal(result).intValue();
    }

    /**
     * 配置含目录直接用；裸名（ffmpeg / ffmpeg.exe）用 where/which 探测成绝对路径
     * */
    private static String resolve(String configured, String name) {
        String v = (configured == null || configured.trim().isEmpty()) ? name : configured.trim();
        if (v.contains("/") || v.contains("\\")) {
            return v;
        }
        String finder = System.getProperty("os.name").toLowerCase().contains("win") ? "where" : "which";
        try {
            Process p = new ProcessBuilder(finder, v).redirectErrorStream(true).start();

            // 【修复点】使用 BufferedReader 兼容 Java 8，替换 readAllBytes()
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
            }
            String out = sb.toString().trim();

            p.waitFor();
            if (p.exitValue() == 0 && !out.isEmpty()) {
                String path = out.split("\\R")[0].trim();
                log.info("[{}] 探测到绝对路径: {}", v, path);
                return path;
            }
        } catch (Exception e) {
            log.warn("[{}] 探测失败: {}", v, e.getMessage());
        }
        log.warn("[{}] 未探测到，回退为裸名；若执行失败请把 app.ffmpeg.address 配成绝对路径", v);
        return v;
    }

    /** 由 ffmpeg 路径推导同目录的 ffprobe；ffmpeg 是裸名时探测 ffprobe */
    private static String sibling(String ffmpegPath, String baseName) {
        File parent = new File(ffmpegPath).getParentFile();
        if (parent == null) {
            return resolve(baseName, baseName);
        }
        String suffix = ffmpegPath.toLowerCase().endsWith(".exe") ? ".exe" : "";
        return new File(parent, baseName + suffix).getAbsolutePath();
    }
}
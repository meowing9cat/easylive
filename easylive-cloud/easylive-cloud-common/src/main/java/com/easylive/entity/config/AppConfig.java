package com.easylive.entity.config;

import com.easylive.utils.StringTools;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {
    @Value("${project.folder:}")
    private String projectFolder;

    @Value("${admin.account:admin}")
    private String adminAccount;

    @Value("${admin.password:admin123456}")
    private String adminPassword;

    @Value("${showFFmegLog:true}")
    private Boolean showFFmpegLog;

    @Value("${ffmpegAddress:D:\\Software_for_English\\ffmpeg\\ffmpeg-n8.1-latest-win64-lgpl-8.1\\bin\\ffmpeg.exe}")
    private String ffmpegAddress;

    @Value("${es.host.port:127.0.0.1:9200}")
    private String esHostPort;

    @Value("${es.index.video.name:easylive_video}")
    private String esIndexVideoName;

    /**
     * 单个上传分片的大小限制（单位：MB），默认 5MB
     */
    @Value("${upload.chunk.size:5}")
    private Integer uploadChunkSize;

    public Integer getUploadChunkSize() {
        return uploadChunkSize;
    }

    public String getEsIndexVideoName() {
        return esIndexVideoName;
    }

    public String getEsHostPort() {
        return esHostPort;
    }

    public Boolean getShowFFmpegLog() {
        return showFFmpegLog;
    }

    public String getAdminAccount() {
        return adminAccount;
    }

    public String getAdminPassword() {
        return adminPassword;
    }

    public String getProjectFolder() {
        if (!StringTools.isEmpty(projectFolder) && !projectFolder.endsWith("/")) {
            projectFolder = projectFolder + "/";
        }
        return projectFolder;
    }

    public String getFFmpegAddress() {
        return ffmpegAddress;
    }

    public void setFfmpegAddress(String ffmpegAddress) {
        this.ffmpegAddress = ffmpegAddress;
    }

}
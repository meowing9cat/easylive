package com.easylive.entity.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件分片上传信息（保存到 redis 中）
 */
public class UploadFileDto implements Serializable {

    /**
     * 上传ID
     */
    private String uploadId;

    /**
     * 原始文件名
     */
    private String fileName;

    /**
     * 分片总数
     */
    private Integer chunks;

    /**
     * 已经上传完成的分片编号
     */
    private List<Integer> uploadedChunks = new ArrayList<>();

    /**
     * 上传目录（相对项目文件夹的路径）
     */
    private String filePath;

    /**
     * 文件大小（字节），上传完成后更新
     */
    private Long fileSize = 0L;

    public String getUploadId() {
        return uploadId;
    }

    public void setUploadId(String uploadId) {
        this.uploadId = uploadId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Integer getChunks() {
        return chunks;
    }

    public void setChunks(Integer chunks) {
        this.chunks = chunks;
    }

    public List<Integer> getUploadedChunks() {
        return uploadedChunks;
    }

    public void setUploadedChunks(List<Integer> uploadedChunks) {
        this.uploadedChunks = uploadedChunks;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
}

package com.easylive.common.entity.po;

import java.io.Serializable;


/**
 * 视频分P上传表
 */
public class VideoPartInfoPost implements Serializable {


	/**
	 * 唯一ID
	 */
	private String partId;

	/**
	 * 上传ID(用于分片上传)
	 */
	private String uploadId;

	/**
	 * 上传者ID
	 */
	private String userId;

	/**
	 * 视频ID
	 */
	private String videoId;

	/**
	 * 文件名
	 */
	private String partName;

	/**
	 * 文件索引/排序
	 */
	private Integer partIndex;

	/**
	 * 文件路径
	 */
	private String filePath;

	/**
	 * 文件大小
	 */
	private Long fileSize;

	/**
	 * 时长(秒)
	 */
	private Integer duration;

	/**
	 * 0:转码中 1:转码成功 2:转码失败
	 */
	private Integer transferResult;

	/**
	 * 0:无更新 1:有更新
	 */
	private Integer updateType;


	public void setPartId(String partId){
		this.partId = partId;
	}

	public String getPartId(){
		return this.partId;
	}

	public void setUploadId(String uploadId){
		this.uploadId = uploadId;
	}

	public String getUploadId(){
		return this.uploadId;
	}

	public void setUserId(String userId){
		this.userId = userId;
	}

	public String getUserId(){
		return this.userId;
	}

	public void setVideoId(String videoId){
		this.videoId = videoId;
	}

	public String getVideoId(){
		return this.videoId;
	}

	public void setPartName(String partName){
		this.partName = partName;
	}

	public String getPartName(){
		return this.partName;
	}

	public void setPartIndex(Integer partIndex){
		this.partIndex = partIndex;
	}

	public Integer getPartIndex(){
		return this.partIndex;
	}

	public void setFilePath(String filePath){
		this.filePath = filePath;
	}

	public String getFilePath(){
		return this.filePath;
	}

	public void setFileSize(Long fileSize){
		this.fileSize = fileSize;
	}

	public Long getFileSize(){
		return this.fileSize;
	}

	public void setDuration(Integer duration){
		this.duration = duration;
	}

	public Integer getDuration(){
		return this.duration;
	}

	public void setTransferResult(Integer transferResult){
		this.transferResult = transferResult;
	}

	public Integer getTransferResult(){
		return this.transferResult;
	}

	public void setUpdateType(Integer updateType){
		this.updateType = updateType;
	}

	public Integer getUpdateType(){
		return this.updateType;
	}

	@Override
	public String toString (){
		return "唯一ID:"+(partId == null ? "空" : partId)+"，上传ID(用于分片上传):"+(uploadId == null ? "空" : uploadId)+"，上传者ID:"+(userId == null ? "空" : userId)+"，视频ID:"+(videoId == null ? "空" : videoId)+"，文件名:"+(partName == null ? "空" : partName)+"，文件索引/排序:"+(partIndex == null ? "空" : partIndex)+"，文件路径:"+(filePath == null ? "空" : filePath)+"，文件大小:"+(fileSize == null ? "空" : fileSize)+"，时长(秒):"+(duration == null ? "空" : duration)+"，0:转码中 1:转码成功 2:转码失败:"+(transferResult == null ? "空" : transferResult)+"，0:无更新 1:有更新:"+(updateType == null ? "空" : updateType);
	}
}

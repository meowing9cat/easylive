package com.easylive.common.entity.po;

import java.io.Serializable;


/**
 * 视频分P信息表
 */
public class VideoPartInfo implements Serializable {


	/**
	 * 分P唯一ID
	 */
	private String partId;

	/**
	 * 所属视频ID
	 */
	private String videoId;

	/**
	 * 上传者ID
	 */
	private String userId;

	/**
	 * 分P名
	 */
	private String partName;

	/**
	 * 文件索引/排序(从1开始)
	 */
	private Integer partIndex;

	/**
	 * 文件存储相对路径
	 */
	private String filePath;

	/**
	 * 文件大小(字节)
	 */
	private Long fileSize;

	/**
	 * 视频时长(秒)
	 */
	private Integer duration;


	public void setPartId(String partId){
		this.partId = partId;
	}

	public String getPartId(){
		return this.partId;
	}

	public void setVideoId(String videoId){
		this.videoId = videoId;
	}

	public String getVideoId(){
		return this.videoId;
	}

	public void setUserId(String userId){
		this.userId = userId;
	}

	public String getUserId(){
		return this.userId;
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

	@Override
	public String toString (){
		return "分P唯一ID:"+(partId == null ? "空" : partId)+"，所属视频ID:"+(videoId == null ? "空" : videoId)+"，上传者ID:"+(userId == null ? "空" : userId)+"，分P名:"+(partName == null ? "空" : partName)+"，文件索引/排序(从1开始):"+(partIndex == null ? "空" : partIndex)+"，文件存储相对路径:"+(filePath == null ? "空" : filePath)+"，文件大小(字节):"+(fileSize == null ? "空" : fileSize)+"，视频时长(秒):"+(duration == null ? "空" : duration);
	}
}

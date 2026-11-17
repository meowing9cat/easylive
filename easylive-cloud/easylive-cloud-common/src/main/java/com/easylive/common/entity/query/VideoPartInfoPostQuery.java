package com.easylive.common.entity.query;



/**
 * 视频分P上传表参数
 */
public class VideoPartInfoPostQuery extends BaseParam {


	/**
	 * 唯一ID
	 */
	private String partId;

	private String partIdFuzzy;

	/**
	 * 上传ID(用于分片上传)
	 */
	private String uploadId;

	private String uploadIdFuzzy;

	/**
	 * 上传者ID
	 */
	private String userId;

	private String userIdFuzzy;

	/**
	 * 视频ID
	 */
	private String videoId;

	private String videoIdFuzzy;

	/**
	 * 文件名
	 */
	private String partName;

	private String partNameFuzzy;

	/**
	 * 文件索引/排序
	 */
	private Integer partIndex;

	/**
	 * 文件路径
	 */
	private String filePath;

	private String filePathFuzzy;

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

	public void setPartIdFuzzy(String partIdFuzzy){
		this.partIdFuzzy = partIdFuzzy;
	}

	public String getPartIdFuzzy(){
		return this.partIdFuzzy;
	}

	public void setUploadId(String uploadId){
		this.uploadId = uploadId;
	}

	public String getUploadId(){
		return this.uploadId;
	}

	public void setUploadIdFuzzy(String uploadIdFuzzy){
		this.uploadIdFuzzy = uploadIdFuzzy;
	}

	public String getUploadIdFuzzy(){
		return this.uploadIdFuzzy;
	}

	public void setUserId(String userId){
		this.userId = userId;
	}

	public String getUserId(){
		return this.userId;
	}

	public void setUserIdFuzzy(String userIdFuzzy){
		this.userIdFuzzy = userIdFuzzy;
	}

	public String getUserIdFuzzy(){
		return this.userIdFuzzy;
	}

	public void setVideoId(String videoId){
		this.videoId = videoId;
	}

	public String getVideoId(){
		return this.videoId;
	}

	public void setVideoIdFuzzy(String videoIdFuzzy){
		this.videoIdFuzzy = videoIdFuzzy;
	}

	public String getVideoIdFuzzy(){
		return this.videoIdFuzzy;
	}

	public void setPartName(String partName){
		this.partName = partName;
	}

	public String getPartName(){
		return this.partName;
	}

	public void setPartNameFuzzy(String partNameFuzzy){
		this.partNameFuzzy = partNameFuzzy;
	}

	public String getPartNameFuzzy(){
		return this.partNameFuzzy;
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

	public void setFilePathFuzzy(String filePathFuzzy){
		this.filePathFuzzy = filePathFuzzy;
	}

	public String getFilePathFuzzy(){
		return this.filePathFuzzy;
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

}

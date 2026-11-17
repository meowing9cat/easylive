package com.easylive.common.entity.query;



/**
 * 视频分P信息表参数
 */
public class VideoPartInfoQuery extends BaseParam {


	/**
	 * 分P唯一ID
	 */
	private String partId;

	private String partIdFuzzy;

	/**
	 * 所属视频ID
	 */
	private String videoId;

	private String videoIdFuzzy;

	/**
	 * 上传者ID
	 */
	private String userId;

	private String userIdFuzzy;

	/**
	 * 分P名
	 */
	private String partName;

	private String partNameFuzzy;

	/**
	 * 文件索引/排序(从1开始)
	 */
	private Integer partIndex;

	/**
	 * 文件存储相对路径
	 */
	private String filePath;

	private String filePathFuzzy;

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

	public void setPartIdFuzzy(String partIdFuzzy){
		this.partIdFuzzy = partIdFuzzy;
	}

	public String getPartIdFuzzy(){
		return this.partIdFuzzy;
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

}

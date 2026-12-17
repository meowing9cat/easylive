package com.easylive.entity.dto;

import java.io.Serializable;

/**
 * 弹幕播放信息（播放器只需要时间、位置、颜色、内容）
 */
public class BulletCommentDto implements Serializable {

	/**
	 * 弹幕自增ID（删除弹幕时传该ID）
	 */
	private Integer bulletCommentId;

	/**
	 * 弹幕出现的时间(秒)
	 */
	private Integer time;

	/**
	 * 展示位置：0滚动，1顶部，2底部
	 */
	private Integer mode;

	/**
	 * 弹幕颜色(十六进制)
	 */
	private String color;

	/**
	 * 弹幕内容
	 */
	private String text;

	public Integer getBulletCommentId() {
		return bulletCommentId;
	}

	public void setBulletCommentId(Integer bulletCommentId) {
		this.bulletCommentId = bulletCommentId;
	}

	public Integer getTime() {
		return time;
	}

	public void setTime(Integer time) {
		this.time = time;
	}

	public Integer getMode() {
		return mode;
	}

	public void setMode(Integer mode) {
		this.mode = mode;
	}

	public String getColor() {
		return color;
	}

	public void setColor(String color) {
		this.color = color;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}
}

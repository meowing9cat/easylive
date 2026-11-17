package com.easylive.common.entity.po;

import java.io.Serializable;


/**
 * 分类信息
 */
public class CategoryInfo implements Serializable {


	/**
	 * 自增分类ID
	 */
	private Integer categoryId;

	/**
	 * 分区编码
	 */
	private String categoryCode;

	/**
	 * 分区名称
	 */
	private String categoryName;

	/**
	 * 父级分类ID，0表示顶级
	 */
	private Integer pCategoryId;

	/**
	 * 排序号
	 */
	private Integer sort;


	public void setCategoryId(Integer categoryId){
		this.categoryId = categoryId;
	}

	public Integer getCategoryId(){
		return this.categoryId;
	}

	public void setCategoryCode(String categoryCode){
		this.categoryCode = categoryCode;
	}

	public String getCategoryCode(){
		return this.categoryCode;
	}

	public void setCategoryName(String categoryName){
		this.categoryName = categoryName;
	}

	public String getCategoryName(){
		return this.categoryName;
	}

	public void setpCategoryId(Integer pCategoryId){
		this.pCategoryId = pCategoryId;
	}

	public Integer getpCategoryId(){
		return this.pCategoryId;
	}

	public void setSort(Integer sort){
		this.sort = sort;
	}

	public Integer getSort(){
		return this.sort;
	}

	@Override
	public String toString (){
		return "自增分类ID:"+(categoryId == null ? "空" : categoryId)+"，分区编码:"+(categoryCode == null ? "空" : categoryCode)+"，分区名称:"+(categoryName == null ? "空" : categoryName)+"，父级分类ID，0表示顶级:"+(pCategoryId == null ? "空" : pCategoryId)+"，排序号:"+(sort == null ? "空" : sort);
	}
}

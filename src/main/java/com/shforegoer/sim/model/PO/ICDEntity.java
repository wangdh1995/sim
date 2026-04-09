package com.shforegoer.sim.model.PO;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * ICD Common Entity
 */
public class ICDEntity implements Serializable {
	/**
	 * 主键ID
	 */
	private Integer id;
	/**
	 * 名称
	 */
	private String name;
	/**
	 * 类型：文件夹、XML、标签名称
	 */
	private String type;
	/**
	 * 唯一标识ID
	 */
	private String guid;
	/**
	 * 父（上一层）对象的guid
	 */
	private String prntGuid;
	/**
	 * 父（上一层）对象数据库主键id
	 */
	private Integer prntId;
	/**
	 * 所属文件名称
	 */
	private String fileName;
	/**
	 * 版本号
	 */
	private String version;
	/**
	 * XML标签上的属性
	 */
	private Map<String, String> attributes;
	
	private ICDEntityXref entityXref;
	
	/**
	 * @return the entityXref
	 */
	public ICDEntityXref getEntityXref() {
		return entityXref;
	}

	/**
	 * @param entityXref the entityXref to set
	 */
	public void setEntityXref(ICDEntityXref entityXref) {
		this.entityXref = entityXref;
	}

	/**
	 * @return the attributes
	 */
	public Map<String, String> getAttributes() {
		if (attributes == null) {
			attributes = new HashMap<>();
		}
		return attributes;
	}

	/**
	 * @param attributes the attributes to set
	 */
	public void setAttributes(Map<String, String> attributes) {
		this.attributes = attributes;
	}

	/**
	 * @return the id
	 */
	public Integer getId() {
		return id;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(Integer id) {
		this.id = id;
	}

	/**
	 * @return the name
	 */
	public String getName() {
		return name;
	}

	/**
	 * @param name the name to set
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * @return the type
	 */
	public String getType() {
		return type;
	}

	/**
	 * @param type the type to set
	 */
	public void setType(String type) {
		this.type = type;
	}

	
	/**
	 * @return the version
	 */
	public String getVersion() {
		return version;
	}

	/**
	 * @param version the version to set
	 */
	public void setVersion(String version) {
		this.version = version;
	}

	/**
	 * @return the guid
	 */
	public String getGuid() {
		return guid;
	}

	/**
	 * @param guid the guid to set
	 */
	public void setGuid(String guid) {
		this.guid = guid;
	}

	/**
	 * @return the prntGuid
	 */
	public String getPrntGuid() {
		return prntGuid;
	}

	/**
	 * @param prntGuid the prntGuid to set
	 */
	public void setPrntGuid(String prntGuid) {
		this.prntGuid = prntGuid;
	}

	/**
	 * @return the prntId
	 */
	public Integer getPrntId() {
		return prntId;
	}

	/**
	 * @param prntId the prntId to set
	 */
	public void setPrntId(Integer prntId) {
		this.prntId = prntId;
	}

	/**
	 * @return the fileName
	 */
	public String getFileName() {
		return fileName;
	}

	/**
	 * @param fileName the fileName to set
	 */
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
	
}

package com.shforegoer.sim.model.PO;

import java.io.Serializable;

/**
 * ICD common entity xref
 */
public class ICDEntityXref  implements Serializable {

	private String entity1Id;
	
	private String entity2Id;
	
	private String xrefBy;
	
	private String refOf;
	
	private String version;
	

	public String getRefOf() {
		return refOf;
	}

	public void setRefOf(String refOf) {
		this.refOf = refOf;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	/**
	 * @return the entity1Id
	 */
	public String getEntity1Id() {
		return entity1Id;
	}

	/**
	 * @param entity1Id the entity1Id to set
	 */
	public void setEntity1Id(String entity1Id) {
		this.entity1Id = entity1Id;
	}

	/**
	 * @return the entity2Id
	 */
	public String getEntity2Id() {
		return entity2Id;
	}

	/**
	 * @param entity2Id the entity2Id to set
	 */
	public void setEntity2Id(String entity2Id) {
		this.entity2Id = entity2Id;
	}

	/**
	 * @return the xrefBy
	 */
	public String getXrefBy() {
		return xrefBy;
	}

	/**
	 * @param xrefBy the xrefBy to set
	 */
	public void setXrefBy(String xrefBy) {
		this.xrefBy = xrefBy;
	}
	
}

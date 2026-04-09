package com.shforegoer.sim.repo;

import com.shforegoer.sim.model.PO.ICDEntity;
import com.shforegoer.sim.model.PO.ICDEntityXref;
import org.apache.commons.dbutils.ResultSetHandler;
import org.apache.commons.dbutils.handlers.*;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

/**
 * XML 配置持久化接口
 */
@Component
public class ICDMgrDaoImpl extends BdkeBasicDaoImpl implements ICDMgrDao {
	
	/**
	 * @param entities
	 * @return
	 * @throws SQLException 
	 */
	public int[] insertEntities(List<ICDEntity> entities) throws SQLException {
		String sql = "INSERT INTO icd_entity(id, name, type, guid, prnt_guid, prnt_id, file_name, version) VALUES(?, ?, ?, ?, ?, ?, ?, ?)";
		Object[][] params = new Object[entities.size()][8];
		int index = 0;
		this.connProvider.disableAutoCommit();
		for(ICDEntity entity : entities) {
			params[index][0] = entity.getId();
			params[index][1] = entity.getName();
			params[index][2] = entity.getType();
			params[index][3] = entity.getGuid();
			params[index][4] = entity.getPrntGuid();
			params[index][5] = entity.getPrntId();
			params[index][6] = entity.getFileName();
			params[index][7] = entity.getVersion();
			index ++;
		}
		int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
		this.connProvider.commit();
		return result;
	}
	
	/**
	 * @param entities
	 * @return
	 * @throws SQLException
	 */
	public int[] insertEntityAttrs(List<ICDEntity> entities) throws SQLException {
		String sql = "INSERT INTO icd_entity_attribute (entity_id, attr_name, attr_value) VALUES(?, ?, ?)";
		int size = 0;
		for (ICDEntity entity : entities) {
			size += entity.getAttributes().size();
		}
		Object[][] params = new Object[size][3];
		int index = 0;
		this.connProvider.disableAutoCommit();
		for(ICDEntity entity : entities) {
			int entityId = entity.getId();
			for (Map.Entry<String, String> entry : entity.getAttributes().entrySet()) {
				params[index][0] = entityId;
				params[index][1] = entry.getKey();
				params[index][2] = entry.getValue();
				index++;
			}
		}
		int[] result = this.queryRunner.batch(this.getConnection(),sql, params);
		this.connProvider.commit();
		return result;
	}
	
	/**
	 * @param xrefs
	 * @return
	 * @throws SQLException
	 */
	public int[] insertEntityXrefs(List<ICDEntityXref> xrefs) throws SQLException {
		String sql = "INSERT INTO icd_entity_xref (entity_1_id, entity_2_id, xref_by, version, ref_of) VALUES(?, ?, ?, ?, ?)";
		Object[][] params = new Object[xrefs.size()][5];
		int index = 0;
		this.connProvider.disableAutoCommit();
		for(ICDEntityXref xref : xrefs) {
			params[index][0] = xref.getEntity1Id();
			params[index][1] = xref.getEntity2Id();
			params[index][2] = xref.getXrefBy();
			params[index][3] = xref.getVersion();
			params[index][4] = xref.getRefOf();
			index ++;
		}
		int[]  result = this.queryRunner.batch(this.getConnection(),sql, params);
		this.connProvider.commit();
		return result;
	}
	
	/**
	 * @param prntGuid
	 * @param version
	 * @return
	 * @throws SQLException 
	 */
	public List<ICDEntity> getICDEntitiesByPrntGuid(String prntGuid, String version) throws SQLException {
		String sql = "SELECT id, name, type, guid, prnt_guid as prntGuid, prnt_id as prntId, file_name as fileName, version "
				+ " FROM icd_entity WHERE prnt_guid=? AND version=?";
		ResultSetHandler<List<ICDEntity>> rsh = new BeanListHandler<>(ICDEntity.class);
		return this.queryRunner.query(this.getConnection(), sql, rsh, prntGuid, version);
	}
	
	/**
	 * @param name
	 * @param version
	 * @return
	 * @throws SQLException 
	 */
	public List<ICDEntity> getICDEntitiesByName(String name, String version) throws SQLException {
		String sql = "SELECT id, name, type, guid, prnt_guid as prntGuid, prnt_id as prntId, file_name as fileName, version "
				+ " FROM icd_entity WHERE name=? AND version=?";
		ResultSetHandler<List<ICDEntity>> rsh = new BeanListHandler<>(ICDEntity.class);
		return this.queryRunner.query(this.getConnection(), sql, rsh, name, version);
	}

	/**
	 * @param name
	 * @param fileName
	 * @param version
	 * @return
	 * @throws SQLException
	 */
	public List<ICDEntity> getICDEntitiesByNameAndFilename(String name, String fileName, String version) throws SQLException {
		String sql = "SELECT id, name, type, guid, prnt_guid as prntGuid, prnt_id as prntId, file_name as fileName, version "
				+ " FROM icd_entity WHERE name=? AND file_name=? AND version=?";
		ResultSetHandler<List<ICDEntity>> rsh = new BeanListHandler<>(ICDEntity.class);
		return this.queryRunner.query(this.getConnection(), sql, rsh, name, fileName, version);
	}
	
	/**
	 * @param guids
	 * @param version
	 * @return
	 * @throws SQLException
	 */
	public List<ICDEntity> getICDEntitiesByGuids(Set<String> guids, String version) throws SQLException {
		StringBuilder sql = new StringBuilder("SELECT id, name, type, guid, prnt_guid as prntGuid, prnt_id as prntId, file_name as fileName, version "
				+ "FROM icd_entity WHERE version = ? AND guid IN (");
		for (String guid : guids) {
			sql.append("'").append(guid).append("',");
		}
		sql.deleteCharAt(sql.length()-1);
		sql.append(") ORDER BY id");
		ResultSetHandler<List<ICDEntity>> rsh = new BeanListHandler<>(ICDEntity.class);
		return this.queryRunner.query(this.getConnection(), sql.toString(), rsh, version);
	}

	/**
	 * @param guid
	 * @param version
	 * @return
	 * @throws SQLException
	 */
	public ICDEntity getICDEntitiesByGuid(String guid, String version) throws SQLException {
		String sql = "SELECT id, name, type, guid, prnt_guid as prntGuid, prnt_id as prntId, file_name as fileName, version "
				+ " FROM icd_entity WHERE guid=? AND version=? AND type <> 'Port_Ref'";
		ResultSetHandler<ICDEntity> rsh = new BeanHandler<>(ICDEntity.class);
		Connection conn = this.getConnection();
		return this.queryRunner.query(conn, sql, rsh, guid, version);
	}
	
	/**
	 * @param type
	 * @param version
	 * @return
	 * @throws SQLException 
	 */
	public List<ICDEntity> getICDEntitiesByType(String type, String version) throws SQLException {
		String sql = "SELECT id, name, type, guid, prnt_guid as prntGuid, prnt_id as prntId, file_name as fileName, version "
				+ " FROM icd_entity WHERE type=? AND version=?";
		ResultSetHandler<List<ICDEntity>> rsh = new BeanListHandler<>(ICDEntity.class);
		Connection conn = this.getConnection();
		return this.queryRunner.query(conn, sql, rsh, type, version);
	}

	/**
	 * @param type  标签类名
	 * @param prntId  父标签ID
	 * @param version  版本
	 * @return
	 * @throws SQLException
	 */
	public List<ICDEntity> getICDEntitiesByTypeAndPrntId(String type, int prntId, String version) throws SQLException {
		String sql = "SELECT id, name, type, guid, prnt_guid as prntGuid, prnt_id as prntId, file_name as fileName, version "
				+ " FROM icd_entity WHERE type=? AND prnt_id=? AND version=?";
		ResultSetHandler<List<ICDEntity>> rsh = new BeanListHandler<>(ICDEntity.class);
		Connection conn = this.getConnection();
		return this.queryRunner.query(conn, sql, rsh, type, prntId, version);
	}

	/**
	 * @param appGuid  父标签GUID，应用GUID
	 * @param version  版本
	 * @return 所有输入端口，name 以 "pi" 开头的实例
	 * @throws SQLException
	 */
	public List<ICDEntity> selectInputPortByAppGuid(String appGuid, String version) throws SQLException {
		String sql = "SELECT id, name, type, guid, prnt_guid as prntGuid, prnt_id as prntId, file_name as fileName, version "
				+ " FROM icd_entity WHERE prnt_guid=? AND name like 'pi%' AND version=?";
		ResultSetHandler<List<ICDEntity>> rsh = new BeanListHandler<>(ICDEntity.class);
		return this.queryRunner.query(this.getConnection(), sql, rsh, appGuid, version);
	}
	
	/**
	 * @param prntId
	 * @return
	 * @throws SQLException 
	 */
	public List<ICDEntity> getICDEntitiesByPrntId(int prntId) throws SQLException {
		String sql = "SELECT id, name, type, guid, prnt_guid as prntGuid, prnt_id as prntId, file_name as fileName, version "
				+ " FROM icd_entity WHERE prnt_id=?";
		ResultSetHandler<List<ICDEntity>> rsh = new BeanListHandler<>(ICDEntity.class);
		return this.queryRunner.query(this.getConnection(), sql, rsh, prntId);
	}
	
	/**
	 * @param id
	 * @return
	 * @throws SQLException
	 */
	public ICDEntity getICDEntityById(int id) throws SQLException {
		String sql = "SELECT id, name, type, guid, prnt_guid as prntGuid, prnt_id as prntId, file_name as fileName, version "
				+ " FROM icd_entity WHERE id=?";
		ResultSetHandler<ICDEntity> rsh = new BeanHandler<>(ICDEntity.class);
		return this.queryRunner.query(this.getConnection(), sql, rsh, id);
	}
	
	/**
	 * @param entityIds
	 * @return
	 * @throws SQLException
	 */
	public List<ICDEntity> getICDEntitiesByIds(List<Integer> entityIds) throws SQLException {
		Integer[] ids = new Integer[entityIds.size()];
		entityIds.toArray(ids);
		return this.getICDEntitiesByIds(ids);
	}
	
	/**
	 * @return
	 * @throws SQLException 
	 */
	public List<String> getAllVersions() throws SQLException {
		String sql = "SELECT distinct(version) FROM icd_entity";
		ResultSetHandler<List<String>> rsh = new ColumnListHandler<>(1);
		return this.queryRunner.query(this.getConnection(), sql, rsh);
	}
	
	/**
	 * @param ids
	 * @return
	 * @throws SQLException
	 */
	public List<ICDEntity> getICDEntitiesByIds(Integer[] ids) throws SQLException {
		StringBuilder sql = new StringBuilder("SELECT id, name, type, guid, prnt_guid as prntGuid, prnt_id as prntId, file_name as fileName, version "
				+ " FROM icd_entity WHERE id IN (");
		for (int id : ids) {
			sql.append(id).append(",");
		}
		sql.deleteCharAt(sql.length()-1);
		sql.append(")");
		ResultSetHandler<List<ICDEntity>> rsh = new BeanListHandler<>(ICDEntity.class);
		return this.queryRunner.query(this.getConnection(), sql.toString(), rsh);
	}
	
	/**
	 * @param version
	 * @return
	 * @throws SQLException
	 */
	public List<String> getAllICDEntityTypes(String version) throws SQLException {
		String sql = "SELECT DISTINCT(type) FROM icd_entity WHERE version=?";
		ResultSetHandler<List<String>> rsh = new ColumnListHandler<>(1);
		return this.queryRunner.query(this.getConnection(), sql, rsh, version);
	}
	
	
	/**
	 * @param entityId
	 * @return Attributes in map
	 * @throws SQLException 
	 */
	public Map<String, String> getICDEntityAttrs(int entityId) throws SQLException {
		String sql = "SELECT attr_name, attr_value FROM icd_entity_attribute WHERE entity_id=" + entityId;
		List<Object[]> datum = this.queryRunner.query(this.getConnection(), sql, new ArrayListHandler());
		Map<String, String> attrs = new TreeMap<>();
		for (Object[] obj : datum) {
			attrs.put(obj[0].toString(), obj[1].toString());
		}
		return attrs;
	}
	
	/**
	 * @param entityIds
	 * @return
	 * @throws SQLException
	 */
	public Map<Integer, Map<String, String>> getICDEntityAttrs(List<Integer> entityIds) throws SQLException {
		Integer[] ids = new Integer[entityIds.size()];
		entityIds.toArray(ids);
		return this.getICDEntityAttrs(ids);
	} 
	
	/**
	 * @param entityIds
	 * @return Attributes in map
	 * @throws SQLException 
	 */
	public Map<Integer, Map<String, String>> getICDEntityAttrs(Integer[] entityIds) throws SQLException {
		Map<Integer, Map<String, String>> result = new HashMap<>();
		if (null == entityIds || 0 == entityIds.length) {
			return result;
		}
		StringBuilder sql = new StringBuilder("SELECT entity_id, attr_name, attr_value FROM icd_entity_attribute WHERE entity_id in (");
		for (int entityId : entityIds) {
			sql.append(entityId).append(",");
		}
		sql.deleteCharAt(sql.length()-1);
		sql.append(")");

		List<Object[]> datum = this.queryRunner.query(this.getConnection(), sql.toString(), new ArrayListHandler());
		for (Object[] obj : datum) {
			Integer entityId = (Integer)obj[0];
			Map<String, String> attrs = result.get(entityId);
			if (attrs == null) {
				attrs = new TreeMap<>();
				result.put(entityId, attrs);
			}
			attrs.put(obj[1].toString(), obj[2].toString());
		}
		return result;
	}
	
	/**
	 * @param guid
	 * @return
	 * @throws SQLException 
	 */
	public List<ICDEntityXref> getICDXrefs(String guid, String version) throws SQLException {
		String sql = "SELECT entity_1_id as entity1Id, entity_2_id as entity2Id, xref_by as xrefBy, version, ref_of as refOf "
				+ "FROM icd_entity_xref WHERE entity_1_id=? AND version=?";
		ResultSetHandler<List<ICDEntityXref>> rsh = new BeanListHandler<>(ICDEntityXref.class);
		return this.queryRunner.query(this.getConnection(), sql, rsh, guid, version);
	}
	
	/**
	 * @param guid
	 * @return
	 * @throws SQLException 
	 */
	public List<ICDEntityXref> getICDXrefs(String guid, String version, String xrefBy) throws SQLException {
		String sql = "SELECT entity_1_id as entity1Id, entity_2_id as entity2Id, xref_by as xrefBy, version, ref_of as refOf "
				+ "FROM icd_entity_xref WHERE entity_1_id=? AND version=? AND xref_by = ?";
		ResultSetHandler<List<ICDEntityXref>> rsh = new BeanListHandler<>(ICDEntityXref.class);
		return this.queryRunner.query(this.getConnection(), sql, rsh, guid, version, xrefBy);
	}
	
	/**
	 * @param guid
	 * @return
	 * @throws SQLException 
	 */
	public List<ICDEntityXref> getICDXrefsBySrc(String guid, String version) throws SQLException {
		String sql = "SELECT entity_1_id as entity1Id, entity_2_id as entity2Id, xref_by as xrefBy, version, ref_of as refOf "
				+ "FROM icd_entity_xref WHERE entity_2_id=? AND version=?";
		ResultSetHandler<List<ICDEntityXref>> rsh = new BeanListHandler<>(ICDEntityXref.class);
		return this.queryRunner.query(this.getConnection(), sql, rsh, guid, version);
	}
	
	/**
	 * @param guid
	 * @return
	 * @throws SQLException 
	 */
	public List<ICDEntityXref> getICDXrefsBySrc(String guid, String version, String xrefBy) throws SQLException {
		String sql = "SELECT entity_1_id as entity1Id, entity_2_id as entity2Id, xref_by as xrefBy, version, ref_of as refOf "
				+ "FROM icd_entity_xref WHERE entity_2_id=? AND version=? AND xref_by=?";
		ResultSetHandler<List<ICDEntityXref>> rsh = new BeanListHandler<>(ICDEntityXref.class);
		return this.queryRunner.query(this.getConnection(), sql, rsh, guid, version, xrefBy);
	}
	
	
	/**
	 * @return
	 * @throws SQLException 
	 */
	public Integer getMaxICDEntityId() throws SQLException {
		String sql = "SELECT max(id) FROM icd_entity";
		Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
		return id;
	}

	public Integer clearICDTables() throws SQLException {
		String sql1 = "DELETE FROM icd_entity_attribute";
		this.queryRunner.update(this.getConnection(), sql1);
		String sql2 = "DELETE FROM icd_entity_xref";
		this.queryRunner.update(this.getConnection(), sql2);
		String sql = "DELETE FROM icd_entity";
		return this.queryRunner.update(this.getConnection(), sql);
	}

    @Override
    public List<ICDEntity> getVirtualLinks(String version) throws SQLException {
		List<ICDEntity> folder = this.getICDEntitiesByName("VL Architecture", version);
		List<ICDEntity> xmlFile = this.getICDEntitiesByPrntId(folder.get(0).getId());
		return this.getICDEntitiesByTypeAndPrntId("VirtualLink", xmlFile.get(0).getId(), version);
    }
}

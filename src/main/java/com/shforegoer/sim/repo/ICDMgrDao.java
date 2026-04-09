package com.shforegoer.sim.repo;

import com.shforegoer.sim.model.PO.ICDEntity;
import com.shforegoer.sim.model.PO.ICDEntityXref;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * XML 配置持久化接口
 */
public interface ICDMgrDao {

    int[] insertEntities(List<ICDEntity> entities) throws SQLException;

    int[] insertEntityAttrs(List<ICDEntity> entities) throws SQLException;

    int[] insertEntityXrefs(List<ICDEntityXref> xrefs) throws SQLException;

    List<ICDEntity> getICDEntitiesByPrntGuid(String prntGuid, String version) throws SQLException;

    List<ICDEntity> getICDEntitiesByName(String name, String version) throws SQLException;

    List<ICDEntity> getICDEntitiesByGuids(Set<String> guids, String version) throws SQLException;

    ICDEntity getICDEntitiesByGuid(String guid, String version) throws SQLException;

    List<ICDEntity> getICDEntitiesByType(String type, String version) throws SQLException;

    List<ICDEntity> getICDEntitiesByTypeAndPrntId(String type, int prntId, String version) throws SQLException;

    List<ICDEntity> selectInputPortByAppGuid(String appGuid, String version) throws SQLException;

    List<ICDEntity> getICDEntitiesByPrntId(int prntId) throws SQLException;

    List<ICDEntity> getICDEntitiesByIds(Integer[] ids) throws SQLException;

    Map<String, String> getICDEntityAttrs(int entityId) throws SQLException;

    Map<Integer, Map<String, String>> getICDEntityAttrs(List<Integer> entityIds) throws SQLException;

    Map<Integer, Map<String, String>> getICDEntityAttrs(Integer[] entityIds) throws SQLException;

    List<ICDEntityXref> getICDXrefs(String guid, String version) throws SQLException;

    List<ICDEntityXref> getICDXrefs(String guid, String version, String xrefBy) throws SQLException;

    List<ICDEntityXref> getICDXrefsBySrc(String guid, String version, String xrefBy) throws SQLException;

    /**
     * 取最大ID号
     * @return
     * @throws SQLException
     */
    Integer getMaxICDEntityId() throws SQLException;

    /**
     * 清除数据，用来重置工作空间，重新导入配置数据
     * @return
     * @throws SQLException
     */
    Integer clearICDTables() throws SQLException;

    List<ICDEntity> getVirtualLinks(String version) throws SQLException;
}

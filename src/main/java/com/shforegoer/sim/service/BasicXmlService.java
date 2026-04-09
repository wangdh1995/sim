package com.shforegoer.sim.service;

import com.shforegoer.sim.model.PO.ICDEntity;
import com.shforegoer.sim.model.PO.ICDEntityXref;
import com.shforegoer.sim.repo.ICDMgrDao;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 */
@Component
public class BasicXmlService implements ApplicationContextAware {

	@Autowired
	protected ICDMgrDao icdMgrDao;

	public static ApplicationContext context;

	public void setIcdMgrDao(ICDMgrDao icdMgrDao) {
		this.icdMgrDao = icdMgrDao;
	}

	/**
	 * 获取实例完整属性，即instance关联其class一并返回。
	 * @param entity  查询实例对象
	 * @param intact  是否关联完整属性，true-是，false-否
	 * @return  属性映射表
	 */
	@Deprecated
	public Map<String, String> findIntactAttrs(ICDEntity entity, boolean intact) {
		try {
			Map<String, String> instAttrs = this.icdMgrDao.getICDEntityAttrs(entity.getId());
			if (intact) {
				List<ICDEntityXref> guidDef = this.icdMgrDao.getICDXrefs(entity.getGuid(), entity.getVersion(), "GuidDef");
				if (CollectionUtils.isNotEmpty(guidDef)) {
					String defGuid = guidDef.get(0).getEntity2Id();
					ICDEntity defClass = this.icdMgrDao.getICDEntitiesByGuid(defGuid, entity.getVersion());
					if (null != defClass) {
						Map<String, String> parentAttrs = this.icdMgrDao.getICDEntityAttrs(defClass.getId());
						for (String key : parentAttrs.keySet()) {
							if (!instAttrs.containsKey(key)) {
								instAttrs.put(key, parentAttrs.get(key));
							}
						}
					}
				}
			}
			return instAttrs;
		} catch (SQLException se) {
			se.printStackTrace();
		}
		return new HashMap<>();
	}

	/**
	 * 寻找物理端口名称，AG600的ICD与C919不同，需要特殊处理
	 * @param physical
	 * @param version
	 * @param hardware
	 * @return
	 * @throws SQLException
	 */
	protected String findPortName(String physical, String version, String hardware) throws SQLException {
		String result = "";
		List<ICDEntity> list = this.icdMgrDao.getICDEntitiesByName(physical, version);
		if (CollectionUtils.isNotEmpty(list)) {
			ICDEntity portRef = list.get(0);
			//从LogicalBuses寻找与该端口连接的端口
			List<ICDEntity> brothers = this.icdMgrDao.getICDEntitiesByPrntGuid(portRef.getPrntGuid(), version);
			for (ICDEntity row : brothers) {
				Integer index = row.getName().indexOf(".");
				String deviceName = row.getName().substring(0, index);
				if (deviceName.equals(hardware)) {
					result = row.getName().substring(index + 1);
					break;
				}
			}
		}

		return result;
	}

	@Override
	public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
		this.context = applicationContext;
	}
}

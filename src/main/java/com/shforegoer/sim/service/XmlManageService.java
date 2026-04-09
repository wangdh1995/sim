package com.shforegoer.sim.service;

import com.shforegoer.sim.model.PO.ICDEntity;
import com.shforegoer.sim.model.PO.ICDEntityXref;
import com.shforegoer.sim.repo.ICDMgrDao;
import com.shforegoer.sim.repo.ICDMgrDaoImpl;
import com.shforegoer.sim.utils.CommonToolUtil;
import com.shforegoer.sim.utils.ConfigUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.dom4j.Attribute;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 *
 */
public class XmlManageService extends BasicXmlService {

    private Integer entityId;

    private List<ICDEntity> entities = new ArrayList<>(1000);

    private List<ICDEntityXref> xrefs = new ArrayList<>();

    private SAXReader reader = new SAXReader();

    public XmlManageService() {
        setIcdMgrDao(context.getBean(ICDMgrDaoImpl.class));
    }

    public XmlManageService(ICDMgrDao icdMgrDao) {
        this.icdMgrDao = icdMgrDao;
    }

    /**
     * @param file
     * @return is XML file or not
     */
    public static boolean isXml(File file) {
        return "XML".equalsIgnoreCase(FilenameUtils.getExtension(file.getName()));
    }

    public static void main(String[] str) throws DocumentException, SQLException {
        XmlManageService loader = new XmlManageService();
        loader.setIcdMgrDao(new ICDMgrDaoImpl());
        loader.loadXml(new File("D:\\Workspaces\\IDEA_Space\\RdiuX\\ICD412"), "1.0");
    }

    /**
     * @param file
     * @param version
     * @throws SQLException
     * @throws DocumentException
     */
    public void loadXml(File file, String version) throws DocumentException, SQLException {
        this.loadXml(file, null, version);
        this.doInsert();
    }

    /**
     * 加载文件夹中配置工具生成的文件
     * @param file
     * @param version
     * @throws DocumentException
     * @throws SQLException
     */
    public void loadConfigXml(File file, String version) throws DocumentException, SQLException {
        String configFile = ConfigUtils.getConfigValue("configfile.etherlist", "ether_TopoInfo.xml,ether_Config.xml,ether_AppInfo.xml");
        String[] arr = configFile.split(",");
        Set<String> fileSet = new HashSet<>();
        for (String f : arr) {
            fileSet.add(f);
        }
        this.loadXml(file, version, fileSet);
    }

    /**
     * 加载文件夹中指定的文件
     * @param file
     * @param version
     * @throws DocumentException
     * @throws SQLException
     */
    public void loadSpecifiedXml(File file, String version) throws DocumentException, SQLException {
        String configFile = ConfigUtils.getConfigValue("configfile.list", "TopoInfo.xml,AppInfo.xml");
        String[] arr = configFile.split(",");
        Set<String> fileSet = new HashSet<>();
        for (String f : arr) {
            fileSet.add(f);
        }
        this.loadXml(file, version, fileSet);

        String etherConfigFile = ConfigUtils.getConfigValue("configfile.etherlist", "ether_TopoInfo.xml,ether_Config.xml,ether_AppInfo.xml");
        String[] etherArr = etherConfigFile.split(",");
        Set<String> etherFileSet = new HashSet<>();
        for (String f : etherArr) {
            etherFileSet.add(f);
        }
        this.loadXml(file, "ether2.0", etherFileSet);
    }

    public void loadXml(File file, String version, Set<String> fileSet) throws DocumentException, SQLException {
        if (this.entityId == null) {
            this.entityId = this.icdMgrDao.getMaxICDEntityId();
            if (this.entityId == null) {
                this.entityId = 1;
            } else {
                this.entityId++;
            }
        }
        File[] files = file.listFiles();
        for (File child : files) {
            if (fileSet.contains(child.getName())) {
                ICDEntity xmlFile = this.buildICDEntity(this.entityId++, child.getName(), "XML", null, version);
                this.entities.add(xmlFile);
                //分批导入数据库
                if (this.entities.size() > 2000) {
                    this.doInsert();
                }
                //解析XML文件
                Document doc = this.reader.read(child);
                this.buildElement(doc.getRootElement(), null, xmlFile);
            }
        }
        this.doInsert();
    }

    public void loadICDXrefOnly(File file, String version) throws DocumentException, SQLException {
        this.loadXml(file, null, version);
        this.doInsertXrefOnly();
    }

    /**
     * @param file
     * @throws DocumentException
     * @throws SQLException
     */
    void loadXml(File file, Integer parentId, String version) throws DocumentException, SQLException {
        if (this.entityId == null) {
            this.entityId = this.icdMgrDao.getMaxICDEntityId();
            if (this.entityId == null) {
                this.entityId = 1;
            } else {
                this.entityId++;
            }
        }
        if (file.isDirectory()) {
            CommonToolUtil.println("Searching folder " + file.getAbsolutePath());
            ICDEntity folder = this.buildICDEntity(this.entityId++, file.getName(), "FOLDER", parentId, version);
            this.entities.add(folder);
            File[] files = file.listFiles();
            for (File child : files) {
                this.loadXml(child, folder.getId(), version);
            }
        } else {
            if (isXml(file)) {
                ICDEntity xmlFile = this.buildICDEntity(this.entityId++, file.getName(), "XML", parentId, version);
                this.entities.add(xmlFile);
                //分批导入数据库
                if (this.entities.size() > 2000) {
                    this.doInsert();
                }
                //解析XML文件
                Document doc = this.reader.read(file);
                this.buildElement(doc.getRootElement(), null, xmlFile);
            }
        }
    }

    /**
     * @param element
     * @param prnt
     * @param xmlFile
     */
    void buildElement(Element element, ICDEntity prnt, ICDEntity xmlFile) {
        ICDEntity xmlEntity = this.buildICDEntity(this.entityId++, null, element.getName(), null, xmlFile.getVersion());
        xmlEntity.setFileName(xmlFile.getName());
        if (prnt != null) {
            xmlEntity.setPrntGuid(prnt.getGuid());
            xmlEntity.setPrntId(prnt.getId());
        }
        //解析标签属性
        if (CollectionUtils.isEmpty(element.attributes())) {
            //处理无属性的标签，如"<AppInfo>"、"<EndSystems>"
            xmlEntity.setName(element.getName());
            xmlEntity.setGuid("-");
        } else {
            for (Object attr : element.attributes()) {
                Attribute a = (Attribute) attr;
                String attrName = a.getName();
                if ("name".equalsIgnoreCase(attrName)) {
                    xmlEntity.setName(a.getValue());
                } else if ("guid".equalsIgnoreCase(attrName)) {
                    xmlEntity.setGuid(a.getValue());
                } else {
                    xmlEntity.getAttributes().put(a.getName(), a.getValue());
                }
            }
            if (StringUtils.isEmpty(xmlEntity.getGuid())) {
                String guid = xmlEntity.getAttributes().get("AppID");
                if (null == guid) {
                    guid = xmlEntity.getAttributes().get("MsgID");
                }
                if (null == guid) {
                    guid = xmlEntity.getAttributes().get("MessageDestID");
                }
                if (null == guid) {
                    guid = CommonToolUtil.generateUUID();
                }
                xmlEntity.setGuid(guid);
            }
        }
        String content = element.getText();
        if (CommonToolUtil.isText(content)) {
            xmlEntity.getAttributes().put("Content", content);
        }
        this.entities.add(xmlEntity);
        prnt = xmlEntity;
        for (Object obj : element.elements()) {
            this.buildElement((Element) obj, prnt, xmlFile);
        }
    }

    /**
     * @throws SQLException
     */
    void doInsert() throws SQLException {
        if (CollectionUtils.isEmpty(this.entities)) {
            return;
        }
        CommonToolUtil.println(" Do batch insert, batch size: " + this.entities.size() + ", first id of batch is " + this.entityId);
        this.icdMgrDao.insertEntities(this.entities);
        this.icdMgrDao.insertEntityAttrs(this.entities);
        this.icdMgrDao.insertEntityXrefs(this.xrefs);
        this.xrefs.clear();
        this.entities.clear();
    }

    void doInsertXrefOnly() throws SQLException {
        CommonToolUtil.println(" Do batch insert, batch size: " + this.xrefs.size() + ", first id of batch is " + this.entityId);
        this.icdMgrDao.insertEntityXrefs(this.xrefs);
        this.xrefs.clear();
        this.entities.clear();
    }

    /**
     * @param id
     * @param name
     * @param type
     * @param prntId
     * @return
     */
    private ICDEntity buildICDEntity(int id, String name, String type, Integer prntId, String version) {
        ICDEntity entity = new ICDEntity();
        entity.setId(id);
        entity.setName(name);
        entity.setType(type);
        entity.setVersion(version);
        if (prntId != null) {
            entity.setPrntId(prntId);
        }
        return entity;
    }

    public void clearICDEntity() throws Exception {
        this.icdMgrDao.clearICDTables();
    }
}

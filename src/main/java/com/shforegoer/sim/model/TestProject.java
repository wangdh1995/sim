package com.shforegoer.sim.model;

public class TestProject {

    private String projectName;

    private String dbUrl;

    public TestProject() {
    }

    public TestProject(String projectName) {
        this.projectName = projectName;
    }

    public TestProject(String projectName, String dbUrl) {
        this.projectName = projectName;
        this.dbUrl = dbUrl;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getDbUrl() {
        return dbUrl;
    }

    public void setDbUrl(String dbUrl) {
        this.dbUrl = dbUrl;
    }

}

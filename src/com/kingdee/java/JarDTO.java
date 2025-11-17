package kd.devops.trace.common.dto;

/**
 * @author ：azure_xue
 * @version : 1.0
 * @date ：Created in 2021/9/9 14:45
 * @description ：jar数据传输对象
 * @modified By：
 */
public class JarDTO {
       private String jarId = "";
       private String jarName = "";
       private String jarVerson = "";
       private String buildTime = "";
       private String buildNum = "";
       private String branchName = "";
       private String commitId = "";
       private String lastCommiter = "";
       private String buildJDK = "";
       private String buildImage = "";
       private String buildTool = "";
       private String projectName = "";
       private String cloudName = "";
       private String appName = "";
       private String scmUrl = "";

    public String getJarId() {
        return jarId;
    }

    public void setJarId(String jarId) {
        this.jarId = jarId;
    }

    public String getJarName() {
        return jarName;
    }

    public void setJarName(String jarName) {
        this.jarName = jarName;
    }

    public String getJarVerson() {
        return jarVerson;
    }

    public void setJarVerson(String jarVerson) {
        this.jarVerson = jarVerson;
    }

    public String getBuildTime() {
        return buildTime;
    }

    public void setBuildTime(String buildTime) {
        this.buildTime = buildTime;
    }

    public String getBuildNum() {
        return buildNum;
    }

    public void setBuildNum(String buildNum) {
        this.buildNum = buildNum;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public String getCommitId() {
        return commitId;
    }

    public void setCommitId(String commitId) {
        this.commitId = commitId;
    }

    public String getLastCommiter() {
        return lastCommiter;
    }

    public void setLastCommiter(String lastCommiter) {
        this.lastCommiter = lastCommiter;
    }

    public String getBuildJDK() {
        return buildJDK;
    }

    public void setBuildJDK(String buildJDK) {
        this.buildJDK = buildJDK;
    }

    public String getBuildImage() {
        return buildImage;
    }

    public void setBuildImage(String buildImage) {
        this.buildImage = buildImage;
    }

    public String getBuildTool() {
        return buildTool;
    }

    public void setBuildTool(String buildTool) {
        this.buildTool = buildTool;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getCloudName() {
        return cloudName;
    }

    public void setCloudName(String cloudName) {
        this.cloudName = cloudName;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getScmUrl() {
        return scmUrl;
    }

    public void setScmUrl(String scmUrl) {
        this.scmUrl = scmUrl;
    }
}

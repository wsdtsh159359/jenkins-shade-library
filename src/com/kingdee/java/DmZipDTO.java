package kd.devops.trace.common.dto;

import kd.devops.trace.common.util.daoutil.FieldId;

/**
 * @author ：azure_xue
 * @version :
 * @date ：Created in 2021/9/9 15:40
 * @description ：元数据zip包数据传输对象
 * @modified By：
 */
public class DmZipDTO {
    @FieldId("id")
    private String pkValue;
    @FieldId("dmzipid")
    private String dmZipId = "";
    @FieldId("dmzipname")
    private String dmZipName = "";
    @FieldId("generatetool")
    private String generateTool = "";
    @FieldId("generatenum")
    private String generateNum = "";
    @FieldId("generatetime")
    private String generateTime = "";
    @FieldId("artifactoryurl")
    private String artifactoryUrl = "";
    @FieldId("uploadtime")
    private String uploadTime = "";
    @FieldId("branchname")
    private String branchName = "";
    @FieldId("commitid")
    private String commitId = "";
    @FieldId("triggername")
    private String triggerName = "";
    @FieldId("projectname")
    private String projectName = "";
    @FieldId("cloudname")
    private String cloudName = "";
    @FieldId("appname")
    private String appName = "";
    @FieldId("scmurl")
    private String scmUrl = "";

    public String getPkValue() {
        return pkValue;
    }

    public String getDmZipId() {
        return dmZipId;
    }

    public void setDmZipId(String dmZipId) {
        this.dmZipId = dmZipId;
    }

    public String getDmZipName() {
        return dmZipName;
    }

    public void setDmZipName(String dmZipName) {
        this.dmZipName = dmZipName;
    }

    public String getGenerateTool() {
        return generateTool;
    }

    public void setGenerateTool(String generateTool) {
        this.generateTool = generateTool;
    }

    public String getGenerateNum() {
        return generateNum;
    }

    public void setGenerateNum(String generateNum) {
        this.generateNum = generateNum;
    }

    public String getGenerateTime() {
        return generateTime;
    }

    public void setGenerateTime(String generateTime) {
        this.generateTime = generateTime;
    }

    public String getArtifactoryUrl() {
        return artifactoryUrl;
    }

    public void setArtifactoryUrl(String artifactoryUrl) {
        this.artifactoryUrl = artifactoryUrl;
    }

    public String getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(String uploadTime) {
        this.uploadTime = uploadTime;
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

    public String getTriggerName() {
        return triggerName;
    }

    public void setTriggerName(String triggerName) {
        this.triggerName = triggerName;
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

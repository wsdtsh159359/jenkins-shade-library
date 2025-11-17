package kd.devops.trace.common.dto;

import kd.devops.trace.common.util.daoutil.FieldId;

/**
 * @author ：azure_xue
 * @version : 1.0
 * @date ：Created in 2021/9/9 14:13
 * @description ：appzip数据传输对象
 * @modified By：
 */

public class AppZipDTO {
    @FieldId("id")
    String pkValue;
    @FieldId("appzipid")
    private String appZipId = "";
    @FieldId("appzipname")
    private String appZipName = "";
    @FieldId("projectname")
    private String projectName = "";
    @FieldId("cloudname")
    private String cloudName = "";
    @FieldId("appname")
    private String appName = "";
    @FieldId("generatetime")
    private String generateTime = "";
    @FieldId("generatenum")
    private String generateNum = "";
    @FieldId("branchname")
    private String branchName = "";
    @FieldId("commitid")
    private String commitId = "";
    @FieldId("artifactoryurl")
    private String artifactoryUrl = "";
    @FieldId("uploadtime")
    private String uploadTime = "";
    @FieldId("triggername")
    private String triggerName = "";
    @FieldId("scmurl")
    private String scmUrl = "";
    public String getPkValue() {
        return pkValue;
    }
    public String getScmUrl() {
        return scmUrl;
    }

    public void setScmUrl(String scmUrl) {
        this.scmUrl = scmUrl;
    }

    public String getAppZipId() {
        return appZipId;
    }

    public void setAppZipId(String appZipId) {
        this.appZipId = appZipId;
    }

    public String getAppZipName() {
        return appZipName;
    }

    public void setAppZipName(String appZipName) {
        this.appZipName = appZipName;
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

    public String getGenerateTime() {
        return generateTime;
    }

    public void setGenerateTime(String generateTime) {
        this.generateTime = generateTime;
    }

    public String getGenerateNum() {
        return generateNum;
    }

    public void setGenerateNum(String generateNum) {
        this.generateNum = generateNum;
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

    public String getTriggerName() {
        return triggerName;
    }

    public void setTriggerName(String triggerName) {
        this.triggerName = triggerName;
    }
}

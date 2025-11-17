package com.kingdee
import groovy.json.*

/**
 * 获取通行令牌
 * @return [description]
 */
def getAppToken(){
       def appTokenRq=httpRequest acceptType: 'APPLICATION_JSON',
            consoleLogResponseBody: true,
            contentType: 'APPLICATION_JSON',
            httpMode: 'POST',
            ignoreSslErrors: true,
            requestBody: '''{
                "appId": "trace",
                "appSecuret": "Untitled-1.avi123456",
                "tenantid": "devops",
                "accountId": "1543805405760606521",
                "language": "zh_CN"
            }''',
            responseHandle: 'LEAVE_OPEN',
            url: "https://devops.kingdee.com:8000/api/getAppToken.do"
    wrapAsMultipart: false
    echo "获取到的访问令牌:"
    echo "${appTokenRq.content}"
    def app_content_json = readJSON text: appTokenRq.content
    def apptokon=app_content_json['data'].app_token
    echo "${apptokon}"
    return apptokon
}


/**
 * 通过通行令牌获取访问令牌
 * @param  apptokon [description]
 * @return          [description]
 */
def getAccesstoken(){
         def apptokon=getAppToken()
      def accessTokenRq=httpRequest acceptType: 'APPLICATION_JSON',
            consoleLogResponseBody: true,
            contentType: 'APPLICATION_JSON',
            httpMode: 'POST',
            ignoreSslErrors: true,
            requestBody: """{
                                "user":"13848905872",
                                "apptoken":"${apptokon}",
                                "tenantid":"devops",
                                "accountId":"1543805405760606521"
                                }""",
            responseHandle: 'LEAVE_OPEN',
            url: "https://devops.kingdee.com:8000/api/login.do",
            wrapAsMultipart: false
    def accessToken_content_json = readJSON text: accessTokenRq.content
    def accessToken=accessToken_content_json['data'].access_token
    return accessToken
}


/**
 * 上传构建制品信息
 * @param  buildInfo [description]
 * @return           [description]
 */
def uploadBuildArtInfo(cloudName,appName,branchName,buildNum,scmUrl,commitId,artifactoryUrl,triggerName,buildTime,uploadTime,imageTag,sql_build_version,appMD5,dmMD5,dlType,featureName,jfrogKey,productNum){
    def accesstoken=getAccesstoken()
    def buildInfo=getBuildInfoJsonStr(cloudName,appName,branchName,buildNum,scmUrl,commitId,artifactoryUrl,triggerName,buildTime,uploadTime,imageTag,sql_build_version,appMD5,dmMD5,dlType,featureName,jfrogKey,productNum)
    httpRequest acceptType: 'APPLICATION_JSON',
            consoleLogResponseBody: true,
            contentType: 'APPLICATION_JSON',
            customHeaders: [[name: 'accesstoken', value: "${accesstoken}"]],
            httpMode: 'POST',
            ignoreSslErrors: true,
            requestBody: buildInfo,
            responseHandle: 'LEAVE_OPEN',
            url: "https://devops.kingdee.com:8000/kapi/app/trace/uploadBuildArtInfo",
            wrapAsMultipart: false
}



/**
 * 获取构建信息json
 * @param  cloudName 云名称
 * @param  appName 应用名称
 * @param  branchName 分支名称
 * @param   buildNum  构建编号
 * @param scmUrl 源码库地址
 * @param commitId 提交记录ID
 * @param artifactoryUrl 制品库URL
 * @param triggerName 流水线处罚人
 * @param buildTime 构建时间
 * @param uploadTime 上传时间
 * @param imageTag 镜像名称
 * @param sql_build_version sql版本
 * @return             
 */
def getBuildInfoJsonStr(cloudName,appName,branchName,buildNum,scmUrl,commitId,artifactoryUrl,triggerName,buildTime,uploadTime,imageTag,sql_build_version,appMD5,dmMD5,dlType,featureName,jfrogKey,productNum){
    module_name="${cloudName}-${appName}"
    jarPath="/project/code/build/${module_name}/jar"
    // jarZipExsit=fileExists "${WORKSPACE}/project/zip/${module_name}.zip"
    def jarZipExsit=findFiles glob: "**/project/zip/${module_name}.zip"
    List<AppZip> appZipList = []
    //如果存在jar包zip文件
    if(jarZipExsit){
        echo "存在jar包，开始拼接appZipList"
        AppZip  appZip=new AppZip()
        echo "开始AppZip赋值"
        appZip.setAppZipId("${module_name}.${branchName}.${buildNum}");
        appZip.setAppZipName("${module_name}.zip");
        appZip.setProjectName(module_name);
        appZip.setCloudName(cloudName);
        appZip.setAppName(appName);
        appZip.setGenerateTime(buildTime+"");
        appZip.setGenerateNum(buildNum);
        appZip.setBranchName(branchName);
        appZip.setScmUrl(scmUrl);
        appZip.setCommitId(commitId);
        appZip.setArtifactoryUrl(artifactoryUrl);
        appZip.setUploadTime(uploadTime+"");
        appZip.setTriggerName(triggerName);
        appZip.setAppMD5(appMD5);
        appZip.setProductNum(productNum)
        GeneralField generalField = new GeneralField()
        generalField.setBuildImageVersion(imageTag)
        generalField.setDlType(dlType)
        generalField.setDependcyFeatureName(featureName)
        generalField.setJfrogKey(jfrogKey)
        appZip.setGeneralField(generalField)
        echo "存在jar包，开始拼接appZipList"
        List<JarDTO> jarList = []
        JarDTO jarDTO;
        def files = findFiles glob: "**/${jarPath}/*.jar"
        echo "当前查询到jar包：${files}"
        for (def i=0; i<files.length; i++) {
            jarFilePath = "${files[i].path}" 
            echo "当前jar文件夹路径:${jarFilePath}"      
            jarPath = "${env.WORKSPACE}" + "/" + jarFilePath
            echo "当前jar路径:${jarPath}"
            jarManiFest = readManifest file: jarPath
            jarDTO=new JarDTO()
            jarDTO.setJarId(jarManiFest.main['jarId']);
            def sr=jarPath.tokenize("/")
            def name=sr[sr.size()-1]
            jarDTO.setJarName(name);
            jarDTO.setJarVerson("1.0.0-SNAPSHOT");
            jarDTO.setBuildTime(buildTime+"");
            jarDTO.setBuildNum(buildNum);
            jarDTO.setBranchName(branchName);
            jarDTO.setCommitId(commitId);
            jarDTO.setLastCommiter(triggerName);
            jarDTO.setBuildJDK("1.8.0_121 (Oracle Corporation 25.121-b13)");
            jarDTO.setBuildImage("172.17.54.12:1180/devops/build:${imageTag}");
            jarDTO.setBuildTool("Gradle 3.2.1");
            jarDTO.setProjectName(module_name);
            jarDTO.setCloudName(cloudName);
            jarDTO.setAppName(appName);
            jarDTO.setScmUrl(scmUrl);
            jarList.add(jarDTO)
        }
        appZip.setJarList(jarList);
        appZipList.add(appZip)
    }
    def dmZipExsit=findFiles glob: "**/project/zip/*${module_name}-dm-${sql_build_version}.zip"
    List<DmZipDTO> dmZipList = []
    if(dmZipExsit){
        DmZipDTO dto=new DmZipDTO()
        dto.setDmZipId("${module_name}-dm-${sql_build_version}.${branchName}.${buildNum}");
        dto.setDmZipName("${module_name}-dm-${sql_build_version}.zip");
        dto.setGenerateTool("bos-upgrade-1.0.jar");
        dto.setGenerateNum(buildNum);
        dto.setGenerateTime(buildTime+"");
        dto.setArtifactoryUrl(artifactoryUrl);
        dto.setUploadTime(uploadTime+"");
        dto.setBranchName(branchName);
        dto.setCommitId(commitId);
        dto.setTriggerName(triggerName);
        dto.setProjectName(module_name);
        dto.setCloudName(cloudName);
        dto.setAppName(appName);
        dto.setScmUrl(scmUrl);
        dto.setDmMD5(dmMD5);
        dto.setProductNum(productNum)
        dmZipList.add(dto)
    }
    def buildArtInfo = new BuildArtInfo(dmZipList,appZipList)
    downLoadSpec = new JsonBuilder( buildArtInfo ).toPrettyString()
    print downLoadSpec
    return downLoadSpec
}




class  JarDTO{
    String jarId
    String jarName
    String jarVerson
    String buildTime
    String buildNum
    String branchName
    String commitId
    String lastCommiter
    String buildJDK
    String buildImage
    String buildTool
    String projectName
    String cloudName
    String appName
    String scmUrl
    JarDTO(){}
    JarDTO(def jarId,def jarName,def jarVerson,def buildTime,def buildNum,def branchName,def commitId,def lastCommiter,def buildJDK,def buildImage,def buildTool,def projectName,def cloudName,def appName,def scmUrl){
        this.jarId = jarId
        this.jarName = jarName
        this.jarVerson = jarVerson
        this.buildTime = buildTime
        this.buildNum = buildNum
        this.branchName = branchName
        this.commitId = commitId
        this.lastCommiter = lastCommiter
        this.buildJDK = buildJDK
        this.buildImage = buildImage
        this.buildTool = buildTool
        this.projectName = projectName
        this.cloudName = cloudName
        this.appName = appName
        this.scmUrl = scmUrl
    }

}


class DmZipDTO{
    String dmZipId
    String dmZipName
    String generateTool
    String generateNum
    String generateTime
    String artifactoryUrl
    String uploadTime
    String branchName
    String commitId
    String triggerName
    String projectName
    String cloudName
    String appName
    String scmUrl
    String dmMD5
    String productNum
    DmZipDTO(){}
    DmZipDTO(def dmZipId,def dmZipName,def generateTool,def generateNum,def generateTime,def artifactoryUrl,def uploadTime,def branchName,def commitId,def triggerName,def projectName,def cloudName,def appName,def scmUrl,def dmMD5,def productNum){
        this.dmZipId = dmZipId
        this.dmZipName = dmZipName
        this.generateTool = generateTool
        this.generateNum = generateNum
        this.generateTime = dmZipId
        this.artifactoryUrl = artifactoryUrl
        this.uploadTime = uploadTime
        this.branchName = branchName
        this.commitId = commitId
        this.triggerName = triggerName
        this.projectName = projectName
        this.cloudName = cloudName
        this.appName = appName
        this.scmUrl = scmUrl
        this.dmMD5 = dmMD5
        this.productNum = productNum
    }
}

class AppZip{
    String  appZipId
    String  appZipName
    String  projectName
    String  cloudName
    String  appName
    String  generateTime
    String  generateNum
    String  branchName
    String  scmUrl
    String  commitId
    String  artifactoryUrl
    String  uploadTime
    String  triggerName
    List<JarDTO> jarList = []
    String appMD5
    GeneralField generalField
    String productNum
    AppZip(){}
    AppZip(def appZipId,def appZipName,def projectName,def appcloudName,def appName,def generateTime,def generateNum,def branchName,def scmUrl,def commitId,def artifactoryUrl,def uploadTime,def triggerName,def dmZipDTOs,def appMD5,def generalField,def productNum){
        this.appZipId = appZipId
        this.appZipName = appZipName
        this.projectName = projectName
        this.cloudName = cloudName
        this.appName = appName
        this.generateTime = generateTime
        this.generateNum = generateNum
        this.branchName = branchName
        this.scmUrl = scmUrl
        this.commitId = commitId
        this.artifactoryUrl = artifactoryUrl
        this.uploadTime = uploadTime
        this.triggerName = triggerName
        this.dmZipDTOs = dmZipDTOs
        this.appMD5=appMD5
        this.generalField = generalField
        this.productNum = productNum
    }
}


class BuildArtInfo{
    List<DmZipDTO> dmZipList = []
    List<AppZip> appZipList = []
    BuildArtInfo(){}
    BuildArtInfo(def dmZipList,def appZipList){
        this.dmZipList=dmZipList
        this.appZipList=appZipList
    }
}

class GeneralField  {
    String buildImageVersion;
    String jfrogKey;
    String dlType;
    String dependcyFeatureName;
}
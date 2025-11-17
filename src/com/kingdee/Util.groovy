package com.kingdee


enum BranchTypes {
    task, feature,hotfix,stable
}
enum ProtectBranchs{
    patch,release
}

/**
 * 允许自动构建的分支，hotfix除外
 */
enum AllowAutoBuildBranchs{
   feature,feature_dev,feature_sit,release
}



/**
 * 获取真实参数值(针对容器化构建因资源问题导致的异常中断执行重试)
 * @param  envValue    环境变量值
 * @param  paramsValue job任务参数值
 * @return             [description]
 */
def getValue(envValue,paramsValue){
    if(envValue){
        return envValue
    }else{
        return paramsValue
    }

}


/**
 * 检查当前分支是否可以构建
 * 目前只支持这几种分支构建
 * feature,
 * feature_dev,
 * feature_sit,
 * patch,
 * release,
 * hotfix_*
 * @param  branchName [description]
 * @return            [description]
 */
def branchesAllowBuildChecks(branchName){
    //1.判断是否hotfix类型
    if(branchName.startsWith("hotfix_")||branchName.startsWith("stable_")){
       echo "hotfix/stable分支，允许构建！"
    }else if(branch in AllowAutoBuildBranchs.values().collect { it -> it.name() }){
       if(branchName!=branch){
          error "当前分支名不符合规范，不支持构建！目前只支持feature,feature_dev,feature_sit,release及hotfix_*/stable_*分支构建！" 
       }else{
          echo "${branchName}分支，允许构建！"
       }
    }
    
}

/**
 * 传入分支名称，判断是否合法，如果合法就返回分支的类型，不合法就抛出错误
 * @param branch
 * @return
 */
def checkBranchType(branch) {
    branchType = branch.contains('_') ? branch.split('_')[0] : branch
    if (branchType in BranchTypes.values().collect { it -> it.name() }) {
        return branchType
    }
    if (branchType in ProtectBranchs.values().collect { it -> it.name() }) {
        if(branch==branchType){
            return branchType
        }
    }
    error "请按照分支命名规范，合理创建分支名称！！！当前分支名：${branch}"
}


/**
 * 获取各领域的jenkins master在k8s中的svc端口
 * @param  domainName [description]
 * @return            [description]
 */
def  getDomainK8sSvcPort(domainName){
    if(domainName == 'fi'){
        port=30012
    }else if(domainName == 'scm'){
        port=30010
    }else if(domainName == 'hr'){
        port=30011
    }else if(domainName == 'other'){
        port=30013
    }else if(domainName == 'bos'){
        port=30014
    }
    return port;
}



/**
 * 获取k8s持久存储卷名称
 * @param branch 分支名称
 * @return [description]
 */
//def getPvName(branch) {
//    if (branch.equals('sit')) {
//        pvName = "patch${params.domainName}"
//    } else if (branch.equals('release')||branch.startsWith('hotfix_')) {
//        pvName = "baseline${params.domainName}"
//    } else {
//        pvName = "dev${params.domainName}"
//    }
//    return pvName
//}

/**
 * 获取sonarqube 地址
 * @param  domainName [description]
 * @return            [description]
 */
String getSonarqubeURIByDomain(domainName){
    if(domainName=="fi"){
       sonarPath="http://172.17.201.20:30900/fi/sonarqube"
    }else if(domainName=="scm"){
       sonarPath="http://172.17.201.20:30898/scm/sonarqube"
    }else if(domainName=="hr"){
       sonarPath="http://172.17.201.20:30899/hr/sonarqube"
    }else if(domainName=="other"){
       sonarPath="http://172.17.201.20:30901/other/sonarqube"
    }else if(domainName=="bos"){
       sonarPath="http://172.17.201.20:30902/bos/sonarqube"
    }else{
       sonarPath="http://172.17.54.43:9000/sonarqube"
    }
    return sonarPath
}



/**
 * 根据领域名称获取sonarqube服务端全局环境变量
 * @param  domainName [description]
 * @return            [description]
 */
String getSonarqubeByDomain(domainName){
    if(domainName=="fi"){
       sonarEnv="${env.sonarServerFi}"
    }else if(domainName=="scm"){
       sonarEnv="${env.sonarServerScm}"
    }else if(domainName=="hr"){
       sonarEnv="${env.sonarServerHr}"
    }else if(domainName=="other"){
       sonarEnv="${env.sonarServerOther}"
    }else if(domainName=="bos"){
       sonarEnv="${env.sonarServerBos}"
    }else{
       sonarEnv="${env.sonarServer}"
    }
    return sonarEnv

}


/**
 * 根据分支名称获取构建镜像tag
 * @param  branch 分支清楚
 * @param  hotfixVersion hotfix版本号
 * @return 
 */
def getImageTag(branch,hotfixVersion){
    def tag
    if(branch.contains("feature")){
        if(branch.equals('feature_sit')){
             tag="${env.currentBuildImageVersion}" 
        }else{
             tag="${env.currentBuildImageVersion}" 
        }
    }else if(branch.equals('patch')||branch.equals('origin/sit')){
        tag="${env.currentBuildImageVersion}"
    }else if(branch.equals('release')||branch.equals('origin/release')){
        tag="${env.currentBuildImageVersion}"
    }else if(branch.startsWith("hotfix")||branch.startsWith("origin/hotfix")){
        tag=hotfixVersion
    }else if(branch.startsWith("stable")||branch.startsWith("origin/stable")){
        tag=branch.split("_")[2]
    }else if(branch.startsWith("ptc")||branch.startsWith("origin/ptc")){
        tag=branch.split("_")[2]
    }else if(branch.startsWith("cp")||branch.startsWith("origin/cp")){
        tag=branch.split("_")[2]
    }else if(branch.startsWith("patch_")||branch.startsWith("origin/patch_")){
        tag=branch.split("_")[1]
    }
    echo "当前构建镜像版本:${tag}"
    return tag

}

/**
 * BizBosExt应用分支名称检查，只接受
 * 2:patch
 * 3:release
 * 这三个分支的构建，其他都不行
 * @param  branchName [description]
 * @return            [description]
 */
def bizBosExtBranchNameCheck(branchName){
    def isTure=branchName.equalsIgnoreCase("patch")||branchName.equalsIgnoreCase("release")||branchName.startsWith("hotfix")
    if(isTure){
       echo "当前分支允许构建！"
    } else{
       error "当前分支名不符合规范，不支持构建！目前支持patch、release及hotfix等分支构建！"
    }
}

/**
 * 业务应用根据分支名称获取feature名称
 * @param  branch 分支名称
 * @param  patchVersion 补丁版本号
 * @return        [description]
 */
def getFeatureName(branchName,patchVersion){
    def branch=branchName.trim()
    echo "当前分支：${branch}"
    if (branch.equals('patch')||branch.equals('origin/patch')) {
       featureName = "patch${params.domainName}"
    } else if (branch.equals('release')||branch.equals('origin/release')) {
       featureName = "baseline"
    }else if(branch.startsWith("hotfix")||branch.startsWith("origin/hotfix")){
       featureName = "hotfix/${patchVersion}"
    }else if (branch.startsWith("ptc_")) {
       featureName.append("ptc/").append(branch);
    }else if (branch.startsWith("cp_")) {
       featureName.append("cp/").append(branch);
    }else if (branch.startsWith("patch_")) {
       featureName.append("patch_/").append(branch);
    }else{
       featureName = "dev${params.domainName}"
    }
    echo "当前featureName名称:${featureName}"
    return featureName
}


/**
 * 平台应用根据分支名称获取feature名称
 * @param  branch 分支名称
 * @param  featureNameTag 特性名称tag比如corelib、core、qing...
 * @param  patchVersion 补丁版本号
 * @return        [description]
 */
def getBosFeatureName(branchName,featureNameTag,patchVersion){
    def branch=branchName.trim()
    echo "当前分支：${branch}"
    if (branch.equals('patch')||branch.equals('origin/patch')) {
       featureName = "patch${featureNameTag}"
    } else if (branch.equals('release')||branch.equals('origin/release')) {
       featureName = "baseline"
    }else if(branch.startsWith("hotfix")||branch.startsWith("origin/hotfix")){
       featureName = "hotfix/${patchVersion}"
    } else if(branch.equals("feature_dev")||branch.equals("origin/feature_dev")){
       featureName = "feature_dev"
    }else if(branch.equals("feature_sit")||branch.equals("origin/feature_sit")){
       featureName = "feature_sit"
    }else if(branch.startsWith("stable")||branch.equals("origin/stable")){
        version=branch.split("_")[2]
        featureName = "stable/${version}"   
    }else if (branch.startsWith("ptc_")) {
        featureName.append("ptc/${branchName}")
    }else if (branch.startsWith("cp_")) {
        featureName.append("cp/${branchName}")
    }else if (branch.startsWith("patch_")) {
        featureName.append("patch_/${branchName}")
    }else {
       featureName = "dev${featureNameTag}"
    }
    echo "当前featureName名称:${featureName}"
    return featureName
}


/**
 * 获取平台应用的依赖库feature名称
 * @param  branch 分支名称
 * @param  featureNameTag 特性名称tag比如corelib、core、qing...
 * @param  patchVersion 补丁版本号
 * @return        [description]
 */
def getBosDependFeatureName(branchName,patchVersion){
    def branch=branchName.trim()
    if (branch.equals('patch')||branch.equals('origin/sit')) {
        featureName = "patchcore"
    }else if(branch.equals('release')||branch.equals('origin/release')) {
        featureName = "baseline"
    }else if(branch.startsWith("hotfix")||branch.startsWith("origin/hotfix")){
        featureName = "hotfix/${patchVersion}"
    }else if(branch.startsWith("stable")||branch.equals("origin/stable")) {
        version = branch.split("_")[2]
        featureName = "stable/${version}"
    }else if(branch.equals('feature_dev')||branch.equals('origin/feature_dev')){
        featureName = "feature_dev"
    }else if(branch.equals('feature_sit')||branch.equals('origin/feature_sit')){
        featureName = "feature_sit"
    }else if (branch.startsWith("ptc_")) {
        featureName="${branchName}"
    }else if (branch.startsWith("cp_")) {
        featureName="${branchName}"
    }else if (branch.startsWith("patch_")) {
        featureName="${branchName}"
    }else{
        featureName = "devcore"
    }
    return featureName
}



/**
 * 获取当前登录用户名称
 * @return [description]
 */
def getCurrentUser(){
    def specificCause = currentBuild.getBuildCauses('hudson.model.Cause$UserIdCause')
    def userName=""
    if (specificCause) {
        println("Executed by user $specificCause.userName") 
        userName="$specificCause.userName"
    }
    return userName
}


/**
 * 检查合入bizBosExt主干代码的分支名称
 * @param  sourceBranch 请求合入的分支
 * @param  targetBranch 目标合入分支
 * @return            [description]
 */
def checkBizBosExtMergeBranchName(sourceBranch,targetBranch){
    boolean isRight=sourceBranch.startsWith("feature")||sourceBranch.startsWith("hotfix")||sourceBranch.equals("patch")||sourceBranch.equals("release")
    if(!isRight){
       addGitLabMRComment comment: "**当前PR请求扫描分析状态：``失败``**![ignore](http://172.17.54.43/ignore.png),当前合入的源分支名称不符合规范，只允许feature、patch、hotfix这几类分支"
       updateGitlabCommitStatus name: 'review', state: 'failed' 
       error "当前合入的源分支名称不符合规范"
    }
    if(targetBranch.startsWith("feature")||targetBranch.startsWith("hotfix")||targetBranch.equals("master")){
       addGitLabMRComment comment: "**当前PR请求扫描分析状态：``忽略``**![ignore](http://172.17.54.43/ignore.png),本次合并不涉及sit及release分支" 
       updateGitlabCommitStatus name: 'review', state: 'success'
       error "当前合入的目标分支不涉及develop及release分支"
    }
}

/**
 * 根据分支名称，获取mvn上传jar包的环境变量
 * @param branchName
 */
def getMvnEnv(branch){
    def mvnEnv=""
    if (branch.equals('patch')||branch.equals('origin/sit')) {
        mvnEnv = "patch"
    }else if(branch.equals('release')||branch.equals('origin/release')) {
        mvnEnv = "release"
    }else if(branch.startsWith("hotfix")||branch.startsWith("origin/hotfix")){
      if(branch.equals('hotfix_hwbos2022H2')||branch.equals('origin/hotfix_hwbos2022H2')){
        mvnEnv="hr-hw"
      }else if(branch.equals('hotfix_haixin_bos0519')||branch.equals('origin/hotfix_haixin_bos0519')){
        mvnEnv = "stable-venus-haixin"
      }else if(branch.equals('hotfix_gpt_demo_0521')||branch.equals('origin/hotfix_gpt_demo_0521')){
        mvnEnv = "gptdemo"
      }else if(branch.equals('hotfix_6.0.0_20231008')||branch.equals('origin/hotfix_6.0.0_20231008')){
        mvnEnv = "release"  
      }else if(branch.equals('hotfix_byyy')||branch.equals('origin/hotfix_byyy')){
        mvnEnv = "byyy"  
      }else{
        mvnEnv="hotfix"
      }
    }else if(branch.equals('feature_dev')||branch.equals('origin/feature_dev')){
        mvnEnv = "feature_dev"
    }else if(branch.equals('stable_sp_5.0.011')||branch.equals('origin/stable_sp_5.0.011')){
        mvnEnv = "stable-venus"
    }else if(branch.equals('stable_ptc_5.0.011')||branch.equals('origin/stable_ptc_5.0.011')){
        mvnEnv = "stable-venus-ptc"
    }else if(branch.equals('feature_sit')||branch.equals('origin/feature_sit')){
        mvnEnv = "feature_sit"
    }else if(branch.startsWith("feature")||branch.startsWith("origin/feature")){
      mvnEnv = "feature"
    }else{
        mvnEnv = branch
    }
    echo "当前分支:${branch}"
    echo "当前mvn环境变量:${mvnEnv}"
    return mvnEnv

}
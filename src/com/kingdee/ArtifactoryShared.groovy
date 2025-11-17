package com.kingdee

import groovy.json.*




/**
 * 得到一个pattern
 * @param pattern 源路径
 * @param target  目标路径
 * @return
 */
def getOneSpec(pattern, target) {
    return """
      {
        "pattern": "${pattern}",
        "target": "${target}"
      }
      """
}


class SpecFile {
    String pattern
    String target
    Boolean flat
    // Boolean regexp

    SpecFile(def p, def t) {
        this.pattern = p
        this.target = t
    }
    SpecFile(def p, def t,def f) {
        this.pattern = p
        this.target = t
        this.flat=f
    }
    

}

class UploadOrDownLoadSpec {
    List<SpecFile> files = []
}



/**
 * 制品库分支特殊处理名称
 * @param  branchName [description]
 * @return            [description]
 */
def getArtifactoryBranchString(branchName,cloudName,appName){
    def str=branchName
    if(branchName.contains("feature")){
        str="feature/${cloudName}/${appName}/${branchName}"
    }else if(branchName.contains("hotfix")){
        str="hotfix/${cloudName}/${appName}/${branchName}"
    }else{
        str="${branchName}/${cloudName}/${appName}"
    }
    return str

}


/**
 * 上传构建依赖jar到各领域制品库
 * @param  workspace jenkins工作空间
 * @param  devName devfi、devscm..
 * @param  patchName patchfi、patchscm..
 * @param  cloudName 云名称
 * @param  appName   应用名称
 * @param  server    制品server
 * @return           [description]
 */
def uploadBizBosExtJarToDomainArtifactory(devName,patchName,cloudName,appName,server){
    //TODO 记得修改为生产制品库
    def uploadSpec = """{
        "files": [
          {
            "pattern": "${WORKSPACE}/project/code/build/${cloudName}-${appName}/jar/*.jar",
            "target": "cosmic-build-dependencies/${devName}/share/biz-build/biz-dev-env/mservice/lib/biz/"
          },
          {
            "pattern": "${WORKSPACE}/project/code/build/${cloudName}-${appName}/jar/*.jar",
            "target": "cosmic-build-dependencies/${patchName}/share/biz-build/biz-dev-env/mservice/lib/biz/"
          }
        ]
      }"""
    def info = Artifactory.newBuildInfo()
    info.env.capture = true
    try {
        info = server.upload(uploadSpec)
        server.publishBuildInfo(info)
    } catch (Exception e) {
        error "*****************上传构建jar失败*****************"
    }
}


/**
 * 上传构建依赖jar到各领域制品库
 * @param  workspace jenkins工作空间
 * @param  featureName feature_sit..
 * @param  cloudName 云名称
 * @param  appName   应用名称
 * @param  server    制品server
 * @return           [description]
 */
def uploadFeatureBizBosExtJar(featureName,cloudName,appName,server){
    //TODO 记得修改为生产制品库
    def uploadSpec = """{
        "files": [
          {
            "pattern": "${WORKSPACE}/project/code/build/${cloudName}-${appName}/jar/*.jar",
            "target": "cosmic-build-dependencies/${featureName}/share/biz-build/biz-dev-env/mservice/lib/biz/"
          }
        ]
      }"""
    def info = Artifactory.newBuildInfo()
    info.env.capture = true
    try {
        info = server.upload(uploadSpec)
        server.publishBuildInfo(info)
    } catch (Exception e) {
        error "*****************上传构建jar失败*****************"
    }
}



/**
 * 上传业务应用构建依赖jar到制品库
 * @param  workspace jenkins工作空间
 * @param  featureName 特性领域名称
 * @param  cloudName 云名称
 * @param  appName   应用名称
 * @param  server    制品server
 * @return           [description]
 */
def uploadBuildJarToArtifactory(featureName,cloudName,appName,server){
    //TODO 更新为生产制品库
    def uploadSpec = """{
        "files": [
          {
            "pattern": "${workspace}/project/code/build/${cloudName}-${appName}/jar/*.jar",
            "target": "cosmic-build-dependencies/${featureName}/share/biz-build/biz-dev-env/mservice/lib/biz/"
          }
        ]
      }"""
    def info = Artifactory.newBuildInfo()
    info.env.capture = true
    try {
        info = server.upload(uploadSpec)
        server.publishBuildInfo(info)
    } catch (Exception e) {
        error "*****************上传构建jar失败*****************"
    }
}


/**
 * 上传平台应用构建依赖jar到制品库
 * @param  workspace jenkins工作空间
 * @param  dependentPath 依赖目录名称
 * @param  cloudName 云名称
 * @param  appName   应用名称
 * @param  server    制品server
 * @return           [description]
 */
def uploadBosBuildJarToArtifactory(dependentPath,cloudName,appName,server){
    //TODO 更新为生产制品库
    def uploadSpec = """{
        "files": [
          {
            "pattern": "${workspace}/project/code/build/${cloudName}-${appName}/jar/*.jar",
            "target": "cosmic-build-dependencies/${dependentPath}/share/bos-build/bos-dev-env/mservice/lib/bos/"
          }
        ]
      }"""
    def info = Artifactory.newBuildInfo()
    info.env.capture = true
    try {
        info = server.upload(uploadSpec)
        server.publishBuildInfo(info)
    } catch (Exception e) {
        error "*****************上传构建jar失败*****************"
    }
}





/**
 * 下载制品库中最新构建的biz-bos-ext的jar包
 * @return [description]
 */
def downloadBizBosExtJar(featureName,key,downLoadPath,server){
    print "开始下载biz-bos-ext最新构建的jar"
    def spec = new UploadOrDownLoadSpec()
    spec.files << new SpecFile("cosmic-build-dependencies/${featureName}/share/biz-build/biz-dev-env/mservice/lib/biz/${key}*.jar","${downLoadPath}",true)
    downLoadSpec = new JsonBuilder( spec ).toPrettyString()
    server.download(downLoadSpec) 
}



/**
 * 上传biz-bos-ext压缩好的zip包到Jfrog artifactory
 * @param workspace [description] jenkins工作空间
 * @param module_name [description] 模块名称（cloud-app）
 * @param server [description] Jrog Artifactory服务
 * @return [description]
 */
def uploadBizBoxExtZipToArtiFactory(workspace, cloudName, appName, server, build_num, branch) {
    //生成两个buildInfo.yaml
    lock('writeLock'){
        def yaml = ['lastest_build_num': build_num]
        boolean buildInfoExsit=fileExists "${workspace}/project/buildInfo.yaml"
        if(!buildInfoExsit){
          writeYaml file: "${workspace}/project/buildInfo.yaml", data: yaml
        }
       
    }
    //得到上传的文件字符串
    def uploadSpec = getBizBosExtUploadSpec(workspace, cloudName, appName, build_num, branch)
    echo "${uploadSpec}"
    def info = Artifactory.newBuildInfo()
    info = server.upload(uploadSpec)
    info.env.capture = true
    server.publishBuildInfo(info)

}



/**
 * 得到上传文件的字符串
 * @param workspace [description] jenkins工作空间
 * @param cloudName [description] 云名称
 * @param appName [description] 应用名称
 * @param build_num [description] 构建编号
 * @param branch 分支名称集合
 * @return 上传制品的字符串
 */
def getBizBosExtUploadSpec(workspace,cloudName, appName, build_num, branchList) {
    def upload_path_head = ""
    def zipname = "${workspace}/biz-bos-ext.zip"
     def spec = new UploadOrDownLoadSpec()
    for(branch in branchList){
            def true_branch_name = branch
            def art_path = "cosmic-build-artifacts/${branch}/${cloudName}/${appName}"
            //根据分支名拼接不同的制品库目录
            if (true_branch_name.startsWith('feature') || true_branch_name.startsWith('hotfix')) {
                if(true_branch_name.startsWith('feature')){
                    true_branch_name = 'feature'
                }else{
                    true_branch_name='hotfix'
                }
                //记得修改为生产环境逻辑库名称
                art_path = "cosmic-build-artifacts/${true_branch_name}/${cloudName}/${appName}/${branch}"
            }
            //得到制品库中各个制品路径
            def javaPath="${art_path}/${build_num}/java/"
            
            def metaInfoPath="${art_path}/${build_num}/"
            def buildInfoPath="${art_path}/"
             //应用代码
            spec.files << new SpecFile("biz-bos-ext.zip", javaPath)
            //info文件
            spec.files << new SpecFile("${workspace}/project/metaInfo.yaml", metaInfoPath)
            spec.files << new SpecFile("${workspace}/project/buildInfo.yaml", buildInfoPath)
    }
    uploadSpec = new JsonBuilder( spec ).toPrettyString() //转为json
    return uploadSpec
}

/**
 * 下载java源文件到容器目录中
 * @param  workspace   [description] jenkins工作空间
 * @param  cloudName [description] 云名称
 * @param  appName    [description] 应用名称
 * @param  server      [description] Jrog Artifactory服务
 * @param  branch       分支编号
 * @return             [description]
 *
 */
def downloadJavaResourceFromJfrog(workspace,cloudName,appName,server,branch){
    def downloadSpec = """{
                 "files": [
                   {
                      "pattern": "cosmic-sonarscan-resource/${branch}/${cloudName}/${appName}/resource.zip",
                      "target": "${workspace}/"
                   }
                 ]
            }"""
    try {
        server.download(downloadSpec)
    } catch (Exception exception) {
        println exception.getMessage()
        throw new GroovyRuntimeException("*****************下载sonar扫描源码失败***************")
    }
}


/**
 * 上传java源文件到Jfrog artifactory
 * @param workspace [description] jenkins工作空间
 * @param cloudName [description] 云名称
 * @param appName [description] 应用名称
 * @param server [description] Jrog Artifactory服务
 * @param branch 分支编号
 * @return [description]*
 */
def uploadJavaResourceToJfrog(workspace, cloudName, appName, server, branch,pkPath) {
    def str=branch
    if(branch.contains("feature")){
        str="feature/${cloudName}/${appName}/${branch}"
    }else if(branch.contains("hotfix")){
        str="hotfix/${cloudName}/${appName}/${branch}"
    }else{
        str="${branch}/${cloudName}/${appName}"
    }
    def uploadSpec = """{
        "files": [
          {
            "pattern": "${pkPath}",
            "target": "cosmic-sonarscan-resource/${str}/"
          }
        ]
      }"""
    def info = Artifactory.newBuildInfo()
    info.env.capture = true
    try {
        info = server.upload(uploadSpec)
        server.publishBuildInfo(info)
    } catch (Exception e) {
        error "*****************上传sonar扫描源文件失败*****************"
    }
}


/**
 * 上传带平台应用带resource的jar到制品库，供研发本地debug使用
 * @param  server [description]
 * @param  pkPath [description]
 * @return        [description]
 */
def uploadSourceJarToJfrog(server,branch,pkPath){
    def uploadSpec = """{
        "files": [
          {
            "pattern": "${pkPath}",
            "target": "cosmic-sources-jar-repo/${branch}/"
          }
        ]
      }"""
    def info = Artifactory.newBuildInfo()
    info.env.capture = true
    try {
        info = server.upload(uploadSpec)
        server.publishBuildInfo(info)
    } catch (Exception e) {
        error "*****************上传sources jar失败*****************"
    }
}




/**
 * 上传压缩好的zip包到Jfrog artifactory
 * @param workspace [description] jenkins工作空间
 * @param module_name [description] 模块名称（cloud-app）
 * @param server [description] Jrog Artifactory服务
 * @return [description]
 */
def uploadProductToArtiFactory(workspace, cloudName, appName, server, build_num, branch, options, sql_build_version) {
    //生成两个buildInfo.yaml
    def yaml = ['lastest_build_num': build_num]
    writeYaml file: "${workspace}/project/buildInfo.yaml", data: yaml
    //得到上传的文件字符串
    def uploadSpec = getUploadSpec(workspace, cloudName, appName, build_num, branch, options, sql_build_version)
    println uploadSpec
    def info = Artifactory.newBuildInfo()
    info = server.upload(uploadSpec)
    info.number =build_num
    info.env.capture = true
    // 最大构建数量保持20
    // info.retention maxBuilds: 20
    // 最长保持15天
    // info.retention maxDays: 15
    server.publishBuildInfo(info)
}



/**
 * 得到上传文件的字符串
 * @param workspace [description] jenkins工作空间
 * @param cloudName [description] 云名称
 * @param appName [description] 应用名称
 * @param build_num [description] 构建编号
 * @param branch 分支编号
 * @param options 构建选项（描述构建哪些制品）
 * @param sql_build_version 构建版本号
 * @return 上传制品的字符串
 */
def getUploadSpec(workspace, cloudName, appName, build_num, branch, options, sql_build_version) {
    def upload_path_head = ""
    //拼接出各个包的名字
    def test_module_in = "${params.unittestName}"
    if(!test_module_in?.trim()||test_module_in=="null"){
        test_module_in = "${params.type}-${cloudName}-${appName}-unittest"
    }

    String[] strs=test_module_in.split('-')
    //从testmodulename中得到modulename
    def module_name = getTestModuleName(strs)
    def test_module_name=test_module_in
    def demo_module_name = "${params.type}-${module_name}-demo"
    def web_module_name = "${cloudName}-${appName}-web"
    def zipname = '.zip'
    if (sql_build_version != null&& sql_build_version !="") {
        zipname = '-' + sql_build_version + zipname
    }
    def zipDir = "${workspace}/project/zip"
    def true_branch_name = branch
    def art_path = "cosmic-build-artifacts/${branch}/${cloudName}/${appName}"
    //根据分支名拼接不同的制品库目录
    if (true_branch_name.startsWith('feature') || true_branch_name.startsWith('hotfix')) {
        if(true_branch_name.startsWith('feature')){
            true_branch_name = 'feature'
        }else{
            true_branch_name='hotfix'
        }

        art_path = "cosmic-build-artifacts/${true_branch_name}/${cloudName}/${appName}/${branch}"
    }
    //得到制品库中各个制品路径
    def javaPath="${art_path}/${build_num}/java/"
    def datamodelPath="${art_path}/${build_num}/datamodel/"
    def metaInfoPath="${art_path}/${build_num}/"
    def buildInfoPath="${art_path}/"

    def spec = new UploadOrDownLoadSpec()
    //应用代码
    spec.files << new SpecFile("${zipDir}/${cloudName}-${appName}.zip", javaPath)
    spec.files << new SpecFile("${zipDir}/${cloudName}-${appName}-dm${zipname}", datamodelPath)
    //info文件
    spec.files << new SpecFile("${workspace}/project/metaInfo.yaml", metaInfoPath)
    spec.files << new SpecFile("${workspace}/project/buildInfo.yaml", buildInfoPath)

    //如果不是feature构建出来的包，就要打单元测试包和demo包
    if (options.contains('unittest')) {
        //单元测试
        spec.files << new SpecFile("${zipDir}/${test_module_name}.zip", javaPath)
        spec.files << new SpecFile("${zipDir}/${test_module_name}-dm${zipname}", datamodelPath)
    }
    if (options.contains('demo')) {
        //demo
        spec.files << new SpecFile("${zipDir}/${demo_module_name}-dm${zipname}", datamodelPath)
    }
    if (options.contains('web')) {
        //web
        spec.files << new SpecFile("${zipDir}/${web_module_name}.zip", javaPath)
    }
    uploadSpec = new JsonBuilder( spec ).toPrettyString() //转为json
    echo "当前要上传的zip："
    echo "${uploadSpec}"
    return uploadSpec
}


/**
 * 获取单元测试名称
 * @param  strs [description]
 * @return      [description]
 */
def getTestModuleName(String[] strs){
    def rel_cloud=strs[1]
    def index=2
    def res=rel_cloud
    while(!'unittest'.equals(strs[index])){
        res+='-'
        res+=strs[index]
        index+=1
    }
    return res
}



/**
 * 上传平台单元测试构建依赖jar到制品库
 * @param  workspace jenkins工作空间
 * @param  dependPath 依赖库名称
 * @param  test_module_name 单元测试名称
 * @param  server    制品server
 * @return           [description]
 */
def uploadBosUnitTestBuildJarToArtifactory(workspace,dependPath,test_module_name,server){
    def pattern="${workspace}/unittest/code/build/${test_module_name}/jar/*.jar"
    def uploadSpec = """{
        "files": [
          {
            "pattern": "${pattern}",
            "target": "cosmic-build-dependencies/${dependPath}/share/bos-build/bos-unittest-env/lib/bos/"
          }
        ]
      }"""
    def info = Artifactory.newBuildInfo()
    info.env.capture = true
    try {
        info = server.upload(uploadSpec)
        server.publishBuildInfo(info)
    } catch (Exception e) {
        error "*****************上传单元测试构建依赖jar失败*****************"
    }
}


/**
 * 下载平台依赖jar包到构建镜像中
 * @param  server      制品库
 * @param  featureName 特性目录名称
 * @return             
 */
def downloadBosJarToLocal(server,featureName){
    def isExsit=fileExists "${WORKSPACE}/project/code/package.json"
    if(!isExsit){
        echo "当前应用不存在在研jar依赖，也不存在单元测试依赖！"
    }else{
        def dependentcys = readJSON file: 'project/code/package.json'
        def props
        if(branch.startsWith("hotfix")||branch.startsWith("origin/hotfix")){
            props=dependentcys['hotfix']
        }else{
            props=dependentcys['develop']
        }
        if(props){
            //读取依赖配置文件
            // def bizDependentcy=props['biz']
            def bosDependentcy=props['bos']
            echo "当前平台依赖：${bosDependentcy}"
            def trdDependentcy=props['trd']
            //读取依赖配置文件
            def spec = new UploadOrDownLoadSpec()
            def hasUnittestDependency=props['hasUnittestDependency']
            // if(hasUnittestDependency){
            //     echo "有单元测试在研包需要下载"
            //     def unittestPath="${WORKSPACE}/unittestDependentcy/"
            //     spec.files << new SpecFile("cosmic-build-dependencies/${featureName}/share/biz-build/biz-unittest-env/mservice/lib/biz/*.jar","${unittestPath}",true)
            // }
            if(!"${bosDependentcy}".equals("null")){
                echo "有平台在研依赖包需要下载"
                def bosPath="${WORKSPACE}/bosDependentcy/"
                for(bos in bosDependentcy){
                    //TODO 修改为从bos
                    spec.files << new SpecFile("cosmic-build-dependencies/${featureName}/share/bos-build/bos-dev-env/mservice/lib/bos/${bos}*.jar","${bosPath}",true)
                }
            }
            if(!"${trdDependentcy}".equals("null")){
                echo "有第三方在研依赖包需要下载"
                def trdPath="${WORKSPACE}/trdDependentcy/"
                for(trd in trdDependentcy){
                    //TODO 修改为从bos
                    spec.files << new SpecFile("cosmic-build-dependencies/${featureName}/share/bos-build/bos-dev-env/mservice/lib/trd/${trd}*.jar","${trdPath}",true)
                }
            }
            if ((bosDependentcy&&bosDependentcy.size()>0)||(trdDependentcy&&trdDependentcy.size()>0)||hasUnittestDependency) {
                downLoadSpec = new JsonBuilder( spec ).toPrettyString() //转为json
                downloadBuildJarToLocal(server,downLoadSpec)
                echo "构建依赖包下载完成"
            }
            def bosExsit=fileExists "${WORKSPACE}/bosDependentcy/"
            if(bosExsit){
                sh "cp -rf ${WORKSPACE}/bosDependentcy/*.jar /home/jenkins/bos/"
            }
            def trdExsit=fileExists "${WORKSPACE}/trdDependentcy/"
            if(trdExsit){
                sh "cp -rf ${WORKSPACE}/trdDependentcy/*.jar /home/jenkins/trd/"
            }
            // def unittestExsit=fileExists "${WORKSPACE}/unittestDependentcy/"
            // if (unittestExsit) {
            //     sh "mkdir -p /home/jenkins/build-unittest/biz/"
            //     sh "cp -rf ${WORKSPACE}/unittestDependentcy/*.jar /home/jenkins/build-unittest/biz/"
            // }
        }else{
            echo "依赖配置文件属性值为空"
        }

    }

}



/**
 * 下载构建依赖jar到本地
 * @param  bizApps 业务应用名称
 * @param  bosApps 平台应用名称
 * @return
 */
def downloadBuildJarToLocal(server,downLoadSpec){
    def downloadSpec = """{
                ${downLoadSpec}
            }"""
    echo "${downloadSpec}"
    server.download(downLoadSpec)

}




/**
 * 下载多应用打包的平台应用最新构建的zip包
 * @param  server    [description]
 * @param  zipName   zip包名称
 * @param  branch    分支名称
 * @param  cloudName 云名称
 * @param  appName   应用名称
 * @return           [description]
 */
def getBosLatestBuildNum(server,zipName,branch,cloudName,appName){
    def buildNum=""
    def patternPath=getArtifactoryBranchString(branch,cloudName,appName)
    def downloadYmlSpec = """{
                 "files": [
                   {
                      "pattern": "cosmic-build-artifacts/${patternPath}/buildInfo.yaml",
                      "flat": "true",
                      "target": "${WORKSPACE}/yml/"
                   }
                 ]
            }"""
    server.download(downloadYmlSpec)
    def ymlExsit=fileExists "${WORKSPACE}/yml/buildInfo.yaml"
    if(ymlExsit){
        buildInfo = readYaml file: "${WORKSPACE}/yml/buildInfo.yaml"
        buildNum=buildInfo.lastest_build_num
    }
    return buildNum
}

/**
 * 下载平台相同zip包下面的其他应用构建制品
 * @param  featureName   特性分支名称
 * @param  localJarPath  下载到本地的jar包路径
 * @param  localDmPath   下载到本地的dm包路径
 * @param  otherAppNames 其他应用名称
 * @param  zipName       zip包名称
 * @param  branch        分支名称
 * @param  server        制品库对象
 * @param  cloudName     云名称
 * @param  appName       应用名称
 * @return               [description]
 */
def downLoadBosMultiAppArtifacts(featureName,localJarPath,localDmPath,zipName,branch,server,latestBuildNum){
    String[] zip=zipName.split("-")
    cloudName=zip[0]
    appName=zip[1]
    def headPath=getArtifactoryBranchPath(branch,cloudName,appName)
    def spec = new UploadOrDownLoadSpec()
    //应用代码
    // String[] otherAppNameStr=otherAppNames.split(",");
    // for(String app:otherAppNameStr){
    //    spec.files << new SpecFile("cosmic-build-dependencies/${featureName}/share/bos-build/bossdk/bos/${app}-*.jar","${localJarPath}",true)
    // }
    // def needDownloadDm=fileExists "${WORKSPACE}/project/zip/${zipName}-dm*.zip)"
    spec.files << new SpecFile("cosmic-build-artifacts/${headPath}/${latestBuildNum}/java/${zipName}*.zip","${localJarPath}",true)
    if(params.appType.equals("app")){
       //下载最新的dm包
       def pattern=""
       spec.files << new SpecFile("cosmic-build-artifacts/${headPath}/${latestBuildNum}/datamodel/*.zip","${localDmPath}",true)
    }
    downLoadSpec = new JsonBuilder( spec ).toPrettyString()
    echo "${downLoadSpec}"
    server.download(downLoadSpec) 
}




/**
 * 制品库分支特殊处理名称
 * @param  branchName 分支名称
 * @return            [description]
 */
def getArtifactoryBranchPath(branchName,cloudName,appName){
    def str=branchName
    if(branchName.contains("feature")){
        str="feature/${cloudName}/${appName}/${branchName}"
    }else if(branchName.contains("hotfix")){
        str="hotfix/${cloudName}/${appName}/${branchName}"
    }else{
        str="${branchName}/${cloudName}/${appName}"
    }
    return str

}

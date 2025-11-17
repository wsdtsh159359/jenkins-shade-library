package com.kingdee
import java.text.SimpleDateFormat



enum BranchType {
    task, feature, hotfix
}

enum ProtectBranch{
    patch,release
}



/**
 * 发送构建结果给开发者
 * @param  cosmicInterfaceUrl 苍穹接口地址URL
 * @param  email              开发者邮箱
 * @param  yzjSendUrl         云之家消息发送接口地址URL
 * @param  content            要发送的内容
 * @return                    [description]
 */
def sendBuildResultToDeveloper(cosmicInterfaceUrl,email,yzjSendUrl,content){
    def mobilePhone=getMobilePhoneByEmail(cosmicInterfaceUrl,email)
    if(mobilePhone){
        //url转码
        def urlContent=java.net.URLEncoder.encode(content, "UTF-8")
        invokeCrpInterface(yzjSendUrl,mobilePhone,urlContent)
    }else{
        echo "查询不到手机号码，无法发送消息通知"
    }
}


/**
* 发送构建消息到开发者
* @return [description]
*/
def invokeCrpInterface(yzjSendUrl,mobilePhone,content){
    httpRequest acceptType: 'APPLICATION_JSON',
            consoleLogResponseBody: true,
            contentType: 'APPLICATION_JSON',
            ignoreSslErrors: true,
            responseHandle: 'LEAVE_OPEN',
            url: "${yzjSendUrl}/cd/sendMsgToYZJPerson?phoneNumbers=${mobilePhone}&content=${content}",
            wrapAsMultipart: false
}


/**
 * 获取代码提交者手机账号
 * cosmicInterfaceUrl 苍穹接口地址
 * email 邮箱地址
 * @return [description]
 */
def getMobilePhoneByEmail(cosmicInterfaceUrl,email){
    def appTokenRq=httpRequest acceptType: 'APPLICATION_JSON',
            consoleLogResponseBody: true,
            contentType: 'APPLICATION_JSON',
            httpMode: 'POST',
            ignoreSslErrors: true,
            requestBody: '''{
                        "appId":"pgw",
                        "appSecuret":"pgw",
                        "tenantid":"devops", 
                        "accountId":"1543805405760606521",
                        "language": "zh_CN"
                    }''',
            responseHandle: 'LEAVE_OPEN',
            url: "${cosmicInterfaceUrl}/api/getAppToken.do"
    wrapAsMultipart: false
    echo "获取到的访问令牌:"
    echo "${appTokenRq.content}"
    def app_content_json = readJSON text: appTokenRq.content
    def apptokon=app_content_json['data'].app_token
    echo "${apptokon}"
    def accessTokenRq=httpRequest acceptType: 'APPLICATION_JSON',
            consoleLogResponseBody: true,
            contentType: 'APPLICATION_JSON',
            httpMode: 'POST',
            ignoreSslErrors: true,
            requestBody: """{
                                "user":"15626589025",
                                "apptoken":"${apptokon}",
                                "tenantid":"devops",
                                "accountId":"1543805405760606521"
                                }""",
            responseHandle: 'LEAVE_OPEN',
            url: "${cosmicInterfaceUrl}/api/login.do",
            wrapAsMultipart: false
    def accessToken_content_json = readJSON text: accessTokenRq.content
    def accessToken=accessToken_content_json['data'].access_token
    def mobilePhoneRq=httpRequest acceptType: 'APPLICATION_JSON',
            consoleLogResponseBody: true,
            contentType: 'APPLICATION_JSON',
            ignoreSslErrors: true,
            responseHandle: 'LEAVE_OPEN',
            url: "${cosmicInterfaceUrl}/kapi/app/pgw/GetPhoneByEmail?access_token=${accessToken}&email=${email}",
            wrapAsMultipart: false
    def mobilePhone_content_json=readJSON text: mobilePhoneRq.content
    def status=mobilePhone_content_json['success']
    if (status == "false"){
        return null
    }else{
        def mobilePhone=mobilePhone_content_json['data']
        return mobilePhone;
    }
}

/**
 * 获取质量门禁结果
 * @param  repUrl [description]
 * @return        [description]
 */
def getReleaseAccess(repUrl){
    def response=httpRequest acceptType: 'APPLICATION_JSON',
            consoleLogResponseBody: true,
            contentType: 'APPLICATION_JSON',
            httpMode: 'POST',
            ignoreSslErrors: true,
            requestBody: '''{
                        "appId":"pgw",
                        "appSecuret":"pgw",
                        "tenantid":"devops", 
                        "accountId":"1543805405760606521",
                        "language": "zh_CN"
                    }''',
            responseHandle: 'LEAVE_OPEN',
            url: "${cosmicInterfaceUrl}/api/getAppToken.do"
            wrapAsMultipart: false
    if(response.status==200){
        echo "获取devops令牌结果"
        echo "${response}"
        echo "${response.content}" 
        def jsonObj = readJSON text: response.content
        echo "请求苍穹接口获取appToken"
        echo "${jsonObj}"
        def app_token= jsonObj['data'].app_token 
        def loginResponse=httpRequest contentType: 'APPLICATION_JSON',
            httpMode: 'POST',
            consoleLogResponseBody: true,
            ignoreSslErrors: true,
            requestBody: '''{
                "user":"15626589025",
                "apptoken":"'''+app_token+'''",
                "tenantid":"dev_biz_branch",
                "accountId":"1543805405760606521"
            }''',
            responseHandle: 'LEAVE_OPEN', 
            url: 'https://devops.kingdee.com:8000/api/login.do', 
            wrapAsMultipart: false
            if(loginResponse.status==200){
                def tokenJson = readJSON text: loginResponse.content
                echo "请求苍穹接口获取accessToken"
                echo "${tokenJson}"
                def token= tokenJson['data'].access_token
                //获取云及应用名称
                String[] urls =repUrl.split("/")
                String cloudName = urls[urls.length - 2]
                String appName = urls[urls.length - 1].replaceAll(".git", "")
                //平台的不需要云名称，直接使用appname
                //project=cloudName+'-'+appName
                def access_release=httpRequest responseHandle: 'LEAVE_OPEN', 
                httpMode: 'GET',
                consoleLogResponseBody: true,
                ignoreSslErrors: true,
                url: "https://devops.kingdee.com:8000/kapi/app/pgw/GetReleaseAccess?access_token=${token}&project=${appName}",
                wrapAsMultipart: false
                if(access_release.status==200){
                    def resultJson = readJSON text: access_release.content
                    if(resultJson['success']==true){
                            echo "已获取到该应用的release合入权限；架构师可进行合入操作。"
                            addGitLabMRComment comment: "当前是否可合入release：``可合入release``"
                            updateGitlabCommitStatus name: 'review', state: 'success'
                    }else{
                        echo "质量门禁中该应用无release合入权限；请前往质量门禁中进行申请。"
                        addGitLabMRComment comment: "当前是否可合入release：``无合入release权限，请前往质量门禁中申请``"
                        updateGitlabCommitStatus name: 'review', state: 'failed'
                        error "质量门禁中该应用无release合入权限；请前往质量门禁中进行申请"
                    }
                }else{
                     error '获取应用权限失败，请联系管理员'
                    updateGitlabCommitStatus name: 'review', state: 'failed'
                    error "获取应用权限失败，请联系管理"
                }
            }else{
                error '获取token失败，请联系管理员'
                updateGitlabCommitStatus name: 'review', state: 'failed'
                error "获取token失败，请联系管理员"
            }
    }else{
        error '获取app token失败，请联系管理员'
        updateGitlabCommitStatus name: 'review', state: 'failed'
        error "获取app token失败，请联系管理员"
    }
}

/*
*上传
*流水线类型，触发人，分支名称，commitId,云名，应用名，领域名，制品库路径，执行结果，失败类型（stageNmae），失败原因是stageError
*/
def uploadRecord(pipelineType,triggerName,branchName,commitId,cloudCodification,projectAppCodification,domainCodification,artifactoryUrl,runResult,failedTypeName,failedReason){
    echo "进入上传方法"
    def pipelineName = currentBuild.projectName
    def buildRow = currentBuild.number
    def startTime = currentBuild.startTimeInMillis
    def consumingTime = currentBuild.duration
    def appTokenRq=httpRequest acceptType: 'APPLICATION_JSON',
            consoleLogResponseBody: true,
            contentType: 'APPLICATION_JSON_UTF8',
            httpMode: 'POST',
            ignoreSslErrors: true,
            requestBody: """{
                            "pipelineName": "${pipelineName}",
                            "pipelineType": "${pipelineType}",
                            "buildRow": ${buildRow},
                            "startTime": ${startTime},
                            "consumingTime": ${consumingTime},
                            "triggerName": "${triggerName}",
                            "branchName": "${branchName}",
                            "commitId": "${commitId}",
                            "cloudCodification": "${cloudCodification}",
                            "projectAppCodification": "${projectAppCodification}",
                            "domainCodification": "${domainCodification}",
                            "artifactoryUrl": "${artifactoryUrl}",
                            "buildRecordResultVO": {
                              "runResult": "${runResult}",
                              "failedTypeName": "${failedTypeName}",
                              "failedReason": "${failedReason}"
                            }
                        }""",
            responseHandle: 'LEAVE_OPEN',
            url: "http://gateway-service-svc.cicd.svc.cluster.local/jenkins-service/buildrecord/uploadBuildRecord"
    wrapAsMultipart: false

}



/**
 * 存储review记录结果
 * @param  cloudName       云名称
 * @param  commitId        commitId
 * @param  domainName      领域名称
 * @param  module_name     模块名称
 * @param  projectKey      soanar扫描标识
 * @param  pullRequestId   合并请求ID
 * @param  pullRequestTime 合并请求时间
 * @return                 [description]
 */
def recoredReviewResult(cloudName,commitId,domainName,module_name,projectKey,pullRequestId){
    long timeStamp = System.currentTimeMillis()
    SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
    String sd = sdf.format(new Date().getTime())
    def response=httpRequest contentType: 'APPLICATION_JSON', 
            httpMode: 'POST', 
            requestBody: """{
                "cloudCodification":"${cloudName}",
                "commitId":"${commitId}",
                "domainCodification":"${domainName}",
                "projectAppCodification":"${module_name}",
                "projectKey": "${projectKey}",
                "pullRequestId": "${pullRequestId}",
                "pullRequestTime": "${sd}"
            }""", 
            responseHandle: 'LEAVE_OPEN', 
            url: 'http://code-scanner-service-svc.cicd.svc.cluster.local:8990/code-scanner-service/prRequestResult/save', wrapAsMultipart: false
    echo "${response}"
}


/**
 * 调用中文硬编码扫描服务
 * @param  scmUrl     源码库地址
 * @param  scmType    类型(svn/GIT)
 * @param  domainName 领域名称
 * @param  cloudName  云名称
 * @param  appName    应用名称
 * @param  branchName 分支名称
 * @param  operator   操作人
 * @param  commitId   提交ID
 * @return            服务结果(是否通过)
 */
def invokeHardCode(scmUrl,scmType,domainName,cloudName,appName,branchName,operator,commitId,buildNum){
    echo "开始调用中文硬编码检查服务："
    def data="""{
                "scmUrl": "${scmUrl}",
                "scmType": "${scmType}",
                "domainName":"${domainName}",
                "cloudName":"${cloudName}",
                "appName":"${appName}",
                "branchName":"${branchName}",
                "operator":"${operator}",
                "commitId":"${commitId}",
                "buildId":"${buildNum}"
                }"""
    echo "当前参数信息${data}"
    def resultHttp=httpRequest acceptType: 'APPLICATION_JSON_UTF8',
            consoleLogResponseBody: true,
            contentType: 'APPLICATION_JSON_UTF8',
            httpMode: 'POST',
            ignoreSslErrors: true,
            requestBody: data,
            responseHandle: 'LEAVE_OPEN',
            url: "http://172.17.55.20:8090/trans/api/check"
    wrapAsMultipart: false
    def resultJson=readJSON text: resultHttp.content
    def status=resultJson['status']
    if(status!=0){
        def msg=resultJson['message']
        def logUrl=resultJson['data']
        error "${msg},请点击${logUrl}查看"
    }else{
        echo "当前硬编码扫描通过"
    }
    //return resultJson
}



/**
 * 调用biz-bos-ext构建服务接口
 * @param  branchName    [description]
 * @param  triggerName   [description]
 * @param  phone         [description]
 * @param  runId         [description]
 * @param  taskId        [description]
 * @param  pid           [description]
 * @param  hotfixVersion [description]
 * @return               [description]
 */
def invokeBizBosExtBuildService(branchName,triggerName,phone,runId,taskId,pid,hotfixVersion){
    def data="""
             {
                    "runId": "${runId}",
                    "taskId": "${taskId}",
                    "pid": "${pid}",
                    "invokeType": "jenkinsPipeline",
                    "commonParams":{},
                    "customParams": {"packageType":"app","includeUnittest":false,"includeDemo":false,"webappScope":"","isMutiApp":false,"domainName":"other","hotfixVersion":"${hotfixVersion}"},
                    "depositoryInfos": [
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/bd.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/bsc.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/data.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/drp.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/fi.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/hr.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/imc.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/isc.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/macc.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/mmc.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/occ.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/scm.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/scmc.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/ssc.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/taxc.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/tmc.git\",
                           "branchName": "${branchName}"
                         }
                    ],
                    "pipelineInfo":{"appName":"biz-bos-ext","projectName":"biz-bos-ext","projectCode":"","domainCode":"other","appBranchType":""}
                    ,
                    "webhookInfo": {
                        "triggerName": "${triggerName}",
                        "phone": "${phone}"
                    }
                }
             """
            echo "当前请求数据:${data}"
            def resultHttp=httpRequest acceptType: 'APPLICATION_JSON_UTF8',
            consoleLogResponseBody: true,
            contentType: 'APPLICATION_JSON_UTF8',
            httpMode: 'POST',
            ignoreSslErrors: true,
            requestBody: data,
            responseHandle: 'LEAVE_OPEN',
            url: "http://build-metadata-svc.cicd.svc.cluster.local:8991/build-metadata/cosmic/standard/bizAppBuild",
            wrapAsMultipart: false
            def resultJson=readJSON text: resultHttp.content
            def status=resultJson['success']
            if(status==true){
                def logUrl=resultJson['data']
                echo  "请点击${logUrl}查看"
            }else{
                echo "调用构建服务失败"
            }

}


/**
 * 调用biz-bos-ext构建服务接口
 * @param  branchName    [description]
 * @param  triggerName   [description]
 * @param  phone         [description]
 * @param  runId         [description]
 * @param  taskId        [description]
 * @param  pid           [description]
 * @param  hotfixVersion [description]
 * @return               [description]
 */
def invokeBizBosExtBuildServiceTest(branchName,triggerName,phone,runId,taskId,pid,hotfixVersion){
    def data="""
             {
                    "runId": "${runId}",
                    "taskId": "${taskId}",
                    "pid": "${pid}",
                    "invokeType": "jenkinsPipeline",
                    "commonParams":{},
                    "customParams": {"packageType":"app","includeUnittest":false,"includeDemo":false,"webappScope":"","isMutiApp":false,"domainName":"other","hotfixVersion":"${hotfixVersion}"},
                    "depositoryInfos": [
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/bd.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/bsc.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/data.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/drp.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/fi.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/hr.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/imc.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/isc.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/macc.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/mmc.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/occ.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/scm.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/scmc.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/ssc.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/taxc.git\",
                           "branchName": "${branchName}"
                         },
                         {
                           "url": \"http://gitlab.kingdee.com/biz-bos-ext/tmc.git\",
                           "branchName": "${branchName}"
                         }
                    ],
                    "pipelineInfo":{"appName":"biz-bos-ext","projectName":"biz-bos-ext","projectCode":"","domainCode":"other","appBranchType":""}
                    ,
                    "webhookInfo": {
                        "triggerName": "${triggerName}",
                        "phone": "${phone}"
                    }
                }
             """
            echo "当前请求数据:${data}"
            def resultHttp=httpRequest acceptType: 'APPLICATION_JSON_UTF8',
            consoleLogResponseBody: true,
            contentType: 'APPLICATION_JSON_UTF8',
            httpMode: 'POST',
            ignoreSslErrors: true,
            requestBody: data,
            responseHandle: 'LEAVE_OPEN',
            url: "http://172.17.201.20:30025/build-metadata/cosmic/standard/bizAppBuild",
            wrapAsMultipart: false
            def resultJson=readJSON text: resultHttp.content
            def status=resultJson['success']
            if(status==true){
                def logUrl=resultJson['data']
                echo  "请点击${logUrl}查看"
            }else{
                echo "调用构建服务失败"
            }

}
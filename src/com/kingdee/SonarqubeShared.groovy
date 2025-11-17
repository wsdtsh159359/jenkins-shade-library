package com.kingdee


/**
*@author 高伟
*@data  2021/3/8 10:31
*@description Sonarqube相关
**/


/**
 * 发起http请求
 * @param sonarServer  sonarqube地址
 * @param authentication 凭证
 * @param reqType 请求类型
 * @param reqUrl  请求地址
 * @param reqBody 请求体内容
 * @return
 */
def HttpReq(sonarServer,authentication,reqType,reqUrl,reqBody){
    def result = httpRequest authentication: authentication,
            httpMode: reqType,
            contentType: "APPLICATION_JSON",
            consoleLogResponseBody: true,
            ignoreSslErrors: true,
            requestBody: reqBody,
            url: "${sonarServer}/${reqUrl}"
    //quiet: true

    return result
}

/**
 * 获取Sonar质量阈状态
 * @param sonarServer sonarqube地址
 * @param authentication 凭证
 * @param projectName 工程名称
 * @return
 */
def GetProjectStatus(sonarServer,authentication,projectName){
   apiUrl = "project_branches/list?project=${projectName}"
    response = HttpReq(sonarServer,authentication,"GET",apiUrl,'')

    response = readJSON text: """${response.content}"""
    result = response["branches"][0]["status"]["qualityGateStatus"]

    //println(response)

    return result
}


/**
 * 搜索sonar项目
 * @param sonarServer
 * @param authentication
 * @param projectName
 * @return
 */
def SerarchProject(sonarServer,authentication,projectName){
    def apiUrl = "projects/search?projects=${projectName}"
    def responseHttp = HttpReq(sonarServer,authentication,"GET",apiUrl,'')

    def response = readJSON text: """${responseHttp.content}"""
    def result = response["paging"]["total"]

    if(result.toString() == "0"){
        return "false"
    } else {
        return "true"
    }
}


/**
 * 创建Sonar项目
 * @param sonarServer
 * @param authentication
 * @param projectName
 * @return
 */
def CreateProject(sonarServer,authentication,projectName){
    apiUrl =  "projects/create?name=${projectName}&project=${projectName}"
    response = HttpReq(sonarServer,authentication,"POST",apiUrl,'')
    println(response)
}


/**
 * 配置项目质量规则
 * @param sonarServer
 * @param authentication
 * @param projectName
 * @param lang 语言
 * @param qpname 质量规则名称
 * @return
 */
def ConfigQualityProfiles(sonarServer,authentication,projectName,lang,qpname){
    apiUrl = "qualityprofiles/add_project?language=${lang}&project=${projectName}&qualityProfile=${qpname}"
    response = HttpReq(sonarServer,authentication,"POST",apiUrl,'')
    println(response)
}


/**
 * 获取质量阈ID
 * @param sonarServer
 * @param authentication
 * @param gateName
 * @return
 */
def GetQualtyGateId(sonarServer,authentication,gateName){
    apiUrl= "qualitygates/show?name=${gateName}"
    response = HttpReq(sonarServer,authentication,"GET",apiUrl,'')
    response = readJSON text: """${response.content}"""
    result = response["id"]

    return result
}


/**
 * 配置项目质量阈
 * @param sonarServer
 * @param authentication
 * @param projectName
 * @param gateName 质量阀名称
 * @return
 */
def ConfigQualityGates(sonarServer,authentication,projectName,gateName){
    gateId = GetQualtyGateId(gateName)
    apiUrl = "qualitygates/select?gateId=${gateId}&projectKey=${projectName}"
    response = HttpReq(sonarServer,authentication,"POST",apiUrl,'')
    println(response)println(response)
}



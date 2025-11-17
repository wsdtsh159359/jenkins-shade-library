package com.kingdee


/**
*@author yayong_li
*@data  2023/1/10
*@description meta scan相关
**/


/**
 * 元数据兼容性扫描服务
 * @param zipUrl zip包地址
 * @param checkPoint 检查点
 * @param product 产品编码
 * @param module 模块编码
 * @param branchName 分支名
 * @param commitId commitId
 * @param buildId 构建号
 * @param operator 操作人
 * @return
 */
def invokeMetaScanService(zipUrl,checkPoint,product,module,branchName,commitId,buildId,operator){
    echo "开始调用元数据兼容性扫描服务："
    def data="""{
                "zipUrl": "${zipUrl}",
                "checkPointNumber":"${checkPoint}",
                "productNumber":"${product}",
                "moduleName":"${module}",
                "branch":"${branchName}",
                "commitId":"${commitId}",
                "buildId":"${buildId}",
                "operator":"${operator}"
                }"""
    echo "当前参数信息${data}"
    def resultHttp=httpRequest acceptType: 'APPLICATION_JSON_UTF8',
            consoleLogResponseBody: true,
            contentType: 'APPLICATION_JSON_UTF8',
            httpMode: 'POST',
            ignoreSslErrors: true,
            requestBody: data,
            responseHandle: 'LEAVE_OPEN',
            url: "http://172.17.5.181:8088/metadata/api/check"
    wrapAsMultipart: false
    def resultJson=readJSON text: resultHttp.content
    return resultJson
}

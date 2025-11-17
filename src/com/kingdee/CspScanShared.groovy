def startCspScan(developerEmail,cosmicInterfaceUrl,module_name,cosmicProductNumber,imageTag,commitId,build_num,dlType,branchType,branch,featureName){
    def appTokenRq=httpRequest acceptType: 'APPLICATION_JSON',
            consoleLogResponseBody: true,
            contentType: 'APPLICATION_JSON',
            httpMode: 'POST',
            ignoreSslErrors: true,
            requestBody: '''{
                        "appId":"trace",
                        "appSecuret":"Untitled-1.avi123456",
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
                                "user":"13848905872",
                                "apptoken":"${apptokon}",
                                "tenantid":"devops",
                                "accountId":"1543805405760606521"
                                }""",
            responseHandle: 'LEAVE_OPEN',
            url: "${cosmicInterfaceUrl}/api/login.do",
            wrapAsMultipart: false
    def accessToken_content_json = readJSON text: accessTokenRq.content
    def accessToken=accessToken_content_json['data'].access_token

    jfrogKey = domainName
    checkpoint = 'CP-00000002'
    if( branch.equals('patch')|| branch.equals('develop')){
        checkpoint = 'CP-00000001'
    }
    if( branchType.equals('release')|| branchType.equals('hotfix')){
        jfrogKey = 'baseline'
        checkpoint = 'CP-00000003'
    }

    def engine = '\"ENGINE-CONSISTENCY\"'
    if(params.canCiStart){
        engine = '\"ENGINE-CONSISTENCY\",\"ENGINE-FORTIFY\"'
    }
    def json_str = """{
                                "triggerType":"ci",
                                "projectNumber":"${cosmicProductNumber}-${module_name}",
                                "moduleName":"${module_name}",
                                "startEngine":[
                                    ${engine}
                                ],
                                "settingList":[
                                    {
                                        "key":"CheckPointNumber",
                                        "value":"${checkpoint}"
                                    },
                                     {
                                        "key":"commitAuthor",
                                        "value":"${developerEmail}"
                                    },
                                    {
                                        "key":"buildImageVersion",
                                        "value":"${imageTag}"
                                    },
                                    {
                                        "key":"commitId",
                                        "value":"${commitId}"
                                    },
                                    {
                                        "key":"packageType",
                                        "value":"all"
                                    },
                                    {
                                        "key":"jfrogKey",
                                        "value":"${jfrogKey}"
                                    },
                                    {
                                        "key":"buildNum",
                                        "value":"${build_num}"
                                    },
                                    {
                                        "key":"dlType",
                                        "value":"${dlType}"
                                    },
                                    {
                                        "key":"dependcyFeatureName",
                                        "value":"${featureName}"
                                    },
                                    {
                                        "key":"branch",
                                        "value":"${branch}"
                                    },
                                    {
                                        "key":"dmpProductNumber",
                                        "value":"${cosmicProductNumber}"
                                    }      
                                ]
                            }"""
    println(json_str)

    def startScan=httpRequest acceptType: 'APPLICATION_JSON',
            consoleLogResponseBody: true,
            contentType: 'APPLICATION_JSON',
            customHeaders: [[name: 'accesstoken', value: "${accessToken}"]],
            httpMode: 'POST',
            ignoreSslErrors: true,
            requestBody: json_str,
            responseHandle: 'LEAVE_OPEN',
            url: "${cosmicInterfaceUrl}/kapi/app/csp/CspScanWebApi",
            wrapAsMultipart: false

    def startScan_content_json=readJSON text: startScan.content
    def status=startScan_content_json['success']
    if (status == false){
        echo "启动扫描失败"
        unstable "启动扫描失败"
    }else{
        echo "启动扫描成功"
    }

    def logout=httpRequest acceptType: 'APPLICATION_JSON',
            consoleLogResponseBody: true,
            contentType: 'APPLICATION_JSON',
            customHeaders: [[name: 'access_token', value: "${accessToken}"]],
            httpMode: 'POST',
            ignoreSslErrors: true,
            requestBody: """{
                                "access_token":"${accessToken}"
                            }""",
            responseHandle: 'LEAVE_OPEN',
            url: "${cosmicInterfaceUrl}/api/logout.do",
            wrapAsMultipart: false

}
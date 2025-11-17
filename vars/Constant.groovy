def pipelineType="build"
//  定义随机标签(k8s调度的时候根据标签选择机器生成容器执行任务，如果没有就根据该标签生成新的容器跑任务)
def label = "build-cicd-${UUID.randomUUID().toString()}"
def date=new Date().format("yyyy-MM-dd HH:mm:ss")
//  获取webhook传过来的分支名称
def branch = getValue(env.gitlabSourceBranch,params.branch)
echo "当前分支：${branch}"
//通过gitlab webhook获知开发者用户信息
def userName=getValue(env.gitlabUserName,params.userName)
echo "当前用户名称:${userName}"
def realName=getValue(env.gitlabUserUsername,params.userUserName)
echo "当前用户域账户:${realName}"
def commitId=getValue(env.gitlabAfter,params.commitId)
echo "当前用户提交代码commitId:${commitId}"
//通过gitlab webhook获知开发者邮箱信息
def developerEmail=getValue(env.gitlabUserEmail,params.developerEmail)
echo "当前用户邮箱名称:${developerEmail}"
//检验分支名是否合法，以及得到分支的种类
def branchType = checkBranchType(branch)
//  根据分支名称选择对应的依赖jar目录(通过NFS映射实现)
def pvName = getValue(getPvName(branch),params.pvName)
echo "当前pvName:${pvName}"
//  获取领域名称
def domainName=params.domainName
//  获取各领域jenkins master在k8s集群中的svc地址端口
def svcPort=getDomainK8sSvcPort(domainName)
//获取云及应用名称
def gitlabRepo=getValue(env.gitlabSourceRepoHttpUrl,params.gitlabRepo)
echo "当前代码仓库：${gitlabRepo}"
String[] urls = gitlabRepo.split('/')
String cloudName = urls[urls.length - 2]
String appName = urls[urls.length - 1].replaceAll(".git", '')
def module_name = "${cloudName}-${appName}"
echo "当前应用名称：${module_name}"
def build_num = "${env.BUILD_NUMBER}"
//获取脚本编译版本
def version = "${params.sql_build_version}"
def msgContent
def stageError
def stageName
## 项目名称
智能售货机属于物联网领域的一个细分领域。区别于传统售货机的是，机器能自我管理，通过物联网的技术将分散的设备在一套平台集中管理，智能化的数据采集和分析，设备状态主动上报，设备的远程管理，运营维护人员的工作管理，移动支付的支持等一系列手段来降低运营和运维成本快速实现盈利。这也是一种线上线下的融合模式(Online Merge Offline 线上线下全面融合)

帝可得项目就是一个专注于智能售货机的运营 , 智能售货机区别于传统售货机的是，机器能自我管理，通过物联网的技术将分散的设备在一套平台集中管理，智能化的数据采集和分析，设备状态主动上报，设备的远程管理，设备和人员绑定，运营维护人员的工作管理，移动支付的支持等一系列手段来降低运营和运维成本快速实现盈利。这也是一种线上线下的融合模式(Online Merge Offline 线上线下全面融合)

## 业务架构

![image-20230913165718630](https://dwxw-interview.oss-cn-hangzhou.aliyuncs.com/assets/202309131659233.png)

**原型链接 :** https://codesign.qq.com/s/YDgGjYRqQb9wEVQ    密码: 4DJN

## 技术架构

### 技术栈

![image-20230913165827512](https://dwxw-interview.oss-cn-hangzhou.aliyuncs.com/assets/202309131706942.png)

### 项目分层

![image-20230913165910727](https://dwxw-interview.oss-cn-hangzhou.aliyuncs.com/assets/202309131706641.png)

## 运行说明
基础环境 : JDK11 + IDEA + MAVEN 3.5.X

运行环境 : MYSQL 8.X + Redis 6.X + Nacos 1.4.X + EMQX 4.1.X + Elasticsearch 7.7.X + Logstash 7.7.X

前端环境 : NodeJS + VUE + TS + Element

项目启动 : 

1. 启动对应的网关
2. 启动微服务项目
3. 启动前端工程

## 模块说明
| 服务名称                                                     | 服务说明                                               |
| ------------------------------------------------------------ | ------------------------------------------------------ |
| [dkd_parent]()                                               | 项目父工程                                             |
| [dkd_common](dkd_common)                                     | 项目通用配置管理 , 通用工具类管理                      |
| [dkd_gateway](dkd_gateway)                                   | 统一管理系统重的所有服务网关                           |
| [dkd_gateway_b](dkd_gateway\dkd_gateway_b)                   | B端网关 , 运营端 , 合作商端 , 运营APP端请求均走B端网关 |
| [dkd_gateway_c](dkd_gateway\dkd_gateway_c)                   | C端网关 , 售货机屏幕端 , 小程序端请求均走C端网关       |
| [dkd_service](dkd_service)                                   | 统一管理系统重的所有微服务                             |
| [dkd-client](dkd_service\dkd-client)                         | 售货机设备端工程(模拟)                                 |
| [dkd_acl_service](dkd_service\dkd_acl_service)               | 售货机设备ACL认证管理服务                              |
| [dkd_order_service](dkd_service\dkd_order_service)           | 订单服务                                               |
| [dkd_production_service](dkd_service\dkd_production_service) | 工单服务                                               |
| [dkd_user_service](dkd_service\dkd_user_service)             | 用户服务                                               |
| [dkd_vms_service](dkd_service\dkd_vms_service)               | 售货机服务                                             |
| [service_common](dkd_service\service_common)                 | 服务通用资源管理                                       |







为了标识身份，建议先完成 Git 全局设置

```
git config --global user.name "710758088@qq.com" 
git config --global user.email "" 
```

方式一：克隆仓库

```
git clone https://codeup.aliyun.com/66c084ce684fca2ef6509d2b/group1/dkd_parent.git
cd dkd_parent
touch README.md
git add README.md
git commit -m "add README"
git push -u origin master
```

方式二：已有文件夹或仓库

```
cd existing_folder
git init
git remote add origin https://codeup.aliyun.com/66c084ce684fca2ef6509d2b/group1/dkd_parent.git
git add .
git commit
git push -u origin master
```

方式三：导入代码库

```
git clone --bare https://git.example.com/your/project.git your_path
cd your_path
git remote set-url origin https://codeup.aliyun.com/66c084ce684fca2ef6509d2b/group1/dkd_parent.git
git push origin --tags && git push origin --all
```

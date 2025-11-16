# 授权码系统使用说明

## 概述

本系统实现了完整的授权码验证功能，包括Android客户端和Spring Boot服务器端。

## 功能特性

- ✅ 打开App时弹出授权码输入框
- ✅ 授权码存储在服务器（SQL Server）
- ✅ 每个用户不同的授权码
- ✅ 一个授权码只能绑定一台设备
- ✅ 授权码有效日期检查
- ✅ 授权码使用次数限制
- ✅ 商用级别实现

## 项目结构

```
MsgGo/
├── app/                          # Android客户端
│   └── src/main/java/top/yzzblog/messagehelper/
│       ├── activities/
│       │   ├── CoverActivity.java      # 启动页，集成授权检查
│       │   └── LicenseActivity.java    # 授权码输入页面
│       ├── util/
│       │   ├── LicenseManager.java     # 授权码管理类
│       │   └── Config.java             # 配置类（包含服务器地址）
│       └── model/
│           └── LicenseResponse.java    # 响应模型
│
└── server/                       # Spring Boot服务器
    ├── src/main/java/top/yzzblog/licenseserver/
    │   ├── entity/              # 实体类
    │   ├── repository/          # 数据访问层
    │   ├── service/             # 业务逻辑层
    │   ├── controller/          # 控制器
    │   └── dto/                 # 数据传输对象
    ├── database/
    │   └── init.sql            # 数据库初始化脚本
    └── pom.xml                 # Maven配置
```

## 部署步骤

### 1. 数据库配置

1. 在SQL Server中创建数据库：
   ```sql
   CREATE DATABASE LicenseDB;
   ```

2. 执行初始化脚本：
   - 打开 `server/database/init.sql`
   - 在SQL Server Management Studio中执行该脚本

3. 插入测试授权码（可选）：
   ```sql
   INSERT INTO license_codes (license_code, user_name, user_email, expire_date, max_uses, is_active)
   VALUES ('TEST-1234-5678-ABCD', '测试用户', 'test@example.com', DATEADD(DAY, 30, GETDATE()), 10, 1);
   ```

### 2. 服务器配置

1. 修改 `server/src/main/resources/application.yml`：
   ```yaml
   spring:
     datasource:
       url: jdbc:sqlserver://localhost:1433;databaseName=LicenseDB;encrypt=true;trustServerCertificate=true
       username: sa                    # 修改为你的SQL Server用户名
       password: YourPassword123       # 修改为你的SQL Server密码
   ```

2. 启动服务器：
   ```bash
   cd server
   mvn spring-boot:run
   ```

   服务器将在 `http://localhost:8080/api` 启动

### 3. Android客户端配置

1. 修改 `app/src/main/java/top/yzzblog/messagehelper/util/Config.java`：
   ```java
   public static final String LICENSE_SERVER_URL = "http://your-server-ip:8080/api";
   ```
   将 `your-server-ip` 替换为实际的服务器IP地址

2. 同步Gradle依赖（Android Studio会自动处理）

3. 编译运行Android应用

## 使用流程

1. **首次启动应用**：
   - 应用启动后，在CoverActivity中检查授权状态
   - 如果未授权，自动跳转到LicenseActivity
   - 显示授权码输入对话框

2. **输入授权码**：
   - 用户输入授权码
   - 点击"验证"按钮
   - 应用向服务器发送验证请求（包含授权码和设备ID）

3. **服务器验证**：
   - 检查授权码是否存在且激活
   - 检查授权码是否过期
   - 检查使用次数是否超限
   - 检查是否已绑定其他设备
   - 如果通过验证，绑定设备并增加使用次数

4. **验证成功**：
   - 保存授权信息到本地SharedPreferences
   - 跳转到主界面

5. **后续启动**：
   - 检查本地授权状态
   - 检查授权码是否过期
   - 检查设备ID是否匹配
   - 如果都通过，直接进入主界面

## API接口

### 验证授权码

**URL**: `POST /api/license/verify`

**请求体**:
```json
{
  "licenseCode": "TEST-1234-5678-ABCD",
  "deviceId": "device_unique_id"
}
```

**响应**:
```json
{
  "success": true,
  "message": "授权验证成功",
  "data": {
    "licenseCode": "TEST-1234-5678-ABCD",
    "deviceId": "device_unique_id",
    "expireDate": "2024-12-31",
    "remainingUses": 9
  }
}
```

## 数据库表结构

### license_codes (授权码表)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| license_code | NVARCHAR(100) | 授权码（唯一） |
| user_name | NVARCHAR(100) | 用户名 |
| user_email | NVARCHAR(200) | 用户邮箱 |
| expire_date | DATE | 过期日期 |
| max_uses | INT | 最大使用次数 |
| used_count | INT | 已使用次数 |
| is_active | BIT | 是否激活 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

### device_bindings (设备绑定表)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| license_code | NVARCHAR(100) | 授权码 |
| device_id | NVARCHAR(200) | 设备ID |
| bind_time | DATETIME | 绑定时间 |
| last_verify_time | DATETIME | 最后验证时间 |
| is_active | BIT | 是否激活 |

## 安全建议

1. **生产环境配置**：
   - 使用HTTPS协议
   - 配置SSL证书
   - 修改默认端口
   - 使用强密码

2. **授权码生成**：
   - 使用加密算法生成授权码
   - 授权码应足够复杂（建议32位以上）
   - 定期更换授权码

3. **设备ID**：
   - 当前使用Android ID或IMEI
   - 可以考虑使用更稳定的设备标识方案

4. **网络请求**：
   - 添加请求签名验证
   - 实现请求频率限制
   - 添加IP白名单（可选）

## 常见问题

### 1. 授权码验证失败
- 检查服务器是否正常运行
- 检查网络连接
- 检查服务器地址配置是否正确
- 查看服务器日志

### 2. 设备绑定失败
- 确保一个授权码只绑定一台设备
- 检查授权码是否已过期
- 检查使用次数是否超限

### 3. 数据库连接失败
- 检查SQL Server服务是否启动
- 检查数据库连接配置
- 检查防火墙设置

## 技术支持

如有问题，请查看：
- 服务器日志：`server/logs/`
- Android Logcat：过滤标签 `LicenseManager`


# 授权码系统部署指南

## 快速开始

### 第一步：准备数据库

1. **安装SQL Server**
   - 确保SQL Server已安装并运行
   - 记录服务器地址、端口、用户名和密码

2. **创建数据库**
   ```sql
   CREATE DATABASE LicenseDB;
   ```

3. **执行初始化脚本**
   - 打开 `server/database/init.sql`
   - 在SQL Server Management Studio中连接到数据库
   - 执行脚本创建表结构

4. **插入测试授权码**（用于测试）
   ```sql
   USE LicenseDB;
   GO
   
   INSERT INTO license_codes (license_code, user_name, user_email, expire_date, max_uses, is_active)
   VALUES ('TEST-1234-5678-ABCD', '测试用户', 'test@example.com', DATEADD(DAY, 30, GETDATE()), 10, 1);
   ```

### 第二步：配置并启动服务器

1. **修改配置文件**
   
   编辑 `server/src/main/resources/application.yml`：
   ```yaml
   spring:
     datasource:
       url: jdbc:sqlserver://YOUR_SERVER:1433;databaseName=LicenseDB;encrypt=true;trustServerCertificate=true
       username: YOUR_USERNAME
       password: YOUR_PASSWORD
   ```
   
   替换：
   - `YOUR_SERVER`: SQL Server服务器地址（如：localhost 或 192.168.1.100）
   - `YOUR_USERNAME`: SQL Server用户名（如：sa）
   - `YOUR_PASSWORD`: SQL Server密码

2. **启动服务器**
   
   方式一：使用Maven（推荐）
   ```bash
   cd server
   mvn spring-boot:run
   ```
   
   方式二：打包后运行
   ```bash
   cd server
   mvn clean package
   java -jar target/license-server-1.0.0.jar
   ```

3. **验证服务器运行**
   - 服务器启动后，访问：`http://localhost:8080/api/license/verify`
   - 应该能看到错误信息（因为需要POST请求），说明服务器正常运行

### 第三步：配置Android客户端

1. **修改服务器地址**
   
   编辑 `app/src/main/java/top/yzzblog/messagehelper/util/Config.java`：
   ```java
   public static final String LICENSE_SERVER_URL = "http://YOUR_SERVER_IP:8080/api";
   ```
   
   替换 `YOUR_SERVER_IP` 为服务器实际IP地址：
   - 如果Android设备和服务器在同一网络：使用内网IP（如：192.168.1.100）
   - 如果Android设备通过互联网访问：使用公网IP或域名

2. **同步项目**
   - 在Android Studio中点击 "Sync Project with Gradle Files"
   - 等待依赖下载完成

3. **编译运行**
   - 连接Android设备或启动模拟器
   - 点击运行按钮

## 测试流程

1. **首次启动应用**
   - 应用启动后会显示授权码输入对话框
   - 输入测试授权码：`TEST-1234-5678-ABCD`
   - 点击"验证"

2. **验证成功**
   - 应该看到"授权验证成功"提示
   - 自动跳转到主界面

3. **再次启动应用**
   - 应用应该直接进入主界面（不再要求输入授权码）

4. **测试设备绑定限制**
   - 在另一台设备上使用相同的授权码
   - 应该提示"该授权码已绑定到其他设备"

## 生产环境部署建议

### 服务器端

1. **使用HTTPS**
   - 配置SSL证书
   - 修改 `application.yml` 中的端口为443或8443

2. **数据库安全**
   - 使用专用数据库用户（不要使用sa）
   - 设置强密码
   - 限制数据库访问IP

3. **服务器安全**
   - 配置防火墙规则
   - 使用反向代理（Nginx）
   - 定期更新依赖

### Android客户端

1. **修改服务器地址为HTTPS**
   ```java
   public static final String LICENSE_SERVER_URL = "https://your-domain.com/api";
   ```

2. **代码混淆**
   - 在 `app/proguard-rules.pro` 中添加规则保护授权相关代码

3. **网络安全配置**
   - 如果使用HTTPS，可能需要配置网络安全策略

## 常见问题排查

### 问题1：无法连接到服务器

**症状**：Android应用提示"网络连接失败"

**解决方法**：
1. 检查服务器是否运行：`curl http://YOUR_SERVER_IP:8080/api/license/verify`
2. 检查防火墙是否开放8080端口
3. 检查Android设备网络连接
4. 确认服务器地址配置正确

### 问题2：数据库连接失败

**症状**：服务器启动失败，日志显示数据库连接错误

**解决方法**：
1. 检查SQL Server服务是否运行
2. 检查数据库连接配置（用户名、密码、地址）
3. 检查SQL Server是否允许远程连接
4. 检查防火墙是否开放1433端口

### 问题3：授权码验证失败

**症状**：输入授权码后提示验证失败

**解决方法**：
1. 检查授权码是否存在于数据库中
2. 检查授权码是否过期（expire_date）
3. 检查授权码是否激活（is_active = 1）
4. 检查使用次数是否超限（used_count >= max_uses）
5. 查看服务器日志获取详细错误信息

### 问题4：设备绑定失败

**症状**：提示"该授权码已绑定到其他设备"

**解决方法**：
1. 这是正常行为，一个授权码只能绑定一台设备
2. 如果需要更换设备，需要：
   - 在数据库中删除旧的设备绑定记录
   - 或者创建新的授权码

## 管理授权码

### 创建新授权码

```sql
INSERT INTO license_codes (license_code, user_name, user_email, expire_date, max_uses, is_active)
VALUES ('NEW-CODE-XXXX-XXXX', '用户名', 'user@example.com', '2024-12-31', 1, 1);
```

### 查看授权码状态

```sql
SELECT 
    lc.license_code,
    lc.user_name,
    lc.expire_date,
    lc.max_uses,
    lc.used_count,
    lc.is_active,
    db.device_id,
    db.bind_time
FROM license_codes lc
LEFT JOIN device_bindings db ON lc.license_code = db.license_code AND db.is_active = 1;
```

### 禁用授权码

```sql
UPDATE license_codes 
SET is_active = 0 
WHERE license_code = 'YOUR-LICENSE-CODE';
```

### 解绑设备

```sql
UPDATE device_bindings 
SET is_active = 0 
WHERE license_code = 'YOUR-LICENSE-CODE' AND device_id = 'DEVICE-ID';
```

## 技术支持

如遇到问题，请检查：
- 服务器日志：查看控制台输出
- Android Logcat：过滤标签 `LicenseManager`
- 数据库日志：查看SQL Server错误日志


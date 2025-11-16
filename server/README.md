# 授权码验证服务器

## 项目说明

这是一个基于Spring Boot的授权码验证服务器，用于验证Android应用的授权码。

## 功能特性

- 授权码验证
- 设备绑定（一个授权码只能绑定一台设备）
- 授权码有效期检查
- 使用次数限制
- SQL Server数据库存储

## 环境要求

- JDK 1.8+
- Maven 3.6+
- SQL Server 2012+

## 配置说明

1. 修改 `src/main/resources/application.yml` 中的数据库连接信息：
   ```yaml
   spring:
     datasource:
       url: jdbc:sqlserver://localhost:1433;databaseName=LicenseDB;encrypt=true;trustServerCertificate=true
       username: sa
       password: YourPassword123
   ```

2. 创建数据库：
   - 在SQL Server中创建数据库 `LicenseDB`
   - 执行 `database/init.sql` 脚本创建表结构

## 运行方式

1. 使用Maven运行：
   ```bash
   mvn spring-boot:run
   ```

2. 打包运行：
   ```bash
   mvn clean package
   java -jar target/license-server-1.0.0.jar
   ```

## API接口

### 验证授权码

**POST** `/api/license/verify`

请求体：
```json
{
  "licenseCode": "TEST-1234-5678-ABCD",
  "deviceId": "device_unique_id"
}
```

响应：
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
- id: 主键
- license_code: 授权码（唯一）
- user_name: 用户名
- user_email: 用户邮箱
- expire_date: 过期日期
- max_uses: 最大使用次数
- used_count: 已使用次数
- is_active: 是否激活
- created_at: 创建时间
- updated_at: 更新时间

### device_bindings (设备绑定表)
- id: 主键
- license_code: 授权码
- device_id: 设备ID
- bind_time: 绑定时间
- last_verify_time: 最后验证时间
- is_active: 是否激活

## 测试数据

可以在数据库中手动插入测试授权码：
```sql
INSERT INTO license_codes (license_code, user_name, user_email, expire_date, max_uses, is_active)
VALUES ('TEST-1234-5678-ABCD', '测试用户', 'test@example.com', DATEADD(DAY, 30, GETDATE()), 10, 1);
```


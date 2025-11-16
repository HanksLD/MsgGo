-- 创建数据库（如果不存在）
-- IF NOT EXISTS (SELECT * FROM sys.databases WHERE name = 'LicenseDB')
-- BEGIN
--     CREATE DATABASE LicenseDB;
-- END
-- GO

-- USE LicenseDB;
-- GO

-- 授权码表
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[license_codes]') AND type in (N'U'))
BEGIN
    CREATE TABLE license_codes (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        license_code NVARCHAR(100) NOT NULL UNIQUE,
        user_name NVARCHAR(100),
        user_email NVARCHAR(200),
        expire_date DATE NOT NULL,
        max_uses INT NOT NULL DEFAULT 1,
        used_count INT NOT NULL DEFAULT 0,
        is_active BIT NOT NULL DEFAULT 1,
        created_at DATETIME NOT NULL DEFAULT GETDATE(),
        updated_at DATETIME NOT NULL DEFAULT GETDATE()
    );
END
GO

-- 设备绑定表
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[device_bindings]') AND type in (N'U'))
BEGIN
    CREATE TABLE device_bindings (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        license_code NVARCHAR(100) NOT NULL,
        device_id NVARCHAR(200) NOT NULL,
        bind_time DATETIME NOT NULL DEFAULT GETDATE(),
        last_verify_time DATETIME,
        is_active BIT NOT NULL DEFAULT 1,
        FOREIGN KEY (license_code) REFERENCES license_codes(license_code),
        CONSTRAINT UK_license_device UNIQUE(license_code, device_id)
    );
END
GO

-- 创建索引
IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'idx_license_code' AND object_id = OBJECT_ID('license_codes'))
BEGIN
    CREATE INDEX idx_license_code ON license_codes(license_code);
END
GO

IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'idx_device_id' AND object_id = OBJECT_ID('device_bindings'))
BEGIN
    CREATE INDEX idx_device_id ON device_bindings(device_id);
END
GO

IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'idx_license_device' AND object_id = OBJECT_ID('device_bindings'))
BEGIN
    CREATE INDEX idx_license_device ON device_bindings(license_code, device_id);
END
GO

-- 插入测试数据（可选）
-- INSERT INTO license_codes (license_code, user_name, user_email, expire_date, max_uses, is_active)
-- VALUES 
--     ('TEST-1234-5678-ABCD', '测试用户1', 'test1@example.com', DATEADD(DAY, 30, GETDATE()), 10, 1),
--     ('TEST-ABCD-EFGH-IJKL', '测试用户2', 'test2@example.com', DATEADD(DAY, 60, GETDATE()), 5, 1);


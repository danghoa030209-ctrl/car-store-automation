IF DB_ID(N'CarBusinessDB') IS NULL
    CREATE DATABASE CarBusinessDB;
GO

USE CarBusinessDB;
GO

SET QUOTED_IDENTIFIER ON;
GO

CREATE TABLE Roles (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE Users (
    id INT IDENTITY(1,1) PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    full_name NVARCHAR(100) NOT NULL,
    email VARCHAR(120) NULL UNIQUE,
    role_id INT NOT NULL,
    active BIT NOT NULL CONSTRAINT DF_Users_Active DEFAULT 1,
    created_at DATETIME2 NOT NULL CONSTRAINT DF_Users_CreatedAt DEFAULT SYSDATETIME(),
    CONSTRAINT FK_Users_Roles FOREIGN KEY (role_id) REFERENCES Roles(id)
);

CREATE TABLE Brands (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(100) NOT NULL UNIQUE,
    country NVARCHAR(100) NULL
);

CREATE TABLE Vehicles (
    id INT IDENTITY(1,1) PRIMARY KEY,
    brand_id INT NOT NULL,
    model_name NVARCHAR(120) NOT NULL,
    model_year SMALLINT NOT NULL CHECK (model_year BETWEEN 1900 AND 2200),
    color NVARCHAR(50) NULL,
    price DECIMAL(18,2) NOT NULL CHECK (price >= 0),
    quantity INT NOT NULL CONSTRAINT DF_Vehicles_Quantity DEFAULT 0 CHECK (quantity >= 0),
    status VARCHAR(20) NOT NULL CONSTRAINT DF_Vehicles_Status DEFAULT 'AVAILABLE',
    created_at DATETIME2 NOT NULL CONSTRAINT DF_Vehicles_CreatedAt DEFAULT SYSDATETIME(),
    CONSTRAINT FK_Vehicles_Brands FOREIGN KEY (brand_id) REFERENCES Brands(id),
    CONSTRAINT CK_Vehicles_Status CHECK (status IN ('AVAILABLE', 'OUT_OF_STOCK', 'DISCONTINUED'))
);

INSERT INTO Roles(name) VALUES (N'ADMIN'), (N'STAFF');
INSERT INTO Brands(name, country) VALUES (N'Toyota', N'Nhật Bản'), (N'VinFast', N'Việt Nam'), (N'Ford', N'Mỹ');

INSERT INTO Vehicles(brand_id, model_name, model_year, color, price, quantity)
VALUES
((SELECT id FROM Brands WHERE name = N'Toyota'), N'Camry 2.0Q', 2026, N'Đen', 1220000000, 5),
((SELECT id FROM Brands WHERE name = N'VinFast'), N'VF 8', 2026, N'Trắng', 1099000000, 8),
((SELECT id FROM Brands WHERE name = N'Ford'), N'Everest Titanium+', 2026, N'Xám', 1468000000, 3);
GO
IF OBJECT_ID(N'dbo.Customers', N'U') IS NULL
BEGIN
 CREATE TABLE Customers(id INT IDENTITY(1,1) PRIMARY KEY,full_name NVARCHAR(120) NOT NULL,phone VARCHAR(20) NOT NULL UNIQUE,email VARCHAR(120) NULL UNIQUE,address NVARCHAR(255) NULL,active BIT NOT NULL DEFAULT 1,created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME());
 INSERT INTO Customers(full_name,phone,email,address) VALUES(N'Nguyễn Văn An','0901234567','an.nguyen@example.com',N'Thành phố Hồ Chí Minh'),(N'Trần Thu Hà','0912345678','ha.tran@example.com',N'Hà Nội');
END;
GO
SELECT * FROM Customers;

IF OBJECT_ID(N'dbo.Orders', N'U') IS NULL
BEGIN
 CREATE TABLE Orders(id INT IDENTITY(1,1) PRIMARY KEY,order_code VARCHAR(30) NOT NULL UNIQUE,customer_id INT NOT NULL,user_id INT NOT NULL,status VARCHAR(20) NOT NULL DEFAULT 'NEW',total_amount DECIMAL(18,2) NOT NULL CHECK(total_amount>=0),note NVARCHAR(500) NULL,created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),CONSTRAINT FK_Orders_Customers FOREIGN KEY(customer_id) REFERENCES Customers(id),CONSTRAINT FK_Orders_Users FOREIGN KEY(user_id) REFERENCES Users(id),CONSTRAINT CK_Orders_Status CHECK(status IN('NEW','CONFIRMED','COMPLETED','CANCELLED')));
 CREATE TABLE OrderItems(id INT IDENTITY(1,1) PRIMARY KEY,order_id INT NOT NULL,vehicle_id INT NOT NULL,quantity INT NOT NULL CHECK(quantity>0),unit_price DECIMAL(18,2) NOT NULL CHECK(unit_price>=0),CONSTRAINT FK_OrderItems_Orders FOREIGN KEY(order_id) REFERENCES Orders(id),CONSTRAINT FK_OrderItems_Vehicles FOREIGN KEY(vehicle_id) REFERENCES Vehicles(id));
END;
GO

IF OBJECT_ID(N'dbo.Suppliers',N'U') IS NULL
BEGIN
 CREATE TABLE Suppliers(id INT IDENTITY(1,1) PRIMARY KEY,name NVARCHAR(150) NOT NULL UNIQUE,contact_name NVARCHAR(120) NULL,phone VARCHAR(20) NULL,email VARCHAR(120) NULL,address NVARCHAR(255) NULL,active BIT NOT NULL DEFAULT 1,created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME());
 INSERT INTO Suppliers(name,contact_name,phone,email,address) VALUES(N'Công ty Toyota Việt Nam',N'Phòng kinh doanh','02435536878','sales@toyota.com.vn',N'Hà Nội'),(N'VinFast Auto',N'Phòng phân phối','1900232389','sales@vinfast.vn',N'Hải Phòng');
END;
GO

IF OBJECT_ID(N'dbo.PurchaseReceipts',N'U') IS NULL
BEGIN
 CREATE TABLE PurchaseReceipts(id INT IDENTITY(1,1) PRIMARY KEY,receipt_code VARCHAR(30) NOT NULL UNIQUE,supplier_id INT NOT NULL,user_id INT NOT NULL,total_amount DECIMAL(18,2) NOT NULL CHECK(total_amount>=0),note NVARCHAR(500) NULL,created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),CONSTRAINT FK_Receipts_Suppliers FOREIGN KEY(supplier_id) REFERENCES Suppliers(id),CONSTRAINT FK_Receipts_Users FOREIGN KEY(user_id) REFERENCES Users(id));
 CREATE TABLE PurchaseReceiptItems(id INT IDENTITY(1,1) PRIMARY KEY,receipt_id INT NOT NULL,vehicle_id INT NOT NULL,quantity INT NOT NULL CHECK(quantity>0),unit_cost DECIMAL(18,2) NOT NULL CHECK(unit_cost>=0),CONSTRAINT FK_ReceiptItems_Receipts FOREIGN KEY(receipt_id) REFERENCES PurchaseReceipts(id),CONSTRAINT FK_ReceiptItems_Vehicles FOREIGN KEY(vehicle_id) REFERENCES Vehicles(id));
END;
GO

IF COL_LENGTH('Suppliers','supplier_type') IS NULL
 ALTER TABLE Suppliers ADD supplier_type VARCHAR(20) NOT NULL CONSTRAINT DF_Suppliers_Type DEFAULT 'COMPANY';
GO
IF COL_LENGTH('Vehicles','condition_type') IS NULL
 ALTER TABLE Vehicles ADD condition_type VARCHAR(10) NOT NULL CONSTRAINT DF_Vehicles_Condition DEFAULT 'NEW';
GO
IF COL_LENGTH('Vehicles','mileage_km') IS NULL
 ALTER TABLE Vehicles ADD mileage_km INT NULL;
GO
IF COL_LENGTH('PurchaseReceiptItems','mileage_km') IS NULL
 ALTER TABLE PurchaseReceiptItems ADD mileage_km INT NULL;
GO
IF COL_LENGTH('Suppliers','supplier_type') IS NULL
 ALTER TABLE Suppliers ADD supplier_type VARCHAR(20) NOT NULL CONSTRAINT DF_Suppliers_Type DEFAULT 'COMPANY';
GO
IF COL_LENGTH('Vehicles','condition_type') IS NULL
 ALTER TABLE Vehicles ADD condition_type VARCHAR(10) NOT NULL CONSTRAINT DF_Vehicles_Condition DEFAULT 'NEW';
GO
IF COL_LENGTH('Vehicles','mileage_km') IS NULL
 ALTER TABLE Vehicles ADD mileage_km INT NULL;
GO
IF COL_LENGTH('PurchaseReceiptItems','mileage_km') IS NULL
 ALTER TABLE PurchaseReceiptItems ADD mileage_km INT NULL;
GO

IF COL_LENGTH('Orders','paid_amount') IS NULL
 ALTER TABLE Orders ADD paid_amount DECIMAL(18,2) NOT NULL CONSTRAINT DF_Orders_Paid DEFAULT 0;
GO
IF COL_LENGTH('Orders','payment_status') IS NULL
 ALTER TABLE Orders ADD payment_status VARCHAR(20) NOT NULL CONSTRAINT DF_Orders_PaymentStatus DEFAULT 'UNPAID';
GO
IF OBJECT_ID(N'dbo.Payments',N'U') IS NULL
 CREATE TABLE Payments(id INT IDENTITY(1,1) PRIMARY KEY,payment_code VARCHAR(30) NOT NULL UNIQUE,order_id INT NOT NULL,user_id INT NOT NULL,amount DECIMAL(18,2) NOT NULL CHECK(amount>0),payment_method VARCHAR(20) NOT NULL,note NVARCHAR(500) NULL,paid_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),CONSTRAINT FK_Payments_Orders FOREIGN KEY(order_id) REFERENCES Orders(id),CONSTRAINT FK_Payments_Users FOREIGN KEY(user_id) REFERENCES Users(id),CONSTRAINT CK_Payments_Method CHECK(payment_method IN('CASH','BANK_TRANSFER','CARD')));
GO

IF OBJECT_ID(N'dbo.TestDriveAppointments',N'U') IS NULL
 CREATE TABLE TestDriveAppointments(id INT IDENTITY(1,1) PRIMARY KEY,appointment_code VARCHAR(30) NOT NULL UNIQUE,customer_id INT NOT NULL,vehicle_id INT NOT NULL,scheduled_at DATETIME2 NOT NULL,status VARCHAR(20) NOT NULL DEFAULT 'PENDING',note NVARCHAR(500) NULL,created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),CONSTRAINT FK_TestDrives_Customers FOREIGN KEY(customer_id) REFERENCES Customers(id),CONSTRAINT FK_TestDrives_Vehicles FOREIGN KEY(vehicle_id) REFERENCES Vehicles(id),CONSTRAINT CK_TestDrives_Status CHECK(status IN('PENDING','CONFIRMED','COMPLETED','CANCELLED')));
GO

IF OBJECT_ID(N'dbo.CustomerAccounts',N'U') IS NULL
 CREATE TABLE CustomerAccounts(id INT IDENTITY(1,1) PRIMARY KEY,customer_id INT NOT NULL UNIQUE,email VARCHAR(120) NOT NULL UNIQUE,password_hash VARCHAR(100) NOT NULL,active BIT NOT NULL DEFAULT 1,created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),CONSTRAINT FK_CustomerAccounts_Customers FOREIGN KEY(customer_id) REFERENCES Customers(id));
GO

ALTER TABLE Orders ALTER COLUMN user_id INT NULL;
GO
IF COL_LENGTH('Orders','order_source') IS NULL
 ALTER TABLE Orders ADD order_source VARCHAR(20) NOT NULL CONSTRAINT DF_Orders_Source DEFAULT 'MANAGEMENT';
GO

IF COL_LENGTH('Vehicles','image_url') IS NULL
 ALTER TABLE Vehicles ADD image_url VARCHAR(500) NULL;
GO
IF COL_LENGTH('Vehicles','description') IS NULL
 ALTER TABLE Vehicles ADD description NVARCHAR(MAX) NULL;
GO

IF COL_LENGTH('Payments', 'customer_account_id') IS NULL
BEGIN
    ALTER TABLE Payments ALTER COLUMN user_id INT NULL;
    ALTER TABLE Payments ADD customer_account_id INT NULL;
    ALTER TABLE Payments ADD CONSTRAINT FK_Payments_CustomerAccounts
        FOREIGN KEY(customer_account_id) REFERENCES CustomerAccounts(id);
END;
GO

IF COL_LENGTH('Payments', 'payment_source') IS NULL
BEGIN
    ALTER TABLE Payments ADD payment_source VARCHAR(20) NOT NULL
        CONSTRAINT DF_Payments_Source DEFAULT 'MANAGEMENT';
END;
GO

IF COL_LENGTH('Orders','purchase_type') IS NULL
BEGIN
    ALTER TABLE Orders ADD purchase_type VARCHAR(20) NOT NULL
        CONSTRAINT DF_Orders_PurchaseType DEFAULT 'FULL_PAYMENT';
    ALTER TABLE Orders ADD down_payment DECIMAL(18,2) NULL;
    ALTER TABLE Orders ADD loan_amount DECIMAL(18,2) NULL;
    ALTER TABLE Orders ADD installment_months INT NULL;
    ALTER TABLE Orders ADD annual_interest_rate DECIMAL(5,2) NULL;
    ALTER TABLE Orders ADD estimated_monthly_payment DECIMAL(18,2) NULL;
END;
GO

IF COL_LENGTH('CustomerAccounts','auth_provider') IS NULL
BEGIN
    ALTER TABLE CustomerAccounts ALTER COLUMN password_hash VARCHAR(100) NULL;
    ALTER TABLE CustomerAccounts ADD auth_provider VARCHAR(30) NOT NULL
        CONSTRAINT DF_CustomerAccounts_Provider DEFAULT 'EMAIL';
    ALTER TABLE CustomerAccounts ADD facebook_id VARCHAR(100) NULL;
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name='UX_CustomerAccounts_FacebookId')
    CREATE UNIQUE INDEX UX_CustomerAccounts_FacebookId
        ON CustomerAccounts(facebook_id) WHERE facebook_id IS NOT NULL;
GO

IF OBJECT_ID(N'dbo.CustomerFavoriteVehicles', N'U') IS NULL
BEGIN
 CREATE TABLE CustomerFavoriteVehicles(customer_id INT NOT NULL,vehicle_id INT NOT NULL,created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),CONSTRAINT PK_CustomerFavoriteVehicles PRIMARY KEY(customer_id,vehicle_id),CONSTRAINT FK_Favorites_Customers FOREIGN KEY(customer_id) REFERENCES Customers(id),CONSTRAINT FK_Favorites_Vehicles FOREIGN KEY(vehicle_id) REFERENCES Vehicles(id));
END;
GO

IF OBJECT_ID(N'dbo.VehicleReviews',N'U') IS NULL
BEGIN
 CREATE TABLE VehicleReviews(id INT IDENTITY(1,1) PRIMARY KEY,customer_id INT NOT NULL,vehicle_id INT NOT NULL,rating TINYINT NOT NULL,comment NVARCHAR(1000) NULL,created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),CONSTRAINT UQ_VehicleReviews_CustomerVehicle UNIQUE(customer_id,vehicle_id),CONSTRAINT FK_VehicleReviews_Customers FOREIGN KEY(customer_id) REFERENCES Customers(id),CONSTRAINT FK_VehicleReviews_Vehicles FOREIGN KEY(vehicle_id) REFERENCES Vehicles(id),CONSTRAINT CK_VehicleReviews_Rating CHECK(rating BETWEEN 1 AND 5));
END;
GO

SELECT COL_LENGTH('Orders', 'purchase_type') AS purchase_type_exists;

IF COL_LENGTH('dbo.Orders', 'purchase_type') IS NULL
    ALTER TABLE dbo.Orders ADD purchase_type VARCHAR(20) NOT NULL
        CONSTRAINT DF_Orders_PurchaseType DEFAULT 'FULL_PAYMENT';
GO

IF COL_LENGTH('dbo.Orders', 'down_payment') IS NULL
    ALTER TABLE dbo.Orders ADD down_payment DECIMAL(18,2) NULL;
GO

IF COL_LENGTH('dbo.Orders', 'loan_amount') IS NULL
    ALTER TABLE dbo.Orders ADD loan_amount DECIMAL(18,2) NULL;
GO

IF COL_LENGTH('dbo.Orders', 'installment_months') IS NULL
    ALTER TABLE dbo.Orders ADD installment_months INT NULL;
GO

IF COL_LENGTH('dbo.Orders', 'annual_interest_rate') IS NULL
    ALTER TABLE dbo.Orders ADD annual_interest_rate DECIMAL(5,2) NULL;
GO

IF COL_LENGTH('dbo.Orders', 'estimated_monthly_payment') IS NULL
    ALTER TABLE dbo.Orders ADD estimated_monthly_payment DECIMAL(18,2) NULL;
GO

SELECT
    COL_LENGTH('dbo.Orders', 'purchase_type') AS purchase_type,
    COL_LENGTH('dbo.Orders', 'down_payment') AS down_payment;

    IF COL_LENGTH('dbo.Payments','verification_status') IS NULL
 ALTER TABLE dbo.Payments ADD verification_status VARCHAR(20) NOT NULL CONSTRAINT DF_Payments_Verification DEFAULT 'CONFIRMED';
GO
IF COL_LENGTH('dbo.Payments','transaction_reference') IS NULL
 ALTER TABLE dbo.Payments ADD transaction_reference VARCHAR(100) NULL;
GO
IF COL_LENGTH('dbo.Payments','confirmed_at') IS NULL
 ALTER TABLE dbo.Payments ADD confirmed_at DATETIME2 NULL;
GO
IF COL_LENGTH('dbo.Payments','confirmed_by') IS NULL
 ALTER TABLE dbo.Payments ADD confirmed_by INT NULL CONSTRAINT FK_Payments_ConfirmedBy FOREIGN KEY REFERENCES Users(id);
GO
IF COL_LENGTH('dbo.Orders','delivery_scheduled_at') IS NULL
 ALTER TABLE dbo.Orders ADD delivery_scheduled_at DATETIME2 NULL;
GO
IF COL_LENGTH('dbo.Orders','delivery_address') IS NULL
 ALTER TABLE dbo.Orders ADD delivery_address NVARCHAR(255) NULL;
GO
IF COL_LENGTH('dbo.Orders','delivery_status') IS NULL
 ALTER TABLE dbo.Orders ADD delivery_status VARCHAR(20) NOT NULL CONSTRAINT DF_Orders_DeliveryStatus DEFAULT 'REQUESTED';
GO

IF OBJECT_ID(N'dbo.PurchaseContracts', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.PurchaseContracts (
        id INT IDENTITY(1,1) PRIMARY KEY,
        contract_code VARCHAR(40) NOT NULL UNIQUE,
        supplier_id INT NOT NULL,
        user_id INT NOT NULL,
        signed_at DATETIME2 NOT NULL CONSTRAINT DF_PurchaseContracts_SignedAt DEFAULT SYSDATETIME(),
        start_date DATE NULL,
        end_date DATE NULL,
        total_amount DECIMAL(18,2) NOT NULL CHECK (total_amount >= 0),
        payment_terms NVARCHAR(500) NULL,
        expected_receipt_at DATETIME2 NULL,
        receipt_address NVARCHAR(255) NULL,
        status VARCHAR(20) NOT NULL CONSTRAINT DF_PurchaseContracts_Status DEFAULT 'SIGNED',
        note NVARCHAR(500) NULL,
        created_at DATETIME2 NOT NULL CONSTRAINT DF_PurchaseContracts_CreatedAt DEFAULT SYSDATETIME(),
        CONSTRAINT FK_PurchaseContracts_Suppliers FOREIGN KEY (supplier_id) REFERENCES dbo.Suppliers(id),
        CONSTRAINT FK_PurchaseContracts_Users FOREIGN KEY (user_id) REFERENCES dbo.Users(id),
        CONSTRAINT CK_PurchaseContracts_Status CHECK (status IN ('SIGNED','RECEIVED','CANCELLED')),
        CONSTRAINT CK_PurchaseContracts_Dates CHECK (end_date IS NULL OR start_date IS NULL OR end_date >= start_date)
    );
END;
GO

IF OBJECT_ID(N'dbo.PurchaseContractItems', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.PurchaseContractItems (
        id INT IDENTITY(1,1) PRIMARY KEY,
        contract_id INT NOT NULL,
        vehicle_id INT NOT NULL,
        quantity INT NOT NULL CHECK (quantity > 0),
        unit_cost DECIMAL(18,2) NOT NULL CHECK (unit_cost >= 0),
        mileage_km INT NULL CHECK (mileage_km IS NULL OR mileage_km >= 0),
        CONSTRAINT FK_PurchaseContractItems_Contracts FOREIGN KEY (contract_id) REFERENCES dbo.PurchaseContracts(id),
        CONSTRAINT FK_PurchaseContractItems_Vehicles FOREIGN KEY (vehicle_id) REFERENCES dbo.Vehicles(id)
    );
END;
GO

IF OBJECT_ID(N'dbo.SalesContracts', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.SalesContracts (
        id INT IDENTITY(1,1) PRIMARY KEY,
        contract_code VARCHAR(40) NOT NULL UNIQUE,
        order_id INT NOT NULL UNIQUE,
        user_id INT NULL,
        signed_at DATETIME2 NOT NULL CONSTRAINT DF_SalesContracts_SignedAt DEFAULT SYSDATETIME(),
        total_amount DECIMAL(18,2) NOT NULL CHECK (total_amount >= 0),
        payment_terms NVARCHAR(500) NULL,
        delivery_scheduled_at DATETIME2 NULL,
        delivery_address NVARCHAR(255) NULL,
        status VARCHAR(20) NOT NULL CONSTRAINT DF_SalesContracts_Status DEFAULT 'ACTIVE',
        note NVARCHAR(500) NULL,
        created_at DATETIME2 NOT NULL CONSTRAINT DF_SalesContracts_CreatedAt DEFAULT SYSDATETIME(),
        CONSTRAINT FK_SalesContracts_Orders FOREIGN KEY (order_id) REFERENCES dbo.Orders(id),
        CONSTRAINT FK_SalesContracts_Users FOREIGN KEY (user_id) REFERENCES dbo.Users(id),
        CONSTRAINT CK_SalesContracts_Status CHECK (status IN ('ACTIVE','COMPLETED','CANCELLED'))
    );
END;
GO

IF OBJECT_ID(N'dbo.SalesContractItems', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.SalesContractItems (
        id INT IDENTITY(1,1) PRIMARY KEY,
        contract_id INT NOT NULL,
        vehicle_id INT NOT NULL,
        quantity INT NOT NULL CHECK (quantity > 0),
        unit_price DECIMAL(18,2) NOT NULL CHECK (unit_price >= 0),
        CONSTRAINT FK_SalesContractItems_Contracts FOREIGN KEY (contract_id) REFERENCES dbo.SalesContracts(id),
        CONSTRAINT FK_SalesContractItems_Vehicles FOREIGN KEY (vehicle_id) REFERENCES dbo.Vehicles(id)
    );
END;
GO

/* Chuyển các phiếu nhập cũ thành hợp đồng đã nhận xe, không cộng kho lần thứ hai. */
IF OBJECT_ID(N'dbo.PurchaseReceipts', N'U') IS NOT NULL
BEGIN
    INSERT INTO dbo.PurchaseContracts
        (contract_code, supplier_id, user_id, signed_at, total_amount, status, note, created_at)
    SELECT CONCAT('HDM-', r.receipt_code), r.supplier_id, r.user_id, r.created_at,
           r.total_amount, 'RECEIVED', r.note, r.created_at
    FROM dbo.PurchaseReceipts r
    WHERE NOT EXISTS (
        SELECT 1 FROM dbo.PurchaseContracts c
        WHERE c.contract_code = CONCAT('HDM-', r.receipt_code)
    );

    INSERT INTO dbo.PurchaseContractItems
        (contract_id, vehicle_id, quantity, unit_cost, mileage_km)
    SELECT c.id, i.vehicle_id, i.quantity, i.unit_cost, i.mileage_km
    FROM dbo.PurchaseReceiptItems i
    JOIN dbo.PurchaseReceipts r ON r.id = i.receipt_id
    JOIN dbo.PurchaseContracts c ON c.contract_code = CONCAT('HDM-', r.receipt_code)
    WHERE NOT EXISTS (
        SELECT 1 FROM dbo.PurchaseContractItems ci
        WHERE ci.contract_id = c.id AND ci.vehicle_id = i.vehicle_id
              AND ci.quantity = i.quantity AND ci.unit_cost = i.unit_cost
    );
END;
GO

/* Tạo hợp đồng bán cho các đơn đã hoàn tất để dữ liệu cũ xuất hiện ngay trên màn hình. */
INSERT INTO dbo.SalesContracts
    (contract_code, order_id, user_id, signed_at, total_amount, payment_terms,
     delivery_scheduled_at, delivery_address, status, note, created_at)
SELECT CONCAT('HDB-', o.order_code), o.id, o.user_id, o.updated_at, o.total_amount,
       N'Thanh toán theo giao dịch đã xác minh của đơn hàng',
       o.delivery_scheduled_at, o.delivery_address, 'COMPLETED', o.note, o.created_at
FROM dbo.Orders o
WHERE o.status = 'COMPLETED'
  AND NOT EXISTS (SELECT 1 FROM dbo.SalesContracts c WHERE c.order_id = o.id);
GO

INSERT INTO dbo.SalesContractItems(contract_id, vehicle_id, quantity, unit_price)
SELECT c.id, i.vehicle_id, i.quantity, i.unit_price
FROM dbo.SalesContracts c
JOIN dbo.OrderItems i ON i.order_id = c.order_id
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.SalesContractItems ci
    WHERE ci.contract_id = c.id AND ci.vehicle_id = i.vehicle_id
);
GO

CREATE OR ALTER VIEW dbo.vw_Revenue AS
SELECT p.id AS payment_id,
       p.payment_code,
       p.order_id,
       sc.id AS sales_contract_id,
       sc.contract_code,
       o.order_code,
       o.customer_id,
       c.full_name AS customer_name,
       p.amount,
       p.payment_method,
       p.payment_source,
       p.transaction_reference,
       COALESCE(p.confirmed_at, p.paid_at) AS recognized_at,
       p.confirmed_by,
       u.full_name AS confirmed_by_name
FROM dbo.Payments p
JOIN dbo.Orders o ON o.id = p.order_id
JOIN dbo.Customers c ON c.id = o.customer_id
LEFT JOIN dbo.SalesContracts sc ON sc.order_id = o.id
LEFT JOIN dbo.Users u ON u.id = p.confirmed_by
WHERE p.verification_status = 'CONFIRMED';
GO

SELECT
    (SELECT COUNT(*) FROM dbo.PurchaseContracts) AS purchase_contracts,
    (SELECT COUNT(*) FROM dbo.SalesContracts) AS sales_contracts,
    (SELECT COALESCE(SUM(amount), 0) FROM dbo.vw_Revenue) AS verified_revenue;
GO

SELECT *
FROM TestDriveAppointments
WHERE vehicle_id = 6;

/* Token đặt lại mật khẩu cho website bán xe. */
IF OBJECT_ID(N'dbo.CustomerPasswordResetTokens', N'U') IS NULL
BEGIN
    CREATE TABLE CustomerPasswordResetTokens
    (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        account_id INT NOT NULL,
        token_hash CHAR(64) NOT NULL,
        expires_at DATETIME2 NOT NULL,
        used_at DATETIME2 NULL,
        created_at DATETIME2 NOT NULL
            CONSTRAINT DF_CustomerPasswordResetTokens_CreatedAt DEFAULT SYSDATETIME(),
        CONSTRAINT FK_CustomerPasswordResetTokens_Accounts
            FOREIGN KEY (account_id) REFERENCES CustomerAccounts(id),
        CONSTRAINT UX_CustomerPasswordResetTokens_Hash UNIQUE (token_hash)
    );

    CREATE INDEX IX_CustomerPasswordResetTokens_AccountExpiry
        ON CustomerPasswordResetTokens(account_id, expires_at);
END;
GO

/* Phân loại xe 4 bánh và xe 2 bánh, không tạo thêm bảng. */
IF COL_LENGTH('dbo.Vehicles', 'vehicle_category') IS NULL
BEGIN
    ALTER TABLE dbo.Vehicles ADD vehicle_category VARCHAR(30) NOT NULL
        CONSTRAINT DF_Vehicles_Category DEFAULT 'CAR_GAS';
END;
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.check_constraints
    WHERE name = 'CK_Vehicles_Category'
      AND parent_object_id = OBJECT_ID(N'dbo.Vehicles')
)
BEGIN
    ALTER TABLE dbo.Vehicles ADD CONSTRAINT CK_Vehicles_Category CHECK (
        vehicle_category IN ('CAR_GAS','CAR_ELECTRIC','MOTORCYCLE','MOTORBIKE','ELECTRIC_MOTORBIKE')
    );
END;
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE name = 'IX_Vehicles_Category_Status'
      AND object_id = OBJECT_ID(N'dbo.Vehicles')
)
    CREATE INDEX IX_Vehicles_Category_Status
        ON dbo.Vehicles(vehicle_category, status, quantity);
GO

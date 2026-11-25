USE CarBusinessDB;
GO

IF OBJECT_ID(N'dbo.CarPurchaseRequests', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.CarPurchaseRequests (
        id INT IDENTITY(1,1) PRIMARY KEY,
        request_code VARCHAR(32) NOT NULL UNIQUE,
        customer_id INT NOT NULL,
        brand_name NVARCHAR(80) NOT NULL,
        model_name NVARCHAR(120) NOT NULL,
        model_year INT NOT NULL,
        license_plate VARCHAR(20) NULL,
        color NVARCHAR(50) NOT NULL,
        mileage_km INT NOT NULL,
        condition_description NVARCHAR(1000) NOT NULL,
        expected_price DECIMAL(18,2) NOT NULL,
        image_url NVARCHAR(1000) NULL,
        contact_phone VARCHAR(20) NOT NULL,
        inspection_address NVARCHAR(255) NOT NULL,
        preferred_inspection_at DATETIME2 NULL,
        status VARCHAR(20) NOT NULL
            CONSTRAINT DF_CarPurchaseRequests_Status DEFAULT 'SUBMITTED',
        offered_price DECIMAL(18,2) NULL,
        inspection_at DATETIME2 NULL,
        management_note NVARCHAR(1000) NULL,
        reviewed_by INT NULL,
        created_at DATETIME2 NOT NULL
            CONSTRAINT DF_CarPurchaseRequests_CreatedAt DEFAULT SYSDATETIME(),
        updated_at DATETIME2 NOT NULL
            CONSTRAINT DF_CarPurchaseRequests_UpdatedAt DEFAULT SYSDATETIME(),
        CONSTRAINT FK_CarPurchaseRequests_Customers
            FOREIGN KEY (customer_id) REFERENCES dbo.Customers(id),
        CONSTRAINT FK_CarPurchaseRequests_Users
            FOREIGN KEY (reviewed_by) REFERENCES dbo.Users(id),
        CONSTRAINT CK_CarPurchaseRequests_Year
            CHECK (model_year BETWEEN 1900 AND 2200),
        CONSTRAINT CK_CarPurchaseRequests_Mileage
            CHECK (mileage_km >= 0),
        CONSTRAINT CK_CarPurchaseRequests_ExpectedPrice
            CHECK (expected_price > 0),
        CONSTRAINT CK_CarPurchaseRequests_OfferedPrice
            CHECK (offered_price IS NULL OR offered_price > 0),
        CONSTRAINT CK_CarPurchaseRequests_Status
            CHECK (status IN (
                'SUBMITTED','CONTACTED','APPRAISED',
                'ACCEPTED','REJECTED','CANCELLED'
            ))
    );

    CREATE INDEX IX_CarPurchaseRequests_CustomerCreated
        ON dbo.CarPurchaseRequests(customer_id, created_at DESC);
    CREATE INDEX IX_CarPurchaseRequests_StatusCreated
        ON dbo.CarPurchaseRequests(status, created_at DESC);
END;
GO

SELECT COUNT(*) AS car_purchase_requests
FROM dbo.CarPurchaseRequests;
GO

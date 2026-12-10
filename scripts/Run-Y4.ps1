param(
    [Parameter(Mandatory = $true)][string]$DatabaseConfig,
    [Parameter(Mandatory = $true)][string]$TomcatHome,
    [string]$MavenCommand = 'mvn.cmd',
    [string]$JavaHome = $env:JAVA_HOME,
    [int]$Port = 18084,
    [switch]$ShowBrowser,
    [ValidateSet('y4', 'ci', 'smoke')][string]$TestProfile = 'y4'
)

$ErrorActionPreference = 'Stop'
$project = Split-Path $PSScriptRoot
$database = 'CarStoreY4_' + [guid]::NewGuid().ToString('N')
$created = $false
$server = $null
$testExit = 1
$properties = ConvertFrom-StringData (Get-Content -LiteralPath $DatabaseConfig -Raw)
$databaseUrl = $properties['db.url']
if ($databaseUrl -notmatch '^jdbc:sqlserver://([^;]+);' -or $databaseUrl -notmatch '(?i)databaseName=[^;]+') {
    throw 'File cấu hình cần URL JDBC SQL Server có databaseName.'
}
$serverAddress = [regex]::Match($databaseUrl, '^jdbc:sqlserver://([^;]+)').Groups[1].Value.Replace(':', ',')
$sqlArguments = @('-S', $serverAddress, '-U', $properties['db.username'], '-C', '-b', '-l', '5')
$environmentKeys = 'JAVA_HOME', 'SQLCMDPASSWORD', 'CAR_STORE_DB_URL', 'CAR_STORE_DB_USERNAME', 'CAR_STORE_DB_PASSWORD'
$previousEnvironment = @{}
foreach ($key in $environmentKeys) {
    $previousEnvironment[$key] = [Environment]::GetEnvironmentVariable($key, 'Process')
}
$env:JAVA_HOME = $JavaHome
$env:SQLCMDPASSWORD = $properties['db.password']
$env:CAR_STORE_DB_URL = $databaseUrl -replace '(?i)databaseName=[^;]+', "databaseName=$database"
$env:CAR_STORE_DB_USERNAME = $properties['db.username']
$env:CAR_STORE_DB_PASSWORD = $properties['db.password']
$base = Join-Path $project "target/tomcat-y4-$database"

try {
    $portCheck = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, $Port)
    try {
        $portCheck.Start()
    } finally {
        $portCheck.Stop()
    }
    & $MavenCommand -B -f "$project/pom.xml" package
    if ($LASTEXITCODE -ne 0) { throw 'Maven build thất bại.' }

    & sqlcmd @sqlArguments -d master -Q "CREATE DATABASE [$database];"
    if ($LASTEXITCODE -ne 0) { throw 'Không tạo được database thử.' }
    $created = $true
    foreach ($folder in 'conf', 'logs', 'temp', 'work', 'webapps') {
        New-Item -ItemType Directory -Path (Join-Path $base $folder) -Force | Out-Null
    }
    foreach ($name in '01-create-database.sql', '18-add-car-purchase-requests.sql') {
        $sqlFile = Join-Path $base $name
        (Get-Content -LiteralPath "$project/database/$name" -Raw -Encoding utf8).Replace('CarBusinessDB', $database) |
            Set-Content -LiteralPath $sqlFile -Encoding utf8
        $sqlOutput = & sqlcmd @sqlArguments -f 65001 -i $sqlFile
        if ($LASTEXITCODE -ne 0) { throw "Migration thất bại: $name. $($sqlOutput -join ' ')" }
    }

    Copy-Item -Path "$TomcatHome/conf/*" -Destination "$base/conf" -Force
    $xml = '<Server port="-1"><Service name="Catalina"><Connector address="127.0.0.1" port="' +
        $Port + '" protocol="HTTP/1.1"/><Engine name="Catalina" defaultHost="localhost">' +
        '<Host name="localhost" appBase="webapps" unpackWARs="true" autoDeploy="true"/></Engine></Service></Server>'
    Set-Content -LiteralPath "$base/conf/server.xml" -Value $xml -Encoding utf8
    Copy-Item -LiteralPath "$project/target/car-store.war" -Destination "$base/webapps"
    $javaArguments = @(
        ('-Dcatalina.home="{0}"' -f $TomcatHome),
        ('-Dcatalina.base="{0}"' -f $base),
        ('-Djava.io.tmpdir="{0}/temp"' -f $base),
        ('-cp "{0}/bin/bootstrap.jar;{0}/bin/tomcat-juli.jar"' -f $TomcatHome),
        'org.apache.catalina.startup.Bootstrap start'
    )
    $launch = @{
        FilePath = "$JavaHome/bin/java.exe"
        ArgumentList = $javaArguments
        WindowStyle = 'Hidden'
        PassThru = $true
        RedirectStandardError = "$base/logs/stderr.log"
        RedirectStandardOutput = "$base/logs/stdout.log"
    }
    $server = Start-Process @launch
    $url = "http://127.0.0.1:$Port/car-store"
    $ready = $false
    for ($attempt = 0; $attempt -lt 25; $attempt++) {
        if ($server.HasExited) { throw "Tomcat dừng. Xem $base/logs/stderr.log" }
        try {
            $response = Invoke-WebRequest "$url/home" -NoProxy -TimeoutSec 3 -SkipHttpErrorCheck
            if ($response.StatusCode -eq 200 -and $response.Content -match 'car-grid') {
                $ready = $true
                break
            }
        } catch { }
        Start-Sleep -Milliseconds 500
    }
    if (!$ready) { throw "Car Store chưa sẵn sàng. Xem $base/logs/stderr.log" }
    $headless = (!$ShowBrowser).ToString().ToLowerInvariant()
    & $MavenCommand -B -f "$project/pom.xml" "-P$TestProfile" test "-Dcarstore.baseUrl=$url" "-Dcarstore.headless=$headless"
    $testExit = $LASTEXITCODE
    if ($testExit -ne 0) { throw 'Selenium có ca thất bại. Xem target/surefire-reports và target/y4-evidence.' }
} finally {
    if ($server -and !$server.HasExited) {
        Stop-Process -Id $server.Id
        $server.WaitForExit()
    }
    if ($created) {
        & sqlcmd @sqlArguments -d master -Q "ALTER DATABASE [$database] SET SINGLE_USER WITH ROLLBACK IMMEDIATE; DROP DATABASE [$database];"
        if ($LASTEXITCODE -ne 0) {
            Write-Warning "Cần dọn database thử $database trên $serverAddress."
        }
    }
    foreach ($key in $environmentKeys) {
        [Environment]::SetEnvironmentVariable($key, $previousEnvironment[$key], 'Process')
    }
}
exit $testExit

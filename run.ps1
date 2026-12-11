param(
    [Parameter(Mandatory = $true, Position = 0)]
    [ValidateSet('registration', 'email', 'tuition', 'timetable')]
    [string]$Service,
    [switch]$SharedQueue
)

$ErrorActionPreference = 'Stop'
[Console]::InputEncoding = [System.Text.UTF8Encoding]::new($false)
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false)
$OutputEncoding = [Console]::OutputEncoding

$taskJar = Join-Path $PSScriptRoot "$Service-service\target\$Service-service-1.0.0.jar"
if (-not (Test-Path -LiteralPath $taskJar)) {
    throw 'Chưa có file JAR. Hãy chạy mvn clean package tại thư mục gốc trước.'
}

$taskJavaArgs = @('-Dfile.encoding=UTF-8', '-Dstdout.encoding=UTF-8', '-Dstderr.encoding=UTF-8', '-jar', $taskJar)
if ($SharedQueue) {
    $taskJavaArgs += '--app.demo.shared-queue=true'
    if ($Service -ne 'registration') {
        $taskJavaArgs += '--app.consumer-queue=course.shared.queue'
    }
}
& java @taskJavaArgs
exit $LASTEXITCODE

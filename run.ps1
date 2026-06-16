# Вспомогательный скрипт: пробрасывает все аргументы в turtle jar.
# Пример: .\run.ps1 examples\rosette.turtle -o rosette.svg
# Пример: .\run.ps1 --repl
param([Parameter(ValueFromRemainingArguments=$true)] $Args)
$jar = Join-Path $PSScriptRoot "target\turtle-1.0.0.jar"
if (-not (Test-Path $jar)) {
    Write-Error "Jar не найден. Выполните 'mvn package' сначала."
    exit 1
}
& java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" -jar $jar @Args

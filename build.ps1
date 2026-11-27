param([string]$MinecraftDir = "$env:APPDATA\.minecraft")
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$profile = 'fabric-loader-0.20.1-26.3'
$javaBin = Join-Path $MinecraftDir 'runtime\java-runtime-epsilon\windows-x64\java-runtime-epsilon\bin'
if ($env:JAVA_HOME -and !(Test-Path "$javaBin\javac.exe")) { $javaBin = "$env:JAVA_HOME\bin" }
$game = "$MinecraftDir\versions\$profile\$profile.jar"
if (!(Test-Path $game)) { $game = "$MinecraftDir\versions\26.3\26.3.jar" }
if (!(Test-Path $game)) { throw 'Instale e execute o perfil Fabric 0.20.1 para Minecraft 26.3.' }
$classPath = @($game)
foreach ($id in @('26.3', $profile)) {
    $metadata = Get-Content "$MinecraftDir\versions\$id\$id.json" -Raw | ConvertFrom-Json
    foreach ($lib in $metadata.libraries) {
        $path = $lib.downloads.artifact.path
        if (!$path) {
            $group, $name, $version = $lib.name.Split(':')
            $path = "$($group.Replace('.','/'))/$name/$version/$name-$version.jar"
        }
        $full = Join-Path "$MinecraftDir\libraries" $path
        if (Test-Path $full) { $classPath += $full }
    }
}
New-Item -ItemType Directory -Force build/classes | Out-Null
$argsText = @('-proc:none','--release','25','-encoding','UTF-8','-classpath',('"' + (($classPath -join ';').Replace('\','/')) + '"'),'-d','build/classes')
Get-ChildItem src -Recurse -Filter '*.java' | ForEach-Object { $argsText += '"' + $_.FullName.Replace('\','/') + '"' }
[IO.File]::WriteAllLines("$PWD/build/javac.args", [string[]]$argsText, [Text.UTF8Encoding]::new($false))
& "$javaBin\javac.exe" '@build/javac.args'
if ($LASTEXITCODE) { throw 'Falha ao compilar' }
& "$javaBin\jar.exe" --create --file build/BlockAtlas-26.3.jar -C build/classes . -C resources .
if ($LASTEXITCODE) { throw 'Falha ao gerar JAR' }

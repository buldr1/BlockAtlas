param(
    [string]$MinecraftDir = "$env:APPDATA\.minecraft",
    [ValidateSet('26.3', '26.4.1')]
    [string]$MinecraftVersion = '26.3'
)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$profile = "fabric-loader-0.20.1-$MinecraftVersion"
$javaBin = Join-Path $MinecraftDir 'runtime\java-runtime-epsilon\windows-x64\java-runtime-epsilon\bin'
if ($env:JAVA_HOME -and !(Test-Path "$javaBin\javac.exe")) { $javaBin = "$env:JAVA_HOME\bin" }
$game = "$MinecraftDir\versions\$profile\$profile.jar"
if (!(Test-Path $game)) { $game = "$MinecraftDir\versions\$MinecraftVersion\$MinecraftVersion.jar" }
if (!(Test-Path $game)) { throw "Instale e execute o perfil Fabric 0.20.1 para Minecraft $MinecraftVersion." }
$classPath = @($game)
foreach ($id in @($MinecraftVersion, $profile)) {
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
$buildDir = "build/$MinecraftVersion"
$classes = "$buildDir/classes"
New-Item -ItemType Directory -Force $classes | Out-Null
$argsText = @('-proc:none','--release','25','-encoding','UTF-8','-classpath',('"' + (($classPath -join ';').Replace('\','/')) + '"'),'-d',$classes)
Get-ChildItem src,"versions/$MinecraftVersion" -Recurse -Filter '*.java' | ForEach-Object { $argsText += '"' + $_.FullName.Replace('\','/') + '"' }
$utf8 = [Text.UTF8Encoding]::new($false)
[IO.File]::WriteAllLines("$PWD/$buildDir/javac.args", [string[]]$argsText, $utf8)
& "$javaBin\javac.exe" "@$buildDir/javac.args"
if ($LASTEXITCODE) { throw 'Falha ao compilar' }
Copy-Item resources/* -Destination $classes -Recurse -Force
$manifest = Get-Content resources/fabric.mod.json -Raw | ConvertFrom-Json
$manifest.depends.minecraft = $MinecraftVersion
[IO.File]::WriteAllText("$PWD/$classes/fabric.mod.json", ($manifest | ConvertTo-Json -Depth 10), $utf8)
& "$javaBin\jar.exe" --create --file "build/BlockAtlas-$MinecraftVersion.jar" -C $classes .
if ($LASTEXITCODE) { throw 'Falha ao gerar JAR' }

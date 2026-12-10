param([switch]$Reference)
$ErrorActionPreference = 'Stop'
$courseRoot = Split-Path $PSScriptRoot -Parent
$build = Join-Path ([IO.Path]::GetTempPath()) ('java-desk-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $build | Out-Null
try {
    $sources = foreach ($file in Get-ChildItem (Join-Path $courseRoot 'src/lab/*.java')) {
        $solution = Join-Path $courseRoot ('reference/lab/' + $file.Name)
        if ($Reference -and (Test-Path -LiteralPath $solution)) { $solution }
        else { $file.FullName }
    }
    & javac --release 25 -encoding UTF-8 -d $build @sources (Join-Path $PSScriptRoot 'lab/DeskWalkthrough.java')
    if ($LASTEXITCODE -ne 0) { exit 2 }
    & java -cp $build lab.DeskWalkthrough (Join-Path $PSScriptRoot 'manifest.txt')
    exit $LASTEXITCODE
} finally {
    $absoluteBuild = [IO.Path]::GetFullPath($build)
    $tempParent = [IO.DirectoryInfo]::new([IO.Path]::GetTempPath()).FullName.TrimEnd('\','/')
    if ([IO.Path]::GetDirectoryName($absoluteBuild) -eq $tempParent -and
        [IO.Path]::GetFileName($absoluteBuild) -match '^java-desk-[0-9a-f]{32}$') {
        Remove-Item -LiteralPath $absoluteBuild -Recurse -Force
    }
}

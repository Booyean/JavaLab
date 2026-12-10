param(
    [ValidateSet('01','02','03','04','05','06','07','08','all')]
    [string]$Chapter = 'all',
    [switch]$Reference
)
$ErrorActionPreference = 'Stop'
$units = @{'01'='AssetId'; '02'='Loan'; '03'='Reception'; '04'='Reports'; '05'='Manifest'; '06'='Claims'; '07'='Fees'; '08'='ReturnDesk'}
$buildDir = Join-Path ([IO.Path]::GetTempPath()) ('java-lab-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $buildDir | Out-Null
try {
    $sources = foreach ($file in Get-ChildItem (Join-Path $PSScriptRoot 'src/lab/*.java')) {
        $solution = Join-Path $PSScriptRoot ('reference/lab/' + $file.Name)
        $useSolution = $Reference -or ($Chapter -ne 'all' -and $file.BaseName -ne $units[$Chapter])
        if ($useSolution -and (Test-Path -LiteralPath $solution)) { $solution }
        else { $file.FullName }
    }
    $checks = Join-Path $PSScriptRoot 'checks/lab/CourseChecks.java'
    & javac --release 25 -encoding UTF-8 -d $buildDir @sources $checks
    if ($LASTEXITCODE -ne 0) { exit 2 }
    & java -cp $buildDir lab.CourseChecks $Chapter
    exit $LASTEXITCODE
} finally {
    $absoluteBuild = [IO.Path]::GetFullPath($buildDir)
    $tempParent = [IO.DirectoryInfo]::new([IO.Path]::GetTempPath()).FullName.TrimEnd('\','/')
    if ([IO.Path]::GetDirectoryName($absoluteBuild) -eq $tempParent -and
        [IO.Path]::GetFileName($absoluteBuild) -match '^java-lab-[0-9a-f]{32}$') {
        Remove-Item -LiteralPath $absoluteBuild -Recurse -Force
    }
}

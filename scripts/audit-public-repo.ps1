[CmdletBinding()]
param([Parameter(Position = 0)][string]$RepositoryRoot = ".")

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"
if (Get-Variable -Name PSNativeCommandUseErrorActionPreference -ErrorAction SilentlyContinue) { $PSNativeCommandUseErrorActionPreference = $false }

$root = (Resolve-Path -LiteralPath $RepositoryRoot).Path
$gitArgs = @("-c", "safe.directory=$($root.Replace('\', '/'))", "-C", $root)
$findings = [System.Collections.Generic.List[string]]::new()

function Invoke-Git { param([Parameter(ValueFromRemainingArguments = $true)][string[]]$Arguments) & git @gitArgs @Arguments }
function Get-WorktreePaths([switch]$TrackedApks) {
    # Native PowerShell pipelines consume line breaks. Read Git's NUL records
    # directly so unusual filenames are opened exactly as Git recorded them.
    $start = [System.Diagnostics.ProcessStartInfo]::new()
    $start.FileName = "git"
    $start.WorkingDirectory = $root
    $start.Arguments = if ($TrackedApks) { 'ls-files -z --cached -- "*.apk"' } else { 'ls-files -z --cached --others --exclude-standard' }
    $start.UseShellExecute = $false
    $start.RedirectStandardOutput = $true
    $start.RedirectStandardError = $true
    $start.StandardOutputEncoding = [System.Text.UTF8Encoding]::new($false, $true)
    $i = [int]$env:GIT_CONFIG_COUNT
    $start.EnvironmentVariables["GIT_CONFIG_KEY_$i"] = "safe.directory"
    $start.EnvironmentVariables["GIT_CONFIG_VALUE_$i"] = $root.Replace('\', '/')
    $start.EnvironmentVariables["GIT_CONFIG_COUNT"] = [string]($i + 1)
    $process = [System.Diagnostics.Process]::Start($start)
    try {
        $errors = $process.StandardError.ReadToEndAsync()
        $records = $process.StandardOutput.ReadToEnd()
        $process.WaitForExit()
        $null = $errors.GetAwaiter().GetResult()
        if ($process.ExitCode -ne 0 -or ($records.Length -gt 0 -and $records[-1] -ne [char]0)) {
            throw "Incomplete Git filename inventory."
        }
        $records.Split([char]0, [System.StringSplitOptions]::RemoveEmptyEntries)
    } finally { $process.Dispose() }
}
function Add-Finding {
    param([string]$Message)
    $findings.Add($Message)
    Write-Host "[FAIL] $Message" -ForegroundColor Red
    if ($env:GITHUB_ACTIONS -eq "true") {
        $annotation = $Message.Replace("%", "%25").Replace("`r", "%0D").Replace("`n", "%0A")
        Write-Output "::error title=Public repository audit::$annotation"
    }
}
function Get-PathId([string]$RelativePath) {
    $hasher = [System.Security.Cryptography.SHA256]::Create()
    try {
        return [System.BitConverter]::ToString(
            $hasher.ComputeHash([System.Text.Encoding]::UTF8.GetBytes($RelativePath))
        ).Replace("-", "").Substring(0, 12).ToLowerInvariant()
    } finally { $hasher.Dispose() }
}

Invoke-Git rev-parse --is-inside-work-tree | Out-Null
if ($LASTEXITCODE -ne 0) { throw "Not a Git worktree: $root" }

# Split signatures so the scanner does not match its own source.
$credentialPatterns = @(
    ("BEGIN " + "[A-Z ]*PRIVATE KEY"),
    ("github" + "_pat_[A-Za-z0-9_]+"),
    ("gh" + "[pousr]_[A-Za-z0-9]{20,}"),
    ("sk" + "-[A-Za-z0-9_-]{16,}"),
    ("AK" + "IA[0-9A-Z]{16}"),
    ("AI" + "za[A-Za-z0-9_-]{20,}"),
    ("xox" + "[baprs]-[A-Za-z0-9-]+")
)
$credentialPattern = $credentialPatterns -join "|"

# Keep workstation identities out of public source. Split literals so the
# scanner does not match its own implementation.
$accountSegment = '[\p{L}\p{M}\p{Nd}._'' -]+'
$localPathPatterns = @(
    ('[A-Z]:' + '[\\/]+Users[\\/]+' + $accountSegment + '[\\/]'),
    ('/Users/' + $accountSegment + '/'),
    ('/' + 'home/' + $accountSegment + '/')
)
$localPathPattern = $localPathPatterns -join "|"

Write-Host "Scanning reachable Git history for credentials..."
$commits = @(Invoke-Git rev-list --all 2>$null)
if ($LASTEXITCODE -ne 0) { throw "Incomplete Git commit inventory." }
foreach ($commit in $commits) {
    $matches = @(& git @gitArgs grep -I -l -E $credentialPattern $commit -- ":!*.apk" 2>$null)
    if ($LASTEXITCODE -eq 0) {
        foreach ($match in $matches) { Add-Finding "Credential pattern in reachable history at $commit" }
    } elseif ($LASTEXITCODE -gt 1) { throw "git grep failed while scanning $commit" }
}

Write-Host "Scanning current working files for credentials..."
$workingFiles = @(Get-WorktreePaths)
foreach ($relativePath in $workingFiles) {
    try {
        $path = Join-Path $root $relativePath
        if (-not (Test-Path -LiteralPath $path -PathType Leaf)) { continue }
        # Test-Path sees hidden files, but Get-Item needs -Force to read their metadata.
        $item = Get-Item -LiteralPath $path -Force
        if ($item.Length -gt 5MB -or $item.Extension -eq ".apk") { continue }
        $content = [System.IO.File]::ReadAllText($path)
        if ($content -match $credentialPattern) { Add-Finding "Credential pattern in working file" }
        if ($content -match $localPathPattern) { Add-Finding "Workstation home path in working file" }
    } catch [System.IO.IOException] {
        $exceptionName = $_.Exception.GetType().Name
        Add-Finding "Working file could not be read ($exceptionName; path-id $(Get-PathId $relativePath))"
    } catch [System.UnauthorizedAccessException] {
        $exceptionName = $_.Exception.GetType().Name
        Add-Finding "Working file access denied ($exceptionName; path-id $(Get-PathId $relativePath))"
    }
}

Write-Host "Scanning history for sensitive filenames..."
$sensitiveNamePattern = "(^|/)(\.env($|\.)|local\.properties$|google-services\.json$|.*\.(jks|keystore|p12|pfx|pem|key)$|credentials?.*\.json$|secrets?\.(properties|json|ya?ml)$|LINKEDIN_POST\.md$)"
$objectPaths = @(Invoke-Git rev-list --objects --all 2>$null | ForEach-Object { $parts = $_ -split " ", 2; if ($parts.Count -eq 2) { $parts[1] } })
if ($LASTEXITCODE -ne 0) { throw "Incomplete Git object inventory." }
foreach ($path in $objectPaths) { if ($path -and $path -match $sensitiveNamePattern) { Add-Finding "Sensitive filename in reachable history" } }

Write-Host "Checking public commit identities..."
$emails = @(Invoke-Git log --all --format=%ae 2>$null | Sort-Object -Unique)
if ($LASTEXITCODE -ne 0) { throw "Incomplete Git author inventory." }
foreach ($email in $emails) {
    # v0's shared service identity is not a personal author address; allow only
    # that exact bot identity, not the vendor's entire email domain.
    if ($email -and $email -notmatch "@users\.noreply\.github\.com$" -and $email -notin @("noreply@github.com", "copilot@github.com", "it+v0agent@vercel.com")) {
        Add-Finding "Commit author email is not a GitHub noreply address"
    }
}

Write-Host "Checking APK containers for sensitive entries..."
if (-not ("System.IO.Compression.ZipFile" -as [type])) { Add-Type -AssemblyName System.IO.Compression.FileSystem }
$apks = @(Get-WorktreePaths -TrackedApks)
foreach ($relativePath in $apks) {
    # A local artifact rename can leave old tracked names pending deletion.
    # Audit the containers that actually exist without altering the user's index.
    if (-not (Test-Path -LiteralPath (Join-Path $root $relativePath) -PathType Leaf)) { continue }
    try { $archive = [System.IO.Compression.ZipFile]::OpenRead((Join-Path $root $relativePath)) }
    catch { Add-Finding "Tracked APK could not be opened"; continue }
    try {
        foreach ($entry in $archive.Entries) {
            if ($entry.FullName -match $sensitiveNamePattern) { Add-Finding "Sensitive entry inside tracked APK" }
        }
    } finally { $archive.Dispose() }
}

if ($findings.Count -gt 0) {
    Write-Host "Public repository audit failed with $($findings.Count) finding(s)." -ForegroundColor Red
    exit 1
}
Write-Host "[OK] No findings in the checks run. Workstation paths: current working files up to 5 MiB, not historical contents. APKs: tracked entry names only." -ForegroundColor Green

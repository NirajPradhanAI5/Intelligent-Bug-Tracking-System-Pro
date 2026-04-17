$files = @("AdminServlet.java", "BugServlet.java", "DeveloperServlet.java", "LoginServlet.java", "LogoutServlet.java", "ModuleServlet.java")
$bomBytes = @([byte]0xEF, [byte]0xBB, [byte]0xBF)
$bomRemoved = @()

foreach ($file in $files) {
    if (Test-Path $file) {
        $fileBytes = [System.IO.File]::ReadAllBytes($file)
        if ($fileBytes.Length -ge 3 -and $fileBytes[0] -eq $bomBytes[0] -and $fileBytes[1] -eq $bomBytes[1] -and $fileBytes[2] -eq $bomBytes[2]) {
            $cleanedBytes = $fileBytes[3..($fileBytes.Length - 1)]
            [System.IO.File]::WriteAllBytes($file, $cleanedBytes)
            $bomRemoved += $file
            Write-Host "[$file] BOM removed"
        } else {
            Write-Host "[$file] No BOM"
        }
    }
}
Write-Host "Total files with BOM removed: $($bomRemoved.Count)"

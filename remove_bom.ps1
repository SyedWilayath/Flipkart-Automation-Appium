$path = 'C:\Users\syedw\AndroidStudioProjects\Flipkart-Automation-Appium\src\test\java\pages\SearchPage.java'
$bytes = [System.IO.File]::ReadAllBytes($path)
if ($bytes.Length -ge 3 -and $bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF) {
    $bytes = $bytes[3..($bytes.Length-1)]
    [System.IO.File]::WriteAllBytes($path, $bytes)
    Write-Host "BOM removed successfully"
} else {
    Write-Host "No BOM found"
}
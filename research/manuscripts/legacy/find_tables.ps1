$lines = Get-Content 'CAMPUSOS_FINAL_RESEARCH_PAPER.md'
$inTable = $false
$start = 0
for ($i = 0; $i -lt $lines.Count; $i++) {
    if ($lines[$i] -match '^\|') {
        if (-not $inTable) {
            $inTable = $true
            $start = $i + 1
        }
    } else {
        if ($inTable) {
            $inTable = $false
            $header = $lines[$start-1]
            $caption = "Unknown"
            for ($k = $start - 2; $k -ge [math]::Max(0, $start - 6); $k--) {
                if ($lines[$k] -match 'Table') {
                    $caption = $lines[$k]
                    break
                }
            }
            Write-Host "Table lines $start-$i | Caption: '$caption' | Header: '$($header.Substring(0, [math]::Min(50, $header.Length)))'"
        }
    }
}

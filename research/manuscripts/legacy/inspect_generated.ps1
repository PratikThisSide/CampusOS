$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $doc = $word.Documents.Open((Resolve-Path ".\CAMPUSOS_FINAL_RESEARCH_PAPER.docx").Path)
    Write-Host "Paragraphs count: $($doc.Paragraphs.Count)"
    Write-Host "Tables count: $($doc.Tables.Count)"
    Write-Host "InlineShapes count: $($doc.InlineShapes.Count)"
    Write-Host "Words in story: $($doc.Range().ComputeStatistics(0))"
    for ($i = 1; $i -le [math]::Min(25, $doc.Paragraphs.Count); $i++) {
        $t = $doc.Paragraphs.Item($i).Range.Text.Trim()
        Write-Host "[$i]: $(if ($t.Length -gt 70) { $t.Substring(0, 70) + '...' } else { $t })"
    }
    $doc.Close([ref]0)
} finally {
    $word.Quit()
}

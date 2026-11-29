$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $doc = $word.Documents.Add()
    $p = $doc.Paragraphs.Add()
    $p.Range.Font.Size = [float]22
    Write-Host "Font size set successfully: $($p.Range.Font.Size)"
    $p.Range.Font.Size = [float]10.5
    Write-Host "Font size set successfully: $($p.Range.Font.Size)"
    $doc.Close(0)
} finally {
    $word.Quit()
}

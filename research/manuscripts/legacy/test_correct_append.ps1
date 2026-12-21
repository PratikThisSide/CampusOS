$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $doc = $word.Documents.Add()
    for ($i = 1; $i -le 5; $i++) {
        $range = $doc.Content
        $range.Collapse(0) # wdCollapseEnd = 0
        $range.InsertAfter("This is paragraph number $i`n")
        $p = $doc.Paragraphs.Last
        $p.Range.Font.Name = "Times New Roman"
        $p.Range.Font.Size = 10
    }
    Write-Host "Paragraphs Count: $($doc.Paragraphs.Count)"
    for ($i = 1; $i -le $doc.Paragraphs.Count; $i++) {
        Write-Host "[$i]: $($doc.Paragraphs.Item($i).Range.Text.Trim())"
    }
    $doc.Close(0)
} finally {
    $word.Quit()
}

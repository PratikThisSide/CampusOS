$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $doc = $word.Documents.Add()
    for ($i = 1; $i -le 5; $i++) {
        $endRange = $doc.Range($doc.Content.End - 1, $doc.Content.End - 1)
        $p = $doc.Paragraphs.Add($endRange)
        $p.Range.Text = "This is paragraph number $i"
    }
    for ($i = 1; $i -le $doc.Paragraphs.Count; $i++) {
        Write-Host "[$i]: $($doc.Paragraphs.Item($i).Range.Text.Trim())"
    }
    $doc.Close(0)
} finally {
    $word.Quit()
}

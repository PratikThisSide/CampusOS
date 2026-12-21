$path = (Get-Item "../../../archive/templates/305826.docx").FullName
$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $doc = $word.Documents.Open($path)
    Write-Host "=== DETAILED PARAGRAPHS 1 to 12 ==="
    for ($i = 1; $i -le 12; $i++) {
        $p = $doc.Paragraphs.Item($i)
        Write-Host "[$i] Style='$($p.Style.NameLocal)' Alignment=$($p.Alignment) SpaceBefore=$($p.SpaceBefore) SpaceAfter=$($p.SpaceAfter) LineSpacing=$($p.LineSpacing) LineSpacingRule=$($p.LineSpacingRule)"
        Write-Host "     Text: '$($p.Range.Text.Trim())'"
    }

    Write-Host "`n=== HEADERS AND FOOTERS ==="
    foreach ($sec in $doc.Sections) {
        $hdr = $sec.Headers.Item(1).Range.Text.Trim()
        $ftr = $sec.Footers.Item(1).Range.Text.Trim()
        Write-Host "Header: '$hdr'"
        Write-Host "Footer: '$ftr'"
    }

    Write-Host "`n=== TABLE 1 DETAILS ==="
    if ($doc.Tables.Count -gt 0) {
        $tbl = $doc.Tables.Item(1)
        Write-Host "Rows: $($tbl.Rows.Count), Cols: $($tbl.Columns.Count)"
        $cell1 = $tbl.Cell(1,1).Range.Text.Trim()
        Write-Host "Cell (1,1): '$cell1'"
        $cellFont = $tbl.Cell(1,1).Range.Font
        Write-Host "Cell Font: $($cellFont.Name) $($cellFont.Size)pt Bold=$($cellFont.Bold)"
    }

    Write-Host "`n=== LAST 20 PARAGRAPHS (REFERENCES / CONCLUSION) ==="
    $total = $doc.Paragraphs.Count
    for ($i = [math]::Max(1, $total - 20); $i -le $total; $i++) {
        $p = $doc.Paragraphs.Item($i)
        $t = $p.Range.Text.Trim()
        if ($t.Length -gt 0) {
            Write-Host "[$i] Style='$($p.Style.NameLocal)' Align=$($p.Alignment) Text='$t'"
        }
    }
    $doc.Close([ref]0)
} finally {
    $word.Quit()
}

$path = (Get-Item "../../../archive/templates/305826.docx").FullName
Write-Host "Opening: $path"
$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $doc = $word.Documents.Open($path)
    Write-Host "Sections: $($doc.Sections.Count)"
    for ($s = 1; $s -le $doc.Sections.Count; $s++) {
        $ps = $doc.Sections.Item($s).PageSetup
        Write-Host "Section $s : Width=$($ps.PageWidth) Height=$($ps.PageHeight) Top=$($ps.TopMargin) Bottom=$($ps.BottomMargin) Left=$($ps.LeftMargin) Right=$($ps.RightMargin) Cols=$($ps.TextColumns.Count)"
        if ($ps.TextColumns.Count -gt 1) {
            Write-Host "  Col Spacing=$($ps.TextColumns.Spacing) Width=$($ps.TextColumns.Width)"
        }
    }
    Write-Host "Paragraphs count: $($doc.Paragraphs.Count)"
    for ($i = 1; $i -le [math]::Min(50, $doc.Paragraphs.Count); $i++) {
        $p = $doc.Paragraphs.Item($i)
        $t = $p.Range.Text.Trim()
        if ($t.Length -gt 0) {
            $f = $p.Range.Font
            $textSample = if ($t.Length -gt 90) { $t.Substring(0, 90) + '...' } else { $t }
            Write-Host "[$i] Style='$($p.Style.NameLocal)' Font=$($f.Name) Size=$($f.Size)pt Bold=$($f.Bold) Italic=$($f.Italic) Align=$($p.Alignment)"
            Write-Host "     Text='$textSample'"
        }
    }
    Write-Host "`n=== TABLES COUNT: $($doc.Tables.Count) ==="
    if ($doc.Tables.Count -gt 0) {
        $tbl = $doc.Tables.Item(1)
        Write-Host "Table 1: Rows=$($tbl.Rows.Count), Columns=$($tbl.Columns.Count)"
    }
    $doc.Close([ref]0)
} catch {
    Write-Host "Error: $_"
} finally {
    $word.Quit()
}

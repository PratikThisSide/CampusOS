$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $doc = $word.Documents.Add()
    $p = $doc.Paragraphs.Add()
    $p.Range.Text = "Testing professional table-based equation formatting:"
    
    $range = $doc.Paragraphs.Add().Range
    $tbl = $doc.Tables.Add($range, 1, 2)
    $tbl.Borders.Enable = $false
    $tbl.Columns.Item(1).Width = 425
    $tbl.Columns.Item(2).Width = 50
    $tbl.Cell(1,1).Range.ParagraphFormat.Alignment = 1
    $tbl.Cell(1,2).Range.ParagraphFormat.Alignment = 2
    $tbl.Cell(1,1).Range.Font.Name = "Times New Roman"
    $tbl.Cell(1,1).Range.Font.Size = 10.5
    $tbl.Cell(1,2).Range.Font.Name = "Times New Roman"
    $tbl.Cell(1,2).Range.Font.Size = 10
    $tbl.Cell(1,1).Range.Text = "M = max(0, ⌊ (P - R · C) / R ⌋)"
    $tbl.Cell(1,2).Range.Text = "(4)"

    $pdfPath = (Resolve-Path ".").Path + "\test_eq_table.pdf"
    $doc.SaveAs([ref]$pdfPath, [ref]17)
    Write-Host "PDF exported to: $pdfPath"
    $doc.Close([ref]0)
} catch {
    Write-Host "Error: $_"
} finally {
    $word.Quit()
}

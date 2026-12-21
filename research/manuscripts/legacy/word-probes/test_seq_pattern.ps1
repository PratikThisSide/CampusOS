$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $doc = $word.Documents.Add()
    
    # Title
    $r = $doc.Content; $r.Collapse(0); $r.InsertAfter("Document Title`n")
    $p = $doc.Paragraphs.Item($doc.Paragraphs.Count - 1)
    $p.Range.Font.Name = "Times New Roman"; $p.Range.Font.Size = 22; $p.Range.Font.Bold = $true; $p.Alignment = 1

    # Paragraph 1
    $r = $doc.Content; $r.Collapse(0); $r.InsertAfter("This is paragraph 1 with introductory content.`n")
    $p = $doc.Paragraphs.Item($doc.Paragraphs.Count - 1)
    $p.Range.Font.Name = "Times New Roman"; $p.Range.Font.Size = 10; $p.Alignment = 3

    # Table
    $r = $doc.Content; $r.Collapse(0)
    $tbl = $doc.Tables.Add($r, 2, 2)
    $tbl.Cell(1,1).Range.Text = "H1"; $tbl.Cell(1,2).Range.Text = "H2"
    $tbl.Cell(2,1).Range.Text = "D1"; $tbl.Cell(2,2).Range.Text = "D2"
    
    # Paragraph 2
    $r = $doc.Content; $r.Collapse(0); $r.InsertAfter("This is paragraph 2 following the table.`n")
    $p = $doc.Paragraphs.Item($doc.Paragraphs.Count - 1)
    $p.Range.Font.Name = "Times New Roman"; $p.Range.Font.Size = 10; $p.Alignment = 3

    # Figure
    $r = $doc.Content; $r.Collapse(0)
    $figPath = (Resolve-Path "$PSScriptRoot\..\..\..\figures\fig1_dual_plane_architecture.svg").Path
    $shape = $r.InlineShapes.AddPicture($figPath)
    $shape.Width = 460; $shape.Height = 250
    $r = $doc.Content; $r.Collapse(0); $r.InsertAfter("`nFigure 1: Dual-Plane Architecture Caption.`n")
    $p = $doc.Paragraphs.Item($doc.Paragraphs.Count - 1)
    $p.Range.Font.Name = "Times New Roman"; $p.Range.Font.Size = 9.5; $p.Range.Font.Bold = $true; $p.Alignment = 1

    # Paragraph 3
    $r = $doc.Content; $r.Collapse(0); $r.InsertAfter("This is paragraph 3 after the figure.`n")
    $p = $doc.Paragraphs.Item($doc.Paragraphs.Count - 1)
    $p.Range.Font.Name = "Times New Roman"; $p.Range.Font.Size = 10; $p.Alignment = 3

    Write-Host "Total Paragraphs: $($doc.Paragraphs.Count)"
    for ($i = 1; $i -le $doc.Paragraphs.Count; $i++) {
        $t = $doc.Paragraphs.Item($i).Range.Text.Trim()
        Write-Host "[$i]: $t"
    }
    $doc.Close(0)
} finally {
    $word.Quit()
}

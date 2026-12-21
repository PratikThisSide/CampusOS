$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $doc = $word.Documents.Add()
    $p = $doc.Paragraphs.Add()
    $p.Range.Font.Name = "Times New Roman"
    $p.Range.Font.Size = 10
    $p.Range.Text = "Standard paragraph with inline math: CGPA is computed as sum of quality points."
    
    # Equation 4
    $p2 = $doc.Paragraphs.Add()
    $p2.Range.Font.Name = "Times New Roman"
    $p2.Range.Font.Size = 10.5
    $p2.Alignment = 1 # Center
    $p2.Range.Text = "M = max(0, ⌊ (P - R · C) / R ⌋)                                                                (4)"
    
    # Equation 5
    $p3 = $doc.Paragraphs.Add()
    $p3.Range.Font.Name = "Times New Roman"
    $p3.Range.Font.Size = 10.5
    $p3.Alignment = 1 # Center
    $p3.Range.Text = "N = max(0, ⌈ (R · C - P) / (1 - R) ⌉)                                                        (5)"

    $pdfPath = (Resolve-Path ".").Path + "\test_math.pdf"
    $doc.SaveAs([ref]$pdfPath, [ref]17)
    Write-Host "PDF exported to: $pdfPath"
    $doc.Close([ref]0)
} catch {
    Write-Host "Error: $_"
} finally {
    $word.Quit()
}

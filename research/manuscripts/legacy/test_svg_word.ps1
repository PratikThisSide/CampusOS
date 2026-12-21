$svgContent = @"
<svg xmlns="http://www.w3.org/2000/svg" width="600" height="200" viewBox="0 0 600 200">
  <rect width="600" height="200" fill="#f8f9fa" stroke="#333333" stroke-width="2" rx="10"/>
  <text x="300" y="50" font-family="Times New Roman" font-size="20" font-weight="bold" text-anchor="middle" fill="#003366">TEST SVG RENDERING IN WORD</text>
  <rect x="50" y="80" width="220" height="80" fill="#e6f2ff" stroke="#0066cc" stroke-width="1.5" rx="5"/>
  <text x="160" y="125" font-family="Times New Roman" font-size="14" text-anchor="middle" fill="#002244">Deterministic Core Plane</text>
  <rect x="330" y="80" width="220" height="80" fill="#fff0e6" stroke="#cc5500" stroke-width="1.5" rx="5"/>
  <text x="440" y="125" font-family="Times New Roman" font-size="14" text-anchor="middle" fill="#442200">Advisory Intelligence Plane</text>
  <line x1="270" y1="120" x2="330" y2="120" stroke="#cc0000" stroke-width="2" stroke-dasharray="5,5"/>
</svg>
"@
$svgContent | Set-Content "test_fig.svg"

$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $doc = $word.Documents.Add()
    $p = $doc.Paragraphs.Add()
    $p.Range.Text = "Testing SVG insertion:"
    $shape = $doc.InlineShapes.AddPicture((Resolve-Path "test_fig.svg").Path)
    Write-Host "Shape added: Width=$($shape.Width), Height=$($shape.Height)"
    $pdfPath = (Resolve-Path ".").Path + "\test_svg.pdf"
    $doc.SaveAs([ref]$pdfPath, [ref]17)
    Write-Host "PDF exported to: $pdfPath"
    $doc.Close([ref]0)
} catch {
    Write-Host "Error: $_"
} finally {
    $word.Quit()
}

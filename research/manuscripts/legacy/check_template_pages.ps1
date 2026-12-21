$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $doc = $word.Documents.Open((Resolve-Path "../../../archive/templates/305826.docx").Path)
    $pages = $doc.ComputeStatistics(2) # wdStatisticPages = 2
    Write-Host "../../../archive/templates/305826.docx Total Pages: $pages"
    $doc.Close([ref]0)
} finally {
    $word.Quit()
}

$word = New-Object -ComObject Word.Application
$word.Visible = $false
$doc = $word.Documents.Add(".\CAMPUSOS_FINAL_RESEARCH_PAPER.docx")
$selection = $word.Selection
$selection.WholeStory()
$selection.Delete()

$lines = Get-Content ".\paper.txt"
foreach ($line in $lines) {
    if ($line.StartsWith("[IMAGE: ")) {
        $imgPath = $line.Replace("[IMAGE: ", "").Replace("]", "")
        $imgPath = ".\" + $imgPath
        $imgPath = $imgPath.Replace("/", "\")
        if (Test-Path $imgPath) {
            $selection.InlineShapes.AddPicture($imgPath, $false, $true) | Out-Null
            $selection.TypeParagraph()
        }
    } else {
        $selection.TypeText($line)
        $selection.TypeParagraph()
    }
}
$doc.SaveAs(".\CAMPUSOS_FINAL.docx", 16)
$doc.ExportAsFixedFormat(".\CAMPUSOS_FINAL.pdf", 17)
$doc.Close(0)
$word.Quit()

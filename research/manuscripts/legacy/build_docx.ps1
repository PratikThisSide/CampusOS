param (
    [string]$inputFile = "paper.txt",
    [string]$templateFile = "../../../archive/templates/305826.docx",
    [string]$outputDocx = "CAMPUSOS_FINAL.docx",
    [string]$outputPdf = "CAMPUSOS_FINAL.pdf"
)

$inputPath = Join-Path (Resolve-Path ".").Path $inputFile
$templatePath = Join-Path (Resolve-Path ".").Path $templateFile
$docxPath = Join-Path (Resolve-Path ".").Path $outputDocx
$pdfPath = Join-Path (Resolve-Path ".").Path $outputPdf

Write-Host "Input: $inputPath"
Write-Host "Docx: $docxPath"

$word = New-Object -ComObject Word.Application
$word.Visible = $true
$word.DisplayAlerts = 0

try {
    Write-Host "Opening template..."
    $doc = $word.Documents.Open($templatePath)
    $selection = $word.Selection

    $doc.Content.Select()
    $selection.Delete() | Out-Null
    $selection.Font.Name = "Times New Roman"
    $selection.Font.Size = 10

    $lines = Get-Content $inputPath
    $inTable = $false
    $tableData = @()
    $tableTitle = ""

    Write-Host "Writing lines..."
    foreach ($line in $lines) {
        if ($line.Trim() -eq "") {
            $selection.TypeParagraph()
            continue
        }

        if ($line -match "^\[TABLE_START: (.*)\]$") {
            $inTable = $true
            $tableTitle = $matches[1]
            $tableData = @()
            continue
        }
        if ($line -match "^\[TABLE_END\]$") {
            $inTable = $false
            if ($tableData.Count -gt 0) {
                $selection.Font.Bold = $true
                $selection.TypeText($tableTitle)
                $selection.Font.Bold = $false
                $selection.TypeParagraph()

                $rows = $tableData.Count
                $cols = ($tableData[0] -split "\|").Count - 2
                
                $table = $doc.Tables.Add($selection.Range, $rows, $cols)
                $table.Borders.Enable = 1
                
                for ($r = 0; $r -lt $rows; $r++) {
                    $cells = ($tableData[$r] -split "\|")
                    for ($c = 1; $c -le $cols; $c++) {
                        $table.Cell($r+1, $c).Range.Text = $cells[$c].Trim()
                    }
                }
                
                $selection.EndKey(6) | Out-Null
                $selection.TypeParagraph()
            }
            continue
        }

        if ($inTable) {
            if ($line -match "^\|---") { continue }
            $tableData += $line
            continue
        }

        if ($line -match "^# (.*)$") {
            $selection.Style = -2
            $selection.TypeText($matches[1])
            $selection.TypeParagraph()
            $selection.Style = -1
            $selection.Font.Name = "Times New Roman"
            $selection.Font.Size = 10
            continue
        }

        if ($line -match "^## (.*)$") {
            $selection.Style = -3
            $selection.TypeText($matches[1])
            $selection.TypeParagraph()
            $selection.Style = -1
            $selection.Font.Name = "Times New Roman"
            $selection.Font.Size = 10
            continue
        }

        if ($line -match "^\[IMAGE: (.*)\]$") {
            $imgPath = Join-Path (Resolve-Path ".").Path $matches[1]
            if (Test-Path $imgPath) {
                $selection.TypeParagraph()
                $shape = $selection.InlineShapes.AddPicture($imgPath, $false, $true)
                $shape.Width = 400
                $selection.TypeParagraph()
            } else {
                $selection.TypeText("[IMAGE NOT FOUND: $($matches[1])]")
                $selection.TypeParagraph()
            }
            continue
        }

        $selection.TypeText($line)
        $selection.TypeParagraph()
    }

    Write-Host "Saving docx..."
    $doc.SaveAs2($docxPath, 16)
    Write-Host "Saving pdf..."
    $doc.ExportAsFixedFormat($pdfPath, 17)
    Write-Host "Success"
} catch {
    Write-Host "Error: $($_.Exception.Message)"
} finally {
    if ($doc) { $doc.Close(0) }
    $word.Quit()
}

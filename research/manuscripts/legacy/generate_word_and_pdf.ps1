$ErrorActionPreference = "Stop"

Write-Host "=== STARTING CAMPUSOS DOCUMENT TYPESETTING (SEQUENTIAL APPEND) ==="

$jsonPath = (Resolve-Path ".\manuscript_model.json").Path
$model = Get-Content $jsonPath -Raw | ConvertFrom-Json

$outputPathDocx = (Resolve-Path ".").Path + "\CAMPUSOS_FINAL_RESEARCH_PAPER_CORRECTED.docx"
$outputPathPdf = (Resolve-Path ".").Path + "\CAMPUSOS_FINAL_RESEARCH_PAPER_CORRECTED.pdf"
$artifactDir = "C:\Users\prati\.gemini\antigravity\brain\949b3c86-9d9d-4c0e-acd3-b42aef1b2317"

Write-Host "Output DOCX: $outputPathDocx"
Write-Host "Output PDF:  $outputPathPdf"

$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0 # wdAlertsNone

try {
    $doc = $word.Documents.Add()
    
    # Page Setup matching ../../../archive/templates/305826.docx (Letter size, 60.0 pt margins, single column)
    $sec = $doc.Sections.Item(1)
    $ps = $sec.PageSetup
    $ps.PageWidth = 612    # 8.5 in (Letter)
    $ps.PageHeight = 792   # 11.0 in
    $ps.TopMargin = 60.0   # ~0.95 in
    $ps.BottomMargin = 60.0
    $ps.LeftMargin = 60.0
    $ps.RightMargin = 60.0
    $ps.TextColumns.SetCount(1)

    # Footers: Page Numbering
    $ftr = $sec.Footers.Item(1) # wdHeaderFooterPrimary
    $ftr.PageNumbers.Add([ref]1, [ref]$true) # wdAlignPageNumberCenter
    $ftr.Range.Font.Name = "Times New Roman"
    $ftr.Range.Font.Size = 9

    # Core Helper to Append and Format a Paragraph
    function Append-Para($text, $fontSize, $bold, $italic, $align, $spBefore, $spAfter, $lineSp, $keepNext, $leftInd, $firstLineInd) {
        $r = $doc.Content
        $r.Collapse(0) # wdCollapseEnd
        $r.InsertAfter("$text`n")
        
        $p = $doc.Paragraphs.Item($doc.Paragraphs.Count - 1)
        $p.Range.Font.Name = "Times New Roman"
        $p.Range.Font.Size = [float]$fontSize
        $p.Range.Font.Bold = $bold
        $p.Range.Font.Italic = $italic
        $p.Alignment = $align
        $p.SpaceBefore = [float]$spBefore
        $p.SpaceAfter = [float]$spAfter
        $p.LineSpacing = [float]$lineSp
        $p.KeepWithNext = $keepNext
        if ($leftInd -gt 0) {
            $p.LeftIndent = [float]$leftInd
            $p.FirstLineIndent = [float]$firstLineInd
        }
        return $p
    }

    # Header elements
    Write-Host "Rendering Title and Authors..."
    Append-Para $model.metadata.title 22 $true $false 1 0 12 24 $true 0 0 | Out-Null
    Append-Para $model.metadata.authors 10.5 $true $false 1 0 4 14 $true 0 0 | Out-Null
    foreach ($aff in $model.metadata.affiliations) {
        Append-Para $aff 9 $false $false 1 0 2 12 $true 0 0 | Out-Null
    }
    Append-Para $model.metadata.emails 9.5 $false $false 1 0 14 13 $false 0 0 | Out-Null

    # Blocks loop
    $total = $model.blocks.Count
    Write-Host "Processing $total structured blocks..."

    for ($i = 0; $i -lt $total; $i++) {
        $b = $model.blocks[$i]

        switch ($b.type) {
            "heading_abstract" {
                Append-Para "Abstract" 10 $true $false 3 10 2 14 $true 0 0 | Out-Null
            }
            "index_terms" {
                $p = Append-Para "$($b.label) $($b.text)" 10 $false $false 3 0 14 14.5 $false 0 0
                $rng = $p.Range
                $find = $rng.Find
                $find.Text = $b.label
                $find.Execute()
                if ($find.Found) {
                    $rng.Font.Bold = $true
                }
            }
            "heading_1" {
                Append-Para ($b.text.ToUpper()) 10 $true $false 3 14 3 14 $true 0 0 | Out-Null
            }
            "heading_2" {
                Append-Para $b.text 10 $true $true 3 9 2 13 $true 0 0 | Out-Null
            }
            "heading_3" {
                Append-Para $b.text 10 $false $true 3 6 2 13 $true 0 0 | Out-Null
            }
            "paragraph" {
                Append-Para $b.text 10 $false $false 3 0 2.0 13.0 $false 0 0 | Out-Null
            }
            "equation" {
                $r = $doc.Content
                $r.Collapse(0)
                $tbl = $doc.Tables.Add($r, 1, 2)
                $tbl.Borders.Enable = $false
                $tbl.Columns.Item(1).Width = 425
                $tbl.Columns.Item(2).Width = 50
                $tbl.Cell(1,1).Range.ParagraphFormat.Alignment = 1 # Center
                $tbl.Cell(1,2).Range.ParagraphFormat.Alignment = 2 # Right
                $tbl.Cell(1,1).Range.Font.Name = "Times New Roman"
                $tbl.Cell(1,1).Range.Font.Size = [float]10
                $tbl.Cell(1,2).Range.Font.Name = "Times New Roman"
                $tbl.Cell(1,2).Range.Font.Size = [float]9.5
                $tbl.Cell(1,1).Range.Text = $b.text
                $tbl.Cell(1,2).Range.Text = $b.tag
                
                $r = $doc.Content
                $r.Collapse(0)
                $r.InsertAfter("`n")
                $p = $doc.Paragraphs.Item($doc.Paragraphs.Count - 1)
                $p.SpaceBefore = [float]0
                $p.SpaceAfter = [float]2
            }
            "figure" {
                $figObj = $model.figures.$($b.id)
                if ($figObj -and (Test-Path $figObj.file)) {
                    Write-Host "Adding Figure: $($b.id)..."
                    $r = $doc.Content
                    $r.Collapse(0)
                    $shape = $r.InlineShapes.AddPicture($figObj.file)
                    if ($shape.Width -gt 0) {
                        $origW = $shape.Width
                        $origH = $shape.Height
                        $shape.Width = [float]280
                        $shape.Height = [float](($origH / $origW) * 280)
                    }
                    $r = $doc.Content
                    $r.Collapse(0)
                    $r.InsertAfter("`n")
                    $p = $doc.Paragraphs.Item($doc.Paragraphs.Count - 1)
                    $p.Alignment = 1 # Center
                    $p.SpaceBefore = [float]8
                    $p.SpaceAfter = [float]2
                    
                    # Caption
                    Append-Para $figObj.caption 9.5 $true $false 1 2 12 13 $false 0 0 | Out-Null
                }
            }
            "table" {
                $tblObj = $model.tables.$($b.id)
                if ($tblObj) {
                    Write-Host "Adding Table: $($b.id)..."
                    # Caption
                    Append-Para $tblObj.caption 9.5 $true $false 3 12 3 13 $true 0 0 | Out-Null
                    
                    # Add Table
                    $rowsCount = $tblObj.rows.Count + 1
                    $colsCount = $tblObj.headers.Count
                    $r = $doc.Content
                    $r.Collapse(0)
                    $tbl = $doc.Tables.Add($r, $rowsCount, $colsCount)
                    $tbl.AutoFitBehavior(2) # wdAutoFitWindow

                    # Headers
                    for ($c = 1; $c -le $colsCount; $c++) {
                        $cell = $tbl.Cell(1, $c)
                        $cell.Range.Font.Name = "Times New Roman"
                        $cell.Range.Font.Size = [float]8.0
                        $cell.Range.Font.Bold = $true
                        $cell.Range.Text = $tblObj.headers[$c - 1]
                        $cell.Shading.BackgroundPatternColor = 15329769 # #EAEAEA
                    }
                    $tbl.Rows.Item(1).HeadingFormat = $true
                    $tbl.Rows.Item(1).AllowBreakAcrossPages = $false

                    # Data rows
                    for ($rowIdx = 1; $rowIdx -le $tblObj.rows.Count; $rowIdx++) {
                        $rowObj = $tblObj.rows[$rowIdx - 1]
                        for ($c = 1; $c -le [math]::Min($colsCount, $rowObj.Count); $c++) {
                            $cell = $tbl.Cell($rowIdx + 1, $c)
                            $cell.Range.Font.Name = "Times New Roman"
                            $cell.Range.Font.Size = [float]7.5
                            $cell.Range.Font.Bold = $false
                            $cell.Range.Text = $rowObj[$c - 1]
                        }
                    }

                    # Booktabs style borders
                    $tbl.Borders.Enable = $false
                    $tbl.Borders.Item(-1).LineStyle = 1 # Top border
                    $tbl.Borders.Item(-1).LineWidth = 8 # 1.0 pt
                    $tbl.Borders.Item(-3).LineStyle = 1 # Bottom border
                    $tbl.Borders.Item(-3).LineWidth = 8 # 1.0 pt
                    $tbl.Rows.Item(1).Borders.Item(-3).LineStyle = 1 # Header underline
                    $tbl.Rows.Item(1).Borders.Item(-3).LineWidth = 6 # 0.75 pt
                    $tbl.Borders.Item(-5).LineStyle = 1 # Inside horizontal
                    $tbl.Borders.Item(-5).LineWidth = 2 # 0.25 pt
                    $tbl.Borders.Item(-5).Color = 12632256 # Light gray

                    $r = $doc.Content
                    $r.Collapse(0)
                    $r.InsertAfter("`n")
                    $p = $doc.Paragraphs.Item($doc.Paragraphs.Count - 1)
                    $p.SpaceBefore = [float]0
                    $p.SpaceAfter = [float]4
                }
            }
            "custom_figure" { Write-Host "Adding Custom Figure: $($b.path)..."; $figPath = Join-Path (Resolve-Path ".").Path $b.path; if (Test-Path $figPath) { $r = $doc.Content; $r.Collapse(0); $shape = $r.InlineShapes.AddPicture($figPath, $false, $true); $shape.Width = 280; $r.InsertAfter("`n"); } } "custom_table" {
                Write-Host "Adding Custom Table: $($b.caption)..."
                Append-Para $b.caption 9.5 $true $false 3 12 3 13 $true 0 0 | Out-Null
                
                $rowsCount = $b.rows.Count + 1
                $colsCount = $b.headers.Count
                $r = $doc.Content
                $r.Collapse(0)
                $tbl = $doc.Tables.Add($r, $rowsCount, $colsCount)
                $tbl.AutoFitBehavior(2)

                for ($c = 1; $c -le $colsCount; $c++) {
                    $cell = $tbl.Cell(1, $c)
                    $cell.Range.Font.Name = "Times New Roman"
                    $cell.Range.Font.Size = [float]8.0
                    $cell.Range.Font.Bold = $true
                    $cell.Range.Text = $b.headers[$c - 1]
                    $cell.Shading.BackgroundPatternColor = 15329769
                }
                $tbl.Rows.Item(1).HeadingFormat = $true
                $tbl.Rows.Item(1).AllowBreakAcrossPages = $false

                for ($rowIdx = 1; $rowIdx -le $b.rows.Count; $rowIdx++) {
                    $rowObj = $b.rows[$rowIdx - 1]
                    for ($c = 1; $c -le [math]::Min($colsCount, $rowObj.Count); $c++) {
                        $cell = $tbl.Cell($rowIdx + 1, $c)
                        $cell.Range.Font.Name = "Times New Roman"
                        $cell.Range.Font.Size = [float]7.5
                        $cell.Range.Text = $rowObj[$c - 1]
                    }
                }

                $tbl.Borders.Enable = $false
                $tbl.Borders.Item(-1).LineStyle = 1; $tbl.Borders.Item(-1).LineWidth = 8
                $tbl.Borders.Item(-3).LineStyle = 1; $tbl.Borders.Item(-3).LineWidth = 8
                $tbl.Rows.Item(1).Borders.Item(-3).LineStyle = 1; $tbl.Rows.Item(1).Borders.Item(-3).LineWidth = 6
                $tbl.Borders.Item(-5).LineStyle = 1; $tbl.Borders.Item(-5).LineWidth = 2; $tbl.Borders.Item(-5).Color = 12632256

                $r = $doc.Content
                $r.Collapse(0)
                $r.InsertAfter("`n")
                $p = $doc.Paragraphs.Item($doc.Paragraphs.Count - 1)
                $p.SpaceBefore = [float]0
                $p.SpaceAfter = [float]4
            }
            "heading_references" {
                Append-Para "REFERENCES" 10 $true $false 3 16 4 14 $true 0 0 | Out-Null
            }
            "reference_item" {
                Append-Para $b.text 9.5 $false $false 3 0 3 13.5 $false 18 -18 | Out-Null
            }
        }
    }

    # Save DOCX
    Write-Host "Saving DOCX to: $outputPathDocx..."
    $doc.SaveAs([ref]$outputPathDocx, [ref]16) # wdFormatDocumentDefault
    Write-Host "DOCX saved successfully!"

    # Export PDF
    Write-Host "Exporting PDF to: $outputPathPdf..."
    $doc.SaveAs([ref]$outputPathPdf, [ref]17) # wdFormatPDF
    Write-Host "PDF exported successfully!"

    # Compute Statistics
    $pages = $doc.ComputeStatistics(2) # wdStatisticPages
    $words = $doc.ComputeStatistics(0) # wdStatisticWords
    Write-Host "=== FINAL DOCUMENT STATISTICS ==="
    Write-Host "Total Pages: $pages"
    Write-Host "Total Words: $words"

    $doc.Close([ref]0)

    # Copy to artifact directory and mirrors
    if (Test-Path $artifactDir) {
        Copy-Item $outputPathDocx (Join-Path $artifactDir "CAMPUSOS_FINAL_RESEARCH_PAPER_CORRECTED.docx") -Force
        Copy-Item $outputPathPdf (Join-Path $artifactDir "CAMPUSOS_FINAL_RESEARCH_PAPER_CORRECTED.pdf") -Force
        Write-Host "Copied corrected files to artifact directory: $artifactDir"
    }
    Copy-Item $outputPathDocx (Join-Path (Resolve-Path ".").Path "CAMPUSOS_FINAL_RESEARCH_PAPER.docx") -Force
    Copy-Item $outputPathPdf (Join-Path (Resolve-Path ".").Path "CAMPUSOS_FINAL_RESEARCH_PAPER.pdf") -Force
} catch {
    Write-Host "ERROR: $_"
    throw $_
} finally {
    $word.Quit()
}

Write-Host "=== SCRIPT FINISHED ==="

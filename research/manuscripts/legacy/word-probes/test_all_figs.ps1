$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $doc = $word.Documents.Add()
    for ($i = 1; $i -le 7; $i++) {
        $name = switch ($i) {
            1 { "fig1_dual_plane_architecture.svg" }
            2 { "fig2_component_architecture.svg" }
            3 { "fig3_security_anti_idor.svg" }
            4 { "fig4_risk_scoring_model.svg" }
            5 { "fig5_intervention_fsm.svg" }
            6 { "fig6_sobol_sensitivity.svg" }
            7 { "fig7_latency_distributions.svg" }
        }
        $svgPath = (Resolve-Path "$PSScriptRoot\..\..\..\figures\$name").Path
        $p = $doc.Paragraphs.Add()
        $p.Range.Text = "Figure $i Test:"
        $shape = $doc.InlineShapes.AddPicture($svgPath)
        Write-Host "Fig $i ($name) inserted: Width=$($shape.Width), Height=$($shape.Height)"
    }
    $pdfPath = (Resolve-Path ".").Path + "\test_all_figs.pdf"
    $doc.SaveAs([ref]$pdfPath, [ref]17)
    Write-Host "PDF exported to: $pdfPath"
    $doc.Close([ref]0)
} catch {
    Write-Host "Error: $_"
} finally {
    $word.Quit()
}

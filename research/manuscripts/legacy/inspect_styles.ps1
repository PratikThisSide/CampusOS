$path = (Get-Item "../../../archive/templates/305826.docx").FullName
$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $doc = $word.Documents.Open($path)
    Write-Host "Styles in ../../../archive/templates/305826.docx:"
    foreach ($st in $doc.Styles) {
        if ($st.InUse) {
            Write-Host "Style: '$($st.NameLocal)' (Type: $($st.Type), Font: $($st.Font.Name), Size: $($st.Font.Size))"
        }
    }
    $doc.Close([ref]0)
} finally {
    $word.Quit()
}

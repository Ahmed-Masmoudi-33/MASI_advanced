#Requires -Version 5.1
# Supprime uniquement les anciens fichiers CSR fournis dans la version de depart.
# Verifie le contenu avant de supprimer quoi que ce soit ; aucune suppression recursive.
$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
foreach ($required in @("pom.xml", "compose.yaml", "frontend/src/main.jsx", "src/main/resources/static/js/react-app.js")) {
    if (-not (Test-Path -LiteralPath (Join-Path $Root $required) -PathType Leaf)) {
        throw "Projet React incomplet : $required. Extrayez d'abord le ZIP de mise a jour a la racine du projet."
    }
}
$legacy = @{
    "src/main/resources/static/js/api.js" = "958DB337FF7A1AFF8BCD7C9D2033136FE44C859BBA2CE2340C78F8AA65C583D6"
    "src/main/resources/static/js/csr.js" = "6193A2527798AEC609F7AB84C0BDA085425D956B90AD72D42DC18449B1B3BFE2"
    "src/main/resources/static/js/admin-entreprises.js" = "C72F2DEE466823763FB02721475DBA70350E1CFA743CE39E4D1847B82A949518"
    "src/main/resources/static/js/admin-personnes.js" = "E260D66DB76D57B1C95AD6A102DD49CBE12D36A6B24F4C403CDC6310697F75D8"
    "src/main/resources/static/js/admin-stages.js" = "13EE376CFB26B78ADCF912CF881AE3BD4492E970611A5E0AF28A7F88C4231C27"
    "src/main/resources/static/js/enseignant-suivi.js" = "1994D60EDA4C7FDA2F98854352FC4B69B230CDEAB0AB91500CD6509FF52A48F5"
    "src/main/resources/static/js/etudiant-espace.js" = "486A3BE04E50F5F1B3A106282EAA9C959C31246D39218B8E559E818DA313249E"
    "tests/csr/browser.test.cjs" = "3C2B96DFDC3D8FA271A46A5D6E295862F724C6FD79FBC130A75C9EFF8BEE20EB"
    "tests/csr/dom.test.cjs" = "801F8C57048DF39B23F660987931CA85085FFC2321F6A3623154639C814E2C9A"
    "tests/csr/package.json" = "E0E8686010CBED5D0D5841F81D015EF4F2810252F35CFFED0764A0D468C28871"
}
$sha = [System.Security.Cryptography.SHA256]::Create()
try {
    $pending = @()
    foreach ($name in $legacy.Keys) {
        $file = Join-Path $Root $name
        if (-not (Test-Path -LiteralPath $file -PathType Leaf)) { continue }
        $text = [System.IO.File]::ReadAllText($file, [System.Text.Encoding]::UTF8).Replace("`r`n", "`n")
        $hash = ([System.BitConverter]::ToString($sha.ComputeHash([System.Text.Encoding]::UTF8.GetBytes($text)))).Replace("-", "")
        if ($hash -ne $legacy[$name]) {
            throw "Le fichier $name differe de la version de depart. Aucun fichier supprime. Verifiez et sauvegardez ce fichier avant de le retirer manuellement."
        }
        $pending += $file
    }
    foreach ($file in $pending) { Remove-Item -LiteralPath $file }
    Write-Host "Nettoyage termine : $($pending.Count) ancien(s) fichier(s) CSR retire(s)."
} finally { $sha.Dispose() }

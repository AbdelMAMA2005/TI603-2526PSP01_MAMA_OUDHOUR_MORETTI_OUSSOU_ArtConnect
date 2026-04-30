# Configuration Maven pour ce projet
$mavenPath = "$PSScriptRoot\..\apache-maven-3.9.14-bin\apache-maven-3.9.14\bin"
$env:Path = "$mavenPath;$env:Path"
$env:MAVEN_HOME = "$PSScriptRoot\..\apache-maven-3.9.14-bin\apache-maven-3.9.14"

# Alias pour mvn
New-Alias -Name mvn -Value "$mavenPath\mvn.cmd" -Force -ErrorAction SilentlyContinue

Write-Host "✅ Maven configuré avec succès!" -ForegroundColor Green
Write-Host "Version Maven:" (& "$mavenPath\mvn.cmd" --version | Select-Object -First 1)

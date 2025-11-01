# PowerShell script to set up GitHub repository named "Android"
# This script prepares all files and provides instructions for creating the GitHub repo

Write-Host "===========================================" -ForegroundColor Cyan
Write-Host "GitHub Repository Setup: Android" -ForegroundColor Cyan
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host ""

# Step 1: Stage all files
Write-Host "Step 1: Staging all files..." -ForegroundColor Yellow
git add .
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Error: Failed to stage files" -ForegroundColor Red
    exit 1
}
Write-Host "✅ All files staged successfully" -ForegroundColor Green
Write-Host ""

# Step 2: Check what will be committed
Write-Host "Step 2: Checking changes..." -ForegroundColor Yellow
$status = git status --short
$changeCount = ($status | Measure-Object -Line).Lines
Write-Host "Found $changeCount files to commit" -ForegroundColor Cyan
Write-Host ""

# Step 3: Commit changes
Write-Host "Step 3: Committing changes..." -ForegroundColor Yellow
$commitMessage = "Complete TLS 1.3 + Certificate Pinning Implementation

- TLS 1.3 enforcement
- Certificate pinning with SPKI hashes
- Certificate rotation system
- Comprehensive security audit
- Complete documentation (5-part README)
- CI/CD pipeline with security checks
- Automated testing and validation scripts"

git commit -m $commitMessage
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Error: Failed to commit" -ForegroundColor Red
    exit 1
}
Write-Host "✅ Changes committed successfully" -ForegroundColor Green
Write-Host ""

# Step 4: Check if GitHub CLI is available
Write-Host "Step 4: Checking GitHub CLI availability..." -ForegroundColor Yellow
$ghAvailable = Get-Command gh -ErrorAction SilentlyContinue

if ($ghAvailable) {
    Write-Host "✅ GitHub CLI (gh) is available" -ForegroundColor Green
    Write-Host ""
    Write-Host "Attempting to create GitHub repository..." -ForegroundColor Yellow
    
    # Check if authenticated
    gh auth status 2>&1 | Out-Null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ GitHub CLI is authenticated" -ForegroundColor Green
        Write-Host ""
        
        # Create repository
        Write-Host "Creating repository 'Android' on GitHub..." -ForegroundColor Yellow
        gh repo create Android --public --source=. --remote=new-origin --push 2>&1
        
        if ($LASTEXITCODE -eq 0) {
            Write-Host ""
            Write-Host "===========================================" -ForegroundColor Green
            Write-Host "✅ SUCCESS! Repository created and pushed!" -ForegroundColor Green
            Write-Host "===========================================" -ForegroundColor Green
            Write-Host ""
            Write-Host "Repository URL:" -ForegroundColor Cyan
            gh repo view Android --web 2>&1 | Select-String -Pattern "https://"
            Write-Host ""
            exit 0
        } else {
            Write-Host "⚠️  Failed to create repo with GitHub CLI. Use manual method below." -ForegroundColor Yellow
            Write-Host ""
        }
    } else {
        Write-Host "⚠️  GitHub CLI not authenticated. Use manual method below." -ForegroundColor Yellow
        Write-Host ""
        Write-Host "To authenticate GitHub CLI, run:" -ForegroundColor Cyan
        Write-Host "  gh auth login" -ForegroundColor White
        Write-Host ""
    }
} else {
    Write-Host "⚠️  GitHub CLI (gh) not found. Use manual method below." -ForegroundColor Yellow
    Write-Host ""
}

# Manual instructions
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host "MANUAL SETUP INSTRUCTIONS" -ForegroundColor Cyan
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Since GitHub CLI is not available or not authenticated," -ForegroundColor Yellow
Write-Host "please follow these steps manually:" -ForegroundColor Yellow
Write-Host ""
Write-Host "1. Create the repository on GitHub:" -ForegroundColor White
Write-Host "   - Go to: https://github.com/new" -ForegroundColor Cyan
Write-Host "   - Repository name: Android" -ForegroundColor Cyan
Write-Host "   - Description: TLS 1.3 + Certificate Pinning Implementation for Android" -ForegroundColor Cyan
Write-Host "   - Choose Public or Private" -ForegroundColor Cyan
Write-Host "   - DO NOT initialize with README, .gitignore, or license" -ForegroundColor Yellow
Write-Host "   - Click 'Create repository'" -ForegroundColor Cyan
Write-Host ""
Write-Host "2. After creating the repo, run these commands:" -ForegroundColor White
Write-Host ""
Write-Host "   # Remove old remote (if exists)" -ForegroundColor Gray
Write-Host "   git remote remove origin" -ForegroundColor White
Write-Host ""
Write-Host "   # Add new remote" -ForegroundColor Gray
Write-Host "   git remote add origin https://github.com/Ishan-ByoSync/Android.git" -ForegroundColor White
Write-Host ""
Write-Host "   # Push to GitHub" -ForegroundColor Gray
Write-Host "   git push -u origin master" -ForegroundColor White
Write-Host ""
Write-Host "   OR if your default branch is 'main':" -ForegroundColor Gray
Write-Host "   git branch -M main" -ForegroundColor White
Write-Host "   git push -u origin main" -ForegroundColor White
Write-Host ""
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "✅ All files are staged and committed locally!" -ForegroundColor Green
Write-Host "✅ Ready to push to GitHub!" -ForegroundColor Green
Write-Host ""


# How to Upload Mental Math Audio to GitHub

Here are the step-by-step instructions to upload your project to GitHub.

## Prerequisites
1.  **Git Installed**: Make sure you have Git installed (`git --version` in terminal).
2.  **GitHub Account**: You need an account on [github.com](https://github.com).
3.  **New Repository**: Go to GitHub and create a NEW repository (e.g., named `MentalMathAudio`). **Do not** add a README or .gitignore during creation (we have them local).

## Step-by-Step commands

Open your terminal (PowerShell or Command Prompt) in the project folder:
`C:\Users\Sayed Bin Rahman\.gemini\antigravity\scratch\MentalMathAudio`

Run these commands one by one:

### 1. Initialize Git
```powershell
git init
```

### 2. Add Files
This will stage all your files. We added a `.gitignore` so it won't add junk files.
```powershell
git add .
```

### 3. Commit
Save your current version.
```powershell
git commit -m "Initial commit of Mental Math Audio app"
```

### 4. Link to GitHub
Replace `YOUR_USERNAME` with your actual GitHub username.
```powershell
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/MentalMathAudio.git
```

### 5. Push (Upload)
```powershell
git push -u origin main
```

---

## Troubleshooting
-   **"Remote origin already exists"**: Run `git remote remove origin` and try step 4 again.
-   **Authentication**: It may ask for your password. If you use 2FA, you might need a Personal Access Token instead of a password.

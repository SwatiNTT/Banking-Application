# React Frontend - Troubleshooting Guide

## Issue: PowerShell Script Execution Policy Error

### Error Message:
```
npm : File C:\Program Files\nodejs\npm.ps1 cannot be loaded because running scripts is disabled on this system.
```

### Solution:
This is a Windows PowerShell security feature. To fix it:

**Option 1: Change Execution Policy (Recommended)**
```powershell
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
```

**Option 2: Use Command Prompt (CMD) instead of PowerShell**
- Open Command Prompt (cmd.exe) instead of PowerShell
- Navigate to the banking-frontend directory
- Run `npm install`

**Option 3: Run with Bypass (One-time)**
```powershell
powershell -ExecutionPolicy Bypass -Command "cd banking-frontend; npm install"
```

---

## Issue: npm install taking too long

### Possible Causes:
1. Slow internet connection
2. npm cache issues
3. Firewall/antivirus blocking downloads

### Solutions:

**1. Check if npm is working:**
```bash
npm --version
node --version
```

**2. Clear npm cache:**
```bash
npm cache clean --force
```

**3. Try with verbose output to see what's happening:**
```bash
npm install --verbose
```

**4. Use different registry (if corporate network blocks npm):**
```bash
npm config set registry https://registry.npmjs.org/
npm install
```

---

## Issue: Module not found errors after installation

### Error Message:
```
Module not found: Can't resolve 'react-router-dom'
```

### Solution:
```bash
# Delete node_modules and package-lock.json
rm -rf node_modules package-lock.json

# Reinstall
npm install
```

---

## Issue: Port 3000 already in use

### Error Message:
```
Something is already running on port 3000
```

### Solutions:

**Option 1: Kill the process using port 3000**
```bash
# Find the process
netstat -ano | findstr :3000

# Kill it (replace PID with actual process ID)
taskkill /PID <PID> /F
```

**Option 2: Use a different port**
When prompted, type 'Y' to run on a different port

**Option 3: Set a different port manually**
```bash
# Windows CMD
set PORT=3001 && npm start

# Windows PowerShell
$env:PORT=3001; npm start
```

---

## Issue: Cannot connect to backend API

### Error in Browser Console:
```
Network Error
ERR_CONNECTION_REFUSED
```

### Solutions:

**1. Check if backend is running:**
- Open http://localhost:8080 in browser
- Should see some response (even if it's an error page)

**2. Start the backend:**
```bash
cd c:/HPI/demo
mvnw.cmd spring-boot:run
```

**3. Check backend URL in frontend:**
- File: `src/services/api.js`
- Should be: `http://localhost:8080/api`

**4. Check for CORS issues:**
- Backend should have CORS configured
- Check Spring Boot SecurityConfig for CORS settings

---

## Issue: 401 Unauthorized errors

### Cause:
JWT token expired or invalid

### Solution:
1. Open browser Developer Tools (F12)
2. Go to Application tab → Local Storage
3. Clear all entries
4. Refresh the page
5. Login again

---

## Issue: White screen after npm start

### Possible Causes:
1. JavaScript errors
2. Build errors
3. Missing files

### Solutions:

**1. Check browser console:**
- Press F12
- Look for red error messages
- Share the error for specific help

**2. Check terminal for build errors:**
- Look for compilation errors in the terminal where you ran `npm start`

**3. Verify all files exist:**
```bash
cd banking-frontend
dir src\index.js
dir src\App.js
dir public\index.html
```

---

## Issue: npm command not found

### Error Message:
```
'npm' is not recognized as an internal or external command
```

### Solution:
Node.js is not installed or not in PATH

**1. Install Node.js:**
- Download from https://nodejs.org/
- Install LTS version
- Restart terminal after installation

**2. Verify installation:**
```bash
node --version
npm --version
```

---

## Issue: EACCES permission errors (Linux/Mac)

### Error Message:
```
EACCES: permission denied
```

### Solution:
```bash
# Option 1: Fix npm permissions
mkdir ~/.npm-global
npm config set prefix '~/.npm-global'
export PATH=~/.npm-global/bin:$PATH

# Option 2: Use sudo (not recommended)
sudo npm install
```

---

## Issue: Proxy/Corporate Network Issues

### If behind corporate firewall:

**1. Set proxy:**
```bash
npm config set proxy http://proxy.company.com:8080
npm config set https-proxy http://proxy.company.com:8080
```

**2. Remove proxy:**
```bash
npm config delete proxy
npm config delete https-proxy
```

**3. Use VPN or different network**

---

## Quick Command Reference

| Issue | Command |
|-------|---------|
| Check npm version | `npm --version` |
| Check node version | `node --version` |
| Clear cache | `npm cache clean --force` |
| Fresh install | `rm -rf node_modules package-lock.json && npm install` |
| Verbose install | `npm install --verbose` |
| Start app | `npm start` |
| Build for production | `npm run build` |
| Run tests | `npm test` |

---

## Getting Help

If none of these solutions work:

1. **Check the error message carefully** - Often contains the solution
2. **Search the error online** - Someone likely had the same issue
3. **Check Node.js and npm versions** - Ensure they're up to date
4. **Try in a fresh directory** - Copy package.json and reinstall
5. **Check antivirus/firewall** - May be blocking npm

---

## Useful Links

- Node.js Download: https://nodejs.org/
- npm Documentation: https://docs.npmjs.com/
- React Documentation: https://react.dev/
- React Router: https://reactrouter.com/
- Axios Documentation: https://axios-http.com/

---

## Contact

For project-specific issues, refer to:
- `REACT_APP_SETUP.md` - Setup instructions
- `banking-frontend/README.md` - Project documentation

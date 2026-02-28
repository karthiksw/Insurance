# Podman Connection Issues - Fix Guide

## Error Message
```
Cannot connect to Podman. Please verify your connection to the Linux system using `podman system connection list`
Error: unable to connect to Podman socket: failed to connect: ssh: handshake failed
```

## Root Cause
The Podman machine (WSL2 VM) has stopped or the SSH connection was interrupted.

## Quick Fix

### Step 1: Check Podman Machine Status
```powershell
podman machine list
```

Expected output:
```
NAME                     VM TYPE     CREATED      LAST UP            CPUS        MEMORY      DISK SIZE
podman-machine-default*  wsl         2 weeks ago  Currently running  4           2048MB      100GB
```

### Step 2: Start Podman Machine (if stopped)
```powershell
podman machine start
```

Wait 10-20 seconds for the machine to start.

### Step 3: Verify Connection
```powershell
podman ps
```

If this works, your connection is restored!

### Step 4: Check Your Containers
```powershell
podman ps -a
```

Your containers should still be there and may still be running.

## Complete Recovery Steps

### Option A: Containers Still Running (Best Case)
```powershell
# Check if containers are running
podman ps

# If they're running, just verify health
cd C:\Lab\AgenticAI\InsuranceSalesSystem\scripts
.\check-service-health.ps1
```

### Option B: Containers Stopped
```powershell
# Restart all services
cd C:\Lab\AgenticAI\InsuranceSalesSystem\scripts
podman-compose -f springboot-app.yml start

# Or restart specific service
podman start springboot-product-service
```

### Option C: Clean Restart (if issues persist)
```powershell
cd C:\Lab\AgenticAI\InsuranceSalesSystem\scripts

# Stop everything
podman-compose -f springboot-app.yml down
podman-compose -f springboot-infra.yml down

# Restart Podman machine
podman machine stop
podman machine start

# Wait 20 seconds, then redeploy
.\podman-springboot-infra-up.ps1
# Wait 30 seconds
.\podman-springboot-app-up.ps1
```

## Troubleshooting

### Issue 1: Podman Machine Won't Start
```powershell
# Check machine status
podman machine list

# If stuck, try stopping first
podman machine stop

# Wait 10 seconds, then start
podman machine start

# If still fails, restart Podman Desktop application
```

### Issue 2: Connection Still Fails
```powershell
# Reset connection
podman system connection list
podman system connection default podman-machine-default

# Test connection
podman version
```

### Issue 3: Containers Lost
```powershell
# List all containers (including stopped)
podman ps -a

# If containers are gone, redeploy
cd C:\Lab\AgenticAI\InsuranceSalesSystem\scripts
.\podman-springboot-infra-up.ps1
.\podman-springboot-app-up.ps1
```

## Prevention

### Keep Podman Machine Running
```powershell
# Check if machine is running
podman machine list

# Start if stopped
podman machine start
```

### Auto-start Podman Machine
In Podman Desktop settings:
1. Open Podman Desktop
2. Go to Settings
3. Enable "Start Podman machine on system startup"

## Quick Commands Reference

```powershell
# Check Podman status
podman machine list
podman version
podman ps

# Start Podman
podman machine start

# Check containers
podman ps -a

# Restart services
podman-compose -f scripts/springboot-app.yml restart

# View logs
podman logs springboot-product-service
```

## Your Current Situation

Based on your output, the containers were created successfully but the Podman connection dropped during the status check. Your containers are likely still running!

### Immediate Steps:

1. **Restart Podman Machine**:
```powershell
podman machine start
```

2. **Check Container Status**:
```powershell
podman ps
```

3. **If Containers Running**:
```powershell
cd C:\Lab\AgenticAI\InsuranceSalesSystem\scripts
.\check-service-health.ps1
```

4. **If Containers Stopped**:
```powershell
cd C:\Lab\AgenticAI\InsuranceSalesSystem\scripts
podman-compose -f springboot-app.yml start
```

## Related Documentation

- [DEPLOYMENT_QUICKSTART.md](DEPLOYMENT_QUICKSTART.md) - Quick start guide
- [DEPLOYMENT_TROUBLESHOOTING.md](DEPLOYMENT_TROUBLESHOOTING.md) - Complete troubleshooting
- [SPRINGBOOT_PODMAN_DEPLOYMENT_GUIDE.md](SPRINGBOOT_PODMAN_DEPLOYMENT_GUIDE.md) - Full deployment guide
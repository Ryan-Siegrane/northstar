# AlekiShips Port Research - Documentation Index
**NeoForge 1.21.1 Porting Knowledge Base**  
**Last Updated:** January 20, 2026

---

## 📚 Research Files Overview

This folder contains comprehensive documentation from the AlekiShips mod port from Forge 1.20.x to NeoForge 1.21.1. Use these guides to accelerate future mod porting projects.

---

## 🗂️ File Guide

### 1. [PROJECT_COMPLETION_SUMMARY.md](PROJECT_COMPLETION_SUMMARY.md)
**📊 Executive Summary - Start Here**

What it contains:
- Project completion status
- All issues resolved (structure spawning, item models, duplicates)
- Verification results (7 items, 10 structures, 26 blocks all working)
- Files modified count
- Time investment breakdown
- Key lessons learned
- Success metrics

**When to use:** 
- Overview of what was accomplished
- Quick reference for what issues were fixed
- Verification checklist

**Read time:** 5 minutes

---

### 2. [MASTER_PORTING_GUIDE.md](MASTER_PORTING_GUIDE.md)
**📖 Complete Reference Manual - Your Primary Resource**

What it contains:
- Quick Start (5-minute checklist)
- Critical breaking changes (structure paths, packages, namespaces, jukebox)
- Complete porting workflow (3 phases)
  - Phase 1: Build configuration (15 min)
  - Phase 2: Core code migration (30-60 min)
  - Phase 3: Data generators (45-90 min)
- 5 common issues with detailed solutions
- Testing & verification procedures
- Best practices (DO's and DON'Ts)
- File location reference
- Troubleshooting checklist

**When to use:**
- Planning a new mod port
- Step-by-step guidance during porting
- Understanding breaking changes
- Learning best practices

**Read time:** 30 minutes (reference as needed during porting)

---

### 3. [QUICK_REFERENCE.md](QUICK_REFERENCE.md)
**🚀 One-Page Cheat Sheet - Keep This Open**

What it contains:
- Critical fixes (PowerShell commands ready to copy/paste)
- Code pattern examples (imports, registries, data generators)
- Common error messages with instant solutions
- File location quick lookup
- 5-minute quick start
- Top 5 mistakes to avoid

**When to use:**
- Active porting session (keep open in second monitor)
- Quick lookup for code patterns
- Copy/paste PowerShell fix commands
- Instant error solutions

**Read time:** 10 minutes (bookmark for constant reference)

---

### 4. [TROUBLESHOOTING_LOG.md](TROUBLESHOOTING_LOG.md)
**🔍 Detailed Investigation Log - Learn from Mistakes**

What it contains:
- Issue #1: Jukebox crash (data-driven system)
- Issue #2: Anchor model namespace
- Issue #3: Particle texture path
- Issue #4: Missing item models (datagen bug)
- Issue #5: Structures not spawning (CRITICAL PATH FIX)
- Root cause analysis for each
- Investigation process documented
- Solutions with full code
- Prevention strategies
- Commands used during debugging

**When to use:**
- Encountering similar issues
- Understanding WHY something broke
- Learning investigation techniques
- Debugging mysterious problems

**Read time:** 20 minutes (read specific issues as needed)

---

## 🎯 Recommended Reading Order

### For Your First Port:
1. **PROJECT_COMPLETION_SUMMARY.md** (5 min) - Understand scope
2. **MASTER_PORTING_GUIDE.md** (30 min) - Learn complete workflow
3. **QUICK_REFERENCE.md** (10 min) - Bookmark for reference
4. **TROUBLESHOOTING_LOG.md** (as needed) - When issues arise

### For Subsequent Ports:
1. **QUICK_REFERENCE.md** - Quick start guide
2. **MASTER_PORTING_GUIDE.md** - Specific sections as needed
3. **TROUBLESHOOTING_LOG.md** - If you hit similar issues

---

## 🔑 Key Takeaways

### Most Critical Information

#### 1. Structure Paths Changed in 1.21.1 ⚠️
```powershell
# FIX: Add structures/ prefix to all template pools
Get-ChildItem "src/main/resources/data/*/worldgen/template_pool/" -Recurse -Filter "*.json" | ForEach-Object { 
    (Get-Content $_.FullName -Raw) -replace '"location": "([^"]+):([^/"]+)"', '"location": "$1:structures/$2"' | 
    Set-Content $_.FullName -NoNewline 
}
```

Without this fix: `/locate` finds coordinates but structure doesn't exist there!

#### 2. Package Migration
```java
// Update ALL imports
net.minecraftforge.* → net.neoforged.neoforge.*
```

#### 3. JSON Namespaces
```json
// Update ALL custom loaders
"loader": "forge:*" → "loader": "neoforge:*"
```

#### 4. Worldgen Files
```
✅ Keep in: src/main/resources/data/modid/worldgen/
❌ NEVER in: src/generated/resources/
```

#### 5. Data Generation Verification
```powershell
# Always verify output completeness
Get-ChildItem "src/generated/resources/assets/modid/models/item/" | Measure-Object
# Create missing models manually
```

---

## 📊 Documentation Statistics

| File | Size | Lines | Focus Area |
|------|------|-------|------------|
| PROJECT_COMPLETION_SUMMARY.md | 14 KB | 450 | Overview & Results |
| MASTER_PORTING_GUIDE.md | 23 KB | 750 | Complete Workflow |
| QUICK_REFERENCE.md | 9 KB | 350 | Quick Lookup |
| TROUBLESHOOTING_LOG.md | 18 KB | 600 | Issue Deep-Dives |
| **Total** | **64 KB** | **2,150** | - |

---

## 🛠️ Using These Guides

### During Active Porting

**Setup Phase:**
1. Open MASTER_PORTING_GUIDE.md - Read "Quick Start" section
2. Open QUICK_REFERENCE.md - Keep in second monitor/window
3. Follow Phase 1-3 workflow from Master Guide

**When Issues Arise:**
1. Check QUICK_REFERENCE.md "Common Errors & Fixes" section
2. If not listed, search TROUBLESHOOTING_LOG.md for similar issue
3. If still stuck, consult Master Guide's detailed solutions

**Verification Phase:**
1. Use PROJECT_COMPLETION_SUMMARY.md "Final Checklist"
2. Follow Master Guide's "Testing & Verification" section
3. Document any new issues discovered

### Creating Automation

All PowerShell commands in these guides can be extracted into scripts:
- Package import replacer
- JSON namespace updater
- Template pool path fixer
- Duplicate file detector
- Model completeness validator

---

## 🔄 Maintenance

### Updating These Guides

When encountering new issues in future ports:

1. **Document the issue** in TROUBLESHOOTING_LOG.md format:
   - Symptoms
   - Root cause
   - Investigation steps
   - Solution applied
   - Prevention strategy

2. **Add to QUICK_REFERENCE.md** if it's common

3. **Update MASTER_PORTING_GUIDE.md** if it's a breaking change

4. **Keep examples current** with latest NeoForge versions

---

## 🎓 Knowledge Transfer

These documents are designed for:
- Future you (6 months from now)
- Team members
- Community modders
- Anyone porting Forge → NeoForge

They contain:
- **Working code examples** (tested and verified)
- **PowerShell commands** (copy/paste ready)
- **Actual file paths** (from real project)
- **Real error messages** (encountered and solved)
- **Time estimates** (based on actual experience)

Not generic advice - **battle-tested solutions** from successful port.

---

## 📝 Contribution Guidelines

If you find issues or improvements:

1. Test thoroughly before documenting
2. Include exact error messages
3. Provide working solutions
4. Add PowerShell commands where applicable
5. Update multiple guides if change is significant

---

## 🚀 Success Rate

Using these guides, expected mod porting time:

| Experience Level | Time Required | Notes |
|------------------|---------------|-------|
| First time with guides | 3-4 hours | Follow Master Guide step-by-step |
| Second mod | 2-3 hours | Reference Quick Reference |
| Experienced | 1-2 hours | Know the patterns, use for lookup |
| This mod (no guides) | 4.5 hours | Includes discovery time |

**Time saved per mod:** ~2 hours average

---

## ⚡ Quick Access

**Most used sections:**

1. **Structure path fix:** QUICK_REFERENCE.md → Critical Fixes #1
2. **Package imports:** QUICK_REFERENCE.md → Common Code Patterns
3. **Item models:** MASTER_PORTING_GUIDE.md → Issue 2
4. **Data generator code:** QUICK_REFERENCE.md → Item Model Providers
5. **Jukebox system:** MASTER_PORTING_GUIDE.md → Breaking Changes #4

---

## 📞 Support

If you encounter issues not covered in these guides:

1. Check official NeoForge documentation
2. Search NeoForge Discord/GitHub issues
3. Compare with this project's working code
4. Document your solution for future reference

---

## ✅ Verification

Before considering a port complete:

- [ ] Read PROJECT_COMPLETION_SUMMARY.md checklist
- [ ] Run all commands from QUICK_REFERENCE.md
- [ ] Verify against MASTER_PORTING_GUIDE.md testing section
- [ ] Check logs for warnings from TROUBLESHOOTING_LOG.md

---

**Documentation Index**  
**Version:** 1.0  
**Project:** AlekiShips 1.21.1 Port  
**Status:** Complete  
**Last Updated:** January 20, 2026

---

Happy porting! 🎉

Mapping artifacts and useful files collected during migration

- build/vanilla.jar — Parchment/NFRT mapped vanilla jar used on compile classpath
- build/vanilla-entries.txt — list of mapped class/method names used for deterministic replacements
- build/backup_src_before_fixes/ — backup of original sources before bulk textual mapping
- build/backup_jsrc/ — additional backups created during iterative fixes
- build.gradle — modified to include the mapped jar as a compile-only dependency during migration

Keep these artifacts; they are authoritative for resolving obfuscated class names used during porting.

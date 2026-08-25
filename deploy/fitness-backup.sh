#!/usr/bin/env bash
set -euo pipefail

backup_dir=/var/backups/fitness
timestamp=$(date -u +%Y%m%dT%H%M%SZ)
install -d -m 0700 "$backup_dir"
umask 077
mysqldump --protocol=socket --single-transaction --routines --triggers fitness \
  | gzip -9 > "$backup_dir/fitness-$timestamp.sql.gz"
find "$backup_dir" -type f -name 'fitness-*.sql.gz' -mtime +7 -delete

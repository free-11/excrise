# MyLife server deployment

Production layout:

- `/opt/fitness/fitness-server.jar`: application artifact
- `/etc/fitness/fitness.env`: root-owned runtime secrets (`0600`)
- `/etc/systemd/system/fitness-server.service`: systemd unit
- `/etc/nginx/sites-available/mylife`: reverse proxy and TLS endpoint
- `/etc/mysql/mysql.conf.d/fitness.cnf`: low-memory MySQL settings
- `/var/backups/fitness`: daily local database backups (7-day retention)

The application and MySQL share one host. `DB_SSL_MODE=DISABLED` and
`DB_ALLOW_PUBLIC_KEY_RETRIEVAL=true` are limited to the loopback-only database
connection; public API traffic must use HTTPS. Database
schema and seed data are applied explicitly before the service starts.

Useful checks:

```bash
systemctl status fitness-server --no-pager
journalctl -u fitness-server -n 100 --no-pager
curl --fail http://127.0.0.1:8080/actuator/health
curl --fail https://api.121-41-112-199.sslip.io/api/v1/health
```

Local backups protect against application mistakes, but not disk or host loss.
Copy them to separate object storage for disaster recovery.

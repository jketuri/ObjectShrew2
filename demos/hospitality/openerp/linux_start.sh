#!/bin/bash
postgres -D /var/lib/pgsql/data &
echo $! >postgres.pid
openerp-server &
echo $! >openerp-server.pid
# openerp-web &
# echo $! >openerp-web.pid

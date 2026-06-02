su - root
su - postgres
initdb -D /var/lib/pgsql/data
postgres -D /var/lib/pgsql/data &
createuser --createdb --username $USER --no-createrole --pwprompt openerp

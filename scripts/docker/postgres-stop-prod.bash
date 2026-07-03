#!/bin/bash

# W razie problemów z restartem kontenera PostgreSQL
# - tzn. gdy po odtworzeniu kontenera IntelliJ ma problem z podłączeniem się do bazy
# -> sprawdź czy kontener ma ustawione porty
#    w przeszłości po odtworzeniu kontener nie miał mapowania -p 5432:5432
#    czyli po prostu nie wystawiał na zewnątrz portu do podłączenia

# To co poniżej powinno stanowić metodę zamykania kontenera tak by nie było potem tego rodzaju problemów

echo "Sending signal to container to stop PostgreSQL database"
docker exec -u postgres arachne-postgres-prod pg_ctl stop \
-D /var/lib/postgresql/data/pgdata \
-m fast

echo ""
echo "Now stop container"
docker stop -t 60 arachne-postgres-prod
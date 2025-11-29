#!/bin/bash

docker run --name arachne-postgres-prod \
-d \
-p 5432:5432 \
-e POSTGRES_PASSWORD=arachne \
-e POSTGRES_USER=arachne \
-e POSTGRES_DB=arachne \
-e PGDATA=/var/lib/postgresql/data/pgdata \
-v arachne-data-prod:/var/lib/postgresql/data \
postgres:17.2-alpine3.20
FROM postgres:15-alpine

RUN apk add --no-cache bash

COPY init_db.sh /docker-entrypoint-initdb.d/init_db.sh
RUN chmod +x /docker-entrypoint-initdb.d/init_db.sh
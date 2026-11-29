#!/bin/sh
set -eu

: "${PORT:=80}"
export PORT
envsubst '${PORT}' < /usr/local/share/expenseflow/nginx.conf.template > /etc/nginx/conf.d/default.conf
exec nginx -g 'daemon off;'

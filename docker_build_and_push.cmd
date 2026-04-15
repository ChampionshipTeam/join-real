@echo off
:: Please set your GH_TOKEN environment variable or enter it below
set /p GH_TOKEN="Enter GitHub PAT: "
docker login ghcr.io -u nikita22007 -p %GH_TOKEN%
docker compose -f prod.docker-compose.yml build
docker compose -f prod.docker-compose.yml push
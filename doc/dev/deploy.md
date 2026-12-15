# Deployment

Every push to `main` runs `.github/workflows/deploy.yml`, which:

1. builds one Docker image (`Dockerfile`): Spring Boot serving both the API and the built frontend;
2. pushes it to the GitHub container registry;
3. starts it on the server with `infra/compose.yml`, next to a MySQL container.

The application listens on port `9999`, over plain HTTP: do not enter real personal or payment data.

## GitHub settings

| Name      | Kind     | Value                                                  |
|-----------|----------|--------------------------------------------------------|
| `VM_HOST` | Variable | Address of the server                                  |
| `VM_USER` | Variable | SSH user, allowed to run `sudo` without a password     |
| `VM_KEY`  | Secret   | Private SSH key of that user, dedicated to deployments |

## Server

The server needs Docker with Compose, and port `9999` open in its firewall (on Azure, in the network
security group).

Everything lives in `~/flights`. The database passwords are generated there in `.env` by the first
deployment. The data is kept in the `flights_db_data` volume: keep `.env` as long as the volume exists,
since MySQL only reads the passwords when it creates the database.

```bash
cd ~/flights
sudo docker compose ps
sudo docker compose logs -f app
sudo docker compose exec db sh -c 'mysql -uflights -p"$MYSQL_PASSWORD" aviacion'
```

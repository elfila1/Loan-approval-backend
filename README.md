## Tehnoloogiad

* Java 21
* Spring Boot
* PostgreSQL
* Flyway
* Spring Data JPA
* OpenAPI / Swagger
* Docker Compose

## Käivitamine

Kogu lahendus käivitub ühe käsuga:

```bash
docker compose up --build
```

Pärast käivitamist on rakendus kättesaadav aadressil:

```
http://127.0.0.1:8080
```

Swagger API dokumentatsioon:

```
http://127.0.0.1:8080/swagger-ui.html
```

## Testimine

Testide jooksutamine:

```bash
./mvnw test
```


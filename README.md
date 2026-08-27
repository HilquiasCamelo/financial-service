# financial-service

MicroserviÃ§o independente do contexto **Transaction** da plataforma BarberFlow.

## Arquitetura

Clean Architecture organizada em controller, service, usecase, domain, entity, epository, mapper, dto, configuration, security, integration, exception, alidation, event, listener, scheduler e util.

O serviÃ§o Ã© proprietÃ¡rio exclusivo do banco $(System.Collections.Hashtable.Package)_db. IntegraÃ§Ãµes externas ocorrem por REST ou pelo exchange RabbitMQ arber.events.

## Executar

`ash
./mvnw clean verify
docker compose up --build
`

- API: http://localhost:8104/api/v1/transactions
- Swagger: http://localhost:8104/swagger-ui.html
- Health: http://localhost:8104/actuator/health
- OpenAPI JSON: http://localhost:8104/v3/api-docs

## VariÃ¡veis

SERVER_PORT, DB_URL, DB_USER, DB_PASSWORD, REDIS_HOST, RABBIT_HOST, JWT_ISSUER, ZIPKIN_ENDPOINT.

## SeguranÃ§a

Os endpoints de negÃ³cio exigem JWT emitido pelo uth-service. Health e documentaÃ§Ã£o sÃ£o pÃºblicos. Segredos nunca sÃ£o incluÃ­dos na imagem.

## Evento inicial

O cadastro publica $(System.Collections.Hashtable.Event) no exchange arber.events.
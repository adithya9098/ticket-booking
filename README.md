# Event Ticket Booking System

Needs Java 21, Maven and Docker.

    docker compose up -d     # start PostgreSQL
    mvn test                 # concurrency test
    mvn spring-boot:run      # http://localhost:8080

Try it (bash):

    curl -X POST localhost:8080/register -H "Content-Type: application/json" -d '{"username":"adi","password":"secret123"}'
    curl localhost:8080/events/1/seats
    curl -u adi:secret123 -X POST localhost:8080/seats/1/book

Booking the same seat again returns 409.

Next: 5-minute seat holds (Redis), JWT login, load test, deployment.

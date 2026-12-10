# Airport_Management

## Running locally with demo data

By default the app starts with an empty database -- no demo data or demo
accounts are seeded. To get sample airports, flights and the demo
admin/employee/passenger accounts for local testing, run with the `dev`
profile active:

```
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

This loads `src/main/resources/db/test-data.sql` (see
`application-dev.properties`). The demo accounts and their password are
documented at the top of that file -- they only ever exist when the `dev`
profile is active, never in a default or deployed run of the app.


### Bajaj Finserv Health | Qualifier 1 | JAVA

This Spring Boot app performs the required flow automatically on startup:
- Sends a POST to generate a webhook and token
- Submits your final SQL query to the returned webhook URL with JWT in Authorization header

### Configure
Edit `src/main/resources/application.yml`:
- `bfh.name`: Your full name
- `bfh.regNo`: Your registration number
- `bfh.email`: Your email
- `bfh.finalQuery`: The final SQL query (string)

The generate webhook endpoint is set to:
`https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA`

### Build

```bash
mvn -q -e -DskipTests package
```

The fat JAR will be at:
`target/bfh-java-qualifier-0.0.1-SNAPSHOT.jar`

### Run

```bash
java -jar target/bfh-java-qualifier-0.0.1-SNAPSHOT.jar
```

### Notes
- No controller/endpoint triggers this; it runs on startup.
- Uses `WebClient` as required.



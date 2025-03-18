# Mesmorize CLI

## How to Run

### SSH Tunnel to Remote machine for local development

```bash
# <local-port>:<remote-target-host>:<remote-target-port> remote
ssh -L 50000:localhost:50000 cs421g111@winter2025-comp421.cs.mcgill.ca
```

### Database credentials

Ensure the variables in ./src/main/resources/app.properties are set

>Note: the host in `database.url` is localhost, not cs421g111... This is because of the ssh tunnel.

### Execution while developing

```bash
mvn exec:java -Dexec.mainClass=ecse421.g111.mesmorize.App
```

### Execution for use

```bash

mvn clean
mvn package
java -jar target/mesmorize-1.0-SNAPSHOT.jar
```

# ---------- Etape 1 : build du WAR avec Maven ----------
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

# Les dependances sont mises en cache tant que le pom.xml ne change pas
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- Etape 2 : image finale Tomcat ----------
FROM tomcat:9.0-jdk17-temurin

LABEL org.opencontainers.image.title="spring-mvc-g2" \
      org.opencontainers.image.description="CRUD Product/Type (OneToMany) - Spring MVC 5 + Hibernate + PostgreSQL" \
      org.opencontainers.image.source="https://github.com/SatoshiJr1/spring-mvc-g2"

# Tomcat 9 = API javax.servlet, requise par Spring 5.3
RUN rm -rf /usr/local/tomcat/webapps/*

# Deploye a la racine du contexte : http://localhost:8080/
COPY --from=build /app/target/gestion_g2_spring_mvc.war /usr/local/tomcat/webapps/ROOT.war

# Valeurs par defaut surchargeables au docker run / docker-compose.
# DB_PASSWORD n'est volontairement pas defini ici : il doit etre fourni a l'execution.
ENV DB_URL=jdbc:postgresql://db:5432/groupe2_mvc \
    DB_USERNAME=postgres \
    HIBERNATE_DDL_AUTO=update \
    HIBERNATE_SHOW_SQL=false

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD curl -fsS http://localhost:8080/api/health || exit 1

CMD ["catalina.sh", "run"]

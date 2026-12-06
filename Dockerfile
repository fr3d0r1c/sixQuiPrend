# ===== Étape 1 : compiler =====
FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /app

# d'abord le pom seul : les dépendances sont téléchargées dans une couche à part
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# puis le code
COPY src ./src
RUN mvn -B -q compile                # compiler seulement : les tests tournent déjà dans la CI

# les jars des dépendances (Java-WebSocket et ce qu'elle utilise), sans JavaFX : un serveur n'a pas d'écran
RUN mvn -B -q dependency:copy-dependencies \
        -DincludeScope=runtime \
        -DexcludeGroupIds=org.openjfx \
        -DoutputDirectory=target/lib

# ===== Étape 2 : exécuter =====
FROM eclipse-temurin:27-jre
WORKDIR /app

# un utilisateur sans droits : si le serveur était compromis, l'attaquant ne serait pas root
RUN useradd --system --no-create-home joueur
COPY --from=build /app/target/classes ./classes
COPY --from=build /app/target/lib ./lib
USER joueur

EXPOSE 5555 5556
ENTRYPOINT ["java", "-Dstdout.encoding=UTF-8", "-cp", "classes:lib/*", "reseau.ServeurJeu"]
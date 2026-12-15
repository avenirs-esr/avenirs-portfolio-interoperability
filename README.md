# avenirs-portfolio-interoperability
Connectors and integrations with external systems and APIs.

## 📦 Accès à `avenirs-portfolio-common` (GitHub Packages)

`avenirs-portfolio-common` est une dépendance Maven publiée sur GitHub Packages, qui exige un jeton
même en lecture. Une seule fois par poste :

1. Créer un jeton GitHub (classic) avec le seul droit `read:packages`.
2. Le déclarer dans `~/.m2/settings.xml`, sous l'identifiant `github` :

```xml
<settings>
  <servers>
    <server>
      <id>github</id>
      <username>VOTRE_LOGIN_GITHUB</username>
      <password>VOTRE_JETON</password>
    </server>
  </servers>
</settings>
```

Par défaut, le build prend la dernière release de common. Pour tester une branche de common,
publiée en `<branche>-SNAPSHOT` par sa CI : `./mvnw verify -Davenirs-common.version=<branche>-SNAPSHOT`.
Pour construire l'image en local : `docker build --secret id=maven_settings,src=$HOME/.m2/settings.xml .`


# Auto-école

Mini-projet EST Khénifra de gestion des candidats, des moniteurs et des séances de conduite. L’application utilise Jakarta Servlet, JSP, JSTL et JDBC, avec une base MySQL.

## Prérequis

- Java 17 et Maven
- Apache Tomcat 10.0.27
- MySQL 8
- MySQL Connector/J dans le dossier `lib` de Tomcat. Le déploiement de démonstration utilise `mysql-connector-j-9.7.0.jar`.

## Préparer une base MySQL

Dans MySQL Workbench, ouvrez une connexion d’administration et créez une base vide. L’exemple utilise `autoecole_demo`.

```sql
CREATE DATABASE autoecole_demo CHARACTER SET utf8mb4;
CREATE USER 'autoecole_demo_app'@'127.0.0.1' IDENTIFIED BY 'REMPLACER_PAR_UN_MOT_DE_PASSE_SQL';
GRANT SELECT, INSERT, UPDATE, DELETE ON autoecole_demo.* TO 'autoecole_demo_app'@'127.0.0.1';
USE autoecole_demo;
```

Exécutez [sql/schema.sql](sql/schema.sql), puis [sql/data.sql](sql/data.sql), dans `autoecole_demo`. Si vous utilisez des onglets séparés, sélectionnez `autoecole_demo` dans chaque onglet.

## Configurer la source de données Tomcat

Dans `conf/Catalina/localhost` de l’instance Tomcat utilisée, créez `autoecole.xml` avec cette ressource. Renseignez le mot de passe SQL local choisi à l’étape précédente. Conservez ce fichier de configuration localement.

```xml
<Context>
    <Resource name="jdbc/AutoEcoleDB"
              auth="Container"
              type="javax.sql.DataSource"
              driverClassName="com.mysql.cj.jdbc.Driver"
              url="jdbc:mysql://127.0.0.1:3306/autoecole_demo"
              username="autoecole_demo_app"
              password="REMPLACER_PAR_UN_MOT_DE_PASSE_SQL"
              maxTotal="20"
              maxIdle="10"
              maxWaitMillis="10000"/>
</Context>
```

## Initialiser les comptes de démonstration

Les comptes d’application créés par `data.sql` sont `admin_demo` (ADMIN) et `agent_demo` (AGENT). Sur une base neuve, choisissez leurs mots de passe de démonstration. La fonction PowerShell suivante génère un `UPDATE` au format PBKDF2 attendu par l’application, avec une saisie masquée du mot de passe.

```powershell
function Get-AutoecoleDemoPasswordUpdate {
    param(
        [Parameter(Mandatory)]
        [ValidateSet('admin_demo', 'agent_demo')]
        [string]$Compte
    )

    $secret = Read-Host "Mot de passe de demonstration pour $Compte" -AsSecureString
    if ($secret.Length -eq 0) {
        $secret.Dispose()
        throw 'Mot de passe vide.'
    }

    $salt = New-Object byte[] 16
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    try {
        $rng.GetBytes($salt)
        $credential = [System.Net.NetworkCredential]::new('', $secret)
        $kdf = [Security.Cryptography.Rfc2898DeriveBytes]::new(
            $credential.Password, $salt, 600000,
            [Security.Cryptography.HashAlgorithmName]::SHA256)
        try {
            $hash = @(
                'PBKDF2WithHmacSHA256'
                '600000'
                [Convert]::ToBase64String($salt)
                [Convert]::ToBase64String($kdf.GetBytes(32))
            ) -join '$'
        } finally {
            $kdf.Dispose()
        }
    } finally {
        $rng.Dispose()
        $secret.Dispose()
    }

    "UPDATE autoecole_demo.utilisateur SET mot_de_passe_hash = '$hash' WHERE identifiant = '$Compte';"
}
```

Appelez la fonction une fois pour chaque compte, puis exécutez les deux requêtes `UPDATE` affichées dans Workbench avec une connexion d’administration. Si votre base porte un autre nom, adaptez le nom de la base dans les requêtes.

```powershell
Get-AutoecoleDemoPasswordUpdate admin_demo
Get-AutoecoleDemoPasswordUpdate agent_demo
```

## Compiler et déployer

Depuis la racine du dépôt :

```powershell
mvn clean package
```

Arrêtez Tomcat avant de copier `target/autoecole.war` dans son dossier `webapps`. Redémarrez le serveur, puis ouvrez [Connexion](http://localhost:8080/autoecole/connexion). Le journal de l’application doit indiquer `AutoEcoleDB : connexion JDBC valide`.

Si une ancienne version d’une JSP s’affiche après le redéploiement, arrêtez Tomcat et renommez le dossier généré `work/Catalina/localhost/autoecole` avant de redémarrer.

## Parcours de vérification

1. Connectez-vous avec `admin_demo` et vérifiez les trois compteurs du tableau de bord par rapport à la base utilisée.
2. Dans **Candidats**, recherchez un candidat et combinez la recherche avec un filtre de statut. Vérifiez le refus d’un CIN déjà utilisé.
3. Dans **Moniteurs**, ajoutez puis modifiez un moniteur de test. Connectez-vous ensuite avec `agent_demo`, vérifiez que la liste est accessible et que l’ouverture de `/autoecole/app/moniteurs/nouveau` renvoie HTTP 403.
4. Dans **Séances**, combinez les filtres de candidat et de statut. Créez une séance future et vérifiez le refus d’un créneau qui chevauche celui du même moniteur. Vérifiez séparément le refus lorsque le forfait du candidat est épuisé.
5. Déconnectez-vous, puis ouvrez directement une page sous `/autoecole/app/` et vérifiez le retour à **Connexion**.

Les notes et scénarios sont dans [docs](docs). Les schémas Merise sont dans [docs/merise](docs/merise).

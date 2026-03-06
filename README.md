# 🎓 SonarQube CI/CD Demo — Présentation Maîtrise

Projet Spring Boot démontrant l'intégration de SonarQube dans une pipeline CI/CD complète,
avec comparaison avant/après correction, Quality Gate, et analyse des faux positifs.

---

## 🗂️ Structure des branches

```
main  ──── Code avec bugs, vulnérabilités et code smells intentionnels
  │         → Quality Gate ÉCHOUE → déploiement BLOQUÉ
  │
fix   ──── Code corrigé, commenté avec les règles Sonar appliquées
            → Quality Gate PASSE → déploiement AUTORISÉ
```

---

## 🚀 Démarrage rapide

### 1. Lancer SonarQube localement

```bash
docker compose up -d sonarqube sonar-db
# Attendre ~60 secondes
open http://localhost:9000  # admin / admin
```

### 2. Configurer le Quality Gate (une seule fois)

```bash
chmod +x scripts/setup-quality-gate.sh
./scripts/setup-quality-gate.sh http://localhost:9000 admin:admin
```

### 3. Lancer la démo complète

```bash
# Générer un token dans SonarQube : My Account → Security → Generate Token
export SONAR_TOKEN=<votre_token>
chmod +x scripts/demo.sh
./scripts/demo.sh
```

---

## 🔁 Pipeline GitHub Actions

### Secrets à configurer dans le repo GitHub

| Secret | Valeur |
|--------|--------|
| `SONAR_TOKEN` | Token généré dans SonarQube |
| `SONAR_HOST_URL` | `http://your-sonar-instance:9000` |

### Workflows disponibles

| Fichier | Déclencheur | Description |
|---------|-------------|-------------|
| `ci.yml` | Push sur main/fix | Build → Test → Sonar → Deploy |
| `pr-check.yml` | Pull Request | Analyse Sonar + commentaire PR |

### Scénario de démo CI/CD

```
1. Push sur branche main
   → GitHub Actions lance le pipeline
   → SonarQube analyse le code
   → Quality Gate ÉCHOUE
   → Job "deploy" ne s'exécute PAS ✋

2. Push sur branche fix
   → GitHub Actions lance le pipeline
   → SonarQube analyse le code
   → Quality Gate PASSE ✅
   → Job "deploy" s'exécute 🚀
```

---

## 📊 Résultats attendus

### Branche `main` (code bugué)

| Métrique | Valeur | Note |
|----------|--------|------|
| Security | 2 issues | **E** |
| Reliability | 9 issues | **C** |
| Maintainability | 29 issues | A |
| Coverage | ~49% | - |
| Quality Gate | **FAILED ❌** | - |

### Branche `fix` (code corrigé)

| Métrique | Valeur | Note |
|----------|--------|------|
| Security | 0 issues | **A** |
| Reliability | 0-1 issues | **A** |
| Maintainability | ~5 issues | A |
| Coverage | ~65% | - |
| Quality Gate | **PASSED ✅** | - |

---

## 🔍 Problèmes intentionnels (branche main)

### Bugs
| Fichier | Description | Règle |
|---------|-------------|-------|
| `UserService.java` | `Optional.get()` sans vérification | S2259 |
| `UserService.java` | Comparaison String avec `==` | S4973 |
| `CryptoUtils.java` | Condition toujours vraie | S2589 |
| `ProductService.java` | Division par zéro possible | S3518 |

### Vulnérabilités
| Fichier | Description | Règle |
|---------|-------------|-------|
| `SecurityConfig.java` | CSRF désactivé | S4502 |
| `SecurityConfig.java` | Mots de passe hardcodés | S2068 |
| `CryptoUtils.java` | Algorithme MD5 | S4790 |
| `CryptoUtils.java` | `Random` non sécurisé | S2245 |
| `UserController.java` | CORS `*` | S5122 |
| `UserController.java` | XSS potentiel | S5131 |

### Code Smells
| Fichier | Description | Règle |
|---------|-------------|-------|
| `UserService.java` | Complexité cognitive > 15 | S3776 |
| `UserService.java` | Méthodes dupliquées | S4144 |
| `UserService.java` | Exception silencieuse | S2221 |
| `ProductService.java` | Concat String en boucle | S1643 |
| `ProductService.java` | `System.out` | S106 |
| `User.java` | `equals()` sans `hashCode()` | S1206 |

---

## ⚠️ Faux positifs — Points de discussion

### 1. `CryptoUtilsFixed.hashPasswordSHA256()` (S4790)
**Ce que Sonar dit :** SHA-256 est un algorithme de hachage potentiellement faible pour les mots de passe.  
**La réalité :** Sonar a raison en production (BCrypt est préférable), mais dans ce contexte de démo pédagogique, SHA-256 est suffisant pour illustrer le principe.  
**Action dans Sonar :** Marquer "Won't Fix" avec la justification "Code de démonstration pédagogique".

### 2. `DataInitializer.java` — Coverage manquant
**Ce que Sonar dit :** La classe n'est pas couverte par les tests.  
**La réalité :** C'est un bean d'initialisation de données qui s'exécute au démarrage. Le tester unitairement n'apporte pas de valeur réelle.  
**Action :** Ajouter une exclusion dans `sonar-project.properties` :
```properties
sonar.coverage.exclusions=**/DataInitializer.java
```

### 3. Règle S106 (`System.out`) dans un script batch
**Ce que Sonar dit :** Utiliser un logger au lieu de `System.out`.  
**La réalité :** Pour un script de migration one-shot ou un outil CLI, `System.out` est parfois intentionnel et préférable.  
**Discussion :** Montre que les règles Sonar doivent être adaptées au contexte du projet.

### 4. Complexité cognitive — Subjectivité du seuil
**Ce que Sonar dit :** La méthode `validateAndProcessUser` dépasse le seuil de complexité.  
**La réalité :** Le seuil par défaut (15) est parfois trop strict pour des méthodes de validation qui sont naturellement ramifiées.  
**Discussion :** Montre comment personnaliser les seuils dans le profil qualité.

---

## 🏗️ Architecture

```
src/
├── main/java/com/demo/sonar/
│   ├── controller/
│   │   ├── UserController.java        ← Branche main (bugué)
│   │   ├── UserControllerFixed.java   ← Branche fix (corrigé)
│   │   └── ProductController.java
│   ├── service/
│   │   ├── UserService.java           ← Branche main
│   │   ├── UserServiceFixed.java      ← Branche fix
│   │   ├── ProductService.java        ← Branche main
│   │   └── ProductServiceFixed.java   ← Branche fix
│   ├── model/
│   │   ├── User.java                  ← Branche main
│   │   └── UserFixed.java             ← Branche fix
│   └── config/
│       ├── SecurityConfig.java        ← Branche main
│       ├── SecurityConfigFixed.java   ← Branche fix
│       ├── CryptoUtils.java           ← Branche main
│       └── CryptoUtilsFixed.java      ← Branche fix (faux positif intentionnel)
├── test/
│   ├── UserServiceTest.java
│   └── IntegrationTest.java
├── .github/workflows/
│   ├── ci.yml                         ← Pipeline principale
│   └── pr-check.yml                   ← Vérification PR
├── docker-compose.yml                 ← SonarQube + PostgreSQL
├── Dockerfile                         ← Image Spring Boot
├── sonar-project.properties           ← Config SonarQube
└── scripts/
    ├── setup-quality-gate.sh          ← Configure le Quality Gate
    └── demo.sh                        ← Script de démo interactif
```

---

## 📚 Références

- [SonarQube Quality Gates](https://docs.sonarsource.com/sonarqube/latest/user-guide/quality-gates/)
- [SonarQube Branch Analysis](https://docs.sonarsource.com/sonarqube/latest/analyzing-source-code/branch-analysis/)
- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- [Clean Code — Robert C. Martin](https://www.oreilly.com/library/view/clean-code-a/9780136083238/)

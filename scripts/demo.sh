#!/bin/bash
# ============================================================
# Script de démonstration complète
# Usage: ./scripts/demo.sh
# ============================================================

SONAR_URL="http://localhost:9000"
SONAR_TOKEN="${SONAR_TOKEN:-admin:admin}"

echo "╔══════════════════════════════════════════════════════╗"
echo "║     🎓 DÉMO SONARQUBE - MAÎTRISE EN INFORMATIQUE     ║"
echo "╚══════════════════════════════════════════════════════╝"
echo ""

# Vérifier que SonarQube est démarré
check_sonar() {
  STATUS=$(curl -s "$SONAR_URL/api/system/status" | python3 -c "import sys,json; print(json.load(sys.stdin).get('status',''))" 2>/dev/null)
  [ "$STATUS" = "UP" ]
}

echo "⏳ Attente de SonarQube..."
until check_sonar; do
  echo "   SonarQube pas encore prêt, attente 10s..."
  sleep 10
done
echo "✅ SonarQube est UP !"
echo ""

# ─────────────────────────────────────────────
# ÉTAPE 1 : Analyser la branche main (bugué)
# ─────────────────────────────────────────────
echo "══════════════════════════════════════════════════════"
echo "  ÉTAPE 1 — Analyse de la branche MAIN (code bugué)"
echo "══════════════════════════════════════════════════════"
echo ""

git checkout main 2>/dev/null || echo "Déjà sur main"

mvn clean verify sonar:sonar \
  -Dsonar.projectKey=sonar-demo \
  -Dsonar.host.url=$SONAR_URL \
  -Dsonar.token=$SONAR_TOKEN \
  -Dsonar.branch.name=main \
  -Dsonar.qualitygate.wait=true \
  -q 2>&1 | tail -20

echo ""
echo "👉 Ouvrir : $SONAR_URL/dashboard?id=sonar-demo&branch=main"
echo "   → Observer les issues : Security E, Reliability C"
echo ""
read -p "Appuyer sur Entrée pour continuer vers l'étape 2..."

# ─────────────────────────────────────────────
# ÉTAPE 2 : Analyser la branche fix (corrigé)
# ─────────────────────────────────────────────
echo ""
echo "══════════════════════════════════════════════════════"
echo "  ÉTAPE 2 — Analyse de la branche FIX (code corrigé)"
echo "══════════════════════════════════════════════════════"
echo ""

git checkout fix 2>/dev/null || echo "Branche fix non trouvée"

mvn clean verify sonar:sonar \
  -Dsonar.projectKey=sonar-demo \
  -Dsonar.host.url=$SONAR_URL \
  -Dsonar.token=$SONAR_TOKEN \
  -Dsonar.branch.name=fix \
  -Dsonar.qualitygate.wait=true \
  -q 2>&1 | tail -20

echo ""
echo "👉 Ouvrir : $SONAR_URL/dashboard?id=sonar-demo&branch=fix"
echo "   → Observer l'amélioration : Security A, Reliability A"
echo ""
read -p "Appuyer sur Entrée pour continuer vers l'étape 3..."

# ─────────────────────────────────────────────
# ÉTAPE 3 : Montrer les faux positifs
# ─────────────────────────────────────────────
echo ""
echo "══════════════════════════════════════════════════════"
echo "  ÉTAPE 3 — Faux positifs et limites de SonarQube"
echo "══════════════════════════════════════════════════════"
echo ""
echo "Dans le dashboard SonarQube :"
echo ""
echo "  1. Aller dans Issues → Filtrer par 'Won't Fix'"
echo "  2. Montrer CryptoUtils.java :"
echo "     → 'hashPassword' détectée comme vulnérabilité"
echo "     → Mais c'est une méthode de DÉMO, pas de production"
echo "     → On peut la marquer 'Won't Fix' avec justification"
echo ""
echo "  3. Montrer la règle S106 (System.out) :"
echo "     → Sonar la marque comme code smell"  
echo "     → Dans un script batch autonome, c'est parfois acceptable"
echo "     → Illustre la nécessité d'adapter les règles au contexte"
echo ""
echo "  4. Montrer la configuration des exclusions dans sonar-project.properties"
echo ""

echo "══════════════════════════════════════════════════════"
echo "  ✅ DÉMO TERMINÉE"
echo "══════════════════════════════════════════════════════"
echo ""
echo "Métriques finales attendues :"
echo "  Branche main : Security E | Reliability C | QG ❌"
echo "  Branche fix  : Security A | Reliability A | QG ✅"

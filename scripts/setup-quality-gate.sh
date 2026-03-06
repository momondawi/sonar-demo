#!/bin/bash
# ============================================================
# Script de configuration du Quality Gate SonarQube
# Usage: ./scripts/setup-quality-gate.sh <SONAR_URL> <SONAR_TOKEN>
# ============================================================

SONAR_URL="${1:-http://localhost:9000}"
SONAR_TOKEN="${2:-admin:admin}"
GATE_NAME="Demo-Masters-Gate"

echo "🔧 Configuration du Quality Gate SonarQube..."
echo "   URL : $SONAR_URL"
echo ""

# Authentification (Basic Auth)
AUTH_HEADER="Authorization: Basic $(echo -n $SONAR_TOKEN | base64)"

# ─────────────────────────────────────────────
# 1. Créer le Quality Gate personnalisé
# ─────────────────────────────────────────────
echo "📋 Création du Quality Gate : $GATE_NAME"
GATE_RESPONSE=$(curl -s -X POST "$SONAR_URL/api/qualitygates/create" \
  -H "$AUTH_HEADER" \
  -d "name=$GATE_NAME")

GATE_ID=$(echo $GATE_RESPONSE | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])" 2>/dev/null)

if [ -z "$GATE_ID" ]; then
  echo "⚠️  Gate déjà existant, récupération de l'ID..."
  GATE_ID=$(curl -s "$SONAR_URL/api/qualitygates/list" \
    -H "$AUTH_HEADER" | python3 -c "
import sys, json
gates = json.load(sys.stdin)['qualitygates']
for g in gates:
    if g['name'] == '$GATE_NAME':
        print(g['id'])
")
fi

echo "   ID du gate : $GATE_ID"

# ─────────────────────────────────────────────
# 2. Ajouter les conditions
# ─────────────────────────────────────────────
add_condition() {
  local METRIC=$1
  local OP=$2
  local ERROR=$3
  echo "   + Condition : $METRIC $OP $ERROR"
  curl -s -X POST "$SONAR_URL/api/qualitygates/create_condition" \
    -H "$AUTH_HEADER" \
    -d "gateId=$GATE_ID&metric=$METRIC&op=$OP&error=$ERROR" > /dev/null
}

echo ""
echo "📏 Ajout des conditions du Quality Gate..."

# Nouvelles issues uniquement (New Code)
add_condition "new_reliability_rating"    "GT" "1"   # Pas de nouveaux bugs (rating > A)
add_condition "new_security_rating"       "GT" "1"   # Pas de nouvelles vulnérabilités
add_condition "new_maintainability_rating" "GT" "1"  # Pas de nouveau code smell majeur
add_condition "new_coverage"              "LT" "60"  # Couverture min 60% sur le nouveau code
add_condition "new_duplicated_lines_density" "GT" "5" # Pas plus de 5% de duplication

# Global (pour la démo branche main)
add_condition "reliability_rating"        "GT" "2"   # Reliability au moins B
add_condition "security_rating"           "GT" "1"   # Security doit être A
add_condition "security_hotspots_reviewed" "LT" "80" # 80% des hotspots reviewés

# ─────────────────────────────────────────────
# 3. Associer le gate au projet
# ─────────────────────────────────────────────
echo ""
echo "🔗 Association du gate au projet sonar-demo..."
curl -s -X POST "$SONAR_URL/api/qualitygates/select" \
  -H "$AUTH_HEADER" \
  -d "gateId=$GATE_ID&projectKey=sonar-demo" > /dev/null

echo ""
echo "✅ Quality Gate configuré avec succès !"
echo ""
echo "📊 Résumé des conditions :"
echo "   • Reliability (new code) : doit être A"
echo "   • Security (new code) : doit être A"
echo "   • Maintainability (new code) : doit être A"
echo "   • Coverage (new code) : ≥ 60%"
echo "   • Duplications (new code) : ≤ 5%"
echo "   • Reliability (global) : ≥ B"
echo "   • Security (global) : doit être A"
echo "   • Security Hotspots reviewés : ≥ 80%"
echo ""
echo "🎯 Pour la démo :"
echo "   • Branche 'main'  → Quality Gate ÉCHOUE (Security = E, Reliability = C)"
echo "   • Branche 'fix'   → Quality Gate PASSE"

#!/bin/bash
# ============================================================
# Script d'initialisation Git avec les deux branches
# Usage: ./scripts/git-init.sh
# ============================================================

echo "🔧 Initialisation du repo Git avec les branches main et fix..."

cd "$(dirname "$0")/.." || exit 1

# Init git
git init
git add .
git commit -m "feat: initial commit - code with intentional bugs for SonarQube demo

Ce commit représente la branche 'main' :
- Bugs : NPE, comparaison ==, division par zéro
- Vulnérabilités : CSRF off, MD5, password hardcodé
- Code smells : complexité, duplication, System.out
→ Quality Gate prévu : ÉCHEC"

echo "✅ Branche main créée"

# Créer la branche fix
git checkout -b fix

echo ""
echo "📝 Pour compléter la branche fix, supprime les fichiers non-Fixed"
echo "   et renomme les *Fixed.java → remplace les originaux."
echo ""
echo "   Commandes rapides :"
echo "   git mv src/.../UserService.java src/.../UserService.java.bak"
echo "   git mv src/.../UserServiceFixed.java src/.../UserService.java"
echo "   git commit -m 'fix: apply all SonarQube corrections'"
echo ""
echo "🎯 Structure finale :"
echo "   git checkout main  → code bugué   → Quality Gate ❌"
echo "   git checkout fix   → code propre  → Quality Gate ✅"

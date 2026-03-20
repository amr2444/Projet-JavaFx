# 🎮 GUIDE DE DÉMARRAGE RAPIDE

## 🚀 Lancement de l'application

### Option 1 : Avec Maven (recommandé)
```bash
cd baccalaureat-javafx
mvn javafx:run
```

### Option 2 : Avec IDE (IntelliJ/Eclipse)
1. Importer le projet comme projet Maven
2. Attendre le téléchargement des dépendances
3. Exécuter la classe `MainApp.java`

---

## 🎯 UTILISATION

### 🎮 Mode Solo
1. Cliquez sur **"Mode Solo"**
2. Une lettre aléatoire est générée
3. Vous avez 60 secondes pour remplir tous les champs
4. Cliquez sur **"Valider mes réponses"** pour voir votre score
5. Cliquez sur **"Nouvelle lettre"** pour recommencer

**💡 Astuce** : Le système vérifie si vos mots correspondent aux catégories !

---

### 🌐 Mode Multijoueur

#### 👨‍💼 Pour HÉBERGER une partie
1. Cliquez sur **"Mode Multijoueur"** → **"Créer une partie"**
2. Configurez :
   - **Port** : Laissez 5000 (ou changez si nécessaire)
   - **Durée** : Temps de jeu en secondes (ex: 60)
3. Cliquez sur **"Démarrer le serveur"**
4. **Partagez votre adresse IP** aux autres joueurs
   - Windows : `ipconfig` dans cmd
   - Mac/Linux : `ifconfig` dans terminal
   - Exemple : `192.168.1.10`

#### 👥 Pour REJOINDRE une partie
1. Cliquez sur **"Mode Multijoueur"** → **"Rejoindre une partie"**
2. Remplissez :
   - **IP serveur** : L'adresse IP de l'hôte (ex: 192.168.1.10)
   - **Port** : 5000 (ou celui choisi par l'hôte)
   - **Pseudo** : Votre nom de joueur
3. Cliquez sur **"Rejoindre la partie"**
4. Attendez que la partie commence
5. Remplissez vos réponses et cliquez sur **"Envoyer mes réponses"**
6. Les scores seront affichés automatiquement à la fin

**💡 Astuce** : Vous pouvez modifier vos réponses et les renvoyer avant la fin du temps !

---

### 📚 Gérer les Catégories
1. Cliquez sur **"Gérer les catégories"**
2. Pour **ajouter** : Tapez le nom et cliquez "Ajouter"
3. Pour **modifier** : Sélectionnez dans la table, modifiez et cliquez "Modifier"
4. Pour **supprimer** : Sélectionnez et cliquez "Supprimer"

**Catégories reconnues** (avec validation spéciale) :
- Pays
- Ville
- Animal
- Métier / Profession
- Prénom fille
- Prénom garçon

---

### ⚙️ Paramètres

#### Mode de validation
- **RELAX** : Accepte les noms propres sans vérifier l'API (plus rapide, idéal hors-ligne)
- **STRICT** : Vérifie tout via API (plus précis, nécessite internet)

#### Configuration multijoueur
- Changez le port et la durée par défaut

#### Apparence
- Choisissez votre thème préféré
- Activez/désactivez les animations

#### Effacer le cache
- Supprime tous les mots déjà validés (utile pour repartir à zéro)

**💡 N'oubliez pas de cliquer sur "Sauvegarder" !**

---

## ⚠️ PROBLÈMES COURANTS

### "Erreur de connexion" en mode multijoueur
- ✅ Vérifiez que le serveur est bien démarré
- ✅ Vérifiez l'adresse IP (doit être celle du serveur, pas 127.0.0.1)
- ✅ Vérifiez que le port est le même
- ✅ Vérifiez votre pare-feu (autorisez Java)

### "Aucune catégorie dans la DB"
- ✅ Ajoutez d'abord des catégories via "Gérer les catégories"

### "API indisponible"
- ✅ Vérifiez votre connexion internet
- ✅ Passez en mode RELAX dans les paramètres

---

## 🏆 SYSTÈME DE POINTS

- **10 points** : Mot valide (par défaut)
- **20 points** : Mot unique dans la partie multijoueur (par défaut)
- **0 points** : Mot invalide ou ne correspondant pas à la catégorie

**Les points sont configurables dans les Paramètres !**

---

## 🎯 EXEMPLES DE MOTS VALIDES

### Lettre : A

| Catégorie | ✅ Valide | ❌ Invalide |
|-----------|-----------|-------------|
| Pays | Allemagne, Argentine | A123 (chiffres) |
| Ville | Alger, Amsterdam | A (trop court) |
| Animal | Aigle, Antilope | A2 (chiffres) |
| Métier | Architecte, Avocat | Art1 (chiffres) |
| Prénom fille | Alice, Amélie | A-123 (chiffres) |
| Prénom garçon | Antoine, Alexandre | A$ (caractères spéciaux) |

---

## 📝 NOTES IMPORTANTES

1. **Internet requis** : Seulement en mode STRICT pour la validation API
2. **Base de données** : Les mots validés sont mis en cache localement
3. **Multijoueur** : Fonctionne uniquement sur le même réseau local (LAN)
4. **Paramètres** : Sauvegardés dans `config.properties`

---

## 🆘 BESOIN D'AIDE ?

1. Consultez le **README.md** pour la documentation complète
2. Consultez le **CHANGELOG.md** pour voir toutes les fonctionnalités
3. Vérifiez les logs dans la console pour les erreurs

---

## 🎉 AMUSEZ-VOUS BIEN !

Le jeu du Baccalauréat est maintenant prêt à l'emploi !

**Bon jeu ! 🎮**

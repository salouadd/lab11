Ce projet est une application Android de géolocalisation en temps réel utilisant la bibliothèque OpenStreetMap (osmdroid).
Voici une description détaillée de ses composants et de son fonctionnement :
1. Objectif principal
L'application affiche une carte interactive et suit la position géographique de l'utilisateur de manière dynamique. Contrairement à Google Maps, ce projet utilise OpenStreetMap, ce qui permet de s'affranchir de toute clé API payante ou restrictive.
2. Fonctionnalités clés
•
Affichage de carte interactive : Grâce à osmdroid, l'utilisateur peut naviguer, zoomer (via multi-touch) et explorer la carte du monde entier.
•
Suivi GPS en temps réel : L'application utilise le LocationManager d'Android pour écouter les changements de position. Elle est configurée pour utiliser le NETWORK_PROVIDER (Wi-Fi/Antennes mobiles) pour une détection rapide, même à l'intérieur.
•
Marqueur dynamique : Un marqueur unique ("Ma Position") est affiché sur la carte. Au lieu de créer de nouveaux marqueurs à chaque mouvement, le code met à jour la position du marqueur existant pour éviter de surcharger la mémoire.
•
Caméra intelligente : La carte s'anime et se centre automatiquement sur la nouvelle position de l'utilisateur à chaque mise à jour (animateTo).
•
Gestion des permissions : Le projet intègre la logique moderne de demande de permissions "au runtime" pour la localisation précise (ACCESS_FINE_LOCATION).
Alerte GPS : Si le GPS est désactivé sur le téléphone, l'application affiche une boîte de dialogue (AlertDialog) proposant à l'utilisateur d'aller directement dans les paramètres pour l'activer.
3. Stack Technique
•
Langage : Java.
•
Bibliothèque de Cartographie : osmdroid (v6.1.20).
•
Composants Android :
◦
MapView : Le composant UI qui affiche les tuiles de la carte.
◦
LocationManager : Le service système pour récupérer les coordonnées GPS.
◦
PreferenceManager : Utilisé par osmdroid pour gérer le cache local des cartes.
•
SDK : Compilé avec le SDK 36 (Android 15+) pour assurer la compatibilité avec les versions les plus récentes d'Android.
4. Avantage du projet

Le point fort de cette implémentation est sa gratuité totale et sa facilité de déploiement, car elle ne nécessite aucune configuration complexe sur la console Google Cloud. C'est un projet idéal pour apprendre la manipulation des capteurs GPS et l'intégration de vues personnalisées complexes.


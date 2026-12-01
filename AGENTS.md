# ATOUTIA — Directives de travail

## Confirmations solo aux couleurs du club — 1er décembre 2026

Les confirmations de carte et de nouvelle partie reprennent le vert nuit, l’ivoire et le pique doré du club. La carte en lecture seule est à gauche, avec validation et Annuler à droite ; son aperçu grandit avec ses caractères. La nouvelle partie présente séparément le remplacement de la partie, la conservation des statistiques et les PNJ choisis, dans une zone défilante avec actions fixes. Les boutons conservent une cible de 48 dp minimum, une validation dorée et une annulation bordée.

Chaque fenêtre transmet la densité de texte de l’écran appelant et applique/restaure sa politique d’icônes système. Les callbacks, la vérification révision/mode/carte autorisée, le verrou busy, l’annulation du choix à une nouvelle révision et la confirmation explicite de remplacement restent au même endroit dans OfflineSoloScreen. Moteur, bundle, PNJ, replay, stockage et préférences sont inchangés. Les fenêtres d’incident et de sauvegarde restent hors de ce lot.

Un instrumenté supplémentaire vérifie les deux fenêtres à texte 1,3/2, la densité réellement utilisée, l’aperçu entier et sans action, les cibles et limites des boutons, les actions fixes pendant le défilement, le blocage pendant busy, Annuler et le retour Android sans validation. Les contrôles existants avec moteur réel continuent de vérifier aucune écriture à l’annulation, un seul coup validé, nouvelle partie confirmée et statistiques conservées. Attendus : 272 JVM, 97 instrumentés dont 34 paysage et 10 paramètres/tutoriel, 69 captures. SHA final, inspection et résultats réels dans la [PR du lot](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Afeat%2Fsolo-club-confirmations).

Les journaux CI exposent également les quatre PNG synthétiques de confirmation, encodés et découpés avec les marqueurs ATOUTIA_NATIVE_PREVIEW, pour permettre leur inspection à distance sans espace local. Les captures restent dans l’artefact habituel ; aucune donnée d’application n’est ajoutée aux journaux.

Socle `906eefe` (PR nº 72) ; résultats des contrôles après fusion dans sa [conversation](https://github.com/sgramtinne-code/atoutia/pull/72). Backend, online et diffusion restent en pause. Aucun SDK local ni essai appareil assistant revendiqué. Après livraison : depuis ⋯, ouvrir Nouvelle partie solo puis Annuler pour garder la partie actuelle. Pour voir la confirmation de carte, activer Confirmer mes cartes dans les paramètres, revenir au solo et toucher une carte autorisée ; Annuler garde la carte en main. Aucune nouvelle partie ni match complet imposé.

## Noms des personnages dans les styles solo — 1er décembre 2026

La description de la table Variés utilise Marcel prudent, Éloïse solidaire et Samir audacieux. Paramètres et menu Votre table lisent le même libellé ; le remplacement particulier des noms dans les paramètres est supprimé. La présentation de partie ne conserve plus Joueur 2/3/4 dans cette description. Identifiants de politiques, décisions PNJ, préférences encodées, replays et sauvegardes restent inchangés.

Le scénario paysage existant utilise désormais la vraie description de SoloBotTable plutôt qu’un texte recopié. Le parcours instrumenté avec moteur embarqué contrôle aussi les prénoms après confirmation d’une nouvelle partie Variés ; ses vérifications de politique sauvegardée et de statistiques restent actives. Aucun test supplémentaire : attendus 272 JVM, 96 instrumentés dont 34 paysage et 65 captures synthétiques. Résultats réels et SHA final dans la [PR du correctif](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Afix%2Fsolo-character-style-labels).

Socle `1ad7dd6` (PR nº 71), trois CI après fusion revérifiées success : [moteur/backend](https://github.com/sgramtinne-code/atoutia/actions/runs/46701558726), [Android](https://github.com/sgramtinne-code/atoutia/actions/runs/46701558716), [UI](https://github.com/sgramtinne-code/atoutia/actions/runs/46701558885). Backend, online et diffusion restent en pause. Aucun essai appareil assistant revendiqué. Après livraison : reprendre le solo, ouvrir ⋯ et faire défiler Les joueurs. Pour une table Variés, les trois noms correspondent aux portraits. Les autres tables conservent leur description ; aucune nouvelle partie ni match complet imposé.

## Options et bilan solo aux couleurs du club — 1er décembre 2026

Le menu « Votre table » reprend le vert nuit, l’ivoire et le pique doré du club. Le contrat reste en tête ; repères de la donne et joueurs sont séparés par des titres et filets. Fermer garde une cible de 48 dp hors du défilement. Les détails restent consultables sans déplacer la main. Le texte sur les joueurs décrit leurs rôles sans détail d’implémentation.

Le bilan de donne solo reçoit explicitement la même palette, depuis les options comme depuis la fin de partie. Sa fermeture reste fixe et ses points restent ceux du snapshot autoritaire. Le composant partagé conserve son thème historique par défaut pour le code online. Les icônes système suivent chaque fenêtre active et leur politique précédente est restaurée à sa fermeture.

La densité de texte de l’écran appelant est transmise explicitement aux fenêtres solo. Le test vérifie la taille réellement utilisée par le rendu du titre et du bilan. Un instrumenté supplémentaire couvre le menu et son bilan imbriqué, les textes 1,3/2, les thèmes système clair/sombre, les points affichés, le retour fixe et ses cibles, le maintien de la main, la protection de nouvelle partie pendant un envoi et l’absence de cette action après fin de match. La demande de nouvelle partie conserve le callback et la confirmation du contrôleur hôte ; aucune sauvegarde n’est remplacée par la présentation. Attendus : 34 paysage, 96 instrumentés, 64 captures et 272 JVM. Résultats réels et SHA final dans la [PR du lot](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Afeat%2Fsolo-club-table-options).

Socle `a1f799a` (PR nº 70), trois contrôles après fusion revérifiés success : [moteur/backend](https://github.com/sgramtinne-code/atoutia/actions/runs/46473394600), [Android](https://github.com/sgramtinne-code/atoutia/actions/runs/46473394566), [UI](https://github.com/sgramtinne-code/atoutia/actions/runs/46473394592). Aucun changement du moteur, bundle, PNJ, replay, stockage ou préférences. Backend, online et diffusion restent en pause. Aucun essai appareil assistant revendiqué. Après livraison : reprendre le solo, ouvrir ⋯, consulter et faire défiler Votre table, ouvrir un bilan s’il existe, fermer les fenêtres puis reprendre le jeu. Aucune nouvelle partie ni match complet imposé.

## Main agrandie solo aux couleurs du club — 30 novembre 2026

La fenêtre Main ↗ du solo utilise désormais les panneaux vert nuit, le texte ivoire et les accents dorés du club. Le pique de marque et le nombre de cartes complètent son bandeau ; Fermer garde une cible de 48 dp et reste fixe pendant le défilement. Une à quatre cartes sont centrées horizontalement et verticalement dans la zone disponible. Les grandes mains conservent leur grille adaptable et défilante. L’ordre regroupé par couleur reste partagé avec le bandeau de partie.

Ce rendu est activé explicitement par la scène solo. La fenêtre partagée garde son thème système et sa grille historique pour le code online conservé. La politique des icônes système cible la fenêtre de dialogue active et restaure sa valeur à la fermeture. Les cartes gardent leurs dimensions, papier et encres. Sélection, actions autorisées, protection pendant un envoi, mise à jour du tour et fermeture restent gérées par les mêmes conditions et callbacks. Aucun changement de moteur, bundle, PNJ, stockage ou préférences.

Un scénario instrumenté supplémentaire vérifie une, deux, quatre et huit cartes, le centrage des petites mains, la surface sombre sous thème système clair, le retour fixe et ses cibles, puis les transitions jouer/attendre/envoi en cours et la soumission unique de la bonne carte. Les tests existants de regroupement, de grande grille, de lecture des plis et de fermeture restent actifs. Attendus : 33 paysage, 95 instrumentés, 61 captures synthétiques et 272 JVM. Le SHA final et les résultats réels sont consignés dans la [PR du lot](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Afeat%2Fsolo-club-hand-dialog). Aucun essai appareil assistant revendiqué ni observation privée publiée.

Socle `81780ab` (PR nº 69), trois CI après fusion réussies : [moteur/backend](https://github.com/sgramtinne-code/atoutia/actions/runs/46467251600), [Android](https://github.com/sgramtinne-code/atoutia/actions/runs/46467251655), [UI](https://github.com/sgramtinne-code/atoutia/actions/runs/46467251661). Backend, online, diffusion et entraînement GPU restent en pause. Après livraison : reprendre le solo, ouvrir Main ↗, fermer puis rouvrir et jouer une carte autorisée ; vérifier les petites mains lorsqu’elles se présentent naturellement, sans nouvelle partie ni partie complète imposée.

## Main solo regroupée par couleur — 30 novembre 2026

Les cartes solo sont regroupées par couleur dans le bandeau et dans la main agrandie. L’atout connu passe en tête ; les autres groupes suivent pique, cœur, trèfle, carreau. Sans atout, ce même ordre visuel est utilisé aux enchères. À l’intérieur d’une couleur, l’ordre fourni par le moteur est conservé : ce regroupement ne prétend pas classer la force des cartes.

Une copie stable et mémorisée de la main est utilisée uniquement par la présentation. Nombre, identité, ensemble des cartes autorisées, commandes et ordre des enchères restent conservés. La liste du snapshot n’est pas modifiée. Aucun changement des règles, du bundle, des décisions PNJ, des sauvegardes ou des préférences. Le parcours online garde sa présentation existante.

Un scénario instrumenté supplémentaire couvre les groupes à 640 × 320 et 820 × 400 dp/texte 1,3, le passage enchères/atout connu, la cohérence avec la main agrandie et l’identité exacte de la carte soumise. Les cartes interdites et l’envoi en cours restent bloqués. L’ancienne assertion des cibles séparées utilise désormais l’ordre des positions affichées ; son contrôle de non-chevauchement est conservé. Attendus : 32 paysage, 94 instrumentés, 59 captures synthétiques et 272 JVM. Le SHA final et les résultats réels sont consignés dans la [PR du lot](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Afeat%2Fsolo-hand-grouping). Aucun essai appareil assistant revendiqué ni observation privée publiée.

Socle `5ccc1c7` (PR nº 68), code validé avant fusion : 614 moteur, 643 backend, 28 offline, 272 JVM et 93 instrumentés. Les résultats des contrôles après fusion sont consignés dans la [PR nº 68](https://github.com/sgramtinne-code/atoutia/pull/68). Backend, online, diffusion et entraînement GPU restent en pause. Après livraison : reprendre le solo, vérifier les groupes de couleurs et l’atout en tête, ouvrir Main ↗ et jouer une carte autorisée, puis revenir et reprendre ; aucune nouvelle partie ni partie complète imposée.

## Lecture du pli terminé en solo — 30 novembre 2026

Les quatre cartes du pli résolu restent brièvement sur la table ; le gagnant est nommé et sa carte bordée d’or. L’affichage dure 2,2 s en Tranquille, 1,4 s en Normal et 0,8 s en Rapide. Durant cette présentation, aucune carte ou enchère n’est envoyée et les PNJ attendent ; accueil, main en lecture seule et options restent disponibles. À la huitième levée, la nouvelle donne ou le résultat final attend la fin de cet affichage. L’atout affiché reste celui du pli montré ; les nouvelles cartes n’apparaissent qu’ensuite.

Le moteur conserve une copie publique de son résultat autoritaire (donne, numéro, atout, gagnant et quatre cartes jouées), reconstruite par replay. Seule l’enveloppe locale du bundle l’expose ; les DTO HTTP/online restent inchangés. Android valide sa structure sans recalculer de règle ou de point. Le résultat est sauvegardé normalement avant la pause visuelle ; aucune commande d’acquittement ni écriture n’est ajoutée à son expiration. La reprise initialise le résultat déjà vu sans rejouer la pause. Une sortie dispose le runtime et annule la continuation. Une erreur de sauvegarde garde sa priorité et n’entraîne pas de réexécution du coup. Les formats, politiques PNJ, règles versionnées et empreintes des replays restent conservés.

Deux tests moteur, un test offline et deux tests JVM supplémentaires vérifient le résultat, le huitième pli, la fin de match, les replays et le décodage ancien/invalide. Trois instrumentés supplémentaires couvrent le pli réel, les taps bloqués même dans la main agrandie, la reprise, la sortie pendant la pause et l’affichage final. Attendus : 614 moteur, 643 backend, 28 offline, 272 JVM, 93 instrumentés et 56 captures synthétiques. Le SHA final et les résultats réels sont consignés dans la [PR du lot](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Afeat%2Fsolo-trick-reading). Aucun essai appareil assistant revendiqué ni observation privée publiée.

Socle `fc92750` (PR nº 67), trois contrôles après fusion réussis : [moteur/backend](https://github.com/sgramtinne-code/atoutia/actions/runs/46360731328), [Android](https://github.com/sgramtinne-code/atoutia/actions/runs/46360731243), [UI](https://github.com/sgramtinne-code/atoutia/actions/runs/46360731332). Backend, online, diffusion et entraînement GPU restent en pause. Après livraison : reprendre le solo, jouer quelques plis et vérifier les quatre cartes/gagnant avant la suite, puis revenir à l’accueil et reprendre ; aucune nouvelle partie ni partie complète imposée.

## Tutoriel aux couleurs du club — 30 novembre 2026

Le tutoriel rejoint l’accueil, la table, les paramètres et le profil : vert nuit, ivoire et or, leçon mise en avant, question séparée et réponses entières sélectionnables avec rôle radio. Un statut textuel et une annonce accessible accompagnent une réponse correcte ou incorrecte. Le retour reste fixe ; deux panneaux défilants indépendants sont utilisés en paysage large, une colonne sur écran compact ou à texte augmenté. Le titre indique la leçon sur sept, y compris à texte 200 %.

Les sept leçons gardent leurs règles documentaires 0.1.3 et leurs réponses attendues. Le dernier chapitre cite « Jouer en solo » dans le parcours de production ; le menu de développement online opt-in garde son libellé historique. Suivant/Terminer exige toujours une bonne réponse, Précédent reste disponible après la première leçon, un changement de leçon remet la réponse et le défilement à zéro. La leçon et la réponse utilisent toujours rememberSaveable. Aucun accès aux statistiques, préférences, replay, runtime ou réseau n’est ajouté.

Deux tests instrumentés supplémentaires couvrent le retour fixe, les cibles de 48 dp, les textes complets à 820 × 400/640 × 320 dp et texte 1,3/2, la sélection, la navigation et la restauration d’une bonne ou mauvaise réponse. Le parcours complet existant reste actif. Attendus : 9 paramètres/tutoriel, 6 profil, 31 paysage, 5 visuels, 90 instrumentés et 52 captures synthétiques. Le SHA final et les résultats réels sont consignés dans la [PR du lot](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Afeat%2Fsolo-club-tutorial). Aucun essai appareil assistant revendiqué ; les observations privées restent hors du dépôt.

Socle `30e78cf` (PR nº 66), trois contrôles après fusion réussis : [moteur/backend](https://github.com/sgramtinne-code/atoutia/actions/runs/46303406881), [Android](https://github.com/sgramtinne-code/atoutia/actions/runs/46303407070), [UI](https://github.com/sgramtinne-code/atoutia/actions/runs/46303406887). Backend, online, diffusion et entraînement GPU restent en pause. Après livraison : ouvrir Tutoriel, choisir une mauvaise puis une bonne réponse, avancer, revenir au menu et reprendre le solo ; aucune nouvelle partie ni partie complète imposée. Ensuite : confort et lisibilité des transitions de partie.

## Statistiques et profil aux couleurs du club — 29 novembre 2026

Les statistiques solo et le profil adoptent le vert nuit, l’ivoire et l’or du club. Le bilan distingue les compteurs et la dernière partie ; le profil met en avant le palier, sa progression et les six objectifs. Le retour reste fixe et accessible pendant le défilement et la lecture. Sur paysage large, le profil dispose de deux panneaux défilants indépendants ; un écran compact ou à texte augmenté utilise une colonne. À texte 200 %, les titres courts réservent la place aux résultats.

Ce lot reste en lecture seule : mêmes compteurs, arrondi du taux de victoire, paliers et objectifs. Le lecteur existant garde son exécution IO, sa gestion d’erreur et son réessai ; aucune écriture de statistiques, nouveau runtime, migration ou modification de replay. Chargement, résultat vide et erreur suivent aussi l’identité du club. Les anciennes assertions de navigation sont adaptées au retour désormais fixe ; les protections du replay et de l’overlay sont conservées.

Deux scénarios instrumentés supplémentaires couvrent les cibles de 48 dp, le retour fixe, l’accès aux six objectifs à 820 × 400/640 × 320 dp et texte 1,3/2, l’absence de relecture pendant le défilement et la sortie pendant une lecture bloquée. Attendus : 6 tests profil, 31 paysage, 7 paramètres/tutoriel, 5 visuels, 88 instrumentés et 47 captures synthétiques. Le SHA final et les résultats réels sont consignés dans la [PR du lot](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Afeat%2Fsolo-club-profile). Aucun essai appareil assistant revendiqué ; aucune observation privée publiée.

Socle `2585d98` (PR nº 65), trois CI après fusion réussies : [moteur/backend](https://github.com/sgramtinne-code/atoutia/actions/runs/46299329461), [Android](https://github.com/sgramtinne-code/atoutia/actions/runs/46299329395), [UI](https://github.com/sgramtinne-code/atoutia/actions/runs/46299329389). Online, backend, diffusion et entraînement GPU restent en pause. Après livraison : consulter Statistiques solo, ouvrir Mon profil solo, faire défiler les objectifs, revenir puis reprendre le solo ; aucune partie complète ni nouvelle partie imposée. Prochaine harmonisation : tutoriel, puis revue du confort et des transitions de partie.

## Paramètres solo aux couleurs du club — 29 novembre 2026

Les paramètres utilisent le vert nuit, l’ivoire et l’or de l’accueil et de la table. Le retour à l’accueil reste fixe pendant le défilement. Les styles PNJ, le rythme et la confirmation disposent de grandes lignes sélectionnables ; deux panneaux défilants sont proposés en paysage large et une colonne sur écran compact ou à texte augmenté. À texte 200 %, le titre est raccourci en « Réglages » et les choix précèdent les longues explications ; la première option reste visible dès l’ouverture. Un statut fixe annonce l’enregistrement ou son échec. La sélection précédente reste affichée jusqu’à une écriture réussie ; les commandes et le retour sont bloqués pendant cette écriture.

Le rendu est séparé du contrôleur existant. Les valeurs, délais, politiques et formats de préférences sont conservés. Le style Variés nomme Marcel, Éloïse et Samir dans sa description, sans changer leurs décisions. Les explications gardent le périmètre d’application : rythme et confirmation au prochain accès au solo, style à la prochaine nouvelle partie. Le chargement et son erreur suivent aussi l’identité sombre. La politique des icônes système vise la fenêtre active, y compris dans un dialogue de paramètres.

Deux tests instrumentés supplémentaires couvrent le retour fixe et les cibles à 820 × 400/640 × 320 dp, texte 1,3 et 2, puis les lignes complètes pendant une écriture bloquée, un échec et un réessai. Les suites de sauvegarde atomique, reprise, styles PNJ et overlay restent actives ; les assertions de retour sont adaptées à sa position désormais fixe. Attendus : 31 paysage, 7 paramètres/tutoriel, 5 visuels, 86 instrumentés et 42 captures synthétiques. Le SHA final et les résultats sont consignés dans la [PR du lot](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Afeat%2Fsolo-club-settings). Aucune installation appareil assistant revendiquée ni observation privée publiée.

Socle `7c10cc3` (PR nº 64), trois contrôles après fusion réussis : [moteur/backend](https://github.com/sgramtinne-code/atoutia/actions/runs/46289097459), [Android](https://github.com/sgramtinne-code/atoutia/actions/runs/46289097493), [UI](https://github.com/sgramtinne-code/atoutia/actions/runs/46289097460). Moteur, bundle, PNJ, replay, statistiques et confirmations de nouvelle partie sont conservés. Backend, online, diffusion et entraînement GPU restent en pause. Après livraison : ouvrir les paramètres, modifier un réglage de confort, revenir à l’accueil puis rouvrir les paramètres et reprendre le solo ; aucune partie complète ni nouvelle partie imposée.


## Accueil du club et marque vectorielle — 29 novembre 2026

L’accueil de production solo prolonge désormais la scène de partie : fond vert nuit, texte ivoire, action principale dorée et portraits locaux de Marcel, Éloïse et Samir. L’entrée « Jouer en solo » délègue toujours au parcours de reprise existant ; le menu ne lit pas de sauvegarde et ne crée pas de runtime. Statistiques solo, Paramètres et Tutoriel gardent leurs destinations. Les grandes tailles de texte adoptent une colonne défilante et conservent l’action principale visible. L’accueil de développement online opt-in conserve son rendu historique.

La palette du club et la politique des icônes système sont partagées dans `ui/theme/AtoutiaClub.kt`. Le pique de marque est dessiné localement en vecteurs, avec une couleur stable dans l’accueil et le bandeau de partie. La restauration des barres système supprime les deux safe calls Kotlin inutiles du lot précédent sans masquer d’avertissement. Les portraits existants sont réutilisés ; aucune nouvelle génération ou dépendance distante.

Le scénario visuel supplémentaire vérifie le menu à 820 × 400 dp/texte 1,3, ses cibles et textes complets, le contraste clair/sombre et la restauration des icônes système à la sortie. Les contrôles du menu à 640 × 320 dp/texte 1,3 et 2 restent actifs. Attendus : 31 paysage, 5 visuels, 84 instrumentés et 38 captures synthétiques. Le SHA final et les résultats de CI seront consignés dans la [PR du lot](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Afeat%2Fsolo-club-home). Aucune installation appareil assistant revendiquée ; les observations privées ne sont pas publiées.

Socle `dbac42e` (PR nº 63), avec trois CI après fusion réussies : [moteur/backend](https://github.com/sgramtinne-code/atoutia/actions/runs/46277574592), [Android](https://github.com/sgramtinne-code/atoutia/actions/runs/46277574504), [UI](https://github.com/sgramtinne-code/atoutia/actions/runs/46277574509). Les règles, PNJ, bundle, replay AtomicFile, statistiques et confirmations sont conservés. Backend, online, diffusion et entraînement GPU restent en pause. Contrôle après mise à jour : revenir à l’accueil depuis le solo, consulter les trois destinations secondaires puis reprendre la partie existante, sans effacer les données.


## Refonte de la scène solo — 29 novembre 2026

Le solo adopte une composition propre : scène vert nuit, tapis ovale sur toute la largeur, portraits originaux de Marcel, Éloïse et Samir, et main complète fixe en bas. L’ancien écran avec table à gauche et commandes à droite reste réservé au code online en pause. Les sections visuelles historiques ci-dessous ne décrivent donc plus la disposition solo courante.

Le bandeau garde scores, objectif, atout, accueil, main agrandie et options. Les quatre choix d’enchère restent visibles en grille, dans l’ordre du moteur. Le contrat détaillé, le bilan précédent, les styles PNJ et la nouvelle partie sont regroupés dans « Votre table », avec fermeture fixe et contenu défilant. Les confirmations et callbacks existants restent actifs. Les cartes de la main ont des cibles séparées, au moins 54 × 76 dp ; leur zone ne défile pas avec les détails. Les portraits sont locaux et décoratifs, sans changement de politique PNJ ou promesse d’IA entraînée.

Les assertions de disposition propres au solo sont adaptées à cette refonte volontaire ; les garanties d’actions légales, reprise, stockage et statistiques restent vérifiées. Trois scénarios paysage supplémentaires couvrent la main à 640 × 320 et 820 × 400 dp/texte 1,3, les portraits, les cibles, les callbacks, les quatre enchères sans défilement et le résultat final. Attendus : 31 paysage, 83 instrumentés, 37 captures synthétiques. Les résultats exacts, le SHA validé et la fusion sont consignés dans la [PR du lot](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Afeat%2Fsolo-table-redesign). Aucune validation Android locale assistant ou installation PC revendiquée.

Le socle main `eecf6cc` (PR nº 62) a ses trois contrôles réussis : [moteur/backend](https://github.com/sgramtinne-code/atoutia/actions/runs/46272877498), [Android](https://github.com/sgramtinne-code/atoutia/actions/runs/46272877536), [UI](https://github.com/sgramtinne-code/atoutia/actions/runs/46272877585). Règles, bundle TS, replay AtomicFile, styles et statistiques sont conservés. Online, backend, OVH, diffusion et entraînement GPU restent en pause. Après livraison, reprendre le solo sans effacer les données et vérifier la nouvelle scène, un pli, la main agrandie et les options. Ne pas publier d’observations privées d’appareil.


## Identité visuelle et hiérarchie des actions — lot suivant

La direction d’ATOUTIA est fixée dans la [charte visuelle](docs/VISUAL_IDENTITY.md) : club de belote contemporain, vert forêt, ivoire, encre et or doux, avec le pique comme signe de marque. La V1 reste centrée sur le solo et le visuel ; backend, diffusion publique et entraînement GPU restent en pause.

Branche `feat/solo-action-hierarchy` depuis `8453f19` ([PR nº 61 intégrée](https://github.com/sgramtinne-code/atoutia/pull/61)). Le composant partagé `AtoutiaActionButton` harmonise les actions du jeu avec des coins de 16 dp, des textes lisibles et une cible minimale de 48 dp. Prendre/rejouer sont pleins ; passer, agrandir la main, consulter/fermer un bilan et revenir sont bordés. L’ordre fourni par le moteur est conservé. L’accès à la main agrandie passe avant les détails du contrat dans les commandes défilantes, sans déplacer la main ni la table.

Deux tests paysage ajoutés couvrent l’ordre des enchères, les cibles et les taps désactivés en clair/sombre, puis l’accès à la main avant défilement à 640 × 360 dp/texte 1,3, l’ouverture/fermeture du dialogue, la main fixe et les transitions d’état. Les anciennes assertions restent conservées. La CI attend 28 paysage, 80 instrumentés et 33 captures. Pas de changement moteur, règles, PNJ, sauvegarde ou backend ; les confirmations de nouvelle partie et les protections d’envoi restent conservées.

Le statut du dernier SHA, les contrôles et la fusion sont consignés dans la [PR du lot](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Afeat%2Fsolo-action-hierarchy). Aucun SDK Android local assistant ni essai PC de ce nouveau lot revendiqué. Les observations privées restent hors du dépôt. Contrôle appareil après livraison : reprendre le solo, ouvrir la main agrandie, puis vérifier les enchères sans terminer un match. Les transitions et les autres écrans seront harmonisés ensuite selon la charte.


## Finition du tapis et des places — lot visuel

Branche `feat/table-visual-polish` depuis le main `81dc05e` ([PR nº 60 intégrée](https://github.com/sgramtinne-code/atoutia/pull/60)). Son socle est confirmé par les trois CI de main : [moteur/backend](https://github.com/sgramtinne-code/atoutia/actions/runs/46264830821), [Android](https://github.com/sgramtinne-code/atoutia/actions/runs/46264830791), [UI](https://github.com/sgramtinne-code/atoutia/actions/runs/46264830795) : 612 moteur, 643 backend, 27 offline, 270 JVM, 75 instrumentés.

Le nouveau lot Android dessine un tapis vert éclairé, un léger tissage et un filet doré en vecteurs locaux. Le joueur courant conserve le texte « À jouer », avec un badge crème et un contour doré. Les textes des places utilisent la largeur allouée et les marqueurs peuvent passer sur plusieurs lignes. La colonne centrale laisse davantage de place aux badges. Les cartes restent à leur taille et la main garde sa zone fixe. Sur une table d’enchères compacte, la carte retournée reste seule au centre pour libérer les quatre places ; son rôle est conservé pour l’accessibilité et les choix d’enchère restent dans leur panneau.

Aucun changement des règles, points, PNJ, bundle du moteur, sauvegardes, services réseau ou paramètres d’activation online. Les décorations ne sont pas interactives et n’exposent aucune donnée de jeu. Trois tests paysage ajoutés vérifient les quatre places, les marqueurs cumulés et présences à texte 1,3, l’absence de chevauchement et la main fixe, en clair/sombre pour le jeu. La couleur de l’atout suit le thème : en sombre, les enseignes noires utilisent le texte clair et les rouges la couleur contrastée du thème. Les quatre enseignes et l’atout inconnu sont contrôlés en clair/sombre, avec deux captures supplémentaires du vrai rendu solo sans présence réseau. La CI attend 26 tests paysage, 78 instrumentés et 30 captures synthétiques. Les assertions des anciennes suites restent conservées.

Les résultats exacts du dernier SHA, l’inspection visuelle et la fusion sont à vérifier dans la [PR du lot](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Afeat%2Ftable-visual-polish). Pas de SDK Android local assistant : les contrôles Android viennent de GitHub. Le contrôle appareil utile après livraison sera une reprise solo, quelques plis et l’ouverture de la main agrandie, sans backend ni match complet. Aucune donnée ou observation privée d’essai n’est publiée. Prochaine priorité : hiérarchie des commandes solo, puis transitions lisibles.


## Cap prioritaire — V1 solo hors ligne (29 novembre 2026)

La première version Google Play se concentre sur **le solo complet et la qualité visuelle**, sans compte ni backend. Le développement multijoueur et backend est suspendu ; le code est conservé pour une mise à jour ultérieure selon la demande et les moyens disponibles. Cette décision remplace les anciennes priorités multijoueurs ci-dessous. OVH, publication et entraînement GPU restent en pause.

L’accueil propose **Jouer en solo**, Statistiques solo, Paramètres et Tutoriel. L’entrée en ligne est masquée dans le parcours de production. Une ancienne destination ONLINE mémorisée ou restaurée revient au menu sans composer les services réseau, sans déconnexion et sans effacement de sauvegarde, statistiques ou référence de salon. Une destination SOLO existante garde sa reprise habituelle.

Le build debug est solo par défaut ; le code online reste accessible uniquement avec `-PATOUTIA_ONLINE_ENABLED=true` (ou la variable d’environnement homonyme). La release force toujours cette option à false, même si elle est fournie à true. Les anciennes procédures réseau sont des outils de développement opt-in, pas des prérequis de la V1.

Lot [PR nº 60](https://github.com/sgramtinne-code/atoutia/pull/60), branche `feat/solo-first-release`, depuis `364c10d` (PR nº 59 intégrée). Les deux tests de navigation ajoutés vérifient la destination ONLINE mémorisée/restaurée et l’absence d’appels réseau ; un test visuel vérifie le menu solo en clair/sombre à texte 1,3 et à texte 2. La configuration release est contrôlée malgré un opt-in debug true. Les anciennes assertions et la validation des fonctionnalités conservées restent actives. Les résultats exacts et le SHA final sont consignés dans la PR de ce lot ; ne pas confondre captures synthétiques, installation PC et publication Play Store.

Prochaine priorité après ce lot : table solo plus soignée, cartes, hiérarchie des actions et transitions lisibles ; puis confort des PNJ, tests appareils et préparation de diffusion. La force des PNJ n’est pas encore une difficulté mesurée. Aucun nouveau chantier backend n’est requis.


## Cap produit prioritaire confirmé — 28 octobre 2026

Clarification explicite du développeur après PR nº 18 : les **millions de parties concernent l'entraînement futur des PNJ dans l'IA Lab sur son PC NVIDIA RTX 5070**, pour des styles/méthodes de jeu variés, amusants, distrayants et par niveau. Ne plus les présenter comme une validation moteur manquante ou une campagne de CI. La priorité multijoueur de ce jalon est historique ; le cap du 29 novembre ci-dessus privilégie désormais le solo. Les lots de 1 000/10 000 déjà livrés restent des tests bornés, sans entraînement GPU. La CI reste bornée. Aucun entraînement ni installation GPU implicite. [Feuille de route IA](docs/AI_LAB_ROADMAP.md). Cette clarification remplace les formulations historiques contraires plus bas.

## Priorités et reprise

**Priorité révisée par le développeur le 30 octobre : reporter le déploiement OVH.** Poursuivre le multijoueur Android, la lisibilité et l’ergonomie pour les personnes âgées. L’entraînement des PNJ sur la RTX 5070 est en pause. Les millions de parties restent un sujet d’apprentissage, sans campagne massive dans la CI. Cette décision remplace l’ancien ordre qui plaçait l’IA après la bêta/diffusion. Ne pas demander de diagnostic VPS, créer de DNS ou reprendre OVH dans ce lot.

## Bilan de la dernière donne — PR nº 59 intégrée

Branche `feat/deal-summary`, depuis le main `1ab775e` ([PR nº 58 intégrée](https://github.com/sgramtinne-code/atoutia/pull/58)). Le moteur capture un bilan public à la résolution, avant le passage automatique à la donne suivante : contrat réussi/chuté, litige ou huit passes ; points réalisés Belote comprise ; points effectivement ajoutés ; capot, Belote et reports de litige. Android affiche ces valeurs sans recalculer les règles. Le bilan se consulte à la demande dans une fenêtre avec contenu défilant et fermeture fixe ; aucune commande de jeu ni nouvelle étape d’acknowledge n’est ajoutée.

Compatibilité : l’HTTP propose l’extension uniquement avec `X-Atoutia-Deal-Summary: 1`, après les contrôles d’authentification et de participation existants. Sans cet en-tête, les anciens clients reçoivent le même format public. Le nouveau décodeur Android accepte aussi un ancien backend sans bilan. Aucun seed, main adverse, historique privé ou secret dans le bilan. L’état conserve seulement le dernier bilan ; les anciens salons persistés sans ce champ attendent une nouvelle résolution. Les replays reconstruisent les bilans, y compris avec les règles legacy ; format de replay, enveloppes AtomicFile, politiques PNJ, actions et scores restent conservés.

Validation du code `1902b7c` : 612 tests moteur, 643 backend, 27 offline, 270 JVM et 72 instrumentés (23 paysage). Trois CI success : [moteur/backend](https://github.com/sgramtinne-code/atoutia/actions/runs/46261924436), [Android](https://github.com/sgramtinne-code/atoutia/actions/runs/46261924416), [UI](https://github.com/sgramtinne-code/atoutia/actions/runs/46261924412). Les 22 captures synthétiques sont collectées ; bilans contrat réussi, litige et huit passes inspectés. Bundle et continuations des anciennes politiques contrôlés. PR nº 59 fusionnée en `364c10d` ; les contrôles après fusion se lisent dans sa conversation. Aucune installation PC de ce lot revendiquée.

Suite : contrôle court en solo d’une fin de donne et de son bilan, sans match complet. Le développement online est désormais en pause ; conserver sa compatibilité sans poursuivre de nouvelles fonctionnalités réseau.

## Comprendre le contrat pendant la donne — PR nº 58

**Code Android validé : `c3fbd625281ef99292fba446e75f1dfe2f82f752`**, [PR nº 58](https://github.com/sgramtinne-code/atoutia/pull/58), branche `feat/android-contract-clarity`, depuis le main `cdf7861` (PR nº 57 intégrée). Les trois CI de push de ce main ont été revérifiées **success** le 29 novembre 2026 ([moteur/backend](https://github.com/sgramtinne-code/atoutia/actions/runs/43695006906), [Android](https://github.com/sgramtinne-code/atoutia/actions/runs/43695007006), [UI](https://github.com/sgramtinne-code/atoutia/actions/runs/43695006972)). Le statut de fusion de la PR nº 58, le SHA de main et les contrôles après fusion sont à lire dans sa conversation ; toujours reprendre le main courant.

Pendant le jeu, un encart défilant indique **Votre équipe prend / Votre équipe défend**, identifie le preneur (vous, partenaire ou adversaire, avec J1–J4) et explique la comparaison des points de la donne, Belote comprise, ainsi que l’égalité/litige. Le score du HUD reste celui de la partie. Aucun seuil de contrat, point courant ou résultat n’est calculé en Kotlin. Les DTO publics existants suffisent ; un vrai bilan de donne nécessiterait des données autoritaires supplémentaires et reste futur.

L’encart partage le rendu solo/online. Il disparaît aux enchères, sans preneur connu, après une donne terminée ou une fin normale/par forfait. Les incidents et la reprise restent prioritaires dans les commandes défilantes. Les marges verticales de la main compacte sont réduites pour rendre le titre entier sur un écran bas ; les cartes gardent leur taille et la main reste fixe pendant le défilement. Les textes de l’encart utilisent leur largeur allouée pour éviter les débordements de mesure.

| CI sur le code `c3fbd62` | Résultat vérifié le 29 novembre 2026 | Portée |
| --- | --- | --- |
| [Moteur/backend 46255904773](https://github.com/sgramtinne-code/atoutia/actions/runs/46255904773) | success | 601 moteur, 640 backend, 26 offline ; typechecks/builds, bundle et scénarios synthétiques |
| [Android 46255904798](https://github.com/sgramtinne-code/atoutia/actions/runs/46255904798) | success | 266 JVM sans échec/erreur/ignoré, APK debug/test/release, lint : 14 avertissements et 1 suggestion, aucun masquage |
| [Android UI 46255904921](https://github.com/sgramtinne-code/atoutia/actions/runs/46255904921) | success | 69 instrumentés API36, dont 20 paysage et 12 invitations |

Les deux nouveaux tests couvrent les seize couples place/preneur, les transitions, la main fixe, le titre entièrement contenu dans la zone défilante et les textes complets à 240 dp/texte 1,3. Les assertions existantes sont conservées. Les **19 captures synthétiques** de l’[artefact 15308193430](https://github.com/sgramtinne-code/atoutia/actions/runs/46255904921/artifacts/15308193430) ont été collectées ; `contract-game.png`, `contract-taking.png` et `contract-defense.png` ont été inspectées. Les résultats finaux, la reprise et le vrai moteur solo passent aussi leurs contrôles existants.

La clôture documentaire ne change pas les sources, tests, fixtures, dépendances ou workflows de ce code validé. Vérifier les CI réellement déclenchées sur la tête finale avant fusion. Aucune installation PC ni compatibilité universelle revendiquée. Contrôle court après `install -r` : ouvrir le solo, reprendre une sauvegarde si elle existe, attendre un contrat connu puis faire défiler les commandes pour lire le rôle et le preneur. Les cartes restent à leur place pendant ce défilement ; aucune nouvelle partie complète requise. Les observations PC restent privées. Le bilan détaillé de donne demeure le candidat suivant, à concevoir avec des données autoritaires et sans inférence depuis les seuls totaux de partie.

## Scores et équipes pendant le jeu — PR nº 57

**PR nº 57 intégrée en `cdf7861`**, code Android validé `43177900488299373441bca83d558ded7687150b`. Les trois CI après fusion sont réussies et ont été revérifiées le 29 novembre 2026 (liens ci-dessus). Reprendre depuis le main courant, sans forcer un ancien commit applicatif.

Le HUD présente **Votre équipe / Adversaires** depuis la place locale, les totaux autoritaires et **Objectif** séparément. En paysage, les deux scores sont l’un sous l’autre, à côté de l’objectif et de l’atout. La table indique **Vous / Partenaire / Adversaire** avec J1–J4 et les marqueurs de donneur, preneur et tour. Les détails donne/donneur/preneur/révision sont conservés dans les commandes défilantes, après les actions ; la main garde son emplacement fixe. Solo et multijoueur partagent ce rendu. Aucun calcul de points ou de victoire ajouté à Android.

| CI sur le code `4317790` | Résultat vérifié | Portée |
| --- | --- | --- |
| [Moteur/backend 43693350729](https://github.com/sgramtinne-code/atoutia/actions/runs/43693350729) | success | 601 moteur, 640 backend, 26 offline ; typechecks/builds, bundle, simulations bornées et SQLite synthétique |
| [Android 43693350725](https://github.com/sgramtinne-code/atoutia/actions/runs/43693350725) | success | 266 JVM, zéro échec/erreur/ignoré ; APK debug/test/release et lint, 13 avertissements et 1 suggestion existants |
| [Android UI 43693350715](https://github.com/sgramtinne-code/atoutia/actions/runs/43693350715) | success | 67 instrumentés sur AVD API36, dont 18 paysage et 12 invitations |

Deux nouveaux tests paysage vérifient les quatre places, une mise à jour du snapshot, les scores à quatre chiffres, les textes à 1,3 et le HUD empilé avec atout/preneur inconnus. Le contrôle des textes vérifie contenu complet, absence d’ellipse, limites de ligne et de viewport ; seule une tolérance de 0,5 pixel physique couvre les arrondis géométriques. Les assertions existantes sur cartes, enchères, présences, résultats et callbacks sont conservées. Les **16 captures synthétiques** de l’[artefact 14153064585](https://github.com/sgramtinne-code/atoutia/actions/runs/43693350715/artifacts/14153064585) ont été collectées ; `game-teams.png`, `score-stacked.png`, `result-win.png` et `result-loss.png` ont été inspectées.

Ces preuves historiques concernent la PR nº 57 et ne valent ni installation PC ni compatibilité avec tous les appareils ou toutes les tailles de texte. Un contrôle court en solo après `install -r` suffit pour voir cette présentation, sans nouveau match complet. Le lot contrat suivant est décrit en tête ; le bilan détaillé de donne reste futur. Les observations PC restent privées ; coupures Android et renouvellement PNJ restent des sujets distincts.

### Jalon précédent — après la PR nº 55

**Code applicatif intégré : `8107b72536f137d7bf059316df66d60ec2d016cc`**, [PR nº 55](https://github.com/sgramtinne-code/atoutia/pull/55), issue du code validé `6ca600f87ff09e6284e9aeaa2d560847dafb0d2a`. L’arbre de fusion `9bf00f597a297cf666f3adaf9ac090d3bc8f0299` est identique à celui du code testé. Les PR nº 53 et 54 sont également intégrées ; ne pas les présenter comme des lots à terminer.

| Livraison récente | État et comportement |
| --- | --- |
| [PR nº 53](https://github.com/sgramtinne-code/atoutia/pull/53) · `e8badfd` | Banc local deux comptes Android manuels, deux PNJ, cibles ADB explicites et nouveau salon détecté automatiquement |
| [PR nº 54](https://github.com/sgramtinne-code/atoutia/pull/54) · `8bb064a` | Renouvellement rotatif des jetons PNJ après `401 AUTH_INVALID`, une seule nouvelle tentative, clés uniquement en mémoire |
| [PR nº 55](https://github.com/sgramtinne-code/atoutia/pull/55) · `8107b72` | Victoire/Défaite selon la place locale, scores Votre équipe/Adversaires, Rejouer fixe en paysage, présence et marqueur de tour masqués après fin normale ou forfait |

**Preuves historiques de la PR nº 55 avant fusion :** [moteur/backend](https://github.com/sgramtinne-code/atoutia/actions/runs/43581829599), [Android JVM/APK/lint](https://github.com/sgramtinne-code/atoutia/actions/runs/43581829525) et [Android UI](https://github.com/sgramtinne-code/atoutia/actions/runs/43581829534), tous conclus **success** sur `6ca600f`. Socle : **601 tests moteur, 640 backend, 26 offline, 266 JVM et 65 instrumentés** (dont 16 paysage et 12 invitations). Les **14 captures synthétiques** ont été collectées ; victoire/défaite ont été inspectées à 640 × 320 dp, texte 1,3 et scores à quatre chiffres. Ce sont des preuves de CI, pas une installation sur le PC ou une publication Google Play.

**Push main applicatif `8107b72` :** [moteur/backend](https://github.com/sgramtinne-code/atoutia/actions/runs/43582722029), [Android JVM/APK/lint](https://github.com/sgramtinne-code/atoutia/actions/runs/43582722096), [Android UI](https://github.com/sgramtinne-code/atoutia/actions/runs/43582722065). Les trois conclusions **success** ont été vérifiées au checkpoint du 14 novembre 2026 et consignées dans la PR nº 55 ; relire leur état à la reprise. La [préparation documentaire](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Adocs%2Fcontinuity-after-match-results) `docs/continuity-after-match-results` ne modifie aucune source, fixture, configuration ou suite applicative ; son SHA de fusion et ses CI sont à consigner dans sa PR, sans commit destiné à inscrire son propre SHA.

Ce jalon précède le lot scores/équipes décrit en tête. L’installation PC se confirme séparément des CI. Renouvellement des scripts PNJ, restauration Android et diagnostic d’une coupure réseau restent trois sujets distincts ; les données et observations PC restent privées.


Le banc de la règle du dernier joueur est intégré à `main` en **e739508** ([PR nº 45](https://github.com/sgramtinne-code/atoutia/pull/45)). Les travaux d’apprentissage des PNJ sont en pause. La [procédure de partie Android à quatre avec coupure et reprise](README.md#essai-android-à-quatre-avec-coupure) est intégrée dans **83c73ab** (PR nº 46). La correction des plis est intégrée par la PR nº 47. Le salon en paysage est intégré par la PR nº 48. La PR nº 49 ajoute « Agrandir la main » : grandes cartes séparées, actions autorisées conservées et retour au jeu après sélection. Les petites mains utilisent mieux la largeur disponible. La PR nº 50 affiche les quatre places occupées ou libres, votre place, votre partenaire et les adversaires. La PR nº 51 améliore les invitations : actions Copier/Partager sur toute la largeur, sections Inviter/Rejoindre côte à côte en paysage et empilées sur largeur étroite, puis confirmation explicite après reconnaissance du texte. La reconnaissance du format ne prouve ni l’existence ni la disponibilité du salon : le serveur reste seul à accepter l’entrée. Le contrôle entre deux comptes est décrit dans la procédure de test dédiée ; les données et observations PC restent privées.

Cap produit PNJ : distinguer la force mesurée, le style de jeu et la personnalité. Développer des tables variées, avec de courtes répliques désactivables entre PNJ et avec le joueur. Les répliques se fondent sur des événements publics. Mesurer le débit avant d’augmenter les volumes d’autojeu et vérifier le coût des politiques sur Android. Voir [la feuille de route IA](docs/AI_LAB_ROADMAP.md).

Le cap produit confirmé le 13 novembre privilégie une prise en main simple, le plaisir de rejouer, une compétition équitable et une présentation soignée. Poursuivre d’abord les interactions et la lisibilité Android, puis les parcours multijoueurs entre comptes avant le classement et le matchmaking. Les personnages, niveaux mesurés et répliques restent au programme du laboratoire IA. Le document initial de reprise décrit un ancien jalon déjà dépassé par le code actuel.

## Mission et références

Développer une application Android de belote fiable, sécurisée et maintenable, avec une V1 solo hors ligne et une présentation soignée. Le porteur du projet est débutant : prendre les décisions techniques courantes, expliquer simplement et fournir des commandes exactes, courtes et adaptées à WSL.

Lire ce fichier, le [README](README.md), les [règles canoniques](docs/GAME_RULES.md), leur [validation](docs/RULES_VALIDATION.md) et le [prompt de reprise](docs/REPRISE.md) avant de reprendre le développement. Examiner les éventuels `AGENTS.md` plus proches des fichiers modifiés.

La spécification métier du dépôt est `docs/GAME_RULES.md`, version documentaire 0.1.3 au 28 octobre 2026. Le document initial 0.1.0 est une référence historique ; ne pas rétablir ses anciens identifiants ni ses formulations moins précises. Les versions du document, des paquets et des règles enregistrées dans une partie sont des notions distinctes. Signaler toute contradiction métier avant de modifier les règles.

## GitHub et validation

1. Vérifier l'état actuel de `sgramtinne-code/atoutia`, les branches, les PR ouvertes et les capacités réelles des outils disponibles. Un outil exposé ou une permission de compte ne prouve pas qu'une opération a réussi.
2. Lire les fichiers complets nécessaires et leurs dépendances avant de modifier. Ne pas demander au développeur de recopier ce qui est accessible dans le dépôt.
3. Créer une branche depuis le dernier `main` vérifié. Travailler directement sur GitHub ou dans un checkout isolé synchronisé avec ce dépôt ; aucun grand bloc de code à appliquer manuellement par défaut.
4. Ne jamais modifier directement `main`. Livrer les changements par PR, avec problème résolu, comportement obtenu, validations et limites connues.
5. Donner les commandes de récupération de branche puis de validation locale. Attendre les résultats nécessaires du développeur pour les contrôles qui exigent son PC, Android ou sa base.
6. Corriger sur la branche. Fusionner seulement lorsque toutes les validations requises pour le changement sont réussies. Les commits de travail sont permis ; un échec interdit de présenter la branche comme stable ou de la fusionner.
7. L’autorisation de conduire le projet couvre les décisions courantes, les commits, les PR et leur fusion une fois tous les contrôles applicables réussis. Ne pas redemander une confirmation à chaque choix technique ; demander seulement une information réellement manquante ou une autorisation nouvelle pour une action hors périmètre.
8. Après fusion, fournir la procédure complète pour revenir sur `main` et le mettre à jour. Vérifier le statut réel de la PR et du commit avant d'annoncer une fusion.

Maintenir **AGENTS.md et README.md à jour avec chaque évolution pertinente** : conserver les directives toujours valables, les ajuster lorsqu'elles changent et actualiser l'état, les commandes et les validations. Mettre également à jour `docs/REPRISE.md` aux points de passage importants. Éviter les changements purement cosmétiques sans information nouvelle.

Avant de terminer chaque étape importante, enregistrer et pousser sur la branche de travail l'avancement utile à une reprise : commit applicatif concerné, branche/PR, validations réellement obtenues et leur provenance (distant ou développeur), limites, contrôles encore manquants et prochaine action. Le README et `docs/REPRISE.md` doivent permettre à un nouveau chat de poursuivre sans réinventer l'état. Consigner les preuves de code/CI publiques et les consignes utiles à la reprise. Les observations issues de captures ou de journaux PC restent hors des publications sans autorisation explicite ; conserver aussi les données personnelles et détails de base locale hors de la documentation publique.

En cas d'écriture GitHub indisponible, le dire précisément et proposer une solution courte adaptée. Ne pas prétendre avoir poussé, testé, installé ou fusionné sans résultat correspondant.

## Validation automatique GitHub

Le workflow `.github/workflows/ci.yml` (PR nº 6, branche de livraison `ci/engine-backend-validation`, première exécution GitHub réussie sur `3e306cc`) valide le moteur/backend sur PR, push dans `main` et déclenchement manuel. Le job attendu est **Engine and backend** dans **Engine and backend CI**. Il utilise Ubuntu 24.04, Node.js 24.22.1 et pnpm lu dans le champ `packageManager` racine, avec installation au lockfile, typechecks, tests, builds et scénarios CLI SQLite synthétiques. Actions amont épinglées à des SHA de commits vérifiés ; ne pas remplacer ces références par des tags flottants sans raison.

Vérifier le résultat GitHub réel pour le dernier commit de la PR avant fusion, et consulter les logs du job en cas d’échec. Un YAML valide ou des tests locaux ne prouvent pas une exécution Actions réussie. Si le service ne déclenche pas la CI, documenter le blocage au lieu de déclarer le contrôle vert. Le workflow n’active pas à lui seul une protection de branche obligatoire. La première exécution réussie est le run `40086371702` ; elle ne dispense pas de vérifier le résultat du dernier commit de chaque PR.

Ce contrôle ne remplace pas les validations Android, ADB ou de base locale réellement nécessaires à un changement. Ne pas demander au développeur de répéter des suites déjà réussies en CI sans besoin concret ; conserver la provenance des résultats. Aucun secret applicatif, déploiement, vraie base ou démarrage de `src/index.ts` dans cette CI. Les serveurs de test restent sur loopback et les bases sont synthétiques et temporaires. Garder `permissions: contents: read`, `persist-credentials: false` et les déclenchements non privilégiés ; ne pas utiliser `pull_request_target` pour exécuter le code d’une PR.

## Protection du travail et communication

- Vérifier le statut Git avant toute commande locale de changement de branche. Des changements locaux non poussés doivent être préservés ; ne pas proposer de les écraser.
- Aucune commande destructive telle que `git reset --hard`, `git clean -fd` ou `git push --force` sans nécessité et autorisation explicite.
- Ne jamais mettre `exit 1` dans une commande destinée au terminal interactif du développeur.
- Fournir les chemins absolus utiles sur son PC, sous `$HOME/projects/atoutia`. Ne pas confondre ce PC avec l'environnement d'exécution de l'assistant.
- Redonner le scénario complet nécessaire à la tâche : préparation, démarrage, actions dans Android, vérification et résultats attendus. Éviter de renvoyer à une étape oubliée d'un ancien message. Fournir des étapes regroupées et exécutables ; ne pas imposer une confirmation ou une capture à chaque clic, sauf demande explicite de ralentir.
- Le workflow GitHub remplace les immenses copier-coller. Si un fichier doit exceptionnellement être fourni dans le chat, donner son chemin absolu et son contenu complet ; aucun extrait ou patch à compléter manuellement, ni archive à la place du code.
- Distinguer état vérifié aujourd'hui, validation historique rapportée par le développeur, proposition et travail restant. Ne jamais convertir un ancien résultat de test en validation actuelle.

## Architecture et sécurité

- `packages/belote-engine/` reste un domaine TypeScript indépendant de l'UI, d'Android, du réseau, du stockage et du backend métier.
- En multijoueur, le backend est autoritaire : identité, autorisations, révisions, actions légales, règles, scores et victoire. Android affiche les données autorisées et soumet des commandes.
- Ne jamais envoyer les mains adverses, les secrets ou le `baseSeed` au client. Les bots de jeu normal disposent seulement des informations autorisées.
- Préserver les frontières moteur, backend, persistance, DTO, réseau Android et Compose. Réutiliser les fonctionnalités existantes au lieu de les recréer.
- Belote française à 4 joueurs ; `PLAYER_0` + `PLAYER_2` contre `PLAYER_1` + `PLAYER_3`. Belote/Rebelote automatique ; autres annonces hors MVP. Suivre les détails de score et litige de `docs/GAME_RULES.md`.
- Préserver déterminisme, horloges injectées, compatibilité des documents et versionnement. Les horloges `now` et `activityNow` ont des responsabilités distinctes : ne pas les fusionner sans analyser les effets et les tests.
- Développement sur `127.0.0.1:3000`, jamais exposé via `0.0.0.0`. Bootstrap d'authentification réservé aux tests locaux, désactivé ailleurs. Autoplay Android réservé au debug, désactivé par défaut et en release.
- Ne jamais publier de tokens, secrets, base SQLite, sauvegardes, données personnelles de joueurs ou logs sensibles dans Git.
- Android doit rester en paysage `sensorLandscape`. Conserver `--no-daemon --max-workers=2` dans les builds locaux.

## Données et expiration

Base réelle : `$HOME/projects/atoutia/apps/backend/data/atoutia.sqlite`. Ne pas l'écraser ni lancer une purge manuelle sans validation explicite. Conserver les sauvegardes existantes.

L'historique durable des matchs est indépendant des salons. Le nettoyage actuel des salons terminés ne doit supprimer un salon qu'après confirmation de son `MatchResult`. L'historique authentifié reste limité au participant de la session.

La **classification de l'expiration en lecture seule** est implémentée dans `liveRoomExpiration.ts` et `sqliteLiveRoomExpirationPreview.ts`, avec la commande manuelle `preview:expiration` (voir `docs/ROOM_LIFECYCLE.md`). L'absence de mutation ne prouve pas l'absence de joueurs. Prendre en compte présence WebSocket, délai de reconnexion, restauration Android, mode PRIVATE/CASUAL/RANKED, bots et adjudication. Une présence inconnue doit produire une décision conservatrice.

Le diagnostic doit rester séparé de `index.ts`, des timers et des routes. Ne pas remplacer son ouverture SQLite `readOnly: true` par un repository ou par `LiveRoomStore` : leurs constructeurs peuvent écrire. Le diagnostic hors ligne ne connaît pas la présence des occupants ; ne jamais utiliser les places ou les anciennes résolutions persistées pour inventer une absence. Une observation de présence pour le classificateur pur doit venir du serveur, être synchrone et correspondre à la session, la révision et l'horloge évaluées.

Ne pas supprimer de salons abandonnés dans cette première étape, ne pas activer de purge au démarrage, ne pas ajouter de route publique de diagnostic exposant des informations privées. Préserver les règles de forfait RANKED et les résultats nécessaires avant toute suppression future.

Un rapport `PENDING_ABSENCE_RESOLUTION` signale une protection persistée, pas une résolution nécessairement en cours d’exécution ni une preuve d’absence actuelle. Ne pas effacer ces résolutions pour rendre un salon éligible. Ne pas imposer de nouveaux audits répétitifs sans besoin concret et ne pas étendre cette livraison à une suppression implicite. Distinguer l’empreinte inchangée de la copie, les comptages de résultats et l’observation de la présence : ce sont des preuves différentes. Les effectifs et identifiants locaux restent privés.

Un timestamp ajouté par une migration n’est pas une preuve de la dernière activité réelle d’un salon. Son ancienneté apparente ne justifie aucune purge immédiate au déploiement.

La commande `audit:rooms` (PR nº 5, branche `feat/read-only-room-audit-cli`, code `3eff899`) fournit un résumé versionné pour remplacer le bloc Python structurel. Elle doit rester détachée du serveur et ouvrir SQLite en lecture seule, sans store/repositories à effets de bord. Ne jamais ajouter d’identifiants ou de chaînes non validées au résumé ; les documents invalides doivent être comptés à part. `pendingResolutionEntries` compte des entrées, pas des salons. `durableResultRows: null` signifie table absente, distinct de zéro ; `resultValidation: "COUNT_ONLY"` n’atteste aucune validité métier. Un rapport incomplet utilise le code retour `2` ; un échec, `1`. Aucun nouveau diagnostic de la vraie base n’est nécessaire pour valider cet outil : utiliser ses fixtures synthétiques et les tests.

## Validation adaptée

Pour la commande d’audit synthétique : utiliser `sqliteLiveRoomAudit.test.ts` et le scénario CLI existant après build. Le diagnostic ouvre uniquement des fixtures synthétiques ou une copie isolée explicitement choisie ; aucun nouvel audit de la vraie base sans besoin concret.

Pour ce diagnostic : tests ciblés `liveRoomExpiration.test.ts` / `sqliteLiveRoomExpirationPreview.test.ts`, puis suites moteur/backend et `node apps/backend/scripts/dev-expiration-preview.mjs` après build. Le scénario crée uniquement des fixtures temporaires et vérifie aussi la commande CLI. Valider sous WSL avant fusion ; aucun test Android requis tant que le diagnostic reste détaché du serveur et du client.

Pour le code : tests ciblés puis suites concernées, typecheck, builds et validation réelle lorsque nécessaire. Ajouter des tests utiles pour règles métier, présence, persistance, confidentialité et cas limites. Une documentation seule appelle une vérification des liens, commandes, faits et du diff ; ne pas inventer une exécution de tests applicatifs.

Test réel V1 par défaut : build/install avec données conservées, solo sans backend ni compte, reprise de sauvegarde et contrôle court du lot. Ne plus demander de salon ou de script PNJ pour un lot purement solo.

Ancien test réseau de développement, uniquement si explicitement choisi avec `ATOUTIA_ONLINE_ENABLED=true` : un client Android tenu par le développeur en `PLAYER_0` et trois joueurs simulés avec `apps/backend/scripts/dev-android-room.mjs`, backend local en bootstrap de test. Le lanceur construit, installe et démarre Android, attend un **nouveau** salon, puis ajoute les trois PNJ. Le développeur démarre la partie à 4/4. Fournir aussi les étapes de reconnexion, fin de partie et historique si elles concernent le changement.

Le mode deux comptes est opt-in via `apps/backend/scripts/dev-android-duo.mjs --host <serial> --guest <serial>`. Suivre [la procédure complète](docs/ANDROID_TWO_ACCOUNT_TEST.md). Ne pas transformer ce mode en défaut : le lanceur existant exige toujours un seul appareil. Les deux humains restent manuels ; seuls PLAYER_2/3 reçoivent des tokens de test. La preuve SQLite des comptes est une lecture `readOnly`/`query_only`, sans tokens ni identités retournées et sans conclusion de présence. Refuser la base habituelle pour le duo. Aucun wipe, clonage de compte, kill-server, serveur public ou remise en route IA/OVH implicite.

## Contraintes durables des lots Android et solo

- Sessions : conserver le verrou commun des transactions de tokens. Les retours asynchrones ne doivent modifier que la destination/session/requête encore active. Une fermeture dispose le temps réel ; ne pas inventer une annulation réseau déjà effectuée.
- Salons/parties : préserver les protections Start/Leave/refresh, les révisions autoritaires, l’acknowledge et la fermeture des WebSocket. Le retour à l’accueil ou au choix des modes ne vaut pas abandon/forfait, déconnexion de compte ou effacement de la référence de reprise.
- DTO : `PlayerSnapshotJson` valide les documents, les mains restantes et les doublons ; ne pas réintroduire les cartes déjà jouées ni recalculer les règles en Kotlin. Les cinq tests du codec d’invitation s’ajoutent aux 259 JVM antérieurs.
- Sauvegardes Android : garder les exclusions de backup cloud et de transfert d’appareil pour tokens, références sensibles et fichiers solo. Ne pas désinstaller ou vider les données pour tester une mise à jour.
- Solo : moteur TypeScript partagé, bundle généré et contrôlé, AndroidX JavaScriptEngine ; aucune duplication des règles en Kotlin, WebView UI ou téléchargement de code distant. PLAYER_0 reste humain. Le runtime, le contrôleur et le stockage ont des responsabilités distinctes.
- AtomicFile solo : conserver replay, indicateur de résultat compté et statistiques dans une transaction unique `filesDir/offline/solo.json`, enveloppe format 2. Lire les anciennes sauvegardes format 1 ; préserver une donnée invalide et une erreur de stockage sans rejouer l’action. Garder les limites de taille existantes. Aucun double comptage à la reprise, au réessai ou au nouveau match.
- Profil : progression et objectifs dérivés des statistiques locales, sans classement online. Paramètres : rythme et confirmation de carte appliqués au prochain accès ; styles de PNJ appliqués uniquement à une nouvelle partie. Une reprise garde sa politique versionnée.
- PNJ : tables Variés/Prudents/Audacieux/D’origine, politiques varied-v1/careful-v1/bold-v1/starter-v1. Décisions déterministes parmi les actions légales à partir de la seule vue autorisée du PNJ. Préserver les continuations legacy et les empreintes de leurs fixtures ; aucune IA entraînée ou difficulté mesurée revendiquée.
- Nouvelle partie solo : confirmation explicite, conservation des statistiques, pas de remplacement implicite du replay en cours. Paramètres, tutoriel, statistiques et profil ne démarrent pas de moteur ou de service réseau.
- Règles : conserver le versionnement CLASSIC_LITIGE_WINNER / CLASSIC_LEGACY_LITIGE_TAKER et les replays legacy. Aucun changement silencieux des points attribués à une partie existante.
- CI du code 8352973 : 601 moteur, 620 backend, 26 offline ; 266 JVM ; 52 instrumentés API36 avec les invitations et le visuel. Bundle inchangé 6e83cc765603d43c8a1307b3ba9b4bcb69b6b459c562dc25b1842b90351c2650. Un APK instrumenté compilé ne prouve pas des tests exécutés.

## Reprise pratique et références de continuité

À l’ouverture d’un nouveau chat, revalider les faits publics depuis GitHub et l’état Git local avant toute mutation. Les anciens worktrees peuvent contenir des changements préparés ou stagés, même si leur contenu a déjà été livré à distance : les préserver et ouvrir un nouveau checkout isolé depuis main. Ne pas réinitialiser ou nettoyer ces répertoires pour faciliter la reprise. Un espace assistant éphémère absent peut être recréé depuis le dépôt ; cela ne prouve pas la perte du projet sur le PC. Ne pas confondre ces deux environnements.

Les trois workflows sont attendus pour une évolution Android. Pour une PR strictement documentaire, vérifier les liens, commandes et références, attendre les workflows réellement déclenchés et conserver la provenance des 65 instrumentés du code applicatif inchangé ; ne pas inventer un nouveau passage UI lorsqu’il ne se déclenche pas. Un APK compilé ne prouve ni une exécution instrumentée ni une installation PC.



Le [bilan global](docs/PROJECT_STATUS.md) conserve la correspondance des 50 rubriques de règles et 19 rubriques de reprise, les écarts et le périmètre futur. Lire également [REPRISE](docs/REPRISE.md), [ANDROID_REVIEW](docs/ANDROID_REVIEW.md), [ANDROID_OFFLINE](docs/ANDROID_OFFLINE.md), [OFFLINE_BOT_STYLES](docs/OFFLINE_BOT_STYLES.md), [ANDROID_MODE_EXIT](docs/ANDROID_MODE_EXIT.md), [ANDROID_ROOM_INVITATIONS](docs/ANDROID_ROOM_INVITATIONS.md).

Ce fichier conserve les consignes et les preuves de code/CI publiques. Les anciens comptes rendus issus de captures et journaux PC sont retirés de cette version. Ne pas les recopier dans une PR, un document ou un commentaire public. Les instructions d’essai décrivent un scénario à réaliser, pas une observation d’un appareil réel.

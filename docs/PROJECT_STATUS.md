# ATOUTIA — bilan global, exigences et feuille de route

## Confirmations solo aux couleurs du club — 1er décembre 2026

Les confirmations de carte et de nouvelle partie reprennent le vert nuit, l’ivoire et le pique doré du club. La carte en lecture seule est à gauche, avec validation et Annuler à droite ; son aperçu grandit avec ses caractères. La nouvelle partie présente séparément le remplacement de la partie, la conservation des statistiques et les PNJ choisis, dans une zone défilante avec actions fixes. Les boutons conservent une cible de 48 dp minimum, une validation dorée et une annulation bordée.

Chaque fenêtre transmet la densité de texte de l’écran appelant et applique/restaure sa politique d’icônes système. Les callbacks, la vérification révision/mode/carte autorisée, le verrou busy, l’annulation du choix à une nouvelle révision et la confirmation explicite de remplacement restent au même endroit dans OfflineSoloScreen. Moteur, bundle, PNJ, replay, stockage et préférences sont inchangés. Les fenêtres d’incident et de sauvegarde restent hors de ce lot.

Un instrumenté supplémentaire vérifie les deux fenêtres à texte 1,3/2, la densité réellement utilisée, l’aperçu entier et sans action, les cibles et limites des boutons, les actions fixes pendant le défilement, le blocage pendant busy, Annuler et le retour Android sans validation. Les contrôles existants avec moteur réel continuent de vérifier aucune écriture à l’annulation, un seul coup validé, nouvelle partie confirmée et statistiques conservées. Attendus : 272 JVM, 97 instrumentés dont 34 paysage et 10 paramètres/tutoriel, 69 captures. SHA final, inspection et résultats réels dans la [PR du lot](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Afeat%2Fsolo-club-confirmations).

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

La direction d’ATOUTIA est fixée dans la [charte visuelle](VISUAL_IDENTITY.md) : club de belote contemporain, vert forêt, ivoire, encre et or doux, avec le pique comme signe de marque. La V1 reste centrée sur le solo et le visuel ; backend, diffusion publique et entraînement GPU restent en pause.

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


**29 novembre 2026.** Bilan fondé sur le code, les preuves de CI publiques et les deux spécifications de référence : règles initiales 0.1.0 (50 rubriques) et ancien prompt de reprise (19 rubriques). Le cap produit historique complète ces textes techniques. Aucun pourcentage global non mesuré n’est annoncé.

## 1. État réel

Un socle de belote multijoueur locale fonctionne : moteur TypeScript, backend autoritaire et Android Kotlin/Compose. Le premier solo hors ligne est livré ; ses enrichissements et la diffusion publique restent à terminer.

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

## Jalon précédent — après la PR nº 55

**Code applicatif intégré : `8107b72536f137d7bf059316df66d60ec2d016cc`**, [PR nº 55](https://github.com/sgramtinne-code/atoutia/pull/55), issue du code validé `6ca600f87ff09e6284e9aeaa2d560847dafb0d2a`. L’arbre de fusion `9bf00f597a297cf666f3adaf9ac090d3bc8f0299` est identique à celui du code testé. Les PR nº 53 et 54 sont également intégrées ; ne pas les présenter comme des lots à terminer.

| Livraison récente | État et comportement |
| --- | --- |
| [PR nº 53](https://github.com/sgramtinne-code/atoutia/pull/53) · `e8badfd` | Banc local deux comptes Android manuels, deux PNJ, cibles ADB explicites et nouveau salon détecté automatiquement |
| [PR nº 54](https://github.com/sgramtinne-code/atoutia/pull/54) · `8bb064a` | Renouvellement rotatif des jetons PNJ après `401 AUTH_INVALID`, une seule nouvelle tentative, clés uniquement en mémoire |
| [PR nº 55](https://github.com/sgramtinne-code/atoutia/pull/55) · `8107b72` | Victoire/Défaite selon la place locale, scores Votre équipe/Adversaires, Rejouer fixe en paysage, présence et marqueur de tour masqués après fin normale ou forfait |

**Preuves historiques de la PR nº 55 avant fusion :** [moteur/backend](https://github.com/sgramtinne-code/atoutia/actions/runs/43581829599), [Android JVM/APK/lint](https://github.com/sgramtinne-code/atoutia/actions/runs/43581829525) et [Android UI](https://github.com/sgramtinne-code/atoutia/actions/runs/43581829534), tous conclus **success** sur `6ca600f`. Socle : **601 tests moteur, 640 backend, 26 offline, 266 JVM et 65 instrumentés** (dont 16 paysage et 12 invitations). Les **14 captures synthétiques** ont été collectées ; victoire/défaite ont été inspectées à 640 × 320 dp, texte 1,3 et scores à quatre chiffres. Ce sont des preuves de CI, pas une installation sur le PC ou une publication Google Play.

**Push main applicatif `8107b72` :** [moteur/backend](https://github.com/sgramtinne-code/atoutia/actions/runs/43582722029), [Android JVM/APK/lint](https://github.com/sgramtinne-code/atoutia/actions/runs/43582722096), [Android UI](https://github.com/sgramtinne-code/atoutia/actions/runs/43582722065). Les trois conclusions **success** ont été vérifiées au checkpoint du 15 novembre 2026 et consignées dans la PR nº 55 ; relire leur état à la reprise. La [préparation documentaire](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Adocs%2Fcontinuity-after-match-results) `docs/continuity-after-match-results` ne modifie aucune source, fixture, configuration ou suite applicative ; son SHA de fusion et ses CI sont à consigner dans sa PR, sans commit destiné à inscrire son propre SHA.

Ce jalon précède le lot scores/équipes décrit en tête. L’installation PC se confirme séparément des CI. Renouvellement des scripts PNJ, restauration Android et diagnostic d’une coupure réseau restent trois sujets distincts ; les données et observations PC restent privées.


Le banc de la règle du dernier joueur est intégré à `main` en **e739508** ([PR nº 45](https://github.com/sgramtinne-code/atoutia/pull/45)). Les travaux d’apprentissage des PNJ sont en pause. La [procédure de partie Android à quatre avec coupure et reprise](../README.md#essai-android-à-quatre-avec-coupure) est intégrée dans **83c73ab** (PR nº 46). La correction des plis est intégrée par la PR nº 47. Le salon en paysage est intégré par la PR nº 48. La PR nº 49 ajoute « Agrandir la main » : grandes cartes séparées, actions autorisées conservées et retour au jeu après sélection. Les petites mains utilisent mieux la largeur disponible. La PR nº 50 affiche les quatre places occupées ou libres, votre place, votre partenaire et les adversaires. La PR nº 51 améliore les invitations : actions Copier/Partager sur toute la largeur, sections Inviter/Rejoindre côte à côte en paysage et empilées sur largeur étroite, puis confirmation explicite après reconnaissance du texte. La reconnaissance du format ne prouve ni l’existence ni la disponibilité du salon : le serveur reste seul à accepter l’entrée. Le contrôle entre deux comptes est décrit dans la procédure de test dédiée ; les données et observations PC restent privées.

Les résultats de tests sont des preuves ciblées, pas une garantie de zéro bug ou une homologation production. Les instrumentés existants ne testent pas les nouveaux cas HTTP JVM sur le PC du développeur.

Le cap produit confirmé le 13 novembre privilégie une prise en main simple, le plaisir de rejouer, une compétition équitable et une présentation soignée. Poursuivre d’abord les interactions et la lisibilité Android, puis les parcours multijoueurs entre comptes avant le classement et le matchmaking. Les personnages, niveaux mesurés et répliques restent au programme du laboratoire IA. Le document initial de reprise décrit un ancien jalon déjà dépassé par le code actuel.

## 2. Différences de versions à conserver

- La norme actuelle est [GAME_RULES.md](GAME_RULES.md) **0.1.3**, pas le texte initial 0.1.0.
- Positions/équipes : PLAYER_0…3 et TEAM_0/1 ; ne pas restaurer NORTH/EAST/SOUTH/WEST ou TEAM_NS/EW dans les DTO. Ne pas déduire une correspondance fixe avec les positions d’affichage.
- Belote/Rebelote entre dans la comparaison du contrat ; le traitement de deux litiges consécutifs est précisé dans la norme actuelle.
- Les noms de phases sont des concepts adaptés à l’implémentation, pas une raison de renommer toutes les machines à états selon le premier texte.
- Le bloc « snapshot authentifié puis lobby → partie » et l’ÉTAPE 2078 sont historiques : ces fonctions ont été développées depuis. Ne pas les recommencer.
- La méthode actuelle utilise branches, PR et CI ; ne pas rétablir les anciens copier-coller ni interdire les commits de reproduction sur une branche de travail. Aucune fusion avec des contrôles requis en échec.
- Les vrais identifiants de compte/salon présents dans l’ancien prompt restent privés et ne sont pas recopiés ici.

## 3. Traçabilité des 50 rubriques de règles initiales

« Implémenté/testé » décrit le code et ses tests actuels, sans certification exhaustive.

| Rubriques initiales | Exigence | État / suite |
| --- | --- | --- |
| 1–4 | Autorité du moteur, variante classique, joueurs/équipes, paquet unique de 32 cartes | Implémenté ; identifiants adaptés à la norme 0.1.3 ; annonces autres que Belote hors MVP |
| 5–7 | Ordres et valeurs à/hors atout, 152 points + dix de der, Belote séparée | Modules cardRules/scoring et tests présents |
| 8–16 | Donneur, mélange, distribution 5 puis 8, deux tours de prise, tous passent, preneur et entame | Modules random/deck/deal/bidding/dealMachine et tests présents ; revue de l’usage du hasard en production à finaliser |
| 17–26 | Fournir, couper/monter, partenaire maître, défausse, maître et gagnant, quatre cartes/huit plis | legalPlays/trick/trickSequence et tests présents ; préserver autorité du moteur |
| 27–38 | Dix de der, Belote automatique/imprenable, capot, contrat/chute/litige, reports, score cible et victoire | Modules belote/capot/litige/dealResult/matchScore et tests présents ; appliquer les précisions 0.1.3 |
| 39–43 | Revalidation des actions, erreurs sans mutation, phases/invariants, déterminisme | Machines/commandes/DTO et tests présents ; revue des invariants et erreurs restants à borner |
| 44–45 | Replay et versionnement | Modules matchReplay*, validation/intégrité/hash et tests présents ; interfaces utilisateur de replay/analyse et exploitation support/anti-triche non livrées comme produit complet |
| 46 | Annonces, Coinche/Contrée, règles privées/régionales, modes rapides/défis | Évolutions futures ; ne pas les introduire silencieusement dans le MVP |
| 47 | Domaine indépendant des UI, transport, stockage et backend | Séparation moteur/backend/Android existante ; moteur local partagé livré par PR20 (ANDROID_OFFLINE.md) |
| 48 | Autorité locale offline ; même moteur côté serveur online | Online implémenté ; premier solo moteur local livré par PR20, 25 contrôles AVD documentés par la CI de PR20 |
| 49 | Tests moteur et simulations, portée précisée par le développeur | Outil borné livré par PR nº 18 ; lot actuel 601 tests/14 contrôles et 1 000 parties de chaque version. Les millions concernent l’entraînement IA futur sur RTX 5070, pas une validation moteur bloquante |
| 50 | Le moteur décide, humains/bots/UI proposent | Principe conservé ; ne pas calculer de nouvelles règles dans les contrôles de cohérence Android |

Le mélange utilise RandomSource/Mulberry32Random ; le backend génère une baseSeed via node:crypto.randomInt. Cela ne constitue pas à lui seul un audit d’équité, de prédictibilité ou de sécurité pour une compétition publique. Revue et validation production à prévoir.

## 4. Traçabilité des 19 rubriques de l’ancien prompt

| Rubriques | Sujet | État / suite |
| --- | --- | --- |
| 1–2 | Méthode et environnement local | WSL/Android/loopback conservés ; versions et workflow actuels à vérifier plutôt que recopier la baseline ancienne. GitHub/PR actuels prioritaires |
| 3–4 | Architecture et baseline | Architecture conservée ; anciennes valeurs 583/455 historiques, CI main précédente 601/620 et 253 JVM ; lot PNJ validé en PR : 259 JVM/39 instrumentés. Tests ciblés, globaux et builds en place |
| 5 | Google, access/refresh rotatif, logout, bootstrap | Implémentés/testés pour leurs périmètres ; coordination des sessions et stockage renforcés. Bootstrap réservé au local, désactivé par défaut. Ne pas rouvrir les essais acquis sans changement |
| 6–10 | Endpoints salons, start authentifié hôte, lobby temps réel, test réel à quatre, builds Android | Développés, avec contrôles automatisés et scripts existants pour le scénario à quatre ; aucune copie d’ID requise par le lanceur |
| 11–16 | Partie active, HTTP snapshot Bearer, DTO stricts/types, main privée/actions autorisées | Développés : écran, enchères/cartes/scores/pli, commandes, parsing, fin/historique ; correctifs PR nº 7–17 selon statut GitHub. Ne pas recevoir les mains adverses, MatchMachineState ou baseSeed |
| 17 | Ancien sous-test manuel de snapshot après rotation de token | JSON exact de ce sous-test non attesté dans ce prompt ; validations ultérieures existent. Ne pas inventer sa réalisation ni réimposer ce vieux parcours sans besoin concret |
| 18–19 | Vérification Git puis commencer snapshot à l’ÉTAPE 2078 | Dépassé par les livraisons actuelles ; reprendre depuis le main/PR réellement vérifié, pas depuis cet ancien point |

Les sources publiques du bilan n’incluent aucune donnée personnelle de l’ancien prompt.

## 5. Fonctionnalités et lots restant à livrer

1. **Fiabilité bornée** : correctif du litige/versionnement livré par PR19 ; trier ensuite les 13 avertissements et 1 suggestion lint selon leur impact sans transformer les audits sans défaut démontré en blocage produit. Pas d’audit interminable présenté comme une livraison produit.
2. **Validation moteur** : outils et rapports bornés livrés par PR nº 18 ; compatibilité actuel/legacy pour le litige livrée par PR19. Aucun objectif de millions avant le produit : ils concernent l’IA future. La revue du hasard de production reste distincte.
3. **Exécution locale Android** : solution choisie et implémentée sur feat/android-offline-solo (AndroidX JavaScriptEngine, même moteur, bundle contrôlé) ; parité TypeScript et exécution réelle AVD API36 réussies ; compatibilité des appareils visés à vérifier avant diffusion.
4. **Premier solo jouable** : démarrer/jouer/terminer à 1 000 points avec trois bots locaux, sauvegarder/reprendre ; implémentation livrée par PR20. Les contrôles AVD exécutent un match complet, une reprise de fichier et le parcours solo avec le vrai moteur embarqué. Statistiques/tutoriel/niveaux restent distincts. Les scripts PNJ multijoueur restent des outils de test.
5. **Expérience solo/utilisateur** : statistiques locales livrées par PR22 (parties/victoires/défaites/dernier résultat) ; paramètres solo et tutoriel livrés par PR23 (248 JVM/32 instrumentés) ; profil/progression d’activité livré par PR24 (253 JVM/36 instrumentés) ; styles PNJ livrés par PR25 (259 JVM/39 instrumentés) ; accès depuis l’erreur online livré par PR26 (259 JVM/43 instrumentés). Les paramètres de sons/thèmes, le profil de compte online et le classement ne sont pas livrés comme fonctions complètes.
6. **Online produit** : invitations textuelles privées livrées par PR27 ; matchmaking, classement/rating à définir, modes compétitifs. Les politiques serveur PRIVATE/CASUAL/RANKED et forfaits existants ne sont pas un système de classement utilisateur complet.
7. **Social et compétitions progressifs** : amis, saisons/tournois et autres parcours à spécifier avant de les déclarer livrés. Pas besoin de tout ce futur périmètre pour une première bêta.
8. **Replay/IA Lab** : fondations moteur présentes ; interfaces de replay/analyse à développer, pilote d’imitation et banc en parties complètes intégrés, entraînement par lots avec reprise intégré, comparaison appariée intégrée, mesures de l’entraînement intégrées, comparaison des récompenses intégrée, banc de la règle du dernier joueur intégré, travaux d’apprentissage en pause. [Feuille de route IA sur PC NVIDIA RTX 5070](AI_LAB_ROADMAP.md), avec millions de parties pour des PNJ de styles/méthodes et niveaux variés, amusants et distrayants. Aucun entraînement mobile ni carte cachée pour les PNJ normaux ; le solo est livré ; le chantier Android est prioritaire.
9. **Production online** : backend OVH, HTTPS, configuration/auth de production, exploitation, supervision et sauvegarde/restauration opérationnelle. Aucun déploiement public ou bootstrap exposé implicitement.
10. **Release Android/Google Play** : URL backend release vide par défaut ; configuration HTTPS et compilation non signée livrées par PR28, déploiement reporté. Préparer ensuite serveur réel, signature, icône/présentation, essais physiques et grands écrans, puis publication. La CI debug seule ne démontre pas une release connectable.
11. **Identité visuelle et économie cosmétique** : premier socle livré par PR29, table et confort de lecture à poursuivre ; économie cosmétique ultérieure, avec équité et absence de pay-to-win.
12. **Variantes** : annonces supplémentaires, Coinche, Contrée, règles privées/régionales et défis seulement dans une étape future explicite.
13. **Maintenance des données** : nettoyage protégé des salons terminés et audits en lecture seule existants ; suppression des abandonnés non livrée. Toute évolution doit préserver présence/reconnexions/résultats et nécessiter sa politique autorisée, sans purge implicite.
14. **Support des essais longs** : renouvellement des tokens des scripts PNJ livré par la PR nº 54, distinct des sessions Android. Un arrêt du processus perd ses clés en mémoire ; ne pas promettre la reprise automatique des anciennes places PNJ.

## 6. Cap et priorités de pilotage

Android/Google Play d’abord ; règles correctes, plaisir, fluidité, stabilité, UX, sécurité et équité avant graphismes/monétisation. Solo offline obligatoire. Social, compétition, gamification/cosmétique progressifs, sans pay-to-win. AI Lab local séparé.

La validation multijoueur Android est prioritaire. L’IA Lab et le déploiement OVH sont en pause. La configuration release HTTPS est livrée par PR28 ; les commandes VPS sont mises en attente. Les invitations privées sont livrées par PR27. Le retour au menu depuis une erreur online est livré par PR26. Le profil/progression solo de PR24 est livré. Les paramètres/tutoriel de PR23 sont livrés. Les statistiques locales de PR22 sont livrées. Les styles actuels sont des heuristiques distinctes ; le réglage de cadence reste indépendant et aucun niveau mesuré n’est livré. Ne pas remplacer cette progression produit par une suite indéfinie de micro-correctifs.

## 7. Qui fait quoi et continuité

L’assistant conduit lecture/conception/code sur branches, tests pertinents, CI, PR, preuves et documentation. Le développeur intervient pour les essais dépendant réellement de son PC/appareil, les arbitrages d’expérience et la publication. Aucun nouvel essai PC requis pour PR nº 17 ; ne pas redemander les validations déjà reçues sans changement concerné.

Maintenir ce bilan, README, AGENTS et REPRISE à chaque étape importante. Distinguer prévu, implémenté, testé en CI, observé sur le PC et prêt à publier. Le suivi récent sous-représentait le solo offline et avait confondu validation moteur et entraînement IA massif. Le développeur a précisé que les millions concernent l’IA future sur son PC RTX 5070, pour des PNJ variés et plaisants par niveau. Cette clarification corrige le cap ; aucun entraînement n’est déclaré livré.


## 8. Archives de validation — à lire comme des jalons historiques

Les résultats et instructions de clôture ci-dessous décrivent leur commit et leur date. Les anciennes mentions de CI/fusion à faire ne rouvrent pas ces livraisons : l’état courant est le point de reprise en tête de ce document.

### Preuves du premier solo hors ligne — 29 octobre 2026

Code **`34d4ed3`** validé dans les trois CI : [moteur/backend 40756019124](https://github.com/sgramtinne-code/atoutia/actions/runs/40756019124), job **123055012584**, **601 moteur/620 backend/11 offline**, typechecks/builds/bundle et références de simulation inchangées ; [Android Kotlin 40756019046](https://github.com/sgramtinne-code/atoutia/actions/runs/40756019046), job **123055012659**, **237 JVM, zéro échec/ignoré**, deux APK et lint (**13 avertissements/1 suggestion**, dont deux avertissements de style ajoutés par le lot) ; [Android UI 40756018978](https://github.com/sgramtinne-code/atoutia/actions/runs/40756018978), job **123055012437**, **OK (8 tests), OK (3 tests), OK (7 tests), OK (5 tests), OK (2 tests)** réellement exécutés sur AVD API36. Les deux nouveaux contrôles utilisent le vrai JavaScriptSandbox et le bundle APK : partie à 1 000 points avec reprise intermédiaire/finale AtomicFile ; choix solo, prise, main visible, retour/reprise et construction online seulement après sélection. Le premier échec était un geste de défilement du test sur un bouton fixe, corrigé sans enlever les assertions.

Cette clôture ne change que des documents : sources/fixtures/bundle/tests identiques au code validé. Liens/blocs shell/YAML/diff à vérifier ; aucune nouvelle exécution Android locale assistant revendiquée. Vérifier les trois CI du dernier commit de la PR nº 20 avant de la rendre prête et de l'intégrer avec SHA attendu ; vérifier ensuite PR/main/arbre et CI de push. Inscrire SHA de fusion et CI main dans la PR sans nouveau commit destiné à inscrire son propre SHA. Donner la récupération complète de main et le build/install Android ; le solo ne demande ni compte ni backend ni PNJ de script. L'essai sur l'émulateur du développeur reste distinct des preuves AVD et sera utile pour sa compatibilité WebView et l'expérience en mode avion, sans bloquer artificiellement la livraison déjà testée. Compatibilité de tous les appareils, release Google Play et plaisir des PNJ non attestés par ces tests. Suite produit : statistiques/progression locales, paramètres et tutoriel ; entraînement RTX5070 futur conservé, aucun million de validation requis.


## Preuves CI des enchères — 29 octobre 2026

Code **692f91a** validé dans les trois CI : [moteur/backend 40826913637](https://github.com/sgramtinne-code/atoutia/actions/runs/40826913637), job **123291943219**, **601 moteur/620 backend/11 offline**, typechecks/builds/bundle et contrôles existants réussis ; [Android Kotlin 40826913728](https://github.com/sgramtinne-code/atoutia/actions/runs/40826913728), job **123291943550**, **237 JVM, zéro échec/ignoré**, deux APK et lint (**13 avertissements/1 suggestion**) ; [Android UI 40826913635](https://github.com/sgramtinne-code/atoutia/actions/runs/40826913635), job **123291942932**, **OK (9 tests), OK (3 tests), OK (7 tests), OK (5 tests), OK (2 tests)** sur AVD API36, soit **26/26 instrumentés**. Le premier choix est entièrement contenu dans la zone des commandes avant défilement à 640 × 360 dp/police 1,3 ; callback exact, blocage pendant validation, Passer et main immobile vérifiés. Les 25 contrôles antérieurs restent réussis, dont le vrai moteur solo/reprise AtomicFile.


## Statistiques solo validées — 29 octobre 2026

Code **67ec669** validé dans les trois CI : [moteur/backend 40831462142](https://github.com/sgramtinne-code/atoutia/actions/runs/40831462142), job **123306404706**, **601 moteur/620 backend/11 offline**, typechecks/builds/bundle et contrôles existants réussis ; [Android Kotlin 40831462163](https://github.com/sgramtinne-code/atoutia/actions/runs/40831462163), job **123306404500**, **245 JVM, zéro échec/ignoré**, deux APK et lint (**13 avertissements/2 suggestions**, aucune suppression) ; [Android UI 40831462171](https://github.com/sgramtinne-code/atoutia/actions/runs/40831462171), job **123306404510**, **OK (9 tests), OK (3 tests), OK (7 tests), OK (5 tests), OK (3 tests)** sur AVD API36, soit **27/27 instrumentés**. Les huit nouveaux JVM passent. Le test réel du moteur prouve migration legacy à mi-match, fin comptée une fois, reprise et nouveau match gardant les totaux. L'UI vérifie consultation sans mutation, zéro moteur/service démarré pour les statistiques, erreur/réessai et trois choix visibles à 640 × 320 dp/police 1,3. Les agrégats du test d'affichage sont synthétiques ; le test de panne disque est un mock JVM, pas une saturation physique.

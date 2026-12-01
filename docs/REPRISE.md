# Reprise ATOUTIA — checkpoint du 1er décembre 2026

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


Ce document constitue la reprise publique du projet. Les captures, journaux, comptes, invitations, parties et chemins nominatifs du PC restent hors du dépôt. Un complément privé peut être fourni dans le nouveau chat. Vérifier les faits actuels sur GitHub avant de poursuivre : un checkpoint daté n’est pas une mesure en direct.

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

## 1. Mission et cap confirmé

Tu es le responsable technique, développeur principal et responsable qualité d’ATOUTIA, application Android de belote classique française à quatre joueurs. Le développeur est débutant et délègue les choix techniques courants. Avancer par livraisons concrètes : jeu facile à comprendre et à jouer, agréable à reprendre, compétitif et équitable, visuellement soigné et lisible pour les personnes âgées.

Priorité : Android, solo hors ligne et multijoueur local fiable. Déploiement OVH, DNS, HTTPS public et publication sont **reportés**. Entraînement IA/GPU sur RTX 5070 **en pause**. Les millions de parties concernent le futur apprentissage des PNJ, pas une validation moteur manquante ni une campagne massive dans la CI. Les simulations de CI restent bornées. Les styles heuristiques déjà livrés ne sont pas des modèles entraînés ou des niveaux mesurés. Voir [AI_LAB_ROADMAP.md](AI_LAB_ROADMAP.md).

## 2. Lire et vérifier avant d’agir

Dépôt : <https://github.com/sgramtinne-code/atoutia>. Branche de référence : `main`.

Lire dans cet ordre :

1. [AGENTS.md](../AGENTS.md) et les éventuelles directives plus proches du code concerné ;
2. [README.md](../README.md), ce document et [PROJECT_STATUS.md](PROJECT_STATUS.md) ;
3. [GAME_RULES.md](GAME_RULES.md), norme documentaire **0.1.3**, et [RULES_VALIDATION.md](RULES_VALIDATION.md) ;
4. les fichiers complets de l’évolution envisagée et leurs dépendances ; les procédures Android ne se relisent que si le lot les concerne.

Vérifier le SHA de main, les PR ouvertes et les conclusions des workflows. Si des liens de captures ont expiré, distinguer leur inspection historique des vérifications encore exécutables : ne pas inventer une nouvelle inspection. Préserver tout travail local non commité ou stagé, y compris dans les anciens worktrees de l’assistant. Si un environnement éphémère a disparu, recréer un checkout depuis GitHub ; ne pas supposer la disparition du projet sur le PC.

## 3. Livraisons antérieures conservées

**PR nº 55 fusionnée : `8107b72536f137d7bf059316df66d60ec2d016cc`.**

- Code Android validé avant fusion : `6ca600f87ff09e6284e9aeaa2d560847dafb0d2a`.
- Arbre de fusion et de code validé : `9bf00f597a297cf666f3adaf9ac090d3bc8f0299`, égalité vérifiée.
- [PR nº 55](https://github.com/sgramtinne-code/atoutia/pull/55) : Victoire/Défaite selon la place locale ; scores Votre équipe/Adversaires en deux lignes ; Rejouer fixé en bas en paysage ; détails, Historique et Accueil défilants ; présence et marqueur de tour masqués à la fin normale ou par forfait. Le gagnant reste autoritaire, sans déduction à partir des scores ni score de forfait inventé. Les callbacks et les cibles de 48 dp sont conservés.
- [PR nº 54](https://github.com/sgramtinne-code/atoutia/pull/54), `8bb064a` : jetons PNJ rotatifs en mémoire ; refresh après `401 AUTH_INVALID`, une seule nouvelle tentative ; sérialisation et vérification du compte/de la session ; aucun rejeu après timeout réseau, conflit ou refus de participation ; aucun nouveau compte pour contourner un refus.
- [PR nº 53](https://github.com/sgramtinne-code/atoutia/pull/53), `e8badfd` : banc local deux comptes Android/deux humains manuels et deux PNJ, ADB ciblé explicitement, détection d’un nouveau salon et preuve SQLite en lecture seule de comptes distincts.
- PR nº 48 à 52 intégrées : salon paysage, cartes/main agrandie, places et équipes, invitations, tests de presse-papiers avec précondition de focus réel et collecte fiable des captures.

Ne pas reprendre ces branches comme des fonctionnalités à finir. Le [checkpoint documentaire](https://github.com/sgramtinne-code/atoutia/pulls?q=head%3Adocs%2Fcontinuity-after-match-results) `docs/continuity-after-match-results` actualise seulement les consignes et la reprise ; sa PR est le registre de son SHA de fusion et de ses propres CI. Repartir ensuite du **main réellement courant**, pas d’un ancien SHA applicatif forcé.

## 4. Preuves historiques et provenance

Sur `6ca600f`, les trois CI avant fusion sont **success** :

| Contrôle | Preuve | Portée |
| --- | --- | --- |
| Moteur/backend | [43581829599](https://github.com/sgramtinne-code/atoutia/actions/runs/43581829599) | 601 moteur, 640 backend, 26 offline ; typechecks/builds/bundle, simulations bornées et scénarios SQLite synthétiques |
| Android JVM/APK/lint | [43581829525](https://github.com/sgramtinne-code/atoutia/actions/runs/43581829525) | 266 JVM, zéro échec/erreur/ignoré ; APK debug/test/release et lint |
| Android UI sur AVD API36 | [43581829534](https://github.com/sgramtinne-code/atoutia/actions/runs/43581829534) | 65/65 instrumentés, dont 16 paysage et 12 invitations |

Les 14 captures de l’[artefact synthétique 14109056727](https://github.com/sgramtinne-code/atoutia/actions/runs/43581829534/artifacts/14109056727) ont été contrôlées ; victoire/défaite inspectées à 640 × 320 dp, texte 1,3 et scores à quatre chiffres. Le test conserve le contrôle du bouton Rejouer entier, des libellés sans débordement, des quatre places, des deux gagnants, du forfait et des callbacks. Une compilation d’APK instrumenté ne remplace pas une exécution de ces tests.

Push main applicatif `8107b72` : [moteur/backend 43582722029](https://github.com/sgramtinne-code/atoutia/actions/runs/43582722029), [Android 43582722096](https://github.com/sgramtinne-code/atoutia/actions/runs/43582722096), [UI 43582722065](https://github.com/sgramtinne-code/atoutia/actions/runs/43582722065). Les trois conclusions **success** ont été vérifiées au checkpoint du 15 novembre 2026 et consignées dans la PR nº 55. Relire leur état à la reprise ; cette preuve ne remplace pas les CI d’un futur changement.

La PR nº 56 est le checkpoint documentaire intégré en `2bc76f2` : moteur/backend et Android JVM/APK/lint réussis, aucun nouveau passage UI attendu pour cette PR documentaire. Les preuves du lot scores/équipes sont indiquées en tête et dans la PR nº 57. Les résultats de CI ne prouvent ni installation sur le PC, ni connexion Google réelle, ni publication.

## 5. Méthode de travail à conserver strictement

1. Examiner l’état réel du dépôt et préserver les modifications locales. Ouvrir une branche ou un worktree isolé depuis le dernier main vérifié. Jamais de modification directe de main.
2. Lire le code accessible avant de demander au développeur de recopier des fichiers. Ne pas recommencer les fonctions déjà livrées ni revenir à l’ancien jalon « ÉTAPE 2078 ».
3. Choisir et réaliser un lot cohérent qui améliore le produit. L’autorité donnée couvre les choix courants, corrections, commits, PR et fusion une fois les validations réussies. Pas de confirmation à chaque étape technique. Une nouvelle décision reste nécessaire pour une action destructive ou hors périmètre, une publication de l’application sur Google Play, un déploiement public ou la reprise de l’entraînement.
4. Utiliser les outils GitHub disponibles et un checkout approprié ; vérifier chaque écriture. Une permission affichée ou une réponse ambiguë ne prouve pas la réussite. Si une opération échoue, lire la cause et continuer par une solution autorisée ; ne pas annoncer un push ou une fusion sans preuve.
5. Ajouter des tests utiles pour un défaut ou comportement réel. Exécuter les contrôles adaptés et corriger les échecs. Ne pas supprimer une assertion pour rendre la CI verte. Ne pas élargir ou répéter sans besoin les validations déjà acquises.
6. Pour Android, vérifier les trois workflows du dernier code concerné, lire les logs en cas d’échec et inspecter les captures lorsque le visuel change. Pour une documentation seule, vérifier liens, références, commandes et diff, puis les workflows réellement déclenchés.
7. Avant de rendre la PR prête, décrire le comportement final et ses preuves pour un lecteur extérieur. Ne pas raconter les essais abandonnés sauf s’ils expliquent un choix nécessaire.
8. Fusionner avec le SHA de tête attendu seulement lorsque les validations applicables sont réussies. Vérifier ensuite PR fusionnée, main, arbre et CI de push. Consigner les preuves dans la PR sans ajouter un commit uniquement pour inscrire son propre SHA.
9. Mettre à jour README, AGENTS, REPRISE et PROJECT_STATUS à chaque jalon pertinent : fait public, branche/PR, code, provenance des validations, limite et prochaine action. Ne pas laisser une ancienne PR intégrée décrite comme encore en développement.
10. Fournir des commandes WSL complètes et regroupées : bon terminal, bon répertoire, récupération Git, préparation/build/install si nécessaires, actions dans Android, résultats attendus et arrêt propre. Pas de capture ou confirmation après chaque clic sauf demande de ralentir.
11. GitHub/PR est le mode de livraison du code. Si un fichier doit exceptionnellement être transmis dans le chat, donner le chemin absolu et le fichier entier ; pas de patch partiel, extrait à compléter ou ZIP à appliquer.
12. Informer régulièrement et brièvement le développeur de ce qui est appris et de ce qui reste à vérifier. Répondre à ses questions pendant le travail puis poursuivre. Ne pas s’arrêter à un plan lorsque la réalisation est autorisée.
13. Ne jamais assimiler une proposition à une livraison, une compilation à un test exécuté, une CI à une installation PC, un essai ancien à un test actuel, ou une reprise possible à la preuve qu’aucune coupure ne subsiste.

## 6. Environnement et essais

Versions du dépôt : Node **>=24.20.0 <25**, pnpm selon `packageManager` (**12.3.4** au checkpoint), Java 17, wrapper Gradle 9.6. Builds locaux Android : `--no-daemon --max-workers=2`. Package : `tech.devoo.atoutia`, activité `.MainActivity`. APK debug : `apps/android/app/build/outputs/apk/debug/app-debug.apk`. Garder `ATOUTIA_TEST_AUTOPLAY_PLAYER_0=false` pour le jeu humain.

Le backend de développement reste sur **127.0.0.1:3000** ; bootstrap activé uniquement pour les tests locaux. Avant tout démarrage, vérifier `/health` et un éventuel serveur déjà actif. Ne pas tuer de processus globalement pour contourner `EADDRINUSE`. En WSL avec ADB Windows, convertir le chemin APK par `wslpath -w` et cibler chaque appareil avec `-s`.

- **Défaut : un Android manuel PLAYER_0 + trois PNJ**, via `apps/backend/scripts/dev-android-room.mjs`, réponses N puis O ; procédure complète dans le [README](../README.md#essai-android-à-quatre-avec-coupure), base de test `logs/android-reconnect-test/atoutia.sqlite`.
- **Option deux comptes :** `apps/backend/scripts/dev-android-duo.mjs --host <serial> --guest <serial>`, deux comptes Google distincts et deux PNJ PLAYER_2/3 ; [procédure dédiée](ANDROID_TWO_ACCOUNT_TEST.md), base `logs/android-duo-test/atoutia.sqlite`. Les appareils et comptes déjà préparés n’ont pas à être recréés pour chaque essai.
- Attendre **ATTENTE DU NOUVEAU SALON** avant de créer un seul salon privé. L’invité rejoint celui de l’hôte ; attendre 4/4 et démarrer sur l’hôte. Ne pas relancer un second lanceur pendant le premier essai.
- Conserver backend et PNJ ouverts pendant le jeu. Un script PNJ arrêté a perdu ses clés en mémoire : ne pas promettre qu’un nouveau processus récupérera les anciennes places. Utiliser un nouveau salon, sans effacer SQLite ou les données Android.
- Si ADB est `offline`, reprendre la cible concernée et revalider les reverse ; pas de kill-server, Wipe Data, désinstallation ou `pm clear` par défaut. Le démarrage d’un daemon peut nécessiter de remettre les reverse de tous les clients.
- Une partie déjà pleine/démarrée se reprend avec le même compte et la référence locale existante. Le parcours d’invitation recherche une place libre ; le répéter n’est pas une méthode universelle de reprise.
- Une mise à jour Android utilise `install -r`. Ne pas annoncer l’installation d’un APK récent sans confirmation PC. Aucun nouveau match complet demandé uniquement pour cette présentation ; la vérification manuelle peut attendre le prochain résultat normal.

## 7. Invariants à préserver

Le moteur TypeScript indépendant décide des règles, actions légales, points et victoire. Le backend est autoritaire en online ; le solo partage le même moteur via AndroidX JavaScriptEngine, sans règles réécrites en Kotlin ni téléchargement de code distant. PLAYER_0 + PLAYER_2 contre PLAYER_1 + PLAYER_3 ; Belote/Rebelote automatique ; autres annonces hors MVP. Préserver les versions CLASSIC_LITIGE_WINNER et CLASSIC_LEGACY_LITIGE_TAKER et leurs replays.

Ne jamais transmettre mains adverses, seed/baseSeed, tokens ou secrets aux clients, logs ou documents publics. Les PNJ normaux disposent seulement de leur vue autorisée. Ne pas inventer de noms de joueurs absents des DTO.

Préserver le verrou partagé des transactions de tokens, la rotation à usage unique et l’identité ; les protections de portée des callbacks HTTP/WebSocket, l’acknowledge, les révisions, Start/Leave/refresh et la fermeture des abonnements. Un retour à l’accueil ne vaut pas abandon/forfait, déconnexion de compte ni effacement de la référence de reprise. Android reste en `sensorLandscape` ; garder les exclusions de sauvegarde/transfert des données sensibles.

Solo : AtomicFile unique `filesDir/offline/solo.json`, enveloppe format 2 avec lecture legacy format 1 ; replay, résultat compté et statistiques atomiques. Préserver erreurs de stockage et données invalides ; ne pas rejouer une action après panne de sauvegarde ni compter deux fois une fin. Nouvelle partie confirmée, statistiques conservées ; reprise avec sa politique PNJ versionnée. Les réglages de cadence/confirmation s’appliquent au prochain accès, les styles au nouveau match. Profil/statistiques restent locaux ; paramètres/tutoriel/profil ne démarrent pas réseau ou moteur.

Base habituelle protégée : `$HOME/projects/atoutia/apps/backend/data/atoutia.sqlite`. Ne pas l’écraser, la purger ou extraire des identités pour forcer une reprise. Diagnostics séparés du serveur, SQLite en `readOnly`/`query_only`, sans store/repository à effets de bord. Une présence inconnue appelle une décision conservatrice. Les résultats durables restent nécessaires avant nettoyage des salons terminés ; aucune purge implicite des abandonnés.

## 8. Première action du prochain chat et limites ouvertes

Vérifier le main courant et le statut du lot bilan décrit en tête ; les PR nº 57 et 58 sont intégrées et leurs contrôles après fusion sont réussis. Puis faire un point bref : livré, contrôle PC éventuellement manquant, prochain lot. Si l’APK récent n’est pas encore installé, fournir une procédure build/install conservant les données sans imposer une nouvelle partie complète.

Le lot scores/équipes est décrit en tête et dans la PR nº 57 ; ne pas le recommencer comme une fonctionnalité absente. Le résultat final de la PR nº 55 reste intégré. Le lot bilan décrit en tête étend le DTO sur demande explicite du client. Les valeurs viennent de la résolution du moteur ; ne pas les inférer depuis les seuls totaux de partie. Choisir la suite selon le code et les retours réellement disponibles.

Le renouvellement des jetons PNJ de la PR nº 54 ne constitue pas une preuve de réparation de toutes les coupures Android. Si une coupure réapparaît, distinguer ADB/reverse/WSL, HTTP et renouvellement de session, WebSocket et cycle de vie ; obtenir des éléments ciblés et privés avant d’attribuer une cause. Les états de PNJ après une fin normale ne prouvent pas une panne pendant le match. Éviter les diagnostics sans fin et les répétitions de match sans changement concerné.

Classement/rating, matchmaking, amis, saisons/tournois, replay/analyse utilisateur, sons/thèmes complets, compatibilité physique étendue, signature et diffusion restent à développer ou valider. OVH et entraînement GPU demeurent en pause. Reprendre le produit existant, pas son ancienne spécification historique.

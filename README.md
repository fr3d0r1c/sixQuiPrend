# Six qui prend

[![Tests](https://github.com/fr3d0r1c/sixQuiPrend/actions/workflows/ci.yaml/badge.svg)](https://github.com/fr3d0r1c/sixQuiPrend/actions/workflows/ci.yaml)

## Présentation

Adaptation en Java du jeu de cartes **6 qui prend !** (Wolfgang Kramer, 1994). À chaque tour, les joueurs posent une carte en même temps. Les cartes viennent compléter quatre séries, et celui qui pose la 6e carte d'une série la ramasse avec toutes ses têtes de bœuf. La partie s'arrête dès qu'un joueur dépasse 66 têtes (seuil réglable), et c'est le joueur qui en a le moins qui gagne.

Ce projet a été réalisé dans le cadre du cours de programmation orientée objet en Java à l'esaip.

- La **V1** correspond à la version rendue pour le TP : le jeu complet en console.
- La **V2** ajoute quatre niveaux de bots avec un benchmark, une **interface graphique JavaFX** animée, et un **mode multijoueur en ligne** (client-serveur en TCP, jouable entre plusieurs PC).
- La **V3** ajoute un bot **EXPERT** qui simule la suite de la manche (méthode de Monte-Carlo), des **options de partie** (seuil de fin, variante tactique, niveau des bots en ligne), du **confort de jeu** (historique, glisser-déposer, sons), des **statistiques sauvegardées** d'une partie à l'autre, et un **jeu en ligne complet** : chat, délai de jeu avec compte à rebours, et bouton « Rejouer » sans relancer le serveur.
- La **V4** industrialise le projet : construction avec **Maven**, tests **JUnit** lancés par une **intégration continue**, **salons** pour plusieurs parties en même temps, **reconnexion** après une coupure, serveur **hébergé avec Docker** sur un homelab, **sécurisé**, et ouvert à Internet avec Tailscale Funnel.
- La **V5** ajoute un **client web en Vue.js** : on joue depuis un simple navigateur, sur ordinateur ou sur téléphone, sans rien installer, contre les mêmes joueurs que le client JavaFX. Le site a **deux thèmes** (clair et cyberpunk), un écran des **règles**, un **classement en direct**, et il est publié en **HTTPS**. La **V5.1** l'anime : chaque thème a ses propres mouvements, de la distribution des cartes jusqu'au podium final. La **V5.2** corrige les retours des premiers testeurs : les vrais pseudos dès l'attente, un bandeau « En attente de N joueurs », un bouton pour se déconnecter, des options de création repliées, et de nouvelles animations. La **V5.3** permet de **créer sa partie** : des délais de jeu réglables, et des **salons privés** protégés par un code.

![Une partie en ligne](docs/partie-en-ligne.png)

![Le client web, thème clair](docs/client-web-clair.png)
![Le client web, thème cyberpunk](docs/client-web-cyber.png)

**Jouer tout de suite, depuis un navigateur :** <https://homelab.tailef9dea.ts.net:10000>

## Prérequis

- Un **JDK 27** : le `pom.xml` compile pour Java 27 (`maven.compiler.release`).
- **Apache Maven** (3.9 ou plus récent), avec son dossier `bin` dans le `PATH`. `mvn -v` doit répondre et afficher le bon JDK.
- **Rien d'autre à installer pour JavaFX** : Maven télécharge tout seul les modules `javafx-controls` et `javafx-media` (pour les sons) dans sa version 27, au premier lancement.
- **Pour le client web seulement** : **Node.js** (22.18 ou plus, ou 24.12 ou plus, comme le demande `web/package.json`). Le projet est développé, testé et construit avec **Node 26**. Pour **jouer**, il ne faut rien : un navigateur suffit.

## Lancer le projet

Le projet est construit avec **Maven**. Toutes les commandes se tapent à la racine du projet, là où se trouve le `pom.xml`. Maven compile ce qui a changé avant de lancer, et ne lance **rien** si la compilation échoue.

| Ce qu'on lance | Commande Maven | Raccourci Windows |
| --- | --- | --- |
| le jeu graphique en local, contre 1 à 9 bots | `mvn javafx:run` | `.\lancer.bat fx` |
| le client graphique pour jouer en ligne | `mvn javafx:run@enligne` | `.\lancer.bat enligne` |
| le serveur de jeu en ligne (les parties se créent ensuite depuis les clients, voir [Le hall et les salons](#le-hall-et-les-salons)) | `mvn compile exec:java@serveur` | `.\lancer.bat serveur` |
| le jeu en console (la V1) | `mvn compile exec:java@console` | `.\lancer.bat console` |
| le benchmark des bots | `mvn compile exec:java@bench` | `.\lancer.bat bench` |
| un client automatique (il joue toujours sa première carte), pratique pour les tests | `mvn compile exec:java@auto "-Dexec.args=PSEUDO"` | `.\lancer.bat auto PSEUDO` |
| un client en mode texte, pour taper les messages du protocole à la main | `mvn compile exec:java@texte "-Dexec.args=adresse"` | `.\lancer.bat texte [adresse]` |
| une console graphique qui affiche les messages échangés avec le serveur (débogage) | `mvn javafx:run@clientfx` | `.\lancer.bat clientfx` |
| les tests unitaires (JUnit) | `mvn test` | `.\lancer.bat tests` |

- **Deux plugins** se partagent les lancements : `javafx-maven-plugin` pour les programmes qui ouvrent une fenêtre JavaFX (il ajoute les modules et l'option `--enable-native-access`), et `exec-maven-plugin` pour tous les autres. Chaque programme est une **exécution** du plugin, appelée par son nom après `@`.
- **Dans PowerShell, les guillemets autour de `-Dexec.args=…` sont obligatoires** : sans eux, PowerShell coupe l'argument au premier point et Maven reçoit `.args=…`.
- `lancer.bat` passe aussi la console Windows en UTF-8 (`chcp 65001`), pour que les accents et les emojis du chat s'affichent correctement dans le terminal du serveur et du client texte.
- `lancer.bat` ne contient plus aucune logique de compilation : chaque cible appelle une seule commande Maven, en mode silencieux (`-q`). Sans argument, il affiche la liste des cibles.

**Le client web** se lance depuis le dossier `web/`, avec **npm** :

| Ce qu'on lance | Commande (dans `web/`) |
| --- | --- |
| installer les dépendances (la première fois, puis après chaque modification de `package.json`) | `npm install` |
| le site en mode développement, rechargé à chaque modification : <http://localhost:5173> | `npm run dev` |
| les tests unitaires (Vitest) | `npm run test:unit -- --run` |
| la version de production, dans `web/dist/` | `npm run build` |

Le serveur Java doit tourner à côté (`.\lancer.bat serveur`). En développement, le site le cherche à l'adresse écrite dans **`web/.env.development`** (`VITE_WS_URL=ws://localhost:5556`). Pour viser un autre serveur sans modifier ce fichier, par exemple celui du homelab, on crée à côté un **`web/.env.development.local`** : ses valeurs ont la priorité, et il n'est jamais commité (`*.local` est dans le `.gitignore`). Vite ne relit ces fichiers qu'au démarrage : il faut relancer `npm run dev` après les avoir modifiés.

## Le jeu graphique (JavaFX)

- **Écran d'accueil** : choix du nombre de bots (1 à 9), de leur niveau, du seuil de fin de partie, de la variante tactique et des sons. Les réglages sont conservés quand on revient à l'accueil pour rejouer. L'accueil affiche aussi les **statistiques** des parties précédentes (voir [Les statistiques](#les-statistiques)).
- **La table** : les quatre séries au centre, la main du joueur en bas et les scores à droite, avec une couleur par joueur.
- **Les tours animés** : les cartes se posent une par une, dans l'ordre croissant. Chaque carte du dernier tour a un **halo** à la couleur du joueur qui l'a posée, et une bulle d'aide indique son nom au survol.
- **Les ramassages** : un « +N 🐮 » monte sur la ligne du joueur qui ramasse. Quand la carte du joueur est trop petite, les séries s'éclairent et il clique sur celle qu'il veut ramasser.
- **Jouer une carte** : un clic sur la carte, ou un **glisser-déposer** de la main vers la table. Le plateau n'accepte que les cartes de la main du joueur : un texte glissé depuis une autre application est refusé.
- **L'historique** : un panneau sous les scores liste chaque pose et chaque ramassage (« Bot 2 pose 47 », « Moi ramasse 5 🐮 »), avec des séparateurs de manches et de tours. Il garde les 50 dernières lignes, ce qui permet de vérifier après coup ce qui s'est passé pendant une animation.
- **Les sons** : un son quand une carte est posée, un autre pour un ramassage. Ils se coupent depuis l'accueil, et un fichier son manquant n'empêche pas de jouer (le jeu affiche simplement « Son introuvable » dans le terminal).
- **La fin de partie** : un écran affiche le classement, avec un bouton pour revenir à l'accueil et un bouton pour quitter.

## Le client web (navigateur)

Le client web joue **en ligne uniquement** : il se connecte au même serveur que le client JavaFX, et les deux peuvent se retrouver **dans le même salon**. Il est écrit en **Vue 3** (Composition API, `<script setup>`), construit avec **Vite**, et testé avec **Vitest**.

### Les écrans

- **La connexion** : une accroche (un éventail de cartes, les atouts du jeu) et le choix du pseudo. Les erreurs du serveur (« Nom déjà pris »…) s'affichent dans le formulaire, sans effacer ce qui a été tapé.
- **Le hall** : trois grosses actions (**Partie rapide** contre 3 bots de niveau Moyen, **Entre amis** qui descend jusqu'au formulaire de création, **Nouveau ici ?** qui ouvre les règles), la liste des salons mise à jour en direct (sièges occupés, « En attente » ou « Partie en cours », bouton grisé « Complet »), et la création d'un salon. Le niveau des bots, le seuil et la variante sont **repliés** sous « Options avancées » (un `<details>`), avec un résumé des valeurs choisies (« MOYEN · seuil 66 ») : on crée une table en deux clics, et on ne déplie que si on veut changer les règles. Un bouton **Se déconnecter** ramène à l'écran de connexion pour changer de pseudo. Les compteurs d'humains et de bots sont bornés, et le bouton « Créer » reste grisé tant que la table n'est pas valide, avec les **mêmes règles que le serveur** (au moins 1 humain, 2 à 10 joueurs) : le serveur revérifie de toute façon.
- **Le plateau** : les quatre séries sur un tapis, avec les emplacements vides et la 6e place signalée en rouge, le nombre de têtes de chaque série, la consigne (« À toi de jouer ! », « Ta carte est trop petite : choisis la série à ramasser »…), le compte à rebours avec sa jauge (rouge sous 5 secondes), et la main, **collée en bas de l'écran** (`position: sticky`) pour rester visible même quand on fait défiler la page. Au début de chaque nouvelle manche, une annonce « Manche 2 » apparaît au centre pendant deux secondes. Tant que la table n'est pas complète, la consigne indique « La partie démarre dès que la table est complète » et un **bandeau** affiche le nombre de joueurs encore attendus (« En attente de 1 joueur… »), mis à jour à chaque arrivée.
- **L'historique et le chat** : un seul panneau à deux **onglets**, « Partie » (les arrivées à la table, les tours, les poses et les ramassages) et « Chat ». Quand un message arrive pendant qu'on regarde la partie, un compteur de messages non lus s'affiche sur l'onglet « Chat ». Les deux listes restent en mémoire quand on change d'onglet : on retrouve le chat là où on l'avait laissé. Le chat est vidé en revenant au hall, mais pas quand on rejoue avec les mêmes joueurs.
- **Le classement en direct** : à chaque message `SCORES`, les joueurs sont reclassés selon leurs têtes **déjà comptées et celles de la manche en cours**. Les ex aequo partagent leur rang, et une flèche (▲ +1, ▼ -2) montre qui vient de gagner ou de perdre des places. Les flèches ne changent que lorsqu'un rang change vraiment.
- **La fin de partie** : une fenêtre par-dessus le plateau, avec le classement final, des barres proportionnelles aux têtes, « Victoire ! », « Alice gagne ! » ou « Égalité ! », et les boutons **Rejouer** et **Retour au hall**.
- **Les règles** : une fenêtre accessible de partout (bouton « Règles » de l'en-tête), avec un exemple de carte pour chaque nombre de têtes. Elle s'ouvre **par-dessus** l'écran en cours : en pleine partie, le plateau continue de vivre derrière, et l'arrivée d'un message du serveur ne la ferme pas. Elle se ferme avec le bouton, la touche Échap ou un clic à côté.

### Deux thèmes

| | Clair | Cyberpunk |
| --- | --- | --- |
| Ambiance | jeu de société, couleurs vives, gros contours et ombres franches | fond sombre quadrillé, néons, angles droits |
| Polices | Fredoka, Nunito | Orbitron, Rajdhani, JetBrains Mono |
| Cartes | fond coloré, numéro dans une pastille, têtes de bœuf dessinées | fond noir, bordure et halo néon, têtes en losanges |
| Fin de partie | un podium à trois marches et des confettis | un titre « glitch » et des barres néon |
| Animations | rebonds, écrasements, cartes qui se dandinent | balayages, néons qui clignotent, affichage par à-coups |

- **La couleur d'une carte dépend de son nombre de têtes** (1, 2, 3, 5 ou 7), dans les deux thèmes : on repère d'un coup d'œil les cartes dangereuses.
- **Tout passe par des variables CSS.** Le thème choisi est écrit sur la balise `<html>` (`data-theme="clair"` ou `"cyber"`), et chaque thème définit les mêmes variables (`--fond`, `--accent`, `--carte-5`…). Les composants n'utilisent que ces variables : changer de thème ne recharge rien.
- **Le choix est mémorisé** dans le `localStorage` du navigateur. À la première visite, le site suit le réglage clair ou sombre du système (`prefers-color-scheme`). Une valeur stockée est toujours vérifiée avant d'être utilisée : une valeur inconnue (modifiée à la main, ou d'une ancienne version) fait revenir au thème clair.
- **Les polices sont hébergées avec le site** (paquets Fontsource), et non chargées depuis Google Fonts : le navigateur des joueurs n'envoie aucune requête à un service tiers.

### Sur téléphone

La même page s'adapte à l'écran, sans version séparée. Sous 600 pixels de large (`@media (max-width: 600px)`) : l'en-tête et le formulaire se resserrent, les cartes de l'éventail se chevauchent, chaque série tient sur **une seule ligne** de 6 places avec des cartes réduites, et **la main reste collée en bas de l'écran** (`position: sticky`) et défile horizontalement. Deux pièges rencontrés en route :

- un élément flex ne devient jamais plus étroit que son contenu, sauf avec `min-width: 0` : sans cette ligne, l'éventail de l'écran de connexion faisait déborder toute la page ;
- dans une rangée qui défile, les éléments flex **rétrécissent** avant que le défilement ne se déclenche : les cartes ont donc `flex-shrink: 0`.

### Les animations (V5.1)

Chaque moment du jeu a **deux animations**, une par thème : le thème clair rebondit comme un jeu de société, le thème cyberpunk s'affiche comme un écran.

| Moment | Clair | Cyberpunk |
| --- | --- | --- |
| Un titre, une consigne « À toi de jouer ! » | tombe et rebondit | se tape de gauche à droite, lettre par lettre |
| Les salons du hall | montent un par un, **en décalé** | glissent un par un, en se dévoilant |
| Le compte à rebours sous 5 secondes | tremble | clignote comme une alarme |
| Le survol d'une carte jouable | se dandine | son néon grésille |
| Un message du chat | gonfle comme une bulle | s'imprime |
| L'entrée dans une partie | le tapis se déplie | les bandes des séries se dévoilent |
| La distribution de la main | les cartes arrivent une par une, en tournant | les cartes se matérialisent de haut en bas |
| Une carte posée dans une série | tombe et s'écrase avant de reprendre sa forme | arrive en glissant, dans un flash |
| Une série ramassée | les cartes s'aplatissent et filent sur le côté | les cartes se dédoublent puis se dissolvent |
| Un changement de place au classement | les lignes glissent avec un petit rebond | les lignes sautent par à-coups |
| L'annonce d'une nouvelle manche | un coup de tampon | un écran qui s'allume |
| La fin de la partie | des confettis, puis le podium qui monte (3e, 2e, puis 1er) | le titre « glitch », et les barres qui se remplissent l'une après l'autre |

**Ajouts de la V5.2 :**

| Moment | Clair | Cyberpunk |
| --- | --- | --- |
| L'attente des joueurs (« En attente de 1 joueur… ») | les trois points sautillent l'un après l'autre | les points clignotent comme un curseur de terminal |
| Un joueur arrive à la table | sa ligne gonfle dans le classement | sa ligne s'imprime dans le classement |
| L'ouverture des options avancées | les trois réglages montent l'un après l'autre | les trois réglages glissent en se dévoilant |

Ces trois animations **réutilisent les mouvements existants** (`clair-pop`, `cyber-imprime`, `clair-entree`, `cyber-glisse`) : seuls `clair-points` et `cyber-curseur` sont nouveaux. Deux détails : un `<span>` est un élément *en ligne*, sur lequel `transform` n'a aucun effet, d'où le `display: inline-block` des points ; et seule l'**ouverture** des options est animée. À la fermeture, le navigateur retire l'attribut `open` et cache le contenu au même instant : il ne reste rien à animer.

**Comment c'est organisé.** Toutes les animations sont dans **un seul fichier**, `styles/animations.css`, chargé après les thèmes. Il définit les mouvements (`@keyframes clair-…` et `cyber-…`), et des classes au nom neutre (`anim-titre`, `anim-entree`, `anim-alerte`…). Chaque classe a une règle par thème, `[data-theme="clair"] .anim-titre` et `[data-theme="cyber"] .anim-titre` : les composants posent seulement la classe, sans savoir quel thème est actif. Changer de thème change donc aussi les animations, sans toucher au code des composants.

**Les listes animées avec Vue.** Une animation CSS ne se joue qu'à l'apparition d'un élément. Pour animer une carte **qui arrive ou qui part** d'une liste, le site utilise les composants `<Transition>` et `<TransitionGroup>` de Vue : au bon moment, ils ajoutent à l'élément des classes comme `pose-enter-active` (il arrive), `pose-leave-active` (il part, et Vue attend la fin de l'animation avant de le retirer de la page) ou `rang-move` (il a changé de place). Pour cette dernière, Vue mesure la position de chaque ligne avant et après le changement, et la fait glisser de l'une à l'autre (la technique *FLIP*). Les cartes de la main ont `appear`, pour être animées dès l'affichage du plateau, pas seulement quand une carte est ajoutée.

**L'effet « en décalé ».** Chaque salon et chaque carte reçoit son numéro dans une variable CSS (`:style="{ '--i': index }"`), et le délai se calcule en CSS : `animation-delay: calc(var(--i, 0) * 70ms)`. La règle du délai est écrite **après** celle de l'animation : le raccourci `animation: …` remet tous les réglages à zéro, délai compris, et il effacerait un délai écrit avant lui.

**Quelques pièges rencontrés :**

- **Une animation ne se rejoue pas toute seule.** La consigne change de texte, mais l'élément reste le même : l'animation ne repart pas. Avec `:key="consigne"`, Vue considère qu'à chaque nouveau texte, c'est un **nouvel** élément, et le recrée. À l'inverse, les deux onglets utilisent `v-show` et non `v-if` : le panneau caché reste dans la page, et les messages ne rejouent pas leur animation à chaque changement d'onglet.
- **Seulement les vraies cartes.** Les emplacements vides d'une série font partie du même `<TransitionGroup>`. La règle vise donc `.carte.pose-enter-active` (les **deux** classes sur le même élément), pour qu'un emplacement qui disparaît ne s'envole pas comme une carte ramassée.
- **Centrer et animer en même temps.** L'annonce de manche est centrée avec `translate: -50% -50%`, et non avec `transform` : l'animation modifie `transform`, et aurait sinon effacé le centrage. Elle a aussi `pointer-events: none` : les clics passent à travers, et elle ne bloque jamais le jeu.
- **Annoncer seulement une nouvelle manche.** Un `watch` sur le numéro de manche ne déclenche l'annonce que si le numéro **augmente** : « Rejouer » le remet à 1, et l'annonce ne s'affiche pas sur l'écran de fin.

**L'accessibilité.** Certaines personnes sont gênées, voire rendues malades, par les mouvements à l'écran, et l'indiquent dans les réglages de leur système (« Réduire les animations »). Le site le respecte : dans ce cas, une règle `@media (prefers-reduced-motion: reduce)` coupe **toutes** les animations et transitions, et tout s'affiche directement.

### La reprise après un rechargement

Le jeton de reconnexion et le pseudo sont gardés dans le **`sessionStorage`** de l'onglet. Après un rechargement de la page (F5), une mise en veille du téléphone ou une coupure, le site envoie `RETOUR <jeton>` au lieu de `NOM`, et le joueur retrouve sa place. Le `sessionStorage` est propre à chaque onglet : deux onglets peuvent jouer l'un contre l'autre sur le même navigateur. Si la reprise échoue (par exemple parce que le serveur a redémarré entre-temps), le jeton périmé est oublié et le joueur arrive simplement sur l'écran de connexion, **sans message d'erreur** : il n'a rien fait de mal.

### L'organisation du code

```text
web/src/
├── protocole.js      le découpage des messages (commande, données) et le décodage de chaque format (séries, scores, salons…)
├── etat.js           l'état de la partie vu par le client (un objet reactive), et traiter(ligne) qui l'applique message par message
├── connexion.js      la WebSocket : ouverture, envoi, reprise avec le jeton, et l'adresse du serveur
├── classement.js     les rangs (ex aequo compris) et les mouvements du classement en direct
├── cartes.js         le nombre de têtes d'une carte
├── theme.js          le thème choisi, sa validation et sa mémorisation
├── styles/           themes.css (les variables des deux thèmes) et animations.css (les animations de chaque thème)
├── App.vue           l'en-tête, et l'écran à afficher selon etat.ecran
└── components/       EcranConnexion, EcranHall, LigneSalon, EcranPlateau, CarteJeu, ClassementDirect, HistoriqueChat, FinPartie, EcranRegles, BoutonTheme
```

- **Le même découpage que le client JavaFX.** `etat.js` joue le rôle d'`EtatClient` : il ne connaît que ce que le serveur lui a envoyé, et les composants se contentent de l'afficher. Comme l'état est **réactif**, chaque message reçu met à jour l'écran tout seul. `protocole.js`, `etat.js`, `classement.js`, `cartes.js` et `theme.js` ne dépendent d'aucun composant : ils se testent sans navigateur.
- **Le serveur décide, ici aussi.** Le site envoie des demandes (`CARTE 42`, `SERIE 2`) et attend la réponse du serveur pour mettre à jour la main ou les séries.
- **L'adresse du serveur.** En développement, elle vient de `VITE_WS_URL`. En production, la variable n'existe pas, et le site la **déduit de sa propre adresse** : une page ouverte en `https://exemple:10000` se connecte à `wss://exemple:10000/ws`. Le même site fonctionne donc derrière n'importe quelle adresse, sans être reconstruit. Le `wss` (WebSocket chiffrée) est obligatoire derrière une page en HTTPS : le navigateur refuse qu'une page chiffrée ouvre une connexion en clair.
- **Le chat est affiché comme du texte**, jamais comme du HTML (pas de `v-html`) : un message qui contient `<script>` s'affiche tel quel, sans être exécuté.

**Côté serveur, rien n'a été réécrit pour le web.** Avant la V5, `ClientJeu` lisait et écrivait directement dans un socket TCP. Il passe maintenant par une petite interface, `Canal` (`envoyer`, `fermer`, `adresse`), qui a deux implémentations : `CanalTcp` pour les clients JavaFX (port 5555) et `CanalWebSocket` pour les navigateurs (port 5556, avec la bibliothèque **Java-WebSocket**). Le hall, les salons, les règles, la reconnexion et les protections ne savent pas par quel chemin un joueur est arrivé : c'est le polymorphisme, une fois de plus, comme pour les bots.

## Les options de partie

| Option | Valeur par défaut | Effet |
| --- | --- | --- |
| Seuil de fin | 66 | la partie s'arrête dès qu'un joueur **dépasse** ce nombre de têtes |
| Variante tactique | non | on ne joue qu'avec les cartes de **1 à 10 × nombre de joueurs + 4** (34 cartes à 3 joueurs). Toutes les cartes sont distribuées : chaque carte qu'on n'a pas vue est forcément dans la main d'un adversaire |
| Niveau des bots (en ligne) | MOYEN | le niveau des bots ajoutés par le serveur, et de ceux qui remplacent un joueur déconnecté |
| Délai pour choisir sa carte (en ligne) | 30 s | de 10 à 60 s ; une fois le temps écoulé, le serveur joue une carte à la place du joueur |
| Délai pour choisir la série (en ligne) | 15 s | de 5 à 30 s ; une fois le temps écoulé, le serveur ramasse la série la moins chère |
| Salon privé (en ligne) | non | le salon reste visible dans la liste, mais il faut son code pour y entrer (voir « Les salons privés ») |

En local, ces options se choisissent sur l'écran d'accueil. En ligne, chaque **salon** a ses propres options : on les choisit en le créant, dans l'écran du hall, ou avec la commande `CREER` du protocole. Elles sont toutes facultatives, et le niveau ne tient pas compte des majuscules :

```text
CREER humains=2 bots=3                                        (2 humains, 3 bots MOYEN, seuil 66, sans variante)
CREER humains=2 bots=3 niveau=expert                          (bots EXPERT)
CREER humains=1 bots=1 niveau=expert seuil=30 variante=oui    (bots EXPERT, seuil 30, variante tactique)
CREER humains=3 bots=0 delaicarte=20 delaiserie=10 prive=oui  (délais de 20 et 10 s, salon privé)
```

**Le format `clé=valeur` (V5.3).** Les options s'écrivent dans n'importe quel ordre, et seuls `humains` et `bots` sont obligatoires. Les clés ne tiennent pas compte des majuscules ; une clé inconnue, en double, sans valeur ou sans `=` est refusée. Le découpage est fait par `Protocole.decoderOptions()`, qui reçoit la liste des clés autorisées et renvoie une `Map`.

**L'ancien format reste accepté.** `CREER 1 1 expert 30 variante`, par position, fonctionne toujours : les clients JavaFX déjà installés chez des amis ne peuvent pas tous être mis à jour en même temps. Le serveur choisit le décodage selon la présence d'un `=`, et `ancienFormat()` convertit l'ancien format en **la même `Map`** : toutes les options passent ensuite par **un seul chemin de validation**, au lieu de deux qui finiraient par ne plus vérifier les mêmes choses.

Le seuil doit être compris entre `OptionsPartie.SEUIL_MIN` (10) et `OptionsPartie.SEUIL_MAX` (200) : c'est le modèle qui le vérifie, et les spinners de l'accueil et du hall utilisent les mêmes constantes. Les délais ont eux aussi leurs bornes dans `OptionsPartie` (`DELAI_CARTE_MIN`, `DELAI_CARTE_MAX`…). Elles ne sont pas là que pour le confort : sans maximum, un délai d'une heure par tour suffirait à bloquer pour longtemps l'une des 5 places de salon du serveur. Les curseurs du site et les spinners JavaFX reprennent ces bornes, mais c'est le serveur qui fait foi. Une option invalide (niveau inconnu, seuil hors limites, plus de 10 joueurs…) est refusée avec un message d'erreur qui rappelle les niveaux possibles, et le serveur continue de tourner.

Dans le code, les options sont regroupées dans la classe `OptionsPartie`, que l'on passe au constructeur de `Jeu`. Le constructeur sans argument utilise les règles officielles.

## Les statistiques

À la fin de chaque partie locale, le jeu enregistre une ligne dans le fichier `stats.txt`, à la racine du projet. Ce fichier est propre à chaque joueur : il est ignoré par git (`.gitignore`).

```text
2026-11-28;EXPERT;3;24;oui;66;non
```

Les champs sont, dans l'ordre : la date, le niveau des bots, le nombre de bots, le score du joueur, la victoire (`oui`/`non`), le seuil de fin et la variante tactique (`oui`/`non`).

- **Une victoire**, c'est finir **seul** à la première place : une première place ex aequo avec un bot ne compte pas.
- **L'accueil affiche les statistiques des règles choisies.** Une partie à 30 têtes ne se compare pas à une partie à 66 : quand on change le seuil ou la variante sur l'écran d'accueil, les statistiques se mettent à jour aussitôt. Pour ces règles, l'accueil affiche le total puis une ligne par niveau de bots rencontré : nombre de parties, victoires (et leur pourcentage), meilleur score et score moyen.
- **Les anciennes lignes restent lisibles.** Les lignes à 5 champs, écrites avant l'ajout des options, sont comptées avec les règles par défaut (seuil 66, sans variante).
- **Un fichier abîmé n'empêche pas de jouer.** Une ligne invalide (champ manquant, date ou niveau incorrect, autre chose que `oui`/`non`) est ignorée avec un message « Ligne ignorée » dans le terminal, et les autres lignes sont lues normalement. Si le fichier n'existe pas encore, les statistiques sont simplement vides.

Dans le code, `ResultatPartie` représente une partie (avec `versLigne()` et `depuisLigne()` pour passer du texte à l'objet), et `Statistiques` fait les calculs. Sa méthode `pourRegles(seuil, variante)` renvoie de nouvelles statistiques qui ne contiennent que les parties jouées avec ces règles.

## Le jeu en ligne

### Jouer sur un seul PC

1. Dans un premier terminal : `.\lancer.bat serveur`.
2. Dans deux autres terminaux : `.\lancer.bat enligne`, puis garder l'adresse `localhost`, choisir un pseudo et cliquer sur « Se connecter ». Le **hall** s'affiche.
3. Le premier joueur crée un salon (par exemple 2 humains et 2 bots). Le second le voit apparaître dans sa liste, le sélectionne et clique sur « Rejoindre ».

La partie démarre quand tous les humains attendus par le salon sont arrivés. Le serveur complète ensuite avec les bots (du niveau choisi à la création du salon) et enchaîne les manches tout seul.

**Avec le client web**, on remplace l'étape 2 par `npm run dev` dans le dossier `web/`, puis on ouvre <http://localhost:5173> dans deux onglets. On peut aussi mélanger : un joueur dans le navigateur, un autre dans le client JavaFX.

### Jouer entre deux PC du réseau local

Le serveur n'utilise aucune classe de JavaFX : il peut donc tourner sur une machine sans écran, par exemple un serveur Linux.

**Sur la machine serveur** (ici sous Linux, avec un JDK 27 et Maven installés) :

```bash
mvn -q compile exec:java@serveur
```

- Le serveur écoute sur le **port TCP 5555**, sur toutes les interfaces.
- Si un pare-feu est actif sur cette machine, il faut ouvrir ce port en **entrée** (par exemple `sudo ufw allow 5555/tcp`).
- Pour que le serveur continue à tourner après la fermeture d'une session SSH, on peut le lancer dans `tmux`. Pour un serveur permanent, la solution recommandée est Docker (voir la section suivante).

**Sur chaque machine joueur :** `.\lancer.bat enligne`, puis taper l'**adresse IP** du serveur à la place de `localhost`, en laissant la case « Connexion sécurisée (TLS) » décochée. Le champ accepte aussi la forme `adresse:port` si le serveur n'utilise pas le port 5555.

Pour vérifier le chemin réseau avant de jouer (PowerShell) :

```powershell
Test-NetConnection 192.168.1.133 -Port 5555     # doit afficher TcpTestSucceeded : True
```

Les clients n'ouvrent que des connexions **sortantes** : il n'y a rien à ouvrir dans le pare-feu des machines joueurs.

### Héberger le serveur avec Docker

Le serveur et le site tournent en permanence sur un **homelab** (un PC sous Debian 13), dans **deux conteneurs** Docker, à côté d'autres applications. Ils démarrent tout seuls avec la machine, et redémarrent s'ils plantent.

```text
Navigateur ──► nginx (conteneur « web »)  ├─ /    → les fichiers du site (web/dist)
                                           └─ /ws  → conteneur « serveur », port 5556 (WebSocket)
Client JavaFX ───────────────────────────────────► conteneur « serveur », port 5555 (TCP)
```

**Déployer ou mettre à jour** (sur la machine serveur, dans le dossier du dépôt cloné) :

```bash
git pull                       # récupérer la dernière version de main
docker compose up -d --build   # reconstruire les images et relancer les conteneurs en arrière-plan
docker compose logs -f serveur # suivre les logs du serveur (Ctrl+C quitte les logs, le serveur continue)
```

Il n'y a besoin ni de Java, ni de Maven, ni de Node sur la machine serveur : seulement de Docker. Tout ce qu'il faut pour compiler est dans les images.

**L'image du serveur, en deux étapes** (`Dockerfile`) :

```text
Étape « build »   : Maven + JDK 27   ──►  mvn compile  ──►  target/classes
                                     ──►  mvn dependency:copy-dependencies  ──►  target/lib (Java-WebSocket)
                                                              │ seules les classes et les .jar passent
Étape finale       : JRE 27 seul      ◄──────────────────────┘  ──►  java -cp "classes:lib/*" reseau.ServeurJeu
```

- L'image finale ne contient **ni Maven, ni le JDK complet, ni le code source** : seulement Java, les classes compilées, et les `.jar` dont le serveur a besoin pour tourner. Elle est plus légère, et plus sûre : moins d'outils à l'intérieur, c'est moins de choses qu'un attaquant pourrait utiliser.
- **Seulement les bibliothèques utiles.** Depuis la V5, le serveur utilise **Java-WebSocket**, qui n'est pas dans `target/classes` : sans copie de ses `.jar`, le conteneur s'arrêtait au démarrage avec `NoClassDefFoundError`. `copy-dependencies` les copie dans `target/lib`, avec `-DincludeScope=runtime` (pas de JUnit) et `-DexcludeGroupIds=org.openjfx` (pas de JavaFX : un serveur n'a pas d'écran). Dans le classpath `classes:lib/*`, le séparateur est `:` parce que l'image tourne sous Linux, et c'est Java lui-même qui comprend le `*` (« tous les `.jar` de ce dossier »).
- **Le `pom.xml` est copié avant le code.** Docker garde chaque instruction en cache, couche par couche. Quand seul le code Java change, l'étape qui télécharge les dépendances (`mvn dependency:go-offline`) est réutilisée telle quelle : une reconstruction passe de **111 secondes à 20 secondes**.
- **Le serveur ne tourne pas en `root`** : il est lancé par un utilisateur système sans droits, `joueur`. Si une faille permettait un jour de prendre le contrôle du processus Java, l'attaquant n'aurait presque aucun droit dans le conteneur.
- **`-Dstdout.encoding=UTF-8`** : un conteneur n'a pas de langue configurée, et sans cette option les accents des logs (« Salon 1 créé ») deviendraient des `?`. C'est le même problème que le `chcp 65001` de la console Windows.
- Le fichier **`.dockerignore`** exclut ce que Docker n'a pas besoin de recevoir (`target/`, `.git/`, les anciens `.class`, les PDF du sujet, `web/node_modules/`…) : le contexte de construction ne pèse que quelques dizaines de kilo-octets.

**L'image du site, en deux étapes elle aussi** (`web/Dockerfile`) :

```text
Étape « build »   : Node 26   ──►  npm ci  ──►  npm run build  ──►  dist/ (HTML, CSS, JavaScript, polices)
                                                                     │ seuls les fichiers construits passent
Étape finale       : nginx     ◄─────────────────────────────────────┘  + web/nginx.conf
```

- **`npm ci`** et non `npm install` : il installe **exactement** les versions de `package-lock.json`, et échoue si elles ne correspondent pas à `package.json`. Une construction automatique ne doit jamais avoir de surprise de version.
- Node et ses centaines de mégaoctets de `node_modules` ne servent qu'à construire : l'image finale, c'est nginx (95 Mo) **plus environ 1 Mo** pour tout le site.
- Comme pour Maven, `package.json` et `package-lock.json` sont copiés **avant** le reste du code : quand seul le code Vue change, l'installation des dépendances est reprise du cache.
- `web/.dockerignore` exclut `node_modules/`, `dist/` et les fichiers `.env*.local` : la copie locale de Windows ne doit jamais écraser celle installée dans l'image Linux, et un réglage personnel ne doit pas partir dans l'image.

**nginx sert le site et relaie la WebSocket** (`web/nginx.conf`) :

```nginx
location /ws {
    proxy_pass http://serveur:5556;              # « serveur » : le nom du service dans compose.yaml
    proxy_http_version 1.1;
    proxy_set_header Upgrade $http_upgrade;      # recopie l'en-tête « Upgrade: websocket » reçu du navigateur
    proxy_set_header Connection "upgrade";
    proxy_read_timeout 1h;                       # 60 s par défaut : une partie calme serait coupée
}
```

- **Le nom du service comme adresse.** Les conteneurs d'un même `compose.yaml` partagent un réseau privé, où chaque service est joignable par son nom : pas besoin de connaître une adresse IP.
- **Une WebSocket commence comme une requête HTTP**, qui demande à changer de protocole (`Upgrade: websocket`, réponse `101 Switching Protocols`). Par défaut, nginx ne transmet pas ces en-têtes : sans les deux lignes `proxy_set_header`, la connexion serait restée du HTTP ordinaire.
- Pour le navigateur, le site et la WebSocket viennent de **la même adresse**, ce qui permet au site de déduire l'adresse du serveur de la sienne (voir « Le client web »).

**Le lancement** (`compose.yaml`) :

| Service | Réglage | Valeur | Pourquoi |
| --- | --- | --- | --- |
| `serveur` | `ports` | `"5555:5555"` | les clients JavaFX. Le côté conteneur est fixé par le code (`ServeurJeu.PORT`) |
| `serveur` | (aucun) | port 5556 **non publié** | seul nginx joint la WebSocket, par le réseau interne de Docker. `docker compose ps` affiche `5556/tcp`, sans flèche : le port existe, mais il n'est pas joignable depuis l'extérieur |
| `web` | `ports` | `"127.0.0.1:8090:80"` | nginx n'est joignable **que depuis le homelab lui-même**, c'est-à-dire par Caddy et par Tailscale, qui ajoutent le HTTPS. Personne sur le réseau local ne peut le joindre en clair |
| `web` | `depends_on` | `serveur` | le serveur démarre avant le site |
| les deux | `restart` | `unless-stopped` | le conteneur redémarre s'il plante ou si la machine redémarre, sauf si on l'a arrêté soi-même |
| `serveur` | `logging` | `json-file`, `max-size: 10m`, `max-file: 3` | par défaut, Docker garde **tous** les logs d'un conteneur, sans limite de taille, et ils finiraient par remplir le disque de toutes les applications du homelab. Avec cette rotation, ils ne dépassent jamais 30 Mo |

**Une seule porte d'entrée par usage.** Les navigateurs passent tous par nginx, et nginx n'est lui-même joignable qu'à travers une couche HTTPS. Moins on ouvre de ports, moins il y a de surface à défendre.

**Journaliser les événements, pas le trafic.** Jusqu'à la V4, le serveur affichait chaque message envoyé aux joueurs : pratique pour déboguer, mais des centaines de lignes par partie. Les logs racontent maintenant seulement **ce qui se passe** : un salon créé ou fermé, un joueur parti ou revenu, une erreur. Une ligne de débogage oubliée dans `Salon.diffuser()` écrivait pourtant encore chaque message diffusé, **chat compris** : les conversations des joueurs finissaient dans les logs du homelab. Elle a été retirée avant l'ouverture du site à Internet (5.7).

**D'où vient le code.** GitHub reste la source unique du projet (la CI, le badge). Sur le homelab, un **Forgejo** (une forge Git auto-hébergée) en garde un **miroir**, qui se synchronise tout seul, et c'est depuis ce miroir que le homelab récupère le code. Le serveur suit toujours la branche `main`, c'est-à-dire du code mergé et vérifié par la CI.

**Ce que le premier déploiement a appris.** La première construction Docker a échoué : `cannot find symbol: class Salon`. Le fichier `Salon.java` avait disparu du disque, et un commit fait avec `git add -A` avait **enregistré sa suppression** sans que personne ne la remarque : `git add -A` ajoute les nouveaux fichiers, mais aussi les suppressions. Sur le PC de développement, rien ne le signalait ; seule une machine qui repart **uniquement de ce qui est dans Git** (la CI ou Docker) pouvait le révéler. Le fichier a été restauré depuis l'historique de Git. Depuis, un coup d'œil à `git status` avant chaque commit repère les lignes `deleted:`.

**Ce que le déploiement de la V5 a appris.**

- **Windows ne distingue pas les majuscules dans les noms de fichiers, Linux si.** Le fichier du site s'appelait `DockerFile` : il fonctionnait sur le PC, mais Docker, sur le homelab, cherchait `Dockerfile` et ne le trouvait pas. Pour corriger un tel nom, il faut passer par `git mv`, puisque Windows ne voit pas la différence et Git risque de ne pas la voir non plus.
- **Certains bugs n'apparaissent qu'avec un serveur qui tourne longtemps.** Sur le PC, le serveur est relancé à chaque essai. Sur le homelab, un salon « Partie en cours, 3/3 joueurs » est resté affiché alors que plus personne n'était connecté (voir « Le hall et les salons »).
- **Un programme déjà lancé ne voit pas le nouveau code.** Après une correction, un test qui échoue encore peut simplement venir d'un serveur qui tourne depuis avant la modification : il faut le relancer avant de conclure.

### Jouer depuis Internet (Tailscale Funnel)

Le jeu du homelab est aussi ouvert **à tout Internet**, sans que les joueurs aient besoin d'installer Tailscale, sans ouvrir aucun port sur la box et sans révéler l'adresse IP du domicile. C'est le rôle de **Tailscale Funnel**. Deux portes sont ouvertes, une par type de client, et **rien d'autre** du homelab (la forge Git, l'administration du DNS, les autres projets) n'est joignable depuis Internet.

| Client | Adresse publique | Funnel transmet à |
| --- | --- | --- |
| navigateur | `https://homelab.tailef9dea.ts.net:10000` | nginx (`http://127.0.0.1:8090`), qui sert le site et relaie `/ws` |
| client JavaFX | `homelab.tailef9dea.ts.net:8443`, case TLS cochée | le serveur (`tcp://localhost:5555`) |

```text
Joueur (n'importe où)              Relais Funnel de Tailscale                   Homelab
navigateur  ──HTTPS / WSS──► homelab.tailef9dea.ts.net:10000 ──► tunnel chiffré ──► tailscaled ──► nginx ──► serveur
client Java ──TLS──────────► homelab.tailef9dea.ts.net:8443  ──► tunnel chiffré ──► tailscaled ──► localhost:5555
```

**Côté homelab**, une commande par porte, qui reste active après un redémarrage :

```bash
sudo tailscale funnel --bg --https=10000 http://127.0.0.1:8090                 # le site
sudo tailscale funnel --bg --tls-terminated-tcp=8443 tcp://localhost:5555      # le client JavaFX
tailscale funnel status                                                         # vérifier les deux publications
```

Pour refermer une porte : `sudo tailscale funnel --https=10000 off`, ou `sudo tailscale funnel --tls-terminated-tcp=8443 off`.

C'est `tailscaled` qui termine le TLS, avec un **vrai certificat** au nom du homelab, obtenu et renouvelé automatiquement : aucun navigateur n'affiche d'alerte. **Le serveur Java n'a pas changé** : il reçoit toujours du texte en clair, sur le port 5555 ou par nginx. Funnel n'accepte que trois ports publics : 443, 8443 et 10000. Le 443 de l'adresse Tailscale du homelab est déjà celui de **Caddy**, le serveur web qui sert tous les sites internes du homelab ; le JavaFX a pris le 8443 en V4, et le site a donc le 10000. Grâce à `location.host`, qui garde le port, le site se connecte tout seul à `wss://homelab.tailef9dea.ts.net:10000/ws`.

**Pour le propriétaire du homelab**, le site est aussi servi par Caddy à l'adresse interne `https://sixquiprend.homelab.internal`, avec un certificat de l'autorité interne de Caddy (`tls internal`) : elle n'est joignable qu'à travers Tailscale, depuis les appareils qui font confiance à cette autorité. Caddy relaie les WebSockets tout seul, sans configuration particulière. Les deux adresses mènent au **même serveur** : un joueur sur l'adresse publique et un joueur sur l'adresse interne peuvent jouer dans le même salon.

**Côté joueur**, on coche la case **« Connexion sécurisée (TLS) »** sur l'écran de connexion, et on tape `homelab.tailef9dea.ts.net`. Le champ d'adresse accepte `hote` ou `hote:port` ; sans port, le client prend **5555** en clair, ou **8443** en TLS (`AdresseServeur.PORT_DIRECT` et `PORT_TLS`). L'analyse de la saisie est faite par le `record` `AdresseServeur`, testé à part. La reconnexion automatique réutilise la même adresse, dans le même mode.

**Le TLS dans le client.** Un `SSLSocket` est un `Socket` : seule sa création change, le reste de la classe `Connexion` lit et écrit du texte déjà déchiffré. Mais Java a un piège célèbre : par défaut, un `SSLSocket` vérifie que le certificat est signé par une autorité de confiance, **pas qu'il porte le nom du serveur** auquel on veut parler. Un attaquant placé entre le joueur et le serveur pourrait alors présenter n'importe quel certificat valide (celui de son propre site, par exemple) et lire tout ce qui passe. Le client active donc la même vérification qu'un navigateur :

```java
SSLParameters parametres = socket.getSSLParameters();
parametres.setEndpointIdentificationAlgorithm("HTTPS");   // le certificat doit porter le nom du serveur
socket.setSSLParameters(parametres);
socket.startHandshake();                                  // la négociation tout de suite : une erreur se voit à la connexion
```

**La preuve.** Se connecter en TLS à `100.114.54.57:8443` atteint le bon serveur, avec un certificat valide… mais établi pour le nom `homelab.tailef9dea.ts.net`, pas pour cette adresse IP. Le client refuse : « Connexion sécurisée impossible : (certificate_unknown) No subject alternative names matching IP address 100.114.54.57 found ». Une erreur de sécurité est attrapée à part (`SSLException`, avant `IOException`), pour que le joueur sache que le serveur répond mais que la connexion a été refusée par prudence, et non simplement qu'il est « injoignable ».

**Tests réalisés :** une partie jouée à travers le Funnel, **avec Tailscale éteint** sur le PC du joueur (la preuve que l'accès est vraiment public) ; l'unicité des pseudos à travers Internet ; et le refus d'un certificat qui ne correspond pas au nom demandé. Pour le site (5.7) : une partie complète jouée depuis un téléphone **en 4G, Tailscale éteint et Wi-Fi coupé**, contre un PC connecté à l'adresse interne, avec le cadenas et sans alerte de certificat. Pour la V5.1 : une partie avec un camarade, **depuis son téléphone en partage de connexion**.

**Un réseau peut bloquer le port 10000.** Sur le Wi-Fi de l'esaip, l'adresse publique ne répond pas : le réseau de l'école ne laisse passer que les ports web habituels, et le 10000 n'en fait pas partie. Le problème vient du réseau du joueur, pas du serveur : en 4G ou en partage de connexion, le site fonctionne. Libérer le 443 pour le site (aujourd'hui pris par Caddy) réglerait ce cas.

**Limites connues :**

- À travers Funnel, toutes les connexions arrivent au serveur depuis `127.0.0.1`, puisque c'est `tailscaled` qui les transmet. Les protections de la 4.9 fonctionnent toujours, mais le log d'une expulsion ne donne plus la vraie adresse d'un client sans pseudo. Funnel peut transmettre l'adresse d'origine avec le *PROXY protocol*, que le serveur ne sait pas encore lire.
- `AdresseServeur` découpe la saisie au **dernier** `:` : une adresse IPv6 (qui contient elle-même des `:`) serait mal interprétée. Les joueurs utilisent le nom en `.ts.net`, qui n'est pas concerné.
- **Les connexions à moitié ouvertes.** Quand un client disparaît brutalement (réseau coupé net, sans fermeture propre), le serveur ne s'en rend compte que lorsqu'il essaie de lui écrire, ce qui peut prendre longtemps. En attendant, son pseudo reste « pris ». La solution habituelle est un **battement de cœur** (un `PING` régulier, et la coupure d'un client qui ne répond plus). Les **WebSockets** l'ont dans leur norme, et Java-WebSocket l'applique déjà aux navigateurs : un ping régulier, et la coupure d'une connexion qui ne répond plus au bout d'environ une minute. Les clients **TCP** (JavaFX) ne l'ont toujours pas.

### Le hall et les salons

Un seul serveur fait tourner **plusieurs parties en même temps**, chacune dans son **salon**, avec ses propres joueurs et ses propres options.

```text
Connexion (adresse + pseudo) ──NOM──► HALL ──► Écran du hall : la liste des salons, Créer / Rejoindre
                                                   │  CREER ou REJOINDRE
                                                   ▼
                                    SALON, BIENVENUE, MAIN… ──► Écran de jeu
                                                   ▲                  │
                                                   └──── HALL ◄── QUITTER (bouton « Quitter le salon »,
                                                                           ou « Quitter » sur l'écran de fin)
```

- **Le pseudo** se choisit une fois, dans le hall. Il est **unique sur tout le serveur** (sans tenir compte des majuscules), et le pseudo d'un joueur déconnecté reste **réservé** pendant ses 2 minutes de retour possible : personne ne peut le prendre entre-temps.
- **Créer un salon** : on choisit le nombre d'humains et de bots (au moins 1 humain, 2 à 10 joueurs au total), le niveau des bots, le seuil, la variante, les délais de jeu, et si le salon est privé. Le créateur entre directement dans son salon.
- **La liste se met à jour toute seule** : à chaque création, entrée dans un salon ou suppression, le serveur envoie la nouvelle liste à tous les joueurs du hall. Personne n'a besoin de cliquer sur « Actualiser ».
- **Quitter un salon** est un départ **définitif** : un bot prend la place du joueur, sans réservation, et son jeton est détruit. Le joueur revient au hall avec son pseudo et peut rejoindre un autre salon.
- **Un salon abandonné est supprimé** : quand plus aucun humain n'y est connecté et qu'aucune place n'est encore réservée. Si le dernier humain est parti en pleine partie, le salon attend la fin de sa réservation de 2 minutes, au cas où il revient.

**Le salon fantôme (corrigé en 5.7).** Après une partie à trois, tous les joueurs avaient fermé leur fenêtre sur l'écran de fin. Le salon est pourtant resté dans la liste, « Partie en cours, 3/3 joueurs », pour toujours. L'enquête :

1. les deux premiers joueurs partis avaient chacun une **réservation** de 2 minutes ;
2. mais la vérification « ce salon est-il abandonné ? », 2 minutes plus tard, n'était programmée que si le joueur qui partait était le **dernier humain**, ce qui n'était pas leur cas ;
3. le dernier joueur, lui, est parti sur l'écran de fin : pas de réservation, donc pas de vérification non plus. Et au moment de son départ, les réservations des deux autres étaient encore valables : le salon n'était pas abandonné ;
4. quand ces réservations ont expiré, **plus personne ne revérifiait**.

C'était grave : avec 5 salons au maximum, cinq parties terminées de cette façon suffisaient à empêcher tout le monde de créer un salon, jusqu'au redémarrage du serveur. La correction tient en un déplacement de ligne : **chaque réservation programme sa propre vérification**, à son expiration. Si d'autres humains sont encore là à ce moment-là, la vérification ne fait rien ; quand la dernière réservation expire, le salon est fermé. Testé en vrai : le salon disparaît de la liste 2 minutes après le départ du dernier joueur.

**Côté serveur, le travail est partagé entre deux classes.** `ServeurJeu` est le **hall** : il accepte les connexions, gère les pseudos et la liste des salons, et transmet chaque message au salon du client. `Salon` fait tourner **une** partie : c'est presque tout l'ancien `ServeurJeu`, déplacé sans être réécrit. La migration s'est faite en deux temps : d'abord un **déménagement sans changement de comportement** (un seul salon créé au démarrage, et tout devait marcher comme avant), puis l'ajout du hall. Si quelque chose avait cassé à la première étape, on savait que c'était le déménagement.

**Deux verrous, et une règle pour éviter l'interblocage.** Le hall et chaque salon ont leurs méthodes `synchronized`, donc deux verrous différents. Si un thread prenait le verrou du salon puis celui du hall pendant qu'un autre faisait l'inverse, chacun attendrait l'autre pour toujours, et le serveur se figerait sans aucune erreur. La règle : **toujours le hall d'abord, puis le salon, jamais l'inverse**. C'est donc toujours le hall qui décide de supprimer un salon. Quand le minuteur d'un salon vérifie, au bout des 2 minutes, si le salon est abandonné, il n'appelle pas une méthode du salon : il appelle `ServeurJeu.verifierAbandon(salon)`, qui prend le verrou du hall puis interroge le salon.

**Pas de thread oublié.** Chaque salon a son propre minuteur (un `ScheduledExecutorService`, donc un thread). Le retirer de la liste ne l'arrête pas : à la suppression, `fermer()` appelle `minuteur.shutdown()`. Sans ça, chaque salon créé puis supprimé laisserait un thread inutile derrière lui.

**L'attente avant la partie (corrigée en V5.2).** Entre `REJOINDRE` et le début de la partie, le client JavaFX attend dans l'écran du hall, avec le message « Salon 2 : en attente des autres joueurs… », et le client web affiche déjà le plateau. Jusqu'à la V5.1, le serveur n'envoyait `JOUEURS` **qu'au démarrage** de la partie : pendant l'attente, personne ne connaissait le nom des autres, et un camarade testeur a vu ses messages signés « Joueur 0 » dans le chat. Désormais, **chaque arrivée** diffuse `JOUEURS` à tout le salon (pas seulement au nouveau venu : ceux déjà présents doivent apprendre son nom), puis `ATTENTE` avec le nombre d'humains qui manquent. Une seconde liste `JOUEURS`, bots compris, part au démarrage.

**Se déconnecter sans nouvelle commande.** Le bouton « Se déconnecter » du site ferme simplement la WebSocket (`ws.close()`) et vide le `sessionStorage` (jeton et pseudo). Côté serveur, rien n'a changé : la fermeture d'une connexion appelait déjà `ServeurJeu.retirer()`, qui libère le pseudo. Une commande `DECONNEXION` aurait fait exactement la même chose, avec une commande de plus à tester et à sécuriser. Côté client, un drapeau `fermetureVoulue` évite d'afficher « Connexion au serveur perdue » : il est remis à zéro **dans** `onclose`, car `ws.close()` est asynchrone et l'événement arrive plus tard.

**La numérotation des salons.** Quand le dernier salon ferme, le compteur repart de 1 : le salon suivant s'appelle « Salon 1 », et non « Salon 347 » après quelques jours. Le compteur n'est remis à zéro **que** s'il ne reste aucun salon : avec un salon 2 encore ouvert, repartir de 1 finirait par recréer un « Salon 2 », qui écraserait le premier dans la `Map` des salons.

### Les salons privés

Depuis la V5.3, un salon peut être **privé** : il reste visible dans la liste du hall, avec un 🔒 (« · privé » dans le client JavaFX), mais il faut son **code** pour y entrer. On peut ainsi jouer entre amis sur le serveur public, sans qu'un inconnu prenne une place.

- **Le créateur reçoit le code** dès son entrée dans le salon (`CODE K7M2QX`). Le site l'affiche dans la barre du plateau, avec un bouton « Copier ». Le client JavaFX l'affiche dans le hall pendant l'attente (son écran de jeu n'apparaît qu'une fois la table complète), puis en haut de l'écran de jeu.
- **Pour entrer**, on clique sur « Rejoindre » : un champ s'ouvre sous la ligne du salon sur le site, sous la liste en JavaFX. Le client envoie `REJOINDRE 1 k7m2qx` : les majuscules ne comptent pas, et le site n'envoie jamais `REJOINDRE` sans code vers un salon privé.
- **Après un rechargement** de la page ou une reconnexion, le serveur renvoie `CODE` en réponse au `RETOUR`. Le site ne le garde donc **pas** dans le `sessionStorage` : moins le navigateur stocke de secrets, mieux c'est.

**Les choix de sécurité.**

| Choix | Pourquoi |
| --- | --- |
| le code est tiré par le **serveur** | un code choisi par le créateur serait trop souvent « 123456 » ou son pseudo |
| avec `SecureRandom`, pas `Random` | `Random` est prévisible : à partir de quelques valeurs tirées, on peut retrouver sa graine (48 bits) et calculer les codes suivants. `SecureRandom` est fait pour les secrets |
| 6 caractères parmi 31 | l'alphabet retire `0`, `O`, `1`, `I` et `L`, qu'on confond à l'oral ou dans une petite police. Cela fait 31⁶, environ 887 millions de codes |
| 10 essais par connexion | au 10e code faux, la connexion est fermée. Il faudrait ouvrir environ 44 millions de connexions pour avoir une chance sur deux de tomber sur le bon code |
| compter par connexion, ni par salon ni par IP | compter par salon permettrait à un inconnu de **bloquer** le salon de quelqu'un d'autre en épuisant ses essais ; compter par IP ne marche pas derrière Funnel, où tout le trafic arrive de `127.0.0.1` |
| le compteur ne repart jamais à zéro | même après un bon code : sinon, il suffirait de rejoindre son propre salon privé entre deux séries de 9 essais |
| `REJOINDRE` sans code ne compte pas | ce n'est pas un essai, et il ne doit pas coûter un essai à un joueur honnête qui ne savait pas : le serveur répond seulement « Le salon 1 est privé : REJOINDRE 1 <code> » |
| le code n'est **jamais** écrit dans les logs | le log dit « privé » à la création, et « alice : code incorrect pour le salon 1 (4/10) » en cas d'échec, sans le code tapé : une faute de frappe d'une seule lettre écrirait presque le vrai code dans les logs |
| il n'est pas dans `SALONS` | la liste est envoyée à tout le hall : elle dit seulement si le salon est privé |

**L'expulsion passe par un drapeau.** `ClientJeu.expulser()` ne fait qu'écrire dans les logs : c'est le `false` renvoyé par `ClientJeu.recevoir()` qui ferme vraiment la connexion (`CanalTcp` sort de sa boucle de lecture, `ServeurWebSocket` appelle `close()`). La vérification du code a lieu trois appels plus bas, dans `ServeurJeu.traiterRejoindre()`, et ne peut pas renvoyer ce `false` elle-même. Au 10e échec, elle lève donc un drapeau `expulse` dans le `ClientJeu`, et `recevoir()` renvoie `!expulse` une fois le message traité. Le joueur reçoit encore son « Code incorrect (10/10) » avant d'être coupé.

**Un seul endroit pour le code.** `Salon` garde le code dans un attribut `final`, tiré une seule fois dans le constructeur, ou `null` pour un salon public. `estPrive()` revient à tester `code != null` : il n'y a pas de booléen à part qui pourrait finir par dire le contraire. Les codes tapés passent par `GenerateurCode.normaliser()` (espaces retirés, majuscules) avant la comparaison.

### Pendant la partie en ligne

- **Le même confort qu'en local** : l'historique des poses et des ramassages, le glisser-déposer des cartes et les sons fonctionnent aussi dans le client en ligne.
- **Le chat** : une zone de saisie sous l'historique permet d'écrire aux autres joueurs, et les messages s'affichent dans l'historique (« 💬 alice : bien joué »). Le serveur refuse les messages vides ou de plus de 100 caractères, et **masque les mots interdits** par des étoiles. Le filtre ne compare que des mots entiers : « con » est masqué, mais pas « content » ni « second ». C'est aussi le serveur qui ajoute l'auteur du message : un joueur ne peut pas écrire au nom d'un autre.
- **Le délai de jeu** : par défaut, un joueur a **30 secondes** pour choisir sa carte, et **15 secondes** pour choisir la série à ramasser. Depuis la V5.3, le créateur du salon peut changer ces deux délais. Un compte à rebours s'affiche en haut de la fenêtre. Quand le temps est écoulé, le serveur joue à la place du joueur une seule fois (une carte choisie comme le ferait le bot MOYEN, ou la série la moins chère) et le prévient avec un message. Le joueur reprend la main au tour suivant : un joueur absent ne bloque donc plus jamais la table.
- **Rejouer** : à la fin de la partie, le bouton « Rejouer » prévient le serveur. Quand **tous les joueurs encore connectés** ont cliqué, une nouvelle partie démarre avec les mêmes joueurs, dans le même ordre et avec les mêmes options, sans relancer le serveur. Un joueur qui ferme sa fenêtre sur l'écran de fin est remplacé par un bot, et la partie redémarre sans l'attendre.

### Robustesse

| Situation | Ce qui se passe |
| --- | --- |
| Un joueur perd la connexion en pleine partie (coupure réseau, Wi-Fi…) | Un **bot prend sa place** (son nom devient « pseudo (bot) ») et la partie continue pour les autres. Sa place lui est **réservée pendant 2 minutes** : son client se reconnecte tout seul et il reprend la partie là où elle en est (voir « La reconnexion » plus bas). |
| Un joueur ferme sa fenêtre en pleine partie | Même chose : un bot joue à sa place. Une nouvelle fenêtre ne connaît pas son jeton, elle ne peut donc pas reprendre sa place : le bot finit la partie. |
| Un joueur reste connecté mais ne joue plus | Au bout du délai (30 s pour une carte, 15 s pour une série), le serveur joue à sa place et la partie continue. |
| Un joueur part pendant que les autres attendent de rejouer | Il est remplacé par un bot, et la nouvelle partie démarre dès que tous les joueurs restants ont cliqué sur « Rejouer ». |
| Le dernier joueur humain est coupé en pleine partie | Le salon garde la partie **2 minutes**, au cas où le joueur revient. Si personne n'est revenu, le salon est **supprimé** : son minuteur s'arrête, et il disparaît de la liste du hall. Sans ça, les bots continuaient à jouer seuls, un tour toutes les 30 secondes, pour toujours. |
| Le dernier joueur humain quitte le salon (`QUITTER`), ou part sur l'écran de fin ou avant le début de la partie | Il n'y a rien à reprendre pour lui. Le salon est supprimé tout de suite, ou dès que les réservations des joueurs partis avant lui ont expiré (voir « Le salon fantôme »). |
| Le processus du serveur plante | Docker le relance automatiquement (`restart: unless-stopped`). Les parties en cours sont perdues, mais le serveur est de nouveau disponible en quelques secondes. |
| Le serveur s'arrête | Le client désactive les clics et essaie de se reconnecter toutes les 3 secondes. Au bout de 2 minutes, il affiche « Connexion perdue définitivement ». |
| Quelqu'un se connecte au port 5555 sans choisir de pseudo | Il ne reçoit **rien** : chaque salon ne diffuse ses messages (séries, scores, chat…) qu'à ses propres joueurs, et la liste des salons n'est envoyée qu'aux clients du hall qui ont un pseudo. Avant la 4.5, une connexion anonyme, ou un client refusé parce que la partie était complète, pouvait suivre toute la partie et lire le chat. |
| Une commande du hall (`CREER`, `REJOINDRE`…) est envoyée depuis un salon | Le serveur répond « Tu es dans le salon 2 : envoie QUITTER pour revenir au hall ». |
| Une erreur de programmation fait planter le traitement d'un message | L'erreur est journalisée en entier dans le terminal du serveur, le client reçoit « Problème au niveau du serveur », et la connexion **continue**. Avant, l'exception tuait le thread du client sans fermer son socket : le client restait connecté, mais plus personne ne lisait ses messages. À la déconnexion, le socket est maintenant toujours fermé. |
| Pseudo vide, trop long ou déjà pris (sans tenir compte des majuscules, sur tout le serveur, y compris par un joueur dont la place est réservée) | Le serveur refuse avec un message d'erreur. Le joueur peut réessayer sur la même connexion. |
| Serveur injoignable | L'écran de connexion l'indique, avec l'adresse et le port essayés, et on peut recliquer une fois le serveur lancé. |
| Connexion sécurisée refusée (certificat qui ne porte pas le nom demandé, serveur qui ne parle pas TLS…) | « Connexion sécurisée impossible », avec la raison donnée par Java. Le client ne se connecte jamais à un serveur dont il n'a pas pu vérifier l'identité. |
| Adresse mal saisie (port qui n'est pas un nombre, ou hors de 1 à 65535) | « Adresse invalide », avant même d'essayer de se connecter. |
| Un client envoie une ligne de plus de 1024 octets | Il est expulsé dès le 1025e octet (voir « La sécurité du serveur »). |
| Un navigateur envoie un message WebSocket de plus de 1024 octets | La bibliothèque refuse le message **pendant sa réception** et ferme la connexion avec le code **1009** (« message trop gros »). |
| Un joueur recharge la page du site en pleine partie | Le site retrouve son jeton dans le `sessionStorage` de l'onglet, envoie `RETOUR`, et le joueur reprend sa place. |
| Le jeton gardé par le site n'est plus valable (le serveur a redémarré) | Le site oublie le jeton et affiche l'écran de connexion, **sans message d'erreur**. |
| Un client envoie trop de messages | Ses messages en trop sont refusés avec un avertissement ; s'il insiste, il est expulsé. |
| Trop de salons (5) ou de connexions (20) | `CREER` est refusé, ou la nouvelle connexion reçoit « Serveur complet » et elle est fermée. |
| Message invalide (carte absente de la main, mauvais numéro de série, commande inconnue, message de chat vide ou trop long…) | Le serveur répond `ERREUR` et ignore le message : **le serveur ne fait jamais confiance au client**. |
| Création d'un salon invalide (niveau inconnu, seuil hors limites, 0 humain, plus de 10 joueurs, syntaxe incomplète) | Le serveur répond `ERREUR` avec la règle ou la syntaxe attendue, et ne crée rien. |
| Salon inconnu, ou salon complet | `ERREUR Salon inconnu` ou `ERREUR La partie est complète`. |

### La reconnexion

Un joueur qui perd la connexion (Wi-Fi coupé, PC en veille…) peut **reprendre sa place** pendant **2 minutes** (`Salon.DELAI_RETOUR`). Pendant ce temps, un bot joue pour lui, et la partie ne l'attend pas.

**Le jeton.** Quand le serveur accepte un joueur, il lui envoie un **jeton secret** : un identifiant aléatoire (`UUID`), impossible à deviner. Pour revenir, le client envoie `RETOUR <jeton>` au lieu de `NOM`. Le pseudo ne suffit pas : n'importe qui pourrait taper « alice » et voler sa place. Le jeton n'est jamais affiché dans les logs du serveur ni envoyé aux autres joueurs.

**Ce que vérifie le serveur**, dans cet ordre :

| Situation | Réponse |
| --- | --- |
| le client a déjà choisi un pseudo : `RETOUR` ne sert qu'à une **nouvelle** connexion | `ERREUR RETOUR sert seulement juste après une reconnexion` |
| le jeton est inconnu (faux, ou déjà utilisé) | `ERREUR Jeton invalide` |
| le joueur de ce jeton est toujours connecté | `ERREUR Ce joueur est déjà connecté` (on ne peut pas voler la place de quelqu'un qui joue) |
| les 2 minutes sont passées | `ERREUR Trop tard : ta place a été donnée au bot` |

Sinon, le joueur redevient humain (son nom perd le « (bot) »), il retrouve son pseudo, et il reçoit **un nouveau jeton** : l'ancien est détruit dès qu'il a servi, pour qu'un jeton intercepté ne serve qu'une fois.

**Avec les salons**, un client qui revient n'est encore dans aucun salon : son `RETOUR` arrive donc dans le hall. Le hall ne garde pas de liste des jetons : il demande à chaque salon « ce jeton est-il à toi ? », et transmet le retour au bon salon. Chaque jeton ne vit qu'à un seul endroit, ce qui évite d'avoir deux listes à garder synchronisées. Quand un salon est supprimé, ses jetons disparaissent avec lui, et un `RETOUR` répond naturellement « Jeton invalide ».

**Reprendre la partie là où elle en est.** Le serveur envoie au joueur qui revient tout ce qu'il faut pour reconstruire son écran : `SALON`, `BIENVENUE`, le nouveau `JETON`, les joueurs, les séries, les scores et sa main. Puis il regarde **l'état de la partie**, et non les derniers messages envoyés :

- la partie est finie : le classement ;
- un choix de série est en cours : `CHOISIS_SERIE` si c'est à lui de choisir, sinon `ATTENTE_SERIE` avec la position de celui qui choisit ;
- les joueurs choisissent leur carte, et il n'a pas encore joué : `A_TOI_DE_JOUER`.

Dans les deux derniers cas, il reçoit aussi `DELAI` avec le **temps qui reste vraiment** (par exemple `DELAI 46` s'il revient 14 secondes après le début d'un délai d'une minute), et pas le délai complet. Le serveur garde pour cela l'heure de fin du délai en cours.

**Pendant l'absence, le bot ne joue pas tout de suite.** Le joueur absent est traité comme un joueur qui ne répond pas : c'est le minuteur qui joue à sa place quand le délai expire. Un joueur qui revient vite retrouve donc sa main et son choix en attente, au lieu de découvrir que le bot a déjà joué pour lui.

**Côté client.** Le client JavaFX garde son jeton en mémoire. S'il perd la connexion pendant la partie, il désactive les clics, puis il tente de se reconnecter **toutes les 3 secondes** en envoyant `RETOUR`, pendant 2 minutes au plus. Le joueur n'a rien à faire. Avec le client texte, il suffit de relancer le client et de taper `RETOUR <jeton>`. Le client web garde son jeton dans le `sessionStorage` de l'onglet, et le renvoie au chargement de la page (voir « Le client web »).

### La sécurité du serveur

Un serveur ouvert sur un réseau reçoit des messages de clients qu'il ne contrôle pas. Les règles du jeu étaient déjà vérifiées côté serveur depuis la V2 ; la 4.9 protège maintenant le serveur **lui-même** contre un client malveillant ou buggé, qui voudrait le saturer avec des messages pourtant valides.

| Protection | Limite | Si elle est dépassée |
| --- | --- | --- |
| Longueur d'une ligne | 1024 octets (`Protocole.LONGUEUR_MAX_LIGNE`) | le client est **expulsé** |
| Taille d'un message WebSocket | la même limite de 1024 octets | la connexion est fermée avec le code **1009**, avant que le message soit gardé en mémoire |
| Débit de messages | 10 messages d'un coup, puis 5 par seconde | le message est refusé (`ERREUR Trop de messages, ralentis`) ; après 10 refus rapprochés, le client est **expulsé** |
| Nombre de salons | 5 (`ServeurJeu.MAX_SALONS`) | `CREER` est refusé, le client reste dans le hall |
| Nombre de connexions | 20 (`ServeurJeu.MAX_CONNEXIONS`) | la connexion reçoit `ERREUR Serveur complet`, puis elle est fermée, sans démarrer de thread |
| Codes de salon privé (V5.3) | 10 codes faux par connexion (`ClientJeu.ECHECS_CODE_MAX`) | le client est **expulsé** (voir « Les salons privés ») |
| Délais de jeu choisis à la création (V5.3) | carte de 10 à 60 s, série de 5 à 30 s | `CREER` est refusé avec les bornes dans le message |

**La longueur des lignes.** `BufferedReader.readLine()` lit jusqu'au prochain retour à la ligne, **sans aucune limite** : un client qui envoie des centaines de mégaoctets sans jamais de retour à la ligne pouvait remplir la mémoire du serveur et faire tomber toutes les parties de tous les salons, avec une seule connexion. Il est remplacé par la classe `LecteurLignes`, qui lit **octet par octet** et lance une `LigneTropLongueException` dès que la limite est dépassée.

- La limite compte des **octets** et non des caractères : c'est la mémoire qu'elle protège, et elle doit s'appliquer **avant** le décodage. En UTF-8, un « é » occupe 2 octets et un emoji 4.
- La ligne honnête la plus longue est un message de chat de 100 emojis : `CHAT ` + 100 × 4 octets = 405 octets. La limite de 1024 octets garde une marge confortable, et **un test la vérifie** : si un jour `FiltreChat.LONGUEUR_MAX` augmente sans que la limite suive, la CI échoue.
- La ligne est décodée en UTF-8 **une seule fois, une fois complète**. Décoder octet par octet couperait les caractères accentués en deux.

**La taille des messages WebSocket (5.7).** Avec les navigateurs, le même danger revient sous une autre forme. Java-WebSocket appelle `onMessage()` avec un message **déjà entièrement reçu et gardé en mémoire**, et elle accepte par défaut des messages énormes : la vérification de longueur faite dans `onMessage()` arrivait donc trop tard. La limite est maintenant donnée à la bibliothèque elle-même, dans la description du protocole WebSocket qu'elle applique (`Draft_6455`, la norme RFC 6455), avec la **même constante** que pour TCP :

```java
super(new InetSocketAddress(port), brouillonLimite());      // dans le constructeur de ServeurWebSocket

private static List<Draft> brouillonLimite() {              // static : appelée avant que l'objet existe, dans super(...)
    Draft_6455 brouillon = new Draft_6455(
            Collections.<IExtension>emptyList(),
            Collections.<IProtocol>singletonList(new Protocol("")),
            Protocole.LONGUEUR_MAX_LIGNE);                   // taille max d'un message reçu, en octets
    return Collections.singletonList(brouillon);
}
```

La vérification dans `onMessage()` reste en place, comme deuxième barrière. **La preuve**, dans la console d'un navigateur : un message de 100 000 caractères envoyé au serveur ferme la connexion avec le code **1009** (« message trop gros », refusé par la bibliothèque), et non plus 1000 (fermeture normale, décidée par `onMessage()` après avoir tout reçu).

**Le débit de messages : le seau à jetons.** Chaque client a un « seau » de 10 jetons ; chaque message en consomme un, et le seau se remplit tout seul de 5 jetons par seconde. Un humain qui tape vite pendant un instant puise dans sa réserve, qui se reconstitue pendant qu'il réfléchit ; un script qui envoie des centaines de messages vide le seau en un instant. Pour décider **quand couper**, la même classe `LimiteDebit` sert une seconde fois : un seau de **patience** de 10 avertissements, qui se remplit d'un par seconde. Chaque message refusé consomme un avertissement, et un client qui n'a plus de patience est expulsé. Un joueur qui dépasse la limite de temps en temps est seulement averti ; un script est coupé en quelques millisecondes. Testé en vrai avec 100 messages collés d'un coup : 9 réponses (le `NOM` avait déjà consommé un jeton), exactement 10 avertissements, puis l'expulsion.

**Une horloge injectée.** Comme le `Random` de l'EXPERT, l'horloge de `LimiteDebit` est passée à son constructeur. Le serveur utilise la vraie (`System::currentTimeMillis`) ; les tests utilisent une fausse horloge qu'ils font avancer eux-mêmes, et vérifient en quelques millisecondes ce qui demanderait plusieurs secondes d'attente. Les jetons sont des `double` : au bout de 100 ms, un client a gagné un demi-jeton, et un `int` le perdrait.

**Les limites de salons et de connexions.** Chaque salon a son propre thread (son minuteur), et chaque connexion aussi : sans limite, un script lent et parfaitement poli pouvait en accumuler des milliers. La vérification de la limite de connexions et l'ajout du client se font **dans la même méthode `synchronized`** : sinon, deux connexions arrivées en même temps pourraient voir toutes les deux « 19 clients » et passer toutes les deux.

**Les expulsions sont journalisées** avec l'identité du client : son pseudo s'il en a un, sinon son adresse IP (« Client expulsé (pirate) : Ligne trop longue (plus de 1024 octets) »). Le contenu envoyé par l'attaquant n'est jamais écrit dans les logs, pour qu'il ne puisse pas s'en servir pour les remplir.

**L'accès au homelab avec Tailscale.** Sur le réseau privé **Tailscale** (chiffré par WireGuard), on rejoint directement le serveur. Le jeu est aussi ouvert au public, mais **seulement** par Funnel, et seulement ses deux portes : le site et le port du client JavaFX (voir « Jouer depuis Internet »). La configuration par défaut de Tailscale autorisait tout, y compris pour les personnes avec qui on partage une machine : elles auraient pu joindre tous les services du homelab (la forge Git, l'administration du DNS…). Les règles d'accès sont maintenant :

```hujson
"grants": [
    // moi : accès complet à mes machines
    {"src": ["autogroup:member"], "dst": ["*"], "ip": ["*"]},
    // les amis avec qui le homelab est partagé : seulement le serveur de jeu
    {"src": ["autogroup:shared"], "dst": ["homelab"], "ip": ["tcp:5555"]},
],
```

Tailscale bloque les autres ports directement sur le homelab, avant même que le trafic atteigne Docker. Un test, dans le même fichier, vérifie à chaque modification que le propriétaire garde bien l'accès au jeu et à la forge Git : impossible de s'enfermer dehors par erreur.

**Les outils de GitHub.**

- **Dependabot** (`.github/dependabot.yaml`) surveille chaque semaine les cinq sources de dépendances du projet : le `pom.xml` (JavaFX, JUnit, Java-WebSocket, les plugins Maven), les actions de la CI, les images du `Dockerfile` du serveur, le `web/package.json` (Vue, Vite, Vitest…) et les images du `web/Dockerfile` (Node, nginx). Quand une mise à jour sort, il ouvre une pull request, que la CI teste automatiquement. Les petites mises à jour (mineures et correctifs) des **outils de développement** du site sont **regroupées** dans une seule pull request (`groups`) : sans ça, ses 17 outils pourraient ouvrir 17 pull requests la même semaine. Les mises à jour majeures, et celles de Vue, qui part en production, restent séparées pour être examinées une par une.
- **CodeQL** analyse le code à chaque push et cherche des schémas dangereux connus. Sa première analyse n'a trouvé **aucun problème dans le code Java**, et une alerte dans la CI : le workflow ne précisait pas ses permissions, et recevait donc les droits par défaut du dépôt, écriture comprise. Il a maintenant `permissions: contents: read` : la CI n'a besoin que de lire le code. Si une action utilisée par la CI était un jour compromise, elle ne pourrait rien modifier.

Le **principe du moindre privilège** revient partout : le serveur tourne sans `root` dans Docker, les amis n'accèdent qu'au port du jeu, la CI n'a que le droit de lecture, le port WebSocket n'est joignable que par nginx, et nginx que depuis le homelab lui-même.

### Le protocole

Les messages sont des lignes de texte, **les mêmes pour tous les clients** : en TCP, une ligne terminée par un retour à la ligne (en clair, ou chiffrée en TLS à travers Funnel) ; en WebSocket, un message par ligne, sans retour à la ligne. Ils sont **toujours encodés en UTF-8** : le serveur et tous les clients le précisent explicitement en ouvrant leurs flux, au lieu de dépendre de l'encodage par défaut de la machine. Le premier mot est la commande et la suite contient les données. Les joueurs sont toujours désignés par leur **position** (0, 1, 2…), dans l'ordre du message `JOUEURS`.

**Du client vers le serveur :**

| Message | Exemple | Rôle |
| --- | --- | --- |
| `NOM <pseudo>` | `NOM Fred` | choisir son pseudo et entrer dans le hall |
| `SALONS` | | demander la liste des salons (elle est aussi envoyée automatiquement) |
| `CREER humains=<n> bots=<n> [niveau=…] [seuil=…] [variante=oui\|non] [delaicarte=…] [delaiserie=…] [prive=oui\|non]` | `CREER humains=2 bots=1 niveau=expert prive=oui` | créer un salon et y entrer. L'ancien format par position (`CREER 2 1 expert 66 variante`) est toujours accepté |
| `REJOINDRE <numéro> [code]` | `REJOINDRE 3 K7M2QX` | entrer dans un salon (le code seulement pour un salon privé, sans tenir compte des majuscules) |
| `QUITTER` | | quitter son salon et revenir au hall |
| `RETOUR <jeton>` | `RETOUR 3f2a…` | reprendre sa place après une déconnexion |
| `CARTE <valeur>` | `CARTE 42` | jouer une carte de sa main |
| `SERIE <numéro>` | `SERIE 2` | choisir la série à ramasser (de 0 à 3) |
| `CHAT <texte>` | `CHAT bien joué` | envoyer un message aux autres joueurs |
| `REJOUER` | | à la fin de la partie : je veux rejouer |

**Du serveur vers le client :**

| Message | Exemple | Rôle |
| --- | --- | --- |
| `HALL` | | tu es dans le hall (après `NOM` ou `QUITTER`) : il est toujours suivi de la liste des salons |
| `SALONS <id>,<places>/<humains>,<bots>,<niveau>,<seuil>,<variante>,<privé>;…` | `SALONS 1,1/2,0,MOYEN,66,non,non;3,2/2,1,EXPERT,80,oui,oui` | la liste des salons (`SALONS` seul s'il n'y en a aucun). Les places comptent les joueurs déjà dans la partie, sans les bots ajoutés au démarrage. Le 7e champ (V5.3) dit si le salon est privé, jamais son code |
| `SALON <numéro>` | `SALON 3` | tu entres dans ce salon (après `CREER`, `REJOINDRE` ou `RETOUR`) |
| `BIENVENUE <position>` | `BIENVENUE 1` | ta place dans la partie est acceptée, voici ta position |
| `CODE <code>` | `CODE K7M2QX` | le code de ton salon privé, envoyé à l'entrée et à chaque retour (V5.3) |
| `JETON <jeton>` | `JETON 3f2a…` | ton jeton secret, à garder pour revenir après une déconnexion (un nouveau est envoyé à chaque retour et à chaque nouvelle partie) |
| `JOUEURS <nom>;<nom>;…` | `JOUEURS Fred;Alice;Bot 1` | les noms des joueurs, dans l'ordre des positions. Envoyé à tout le salon à **chaque arrivée**, puis au démarrage (bots compris) |
| `ATTENTE <manquants>` | `ATTENTE 1` | la table n'est pas encore complète : il manque ce nombre d'humains (V5.2). Les clients qui ne le connaissent pas l'ignorent |
| `MAIN <v> <v> …` | `MAIN 3 15 27 42` | ta main (renvoyée après chaque carte jouée) |
| `SERIES <cartes>\|<cartes>\|…` | `SERIES 10,22\|30\|45,47\|90` | les quatre séries |
| `SCORES <total>,<pile>\|…` | `SCORES 12,3\|8,0\|15,5` | pour chaque joueur, ses têtes des manches précédentes et celles ramassées dans la manche en cours |
| `A_TOI_DE_JOUER` | | choisis une carte |
| `POSE <position> <valeur>` | `POSE 2 47` | une carte vient d'être posée |
| `RAMASSE <position> <gain>` | `RAMASSE 0 5` | un joueur vient de ramasser une série |
| `CHOISIS_SERIE` | | ta carte est trop petite : choisis la série à ramasser |
| `ATTENTE_SERIE <position>` | `ATTENTE_SERIE 1` | un autre joueur choisit sa série |
| `FIN_MANCHE` | | la manche est terminée |
| `FIN_PARTIE <position>;<position>;…` | `FIN_PARTIE 2;0;1` | le classement final, du premier au dernier |
| `ERREUR <texte>` | `ERREUR Cette carte n'est pas dans ta main` | le message précédent est refusé (ou le délai est écoulé et le serveur a joué à ta place) |
| `DELAI <secondes>` | `DELAI 30` | une attente commence : le client lance son compte à rebours |
| `CHAT <position> <texte>` | `CHAT 1 bien joué` | un message du chat, déjà filtré, avec la position de son auteur |
| `NOUVELLE_PARTIE` | | tous les joueurs ont demandé à rejouer : une nouvelle partie commence, le client remet son affichage à zéro |

**Déroulement d'un tour.** Quand tous les humains ont joué leur carte, le serveur pose les cartes une par une. Après **chaque** étape, il envoie `POSE`, éventuellement `RAMASSE`, puis `SERIES` et `SCORES`. Le client range les messages dans une **file d'attente** et fait une courte pause à la fin de chaque étape : c'est ce qui lui permet de rejouer les animations du tour carte par carte, comme en local.

Les options de partie voyagent seulement dans `CREER` : c'est toujours le serveur qui crée la partie et applique les règles, les clients se contentent d'afficher ce qu'il leur envoie.

**Faire évoluer le protocole sans casser les anciens clients.** Un nouveau champ s'ajoute **à la fin** d'un message, comme le 7e champ de `SALONS`, et un client qui ne connaît pas un message l'ignore (`ATTENTE`, `CODE`). Dans l'autre sens, un client récent peut parler à un ancien serveur, qui n'envoie que 6 champs : il considère alors tous les salons comme publics. En JavaScript, lire `champs[6]` donne simplement `undefined`. En Java, la même lecture lancerait une `ArrayIndexOutOfBoundsException` : le décodage teste donc `champs.length > 6 && champs[6].equals("oui")`, et le `&&` ne lit la case que si elle existe.

**Un message pour chaque situation.** `ERREUR` est réservé aux commandes refusées. Une commande qui réussit reçoit la réponse qui décrit le **nouvel état** du client : `HALL`, `SALON 2`, `BIENVENUE 0`… Après `NOM` comme après `QUITTER`, le client reçoit le même `HALL` : pour lui, c'est la même situation, et il réagit de la même façon.

**Le délai est décidé par le serveur.** Le compte à rebours du client n'est qu'un affichage : c'est le minuteur du serveur qui fait foi. Le message `DELAI` passe par la file d'attente des animations, et peut donc être traité plusieurs secondes après son arrivée. Pour que le compte à rebours reste juste, le client calcule **l'heure de fin du délai dès la réception du message**, avec sa propre horloge, avant de le mettre dans la file. Le chrono affiche ensuite le temps qui reste jusqu'à cette heure, recalculé à chaque mise à jour : il démarre donc sous 30 secondes si les animations ont pris du temps. Le serveur envoie une **durée** et pas une heure, car les horloges de deux machines ne sont jamais parfaitement synchronisées : seul le temps de transport sur le réseau, de quelques millisecondes, sépare les deux minuteurs.

## Les bots

| Bot | Stratégie |
| --- | --- |
| ALEATOIRE | Joue une carte au hasard et ramasse une série au hasard. Il sert de point de comparaison. |
| FACILE | Joue toujours sa plus petite carte. Quand il doit ramasser, il choisit la série qui contient le moins de têtes. |
| MOYEN | Joue la carte la plus proche de la fin d'une série, en écartant les cartes dangereuses (trop petites, ou qui seraient la 6e carte). Si toutes ses cartes sont dangereuses, il joue la plus petite. |
| DIFFICILE | Donne à chaque carte une **note de risque** : écart avec la série ÷ places restantes dans la série. Une carte qui suit de près une série presque vide est sûre, alors qu'une carte éloignée d'une série presque pleine risque d'être devancée. Il joue la carte la moins risquée. Si toutes ses cartes sont dangereuses, il joue celle qui lui fera ramasser le moins de têtes. |
| EXPERT | **Simule la suite de la manche.** Il retient les cartes déjà vues pendant la manche, et en déduit celles qui peuvent être chez ses adversaires. Pour chaque carte de sa main, il joue 100 fins de manche imaginaires : les cartes inconnues sont distribuées au hasard, et les adversaires simulés jouent comme MOYEN. Il garde la carte qui coûte le moins de têtes en moyenne, et départage les égalités avec la note de risque de DIFFICILE. |

### Comment l'EXPERT est devenu fort

L'EXPERT a été construit par étapes, en relançant le benchmark après chacune. Cette démarche a permis de comprendre un paradoxe : la première version gagnait le tournoi, mais **perdait ses duels**.

| Étape | Ce qui change | Tournoi (victoires sur 1000) | EXPERT vs MOYEN | EXPERT vs DIFFICILE |
| --- | --- | --- | --- | --- |
| 3.1c | Simulation du tour en cours seulement, avec des adversaires qui jouent au hasard | 381 | 441 - 551 | 384 - 613 |
| 3.1d-1 | Départage des égalités avec la note de risque | 441 | 545 - 451 | 517 - 470 |
| 3.1d-2 | Adversaires simulés réalistes (ils jouent comme MOYEN) | 454 | 590 - 403 | 569 - 423 |
| 3.1d-3 | Simulation **jusqu'à la fin de la manche** (`EtatSimule`) | 445 | 958 - 41 | 946 - 53 |

- **Le départage** compte beaucoup : quand plusieurs cartes ne coûtent rien ce tour-ci, il faut jouer d'abord celle qui risque de devenir dangereuse.
- **Des adversaires réalistes** rendent les simulations crédibles : un adversaire qui joue au hasard ne remplit pas les séries comme un vrai joueur.
- **Voir jusqu'à la fin de la manche** fait la plus grosse différence : une carte inoffensive maintenant peut devenir impossible à placer trois tours plus tard. La simulation travaille sur une copie légère de la table (`EtatSimule`, des tableaux d'entiers), qui ne modifie jamais la vraie partie.

**Contrôle d'intégrité.** Deux EXPERT l'un contre l'autre donnent **510 - 481** : environ 50/50, ce qui confirme que la position dans la partie ne donne aucun avantage caché.

**En variante tactique à 2 joueurs**, toutes les cartes sont distribuées : les cartes que l'EXPERT n'a pas vues sont exactement la main de son adversaire. Ses simulations ne devinent plus rien, elles calculent sur la vraie main.

## Résultats du benchmark

Les chiffres varient légèrement d'une exécution à l'autre (de quelques pour cent), mais le classement reste le même.

### Tournoi à 5 bots (1000 parties)

| Bot | Victoires |
| --- | --- |
| EXPERT | 445 |
| DIFFICILE | 262 |
| MOYEN | 239 |
| FACILE | 16 |
| ALEATOIRE | 7 |

Les 31 parties restantes se sont terminées sur une égalité pour la première place. L'EXPERT termine avec **25,2 têtes en moyenne**.

À 5 joueurs, l'EXPERT ne gagne « que » 45 % des parties. Avec autant d'adversaires, il y a beaucoup plus de cartes inconnues, et une manche contient une grande part de hasard qu'aucune stratégie ne peut supprimer.

### Duels (1000 parties chacun)

| Duel | Victoires | Matchs nuls |
| --- | --- | --- |
| ALEATOIRE vs FACILE | 307 - 684 | 9 |
| ALEATOIRE vs MOYEN | 14 - 985 | 1 |
| ALEATOIRE vs DIFFICILE | 17 - 983 | 0 |
| FACILE vs MOYEN | 51 - 947 | 2 |
| FACILE vs DIFFICILE | 28 - 969 | 3 |
| MOYEN vs DIFFICILE | 457 - 542 | 1 |
| ALEATOIRE vs EXPERT | 1 - 999 | 0 |
| FACILE vs EXPERT | 1 - 999 | 0 |
| MOYEN vs EXPERT | 41 - 958 | 1 |
| DIFFICILE vs EXPERT | 53 - 946 | 1 |

**Analyse :**

- **La hiérarchie est respectée dans tous les duels** : chaque niveau bat tous les niveaux inférieurs.
- **Le plus grand écart sépare FACILE et MOYEN.** Éviter les cartes dangereuses compte beaucoup plus que jouer petit.
- **Le duel MOYEN contre DIFFICILE est le plus serré.** À deux joueurs, les séries se remplissent moins vite, donc les 6e cartes sont plus rares. Or c'est justement là que la note de risque de DIFFICILE fait la différence.
- **L'EXPERT écrase tout le monde en duel (environ 95 %)**, alors qu'il gagne moins de la moitié des parties à 5. À deux joueurs, il n'y a qu'un adversaire à deviner, et la simulation colle presque parfaitement à la réalité.

## Architecture

Le projet suit l'**arborescence standard de Maven** : le code dans `src/main/java`, les ressources dans `src/main/resources`, les tests dans `src/test/java`. Maven compile tout dans `target/`, qui est ignoré par git.

```text
sixQuiPrend/
├── pom.xml                         la description du projet pour Maven (Java 27, JavaFX, plugins de lancement)
├── lancer.bat                      raccourcis Windows vers les commandes Maven
├── Dockerfile                      l'image du serveur, construite en deux étapes
├── compose.yaml                    le lancement du serveur et du site avec Docker Compose (ports, redémarrage, logs)
├── .dockerignore                   ce que Docker n'envoie pas dans la construction
├── .github/                        la CI (workflows/ci.yaml) et Dependabot (dependabot.yaml)
├── docs/                           les images du README
├── web/                            le client web (V5)
│   ├── package.json                les dépendances (Vue, Vite, Vitest…) et les commandes npm
│   ├── .env.development            l'adresse du serveur en développement
│   ├── Dockerfile                  l'image du site : construction avec Node, puis nginx
│   ├── nginx.conf                  le site, et le relais de /ws vers le serveur
│   └── src/                        le code du site (voir « Le client web »), et les tests dans src/__tests__/
└── src/
    ├── main/
    │   ├── java/
    │   │   ├── Application.java        interface console (V1)
    │   │   ├── ApplicationFX.java      jeu graphique en local
    │   │   ├── BenchmarkBots.java      tournoi automatique entre bots
    │   │   ├── modele/                 les règles du jeu, sans aucun affichage
    │   │   │   ├── Jeu.java                déroulement d'un tour (étape par étape), d'une manche et d'une partie, mémoire des cartes vues
    │   │   │   ├── OptionsPartie.java      seuil de fin et variante tactique
    │   │   │   ├── Historique.java         les 50 dernières lignes de l'historique (poses, ramassages, messages du chat)
    │   │   │   ├── ResultatPartie.java     le résultat d'une partie, et sa ligne dans stats.txt
    │   │   │   ├── Statistiques.java       les calculs (victoires, meilleur score, moyenne), la lecture et l'écriture de stats.txt
    │   │   │   ├── InfosPartie.java        ce qu'une vue a besoin de savoir sur une partie (interface)
    │   │   │   ├── EtatTour.java           CARTE_POSEE, ATTENTE_CHOIX ou TOUR_FINI
    │   │   │   ├── Carte, Serie, Main, Pile, Pioche, Joueur, CarteJouee
    │   │   │   ├── TypeBot.java            les 5 niveaux de bots (enum)
    │   │   │   ├── StrategieBot.java       interface commune à tous les bots
    │   │   │   ├── BotAleatoire, BotFacile, BotMoyen, BotDifficile, BotExpert
    │   │   │   ├── EtatSimule.java         copie légère de la table pour les simulations de l'EXPERT
    │   │   │   └── SimulateurTour.java     calcule le coût d'une carte sur un tour simulé
    │   │   ├── vue/                    les composants JavaFX
    │   │   │   ├── CarteVue, PlateauVue, MainVue, ScoresVue, FinPartieVue
    │   │   │   ├── HallVue.java            l'écran du hall : la liste des salons, Créer et Rejoindre
    │   │   │   ├── HistoriqueVue.java      le panneau de l'historique
    │   │   │   ├── StatsVue.java           les statistiques de l'écran d'accueil
    │   │   │   └── Sons.java               les sons de pose et de ramassage
    │   │   ├── reseau/                 le serveur et le protocole
    │   │   │   ├── ServeurJeu.java         le hall : les connexions (un thread par client), les pseudos et la liste des salons
    │   │   │   ├── Salon.java              une partie en ligne : ses joueurs, son minuteur, ses jetons et ses réservations
    │   │   │   ├── InfoSalon.java          un salon de la liste, vu par le client (record)
    │   │   │   ├── ClientJeu.java          côté serveur : la connexion avec un joueur
    │   │   │   ├── Canal.java              ce que ClientJeu sait faire avec une connexion : envoyer, fermer, donner l'adresse (interface)
    │   │   │   ├── CanalTcp.java           un Canal sur un socket TCP (clients JavaFX), avec son thread de lecture
    │   │   │   ├── CanalWebSocket.java     un Canal sur une WebSocket (navigateurs)
    │   │   │   ├── ServeurWebSocket.java   le serveur WebSocket (port 5556), avec la taille maximale des messages
    │   │   │   ├── Protocole.java          encodage et décodage des messages
    │   │   │   ├── FiltreChat.java         la longueur maximale et le masquage des mots interdits
    │   │   │   ├── LecteurLignes.java      la lecture des lignes avec une limite en octets (et LigneTropLongueException)
    │   │   │   ├── LimiteDebit.java        le seau à jetons qui limite le débit de messages
    │   │   │   ├── GenerateurCode.java     le code des salons privés (SecureRandom) et la normalisation de la saisie
    │   │   │   ├── ClientTexte, ClientAuto clients de test
    │   │   │   └── ServeurEcho, ServeurChat…   exercices d'apprentissage des sockets
    │   │   └── client/                 le client graphique en ligne
    │   │       ├── ApplicationReseauFX.java    écran de connexion, hall et écran de jeu en ligne
    │   │       ├── Connexion.java              le socket, avec un thread de lecture
    │   │       ├── EtatClient.java             la partie vue par le client, reconstruite à partir des messages
    │   │       ├── AdresseServeur.java         l'adresse du serveur saisie par le joueur (hôte, port, TLS)
    │   │       └── ConsoleReseauFX.java        console de débogage du protocole
    │   └── resources/              tout ce qui est chargé avec getResource("/...")
    │       ├── style.css               le style de l'interface graphique (table, cartes, halos, couleurs)
    │       └── sons/                   les fichiers WAV des sons
    └── test/
        └── java/test/              les tests unitaires (JUnit 6)
```

**Les ressources sont cherchées dans le classpath.** `style.css` et les sons sont chargés avec `getClass().getResource("/...")`, qui cherche le fichier parmi les classes compilées et non dans le dossier courant. Maven copie justement `src/main/resources` dans `target/classes` : le passage à Maven n'a demandé aucune modification du code Java pour les trouver.

**Séparation des règles et de l'affichage.** Toutes les règles se trouvent dans `modele/`, qui n'importe ni JavaFX ni rien du réseau. C'est ce qui permet au benchmark de jouer des milliers de parties sans écran, et au serveur de tourner sur une machine sans interface graphique.

**Les bots et le polymorphisme.** Chaque bot est une classe qui implémente l'interface `StrategieBot`, avec deux méthodes : `choisirCarte` et `choisirSerie`. `Jeu` ne connaît pas les différents bots : il demande simplement au joueur sa stratégie et l'appelle. Pour **ajouter un nouveau bot**, il suffit de :

1. créer une classe `BotXxx implements StrategieBot` ;
2. ajouter la valeur dans `TypeBot` et une ligne dans sa méthode `creerStrategie()`.

Il n'y a aucune modification à faire dans `Jeu`. C'est ainsi que l'EXPERT a été ajouté : le benchmark, l'écran d'accueil et le serveur l'ont proposé automatiquement. La même idée permet de **remplacer un joueur déconnecté par un bot** en cours de partie : il suffit de lui donner une stratégie.

**Les mêmes vues en local et en ligne.** Les vues (`PlateauVue`, `MainVue`, `ScoresVue`) ne dépendent pas de `Jeu` mais de l'interface `InfosPartie`. Deux classes l'implémentent :

- `Jeu`, qui connaît toute la partie, pour le jeu local ;
- `EtatClient`, qui ne connaît que ce que le serveur lui a envoyé, pour le jeu en ligne.

Les vues affichent donc l'une ou l'autre sans changer une ligne de leur code.

**Deux transports, un seul joueur.** Côté serveur, la même idée sert pour le réseau : `ClientJeu` ne parle qu'à l'interface `Canal`. `CanalTcp` et `CanalWebSocket` l'implémentent, chacun à sa façon, et tout le reste du serveur traite de la même manière un client JavaFX et un navigateur.

**Le serveur décide.** En ligne, le client ne fait qu'envoyer des demandes (`CARTE`, `SERIE`) et afficher ce que le serveur lui renvoie. Il ne retire même pas lui-même la carte jouée de sa main : il attend le message `MAIN` du serveur. Toutes les règles sont appliquées **une seule fois**, côté serveur, ce qui évite que les joueurs se retrouvent avec des états différents.

**Le minuteur du serveur et les annulations.** Le délai de jeu utilise un `ScheduledExecutorService`, qui exécute une action au bout de N secondes dans un autre thread. Le danger : le joueur peut jouer pile au moment où le délai expire, et le serveur jouerait alors une deuxième fois à sa place. Pour l'éviter, chaque attente reçoit un **numéro**, augmenté à chaque fois qu'une attente se termine. Quand le minuteur se déclenche, il vérifie que son numéro est toujours le numéro en cours, sinon il ne fait rien. Avec `synchronized`, le minuteur et les messages des joueurs ne peuvent pas modifier la partie en même temps.

**Pas de nombres magiques.** Les valeurs des règles ont un nom et ne sont écrites qu'une fois : `OptionsPartie.SEUIL_DEFAUT` (66), `OptionsPartie.SEUIL_MIN` (10) et `SEUIL_MAX` (200), `Pioche.NB_CARTES_MAX` (104), `Historique.TAILLE_MAX` (50), `FiltreChat.LONGUEUR_MAX` (100), `Salon.DELAI_CARTE` (30 s), `Salon.DELAI_SERIE` (15 s), `Salon.DELAI_RETOUR` (120 s), `Protocole.LONGUEUR_MAX_LIGNE` (1024 octets), `ServeurJeu.MAX_SALONS` (5) et `MAX_CONNEXIONS` (20), et les réglages du débit de messages dans `ClientJeu`. La pioche connaît son propre nombre de cartes (`getNombreCartes()`), ce qui a permis d'ajouter la variante tactique sans toucher au reste des règles.

## Tests

Les tests sont écrits avec **JUnit 6** et lancés par Maven :

```text
mvn test                (ou .\lancer.bat tests)
```

Maven compile le code et les tests, puis le plugin Surefire trouve tout seul les classes de `src/test/java` et lance chacune de leurs méthodes `@Test`. À la fin, il affiche le nombre de tests lancés, et la commande **échoue** dès qu'une vérification échoue : c'est ce qui permettra à l'intégration continue de refuser un code cassé.

| Classe | Tests | Ce qui est testé |
| --- | --- | --- |
| `TestJeu` | 73 | les règles, les bots (dont l'EXPERT et ses adversaires simulés), le tour étape par étape, la mémoire des cartes vues, les options de partie (dont les bornes exactes des délais, et une valeur juste en dehors de chaque côté), la variante tactique, le remplacement d'un joueur par un bot et son retour (le nom retrouve sa forme d'origine) |
| `TestSimulateurTour` | 5 | le coût d'une carte sur un tour simulé, et la vérification que la simulation ne modifie pas la vraie partie |
| `TestProtocole` | 23 | l'encodage et le décodage de chaque message, avec des tests d'aller-retour, le décodage de la liste des salons (vide, un salon, plusieurs, et la liste à 6 champs d'un ancien serveur), et les options `clé=valeur` de `CREER` : ordre libre, espaces, majuscules, et le refus d'une clé inconnue, en double, vide, sans valeur ou sans `=` |
| `TestEtatClient` | 10 | la reconstruction de la partie côté client à partir des messages reçus, dont la remise à zéro pour rejouer, la fin du choix de série quand le serveur ramasse à la place du joueur, la mémorisation du jeton, la liste et le numéro du salon, et la remise à zéro en revenant au hall |
| `TestHistorique` | 6 | l'ajout des lignes, la limite des 50 lignes, la remise à zéro et les messages du chat |
| `TestResultatPartie` | 5 | le passage d'une partie à sa ligne de texte et inversement, les anciennes lignes à 5 champs et le refus des lignes invalides |
| `TestStatistiques` | 7 | les calculs par niveau, les cas sans aucune partie, la lecture d'un fichier absent ou abîmé et le filtre par règles |
| `TestAdresseServeur` | 5 | l'analyse de l'adresse saisie : les ports par défaut en clair et en TLS, `hote:port`, les espaces, et le refus d'un port invalide |
| `TestLecteurLignes` | 7 | la lecture des lignes avec une limite en octets : `\r\n`, accents et emojis, dernière ligne sans retour, exactement la limite et un octet de trop, et la marge pour le plus long message de chat |
| `TestLimiteDebit` | 4 | le seau à jetons avec une fausse horloge : la rafale, le remplissage, le plafond et le demi-jeton |
| `TestFiltreChat` | 5 | le masquage des mots interdits, sans tenir compte des majuscules, et seulement pour des mots entiers |
| `TestGenerateurCode` | 5 | l'alphabet sans caractères ambigus, la longueur des codes, 1000 codes qui n'utilisent que l'alphabet et sont presque tous différents, et la normalisation de la saisie. Ces tests ne prouvent pas que les codes sont **imprévisibles** : c'est le rôle de `SecureRandom`, pas quelque chose qu'un test unitaire peut vérifier |
| `TestCarte`, `TestSerie`, `TestMain`, `TestPile`, `TestPioche`, `TestJoueur` | 34 | les classes de base du modèle (V1) |
| **Total** | **189** | |

Les fichiers créés par les tests (pour `Statistiques`) sont des fichiers temporaires : les tests ne touchent jamais au vrai `stats.txt`.

**Le passage à JUnit (étape 4.2).** Avant, chaque classe de test était un programme avec un `main`, et une vérification ratée affichait simplement « error » au milieu des autres lignes, sans faire échouer quoi que ce soit. La migration a aussi révélé :

- six classes de la V1 (`TestCarte`, `TestSerie`…) que plus aucun script ne lançait depuis des semaines ;
- des vérifications trop faibles, par exemple une condition `a && b` qui passait dès qu'une seule des deux était fausse, ou un test qui ne vérifiait rien du tout.

Les vérifications utilisent la méthode la plus précise possible (`assertEquals`, `assertSame`, `assertThrows`…), pour qu'un échec affiche la valeur attendue **et** la valeur obtenue.

**Tester un bot qui utilise le hasard.** L'EXPERT tire au hasard la répartition des cartes inconnues dans ses simulations, ce qui rendait deux de ses tests instables. Le `Random` lui est maintenant **injecté** par son constructeur (`new BotExpert(new Random(graine))`), et le jeu normal garde un vrai hasard avec `new BotExpert()`. Une graine fixe rend un test reproductible, mais ne prouve le comportement que pour cette graine : en essayant plusieurs graines, il est apparu que ces deux choix de l'EXPERT sont des **tendances**, pas des certitudes (les deux cartes en jeu coûtent presque pareil sur l'ensemble de la manche). Ces deux tests font donc jouer l'EXPERT avec **20 graines fixes** et vérifient qu'il fait le bon choix dans la grande majorité des cas :

| Test | Mesuré | Seuil |
| --- | --- | --- |
| jouer d'abord la carte menacée (le 18 plutôt que le 41) | 18 fois sur 20 | 15 |
| éviter la 6e carte (le 45 plutôt que le 22) | 17 fois sur 20 | 14 |

Les tests restent entièrement reproductibles, et ils échoueront si une modification de l'EXPERT dégrade vraiment ses choix.

### Les tests du client web

Le site a ses propres tests, écrits avec **Vitest** et lancés dans le dossier `web/` :

```text
npm run test:unit -- --run
```

Le `--` transmet `--run` à Vitest et non à npm : les tests se lancent une fois, puis la commande se termine, au lieu de surveiller les fichiers. **Dans PowerShell**, le `--` est lui-même un mot réservé, et il est mangé avant d'arriver à npm (« Unknown cli flag: --run ») : il faut l'écrire entre guillemets, `npm run test:unit '--' --run`, ou appeler Vitest directement avec `npx vitest run`.

| Fichier | Tests | Ce qui est testé |
| --- | --- | --- |
| `protocole.spec.js` | 9 | la séparation de la commande et des données (avec ou sans données), et le décodage d'une main, des séries, des salons (deux salons avec le champ « privé », une liste vide, et la liste à 6 champs d'un ancien serveur), des scores et du classement |
| `etat.spec.js` | 15 | l'état du client reconstruit message par message : sa position, sa main et les séries, la fin de son tour (mais pas quand un autre joue), la fin du choix de série (quand il ramasse, ou quand le serveur ramasse pour lui), `HALL` et `SALON`, le délai, l'historique (poses, ramassages, numéros des tours et des manches) et le chat, rangé à part (avec des espaces dans le message), la fin de partie, `NOUVELLE_PARTIE` qui garde la position et le jeton, et la flèche du classement qui reste quand les scores ne changent pas |
| `classement.spec.js` | 6 | le total (points et tas), l'ordre du classement, les ex aequo à la même place (la place suivante est sautée), les montées et les descentes, l'absence de mouvement sans ancien rang, et la comparaison de deux classements |
| `theme.spec.js` | 3 | les thèmes valides, le refus d'une valeur inconnue ou absente, et l'alternance entre les deux thèmes |
| `cartes.spec.js` | 1 | le nombre de têtes de chaque type de carte |
| **Total** | **34** | |

Ces tests ne lancent pas de navigateur : ils testent les fichiers JavaScript qui ne dépendent d'aucun composant. La logique du site est volontairement placée là, et les composants se contentent d'afficher l'état.

### L'intégration continue

À chaque `git push`, sur n'importe quelle branche, et à chaque pull request, **GitHub Actions** lance automatiquement les tests (fichier `.github/workflows/ci.yaml`). Le workflow a **deux jobs**, qui tournent en même temps sur deux machines Linux neuves :

| Job | Étapes |
| --- | --- |
| `tests` (Java) | récupérer le code ; installer le JDK 27 d'Oracle, la même version que celle du `pom.xml` ; lancer `mvn -B test` |
| `web` (site) | récupérer le code ; installer **Node 26**, la même version que dans `web/Dockerfile` ; `npm ci` ; lancer les tests Vitest ; **construire le site** (`npm run build`) |

Le job `web` construit aussi le site, et pas seulement ses tests : un code qui passe les tests mais ne se construit plus (un import cassé, une erreur dans un template) casserait l'image Docker au déploiement suivant. Toutes ses commandes s'exécutent dans `web/`, grâce à `defaults.run.working-directory`.

Le résultat apparaît à côté de chaque commit sur GitHub (une coche verte ou une croix rouge pour chaque job), et le badge en haut de ce README montre l'état de la branche principale. Le dossier `.m2` de Maven et le cache de npm sont gardés d'une exécution à l'autre, pour ne pas tout retélécharger à chaque fois. Ce cache npm n'est invalidé que si `web/package-lock.json` change.

Le workflow n'a que le droit de **lire** le dépôt (`permissions: contents: read`), et le code est aussi analysé par **CodeQL** à chaque push (voir « La sécurité du serveur »).

La machine de GitHub n'a pas d'écran, et ce n'est pas un problème : compiler du code JavaFX n'affiche rien, et aucun test n'ouvre de fenêtre. C'est un bénéfice direct de la séparation entre les règles (`modele/`) et l'affichage (`vue/`) : tout ce qui est testé se teste sans interface graphique.

## Versions

- **v1** (tag git `v1`) : version rendue pour le TP. Jeu complet en console contre des bots aléatoires.
- **v2** (tag git `v2`) :
  - les règles sont extraites dans `Jeu` et testées ;
  - quatre niveaux de bots, un benchmark et une stratégie par classe (`StrategieBot`) ;
  - une interface graphique JavaFX : table de jeu, tours animés carte par carte, halos de couleur par joueur, gains animés et écran de fin de partie ;
  - le multijoueur en ligne : serveur TCP multi-thread, protocole texte, client graphique avec les mêmes vues que le jeu local, remplacement des joueurs déconnectés par des bots, et parties testées entre deux PC du réseau local.
- **v3** (tag git `v3`) :
  - un bot EXPERT : mémoire des cartes vues, simulations de Monte-Carlo jusqu'à la fin de la manche, adversaires simulés réalistes ;
  - des options de partie : seuil de fin configurable, variante tactique, niveau des bots en ligne, réglables depuis l'écran d'accueil et au lancement du serveur ;
  - du confort de jeu : historique des coups, glisser-déposer, sons ;
  - des statistiques sauvegardées dans `stats.txt`, affichées sur l'accueil selon les règles choisies ;
  - un jeu en ligne complet : le même confort qu'en local, un chat filtré, un délai de jeu avec compte à rebours, et le bouton « Rejouer » sans relancer le serveur.
- **v4** (tag git `v4`) : un projet industrialisé, testé automatiquement, hébergé et sécurisé :
  - **4.1** : le projet est construit avec **Maven** (arborescence standard, JavaFX téléchargé automatiquement, un lancement par exécution de plugin). Comme Maven compile tout le projet à chaque fois, il a révélé un bug caché depuis la V3 : le jeu console ne compilait plus ;
  - **4.2** : les tests passent à **JUnit 6** (141 tests lancés par `mvn test`), et le hasard de l'EXPERT est injecté pour rendre ses tests reproductibles ;
  - **4.3** : l'**intégration continue** avec GitHub Actions lance les 141 tests à chaque push, sur une machine Linux ;
  - **4.4** : un **serveur plus fiable** : il se remet à zéro quand le dernier humain part, ses échanges sont explicitement en UTF-8, et le compte à rebours du client est calculé à partir de l'heure de fin du délai ;
  - **4.5** : la **reconnexion** : un jeton secret, à usage unique, permet à un joueur déconnecté de reprendre sa place pendant 2 minutes. Le client JavaFX se reconnecte tout seul, et le joueur retrouve la partie là où elle en est, avec le temps qui reste. Les messages de la partie ne sont plus envoyés aux connexions qui n'ont pas de joueur ;
  - **4.6** : les **salons** : un hall où l'on choisit son pseudo, puis la création et le choix d'un salon, avec une liste mise à jour en direct. Un seul serveur fait tourner plusieurs parties en même temps, et un salon abandonné est supprimé. Le client JavaFX a son écran du hall et un bouton pour quitter un salon ;
  - **4.7** : le serveur est **hébergé avec Docker** sur un homelab : une image en deux étapes qui tourne sans droits `root`, un redémarrage automatique, une rotation des logs, et un déploiement en deux commandes depuis la branche `main` ;
  - **4.8** : l'**accès à distance avec Tailscale** : les règles d'accès ne laissent aux amis invités que le port du jeu, sur la seule machine du serveur. Le test avec un ami reste à faire ;
  - **4.9** : la **sécurité du serveur** : une longueur maximale des lignes, une limite de débit par client (seau à jetons, avertissements puis expulsion), des limites de salons et de connexions, Dependabot, CodeQL, et une CI en lecture seule ;
  - **4.8 bis** : le serveur est **ouvert à tout Internet** avec Tailscale Funnel, sans port ouvert sur la box. Le client peut se connecter en **TLS**, avec un certificat valide et la vérification du nom du serveur.
- **v5** (tag git `v5`) : un **client web** en Vue.js, jouable depuis un simple navigateur, sur ordinateur ou sur téléphone :
  - **5.1** : l'interface **`Canal`** : `ClientJeu` ne dépend plus d'un socket TCP, ce qui prépare un deuxième transport sans toucher au reste du serveur ;
  - **5.2** : le **serveur WebSocket** (Java-WebSocket, port 5556), à côté du serveur TCP. Un navigateur et un client JavaFX jouent dans le même salon ;
  - **5.3** : le projet Vue (Vite, Vitest), la **connexion** et le **hall** ;
  - **5.4** : le **plateau** : séries, main, tour de jeu, choix de série, compte à rebours ;
  - **5.5** : l'**historique**, le **chat**, la **fin de partie** avec « Rejouer », et la **reprise** après un rechargement de la page ;
  - **5.6** : l'application d'une **maquette** : deux **thèmes** (clair et cyberpunk) avec des cartes colorées selon leurs têtes, le plateau sur un tapis, le **classement en direct** avec ses flèches, les écrans de connexion, de hall et de fin, l'écran des **règles**, et la **version téléphone** ;
  - **5.7** : le **déploiement** : l'adresse du serveur déduite de celle du site, une image Docker pour le site (Node puis nginx, qui relaie la WebSocket), le **HTTPS** (Caddy en interne, Tailscale Funnel pour Internet), la CI des tests web, Dependabot pour `web/`, et les corrections trouvées en déploiement : les salons fantômes, l'égalité en fin de partie, le chat qui finissait dans les logs, et la taille maximale des messages WebSocket.
- **v5.1** (tag git `v5.1`) : les **animations**, reprises de la maquette, en deux versions (une par thème) :
  - **5.8a** : les animations en CSS seul (titres, salons du hall, compte à rebours, survol des cartes, messages du chat), et l'historique et le chat séparés en deux **onglets**, avec un compteur de messages non lus ;
  - **5.8b** : les **listes animées** avec `<TransitionGroup>` : la distribution de la main, les cartes posées et ramassées, les changements de place au classement. La main reste collée en bas de l'écran ;
  - **5.8c** : l'entrée dans une partie, l'**annonce des manches**, et la fin de partie (confettis et podium en clair, titre glitch et barres en cyberpunk) ;
  - et partout, le respect du réglage « réduire les animations » du système (`prefers-reduced-motion`).
- **v5.2** (tag git `v5.2`) : les **retours des premiers testeurs** et des finitions :
  - les **vrais pseudos pendant l'attente** : `JOUEURS` est diffusé à chaque arrivée (avant, le chat affichait « Joueur 0 ») ;
  - un **bandeau « En attente de N joueurs »**, grâce au nouveau message `ATTENTE`, et une consigne qui explique quand la partie démarre ;
  - un bouton **Se déconnecter** dans le hall (fermeture de la WebSocket, `sessionStorage` vidé), sans nouvelle commande côté serveur ;
  - les **options avancées repliées** dans la création de salon, avec un résumé des valeurs choisies ;
  - trois **animations** de plus : les points de l'attente, l'arrivée d'un joueur (classement et historique), l'ouverture des options ;
  - côté serveur : le **pluriel** dans les logs (« 1 humain, 0 bot »), le niveau des bots affiché seulement s'il y en a, le **compteur de salons** remis à 1 quand plus aucun salon n'est ouvert, et l'avertissement **SLF4J** supprimé (`slf4j-simple`, à la même version que le `slf4j-api` de Java-WebSocket) ;
  - côté site : les mêmes corrections de pluriel sur les pastilles des salons (« 0 bot », sans niveau).
- **v5.3** (tag git `v5.3`) : **créer sa partie** :
  - **5.3a** : `CREER` au format **`clé=valeur`** (`Protocole.decoderOptions`), dans n'importe quel ordre, avec l'ancien format par position toujours accepté pour les clients JavaFX déjà installés ;
  - **5.3b** : les **délais réglables** (carte de 10 à 60 s, série de 5 à 30 s), bornés dans `OptionsPartie`, avec deux curseurs sur le site et deux spinners en JavaFX. Au passage, le client JavaFX envoie enfin la variante tactique, qu'il oubliait ;
  - **5.3c** : les **salons privés** : un code de 6 caractères tiré avec `SecureRandom`, `REJOINDRE <id> [code]`, l'expulsion après 10 codes faux, aucun code dans les logs. Sur les deux clients : la case « Salon privé », la saisie du code et son affichage avec un bouton « Copier ». Sur le site, la ligne d'un salon devient un composant, `LigneSalon.vue`, qui garde son propre champ de saisie.
 
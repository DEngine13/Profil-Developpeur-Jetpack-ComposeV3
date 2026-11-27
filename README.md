Duncan Hamelin ESGI – M1 IW (2026-2027)

1. Profil développeur interactif V3

2. Description
   Ma mini-application mettant en scène un profil développeur est maintenant interactive ! On peut rechercher un projet
   par son titre, sa description ou une technologie (par exemple "C++", ou "Godot"), il y a aussi une fonctionnalité de favoris (avec une petite étoile) sur laquelle on peut filtrer, et on peut aussi voir le nombre de projets affichés à un moment donné.
   On peut aussi afficher ou masquer les informations de contact.

3. États
   Dans le ViewModel :

- recherche : le texte recherché
- favorisUniquement : le filtre pour "favoris uniquement"
- projetsFavorisIds : les ids des projets favoris
- projets : la liste des projets affichés déjà filtrée

Dans un composable :

- afficherContact : l'encart de contact ouvert ou fermé

4. État local
   J'ai laissé afficherContact dans le composable ZoneContact avec rememberSaveable car ouvrir ou fermer l'encart de contact ne change pas les données de l'écran, donc il n'y a pas besoin de le mettre dans le ViewModel. rememberSaveable permet de garder l'état si l'écran est recréé.

5. State Hoisting
   ProfilDevelopeurEcran est stateless car il ne stocke pas l'état principal. Il reçoit bien les valeurs à afficher
   en paramètres et des callbacks qu'il appelle quand l'utilisateur fait une action, mais il ne sait pas où l'état est stocké : c'est pour ça que les previews l'affichent sans le ViewModel.

6. ViewModel
   ProfilViewModel garde l'état principal de l'écran et contient la logique : les projets sont filtrés selon
   la recherche et le filtre favori, et le ProfilViewModel répond aux actions de l'utilisateur. L'écran se charge d'afficher, et le ViewModel gère la logique.

7. StateFlow
   Le ViewModel garde l'état dans un MutableStateFlow privé (_uiState) et donne une version publique en lecture
   seule (uiState). Quand l'utilisateur fait une action comme onFavoriClick, le ViewModel crée un nouvel état avec update et copy.
   Le container observe uiState avec collectAsState() : dès qu'un nouvel état est publié, Compose va recomposer l'écran avec les nouvelles valeurs.

8. Organisation du code
- ProfilUiState : la classe qui regroupe l'état de l'écran
- ProfilViewModel : garde l'état, filtre les projets et gère les actions
- ProfilDevelopeurContainer : récupère le ViewModel, collecte le StateFlow et transmet les valeurs et les callbacks à l'écran
- ProfilDevelopeurEcran : l'écran stateless qui affiche le profil, la recherche, le filtre et la liste
- CardProjet : affiche un projet avec ses technologies et son bouton favori
- ZoneContact : la zone de contact avec son état local afficher et masquer
- exempleProjets() : les données locales des projets

Les données suivent ce flux : ViewModel → container → écran et les événements, eux, vont dans ce sens : écran → ViewModel.

9. Capture d'écran
   ![](profilDeveloppeurV3.png)
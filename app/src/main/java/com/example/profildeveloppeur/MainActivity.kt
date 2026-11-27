package com.example.profildeveloppeur

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.profildeveloppeur.ui.theme.ProfilDeveloppeurTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Le typage pour le projet
data class Projet(
    val id: Int,
    val titre: String,
    val description: String,
    val technologies: List<String>
)

// Les projets de Beff Jezos pour le ViewModel
fun exempleProjets(): List<Projet> {
    return listOf(
        Projet(
            id = 1,
            titre = "Dungeon!",
            description = "Un jeu d'action dans un donjon généré procéduralement sous Unreal Engine.",
            technologies = listOf("C++", "Unreal Engine")
        ),
        Projet(
            id = 2,
            titre = "Turbo Kart",
            description = "Une réinterprétation de Mario Kart, sous Unity.",
            technologies = listOf("C#", "Unity")
        ),
        Projet(
            id = 3,
            titre = "Tenchu Remake",
            description = "Un jeu d'infiltration au temps du japon féodal, sous Godot.",
            technologies = listOf("C++", "Godot")
        ),
        Projet(
            id = 4,
            titre = "Napoleonic Wars",
            description = "Un jeu de stratégie militaire permettant de revivre les guerres napoléoniennes, sous Unreal Engine.",
            technologies = listOf("C++", "Unreal Engine")
        )
    )
}

// L'état de l'écran
data class ProfilUiState(
    val projets: List<Projet> = emptyList(),
    val recherche: String = "",
    val favorisUniquement: Boolean = false,
    val projetsFavorisIds: List<Int> = emptyList()
)

// Le ViewModel
class ProfilViewModel : ViewModel() {
    private val tousLesProjets: List<Projet> = exempleProjets()
    private val _uiState = MutableStateFlow(
        ProfilUiState(projets = tousLesProjets)
    )
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()
    private fun filtrerProjets(
        recherche: String,
        favorisUniquement: Boolean,
        favorisIds: List<Int>
    ): List<Projet> {
        return tousLesProjets.filter { projet ->
            val correspondRecherche =
                projet.titre.contains(recherche, ignoreCase = true) ||
                        projet.description.contains(recherche, ignoreCase = true) ||
                        projet.technologies.any { techno -> techno.contains(recherche, ignoreCase = true) }

            val correspondFavori =
                !favorisUniquement || favorisIds.contains(projet.id)

            correspondRecherche && correspondFavori
        }
    }

    fun onRechercheChange(nouvelleValeur: String) {
        _uiState.update { etat ->
            etat.copy(
                recherche = nouvelleValeur,
                projets = filtrerProjets(nouvelleValeur, etat.favorisUniquement, etat.projetsFavorisIds)
            )
        }
    }

    fun onToggleFiltreFavoris() {
        _uiState.update { etat ->
            val nouveauFiltre = !etat.favorisUniquement
            etat.copy(
                favorisUniquement = nouveauFiltre,
                projets = filtrerProjets(etat.recherche, nouveauFiltre, etat.projetsFavorisIds)
            )
        }
    }

    fun onFavoriClick(projetId: Int) {
        _uiState.update { etat ->
            val nouveauxFavoris = if (etat.projetsFavorisIds.contains(projetId)) {
                etat.projetsFavorisIds - projetId
            } else {
                etat.projetsFavorisIds + projetId
            }
            etat.copy(
                projetsFavorisIds = nouveauxFavoris,
                projets = filtrerProjets(etat.recherche, etat.favorisUniquement, nouveauxFavoris)
            )
        }
    }
}

// Main
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ProfilDeveloppeurTheme {
                ProfilDevelopeurContainer(
                    nom = "Beff Jezos",
                    metier = "Développeur C++",
                    specialite = "Spécialiste Gameplay",
                    email = "beff.jezos@example.com",
                    disponible = true,
                    description = "Développeur de jeu vidéo spécialisé dans le gameplay avec quatre années d'expérience.",
                    competences = listOf("C++", "Unreal Engine", "Git", "Kotlin")
                )
            }
        }
    }
}

// Le container
@Composable
fun ProfilDevelopeurContainer(
    nom: String,
    metier: String,
    specialite: String,
    email: String,
    disponible: Boolean,
    description: String,
    competences: List<String>,
    modifier: Modifier = Modifier,
    viewModel: ProfilViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    ProfilDevelopeurEcran(
        nom = nom,
        metier = metier,
        specialite = specialite,
        email = email,
        disponible = disponible,
        description = description,
        competences = competences,
        projets = uiState.projets,
        recherche = uiState.recherche,
        onRechercheChange = viewModel::onRechercheChange,
        favorisUniquement = uiState.favorisUniquement,
        onToggleFiltreFavoris = viewModel::onToggleFiltreFavoris,
        projetsFavorisIds = uiState.projetsFavorisIds,
        onFavoriClick = viewModel::onFavoriClick,
        modifier = modifier
    )
}

// L'écran développeur
@Composable
fun ProfilDevelopeurEcran(
    nom: String,
    metier: String,
    specialite: String,
    email: String,
    disponible: Boolean,
    description: String,
    competences: List<String>,
    projets: List<Projet>,
    recherche: String,
    onRechercheChange: (String) -> Unit,
    favorisUniquement: Boolean,
    onToggleFiltreFavoris: () -> Unit,
    projetsFavorisIds: List<Int>,
    onFavoriClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .padding(innerPadding)
                .padding(20.dp)
                .fillMaxWidth()
        ) {

            LazyColumn(
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ImageDeProfil(disponible = disponible)
                        Spacer(modifier = Modifier.width(16.dp))
                        Titre(nom = nom, metier = metier)
                    }
                }

                item {
                    Specialite(nom = specialite)
                }

                item {
                    Text(text = description)
                }

                item {
                    Column {
                        Text(text = "Compétences", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        ListeCompetences(competences = competences)
                    }
                }

                item {
                    Text(text = "Projets", style = MaterialTheme.typography.titleMedium)
                }

                // La recherche
                item {
                    OutlinedTextField(
                        value = recherche,
                        onValueChange = onRechercheChange,
                        label = {
                            Text(text = "Rechercher un projet ou une technologie")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Le filtre favori
                item {
                    Button(onClick = onToggleFiltreFavoris) {
                        Text(
                            text = if (favorisUniquement) {
                                "Afficher tous les projets"
                            } else {
                                "Afficher uniquement les favoris"
                            }
                        )
                    }
                }

                // Le nombre de projets affichés
                item {
                    val nombre = projets.size
                    Text(
                        text = if (nombre > 1) "$nombre projets affichés" else "$nombre projet affiché",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                items(
                    items = projets,
                    key = { projet -> projet.id }
                ) { projet ->
                    CardProjet(
                        projet = projet,
                        estFavori = projetsFavorisIds.contains(projet.id),
                        onFavoriClick = {
                            onFavoriClick(projet.id)
                        }
                    )
                }

                // L'encart de contact
                item {
                    ZoneContact(
                        email = email,
                        onContactClick = { Log.d("Profil", "Bonjour, je suis $nom") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

// Le titre
@Composable
fun Titre(nom: String, metier: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = nom,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text = metier)
    }
}

// L'image de profil du développeur et s'il est disponible
@Composable
fun ImageDeProfil(disponible: Boolean, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = android.R.drawable.ic_menu_gallery),
            contentDescription = "Image de profil du développeur",
            modifier = Modifier.size(96.dp)
        )
        Surface(
            modifier = Modifier.align(Alignment.BottomEnd),
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Disponibilite(
                disponible = disponible,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

// La spécialité du développeur
@Composable
fun Specialite(nom: String, modifier: Modifier = Modifier) {
    Text(text = "$nom", modifier = modifier)
}

// La fonction pour indiquer si le développeur est disponible ou non
@Composable
fun Disponibilite(disponible: Boolean, modifier: Modifier = Modifier) {
    val texte = if (disponible) "Disponible" else "Indisponible"
    Text(
        text = texte,
        style = MaterialTheme.typography.labelMedium,
        modifier = modifier
    )
}

// La LazyRow pour ranger les compétences de façon horizontale
@Composable
fun ListeCompetences(competences: List<String>, modifier: Modifier = Modifier) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(competences) { competence ->
            Competence(label = competence)
        }
    }
}

// Le Badge pour les compétences
@Composable
fun Competence(label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

// La carte pour les projets
@Composable
fun CardProjet(
    projet: Projet,
    estFavori: Boolean,
    onFavoriClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = projet.titre, style = MaterialTheme.typography.titleMedium)
            Text(text = projet.description, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = projet.technologies.joinToString(" • "),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onFavoriClick) {
                Text(text = if (estFavori) "★ Retirer des favoris" else "☆ Ajouter aux favoris")
            }
        }
    }
}

// L'état de la zone de contact
@Composable
fun ZoneContact(
    email: String,
    onContactClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var afficherContact by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier) {
        Button(onClick = { afficherContact = !afficherContact }) {
            Text(
                text = if (afficherContact) {
                    "Masquer les informations de contact"
                } else {
                    "Afficher les informations de contact"
                }
            )
        }
        if (afficherContact) {
            Spacer(modifier = Modifier.height(8.dp))
            ChampEmail(email = email, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            BoutonContact(onClick = onContactClick)
        }
    }
}

// Le champ pour l'email
@Composable
fun ChampEmail(email: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = email,
        onValueChange = {},
        readOnly = true,
        label = {
            Text(text = "Email")
        },
        leadingIcon = {
            Icon(imageVector = Icons.Default.Email, contentDescription = null)
        },
        modifier = modifier
    )
}

// Le bouton de contact
@Composable
fun BoutonContact(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(onClick = onClick, modifier = modifier) {
        Text(text = "Me contacter")
    }
}

// Preview 1
@Preview(showBackground = true, name = "Tous les projets, aucun favori - Light Theme")
@Composable
fun ApercuJeuVideo() {
    ProfilDeveloppeurTheme(darkTheme = false) {
        ProfilDevelopeurEcran(
            nom = "Beff Jezos",
            metier = "Développeur C++",
            specialite = "Spécialiste Gameplay",
            email = "beff.jezos@example.com",
            disponible = true,
            description = "Développeur de jeu vidéo spécialisé dans le gameplay avec quatre années d'expérience.",
            competences = listOf("C++", "Unreal Engine", "Git", "Kotlin"),
            projets = exempleProjets(),
            recherche = "",
            onRechercheChange = {},
            favorisUniquement = false,
            onToggleFiltreFavoris = {},
            projetsFavorisIds = emptyList(),
            onFavoriClick = {}
        )
    }
}

// Preview 2
@Preview(showBackground = true, name = "Recherche + favoris uniquement - Dark Theme")
@Composable
fun ApercuGo() {
    ProfilDeveloppeurTheme(darkTheme = true) {
        ProfilDevelopeurEcran(
            nom = "Melon Usk",
            metier = "Développeur Go",
            specialite = "Spécialiste Backend",
            email = "melon.usk@example.com",
            disponible = false,
            description = "Développeur Go spécialisé en backend avec deux années d'expérience.",
            competences = listOf("Go", "PostgreSQL", "Docker", "API REST"),
            projets = listOf(
                Projet(id = 1, titre = "Happay, une API de paiement", description = "Service Go qui traite les transactions d'un commerce en ligne.", technologies = listOf("Go", "PostgreSQL")),
                Projet(id = 2, titre = "Vauban, outil de monitoring", description = "Tableau de bord des performances d'un serveur hébergé sur AWS.", technologies = listOf("Go", "AWS"))
            ),
            recherche = "go",
            onRechercheChange = {},
            favorisUniquement = true,
            onToggleFiltreFavoris = {},
            projetsFavorisIds = listOf(1, 2),
            onFavoriClick = {}
        )
    }
}
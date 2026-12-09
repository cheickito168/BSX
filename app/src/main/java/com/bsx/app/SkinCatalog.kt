package com.bsx.app

data class CosmeticCatalogItem(
    val category: String,
    val name: String,
    val rarity: String,
    val event: String,
    val period: String,
    val status: String
)

/**
 * Reference metadata supplied for BSX's offline catalogue.
 * This is not an official game API or an unlock list.
 */
object SkinCatalog {
    const val REFERENCE_DATE = "9 décembre 2026"

    val items = listOf(
        CosmeticCatalogItem("Exécution", "Looking Back", "Non précisée", "Strike Pass Graffiti Artist / DJ Snake", "13 nov. – 14 déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Exécution", "Signed", "Légendaire", "Strike Pass Graffiti Artist", "Nov. – déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Emote", "Color Splash Moment", "Légendaire", "Strike Pass Graffiti Artist", "Nov. – déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Parachute", "Parachute - Saitama", "Non précisée", "Collaboration One-Punch Man", "1–31 juil. 2026", "Événement terminé"),
        CosmeticCatalogItem("Parachute", "Parachute - Ken Kaneki", "Non précisée", "Tokyo Ghoul Collab Strike Pass", "4–31 déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Playpal", "Playpal - Meow", "Offert", "Récompense de première connexion", "Depuis mai 2025", "Permanent"),
        CosmeticCatalogItem("Playpal", "Playpal - Half-Kakuja", "Non précisée", "Tokyo Ghoul Collab Strike Pass", "4–31 déc. 2026", "Actif au 9 déc. 2026"),

        CosmeticCatalogItem("Arme", "MP155 - Umbra", "Ultra", "Strike Pass Shadow Frenzy", "Juin 2024", "Expiré"),
        CosmeticCatalogItem("Arme", "AR97 - Moonrise", "Ultra", "Strike Pass", "Oct. 2024", "Expiré"),
        CosmeticCatalogItem("Arme", "RAN - Swift", "Non précisée", "Strike Pass Swift", "Janv. 2025", "Expiré"),
        CosmeticCatalogItem("Arme", "M4A1 - Supersonic", "Non précisée", "Strike Pass Swift", "Janv. 2025", "Expiré"),
        CosmeticCatalogItem("Arme", "QBZ95 - Throat of the Phantom Machine", "Ultra", "Strike Pass", "Juin 2025", "Expiré"),
        CosmeticCatalogItem("Arme", "SVD - MistyTide", "Ultra", "Strike Pass", "Août 2025", "Expiré"),
        CosmeticCatalogItem("Arme", "KAG-6 - Voltique", "Ultra", "Strike Pass", "Sept. – oct. 2025", "Expiré"),
        CosmeticCatalogItem("Arme", "PKM - Redthorn", "Non précisée", "Strike Pass", "Déc. 2025", "Expiré"),
        CosmeticCatalogItem("Collaboration", "Katya - Female Titan", "Non précisée", "Attack on Titan", "Avr. – mai 2025 ; août 2026", "Événement terminé"),
        CosmeticCatalogItem("Collaboration", "M4A1 - Battle of Faith", "Non précisée", "Attack on Titan", "Avr. – mai 2025 ; août 2026", "Événement terminé"),
        CosmeticCatalogItem("Collaboration", "Spear - Relic", "Eternal", "Evangelion", "Nov. 2025", "Événement terminé"),
        CosmeticCatalogItem("Collaboration", "AK47 - Asuka", "Non précisée", "Evangelion", "Nov. 2025", "Événement terminé"),
        CosmeticCatalogItem("Collaboration", "MP5 - EVA-01", "Non précisée", "Evangelion", "Nov. 2025", "Événement terminé"),
        CosmeticCatalogItem("Collaboration", "Cosmétiques BLEACH: TYBW", "Non détaillée", "BLEACH: TYBW", "Janv. – févr. 2026", "Événement terminé"),
        CosmeticCatalogItem("Collaboration", "Cosmétiques The Seven Deadly Sins", "Non détaillée", "The Seven Deadly Sins", "3 avr. – 3 mai 2026", "Événement terminé"),
        CosmeticCatalogItem("Collaboration", "Cosmétiques Mikey, Draken et Izana", "Non détaillée", "Tokyo Revengers", "Mi-mai – mi-juin 2026", "Événement terminé"),
        CosmeticCatalogItem("Arme", "QBZ95 - Genos", "Non précisée", "One-Punch Man", "1–31 juil. 2026", "Événement terminé"),
        CosmeticCatalogItem("Arme", "MP5 - Saitama", "Non précisée", "One-Punch Man", "1–31 juil. 2026", "Événement terminé"),
        CosmeticCatalogItem("Arme", "M4A1 - Garou", "Non précisée", "One-Punch Man", "1–31 juil. 2026", "Événement terminé"),
        CosmeticCatalogItem("Collaboration", "Jack - DJ Snake", "Non précisée", "DJ Snake / Graffiti Artist", "13 nov. – 14 déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Arme", "SCAR - Encore", "Non précisée", "DJ Snake / Graffiti Artist", "13 nov. – 14 déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Arme", "RPK - Constellation", "Non précisée", "DJ Snake / Graffiti Artist", "13 nov. – 14 déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Arme", "Scorpion - Blazing Soundwave", "Non précisée", "DJ Snake / Graffiti Artist", "13 nov. – 14 déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Arme", "Butterfly Knife - Sunset Vice", "Non précisée", "DJ Snake / Graffiti Artist", "13 nov. – 14 déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Arme", "FN2000 - Graffiti Art", "Non précisée", "Strike Pass Graffiti Artist", "13 nov. – 14 déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Striker", "NOVA - Graffiti Artist", "Non précisée", "Strike Pass Graffiti Artist", "13 nov. – 14 déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Arme", "M4A1 - Half-Kakuja", "Non précisée", "Tokyo Ghoul", "4–31 déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Striker", "Nacho - Ken Kaneki", "Non précisée", "Tokyo Ghoul", "4–31 déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Arme", "AUG - One-Eyed", "Non précisée", "Tokyo Ghoul", "4–31 déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Arme", "MCX - Ukaku", "Non précisée", "Tokyo Ghoul", "4–31 déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Arme", "M700 - Ken Kaneki", "Non précisée", "Tokyo Ghoul", "4–31 déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Striker", "Zero - Ken Kaneki: Half-Kakuja", "Non précisée", "Tokyo Ghoul", "4–31 déc. 2026", "Actif au 9 déc. 2026"),
        CosmeticCatalogItem("Arme", "G36 - Crimson Verdict", "Ultra", "Strike Pass Crimson Crystal Night", "15 déc. 2026 – 14 janv. 2027", "À venir"),
        CosmeticCatalogItem("Arme", "VAL - Crimson Thorn", "Ultra Élite", "Strike Pass Crimson Crystal Night", "15 déc. 2026 – 14 janv. 2027", "À venir")
    )
}

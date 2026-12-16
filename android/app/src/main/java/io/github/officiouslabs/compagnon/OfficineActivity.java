package io.github.officiouslabs.compagnon;

/**
 * Icône « Officine » (15/12/2026, demande de François) : l'appli elle-même, pas un outil. Sa page
 * (https://officious-labs.github.io/officine/) montre la version installée et la version publiée, « Mettre à jour »,
 * et les icônes affichées sur l'écran d'accueil ; en tête, une tuile par outil (hub). Elle n'est pas dans la table d'Outils.java : elle ne se masque pas, la synchro du matin
 * la saute.
 */
public class OfficineActivity extends MainActivity {
    @Override
    protected String appli() { return "officine"; }
}

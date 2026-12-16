package io.github.officiouslabs.compagnon;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Les outils de la suite. Chacun a une activité (XxxOutil extends MainActivity), toujours active, et une icône sur
 * l'écran d'accueil : un alias (activity-alias « .XxxActivity », l'ancien nom de l'activité, pour garder les icônes posées
 * et les réglages faits avant le 16/12/2026). Pour en ajouter un : une ligne ici, son activité, et dans AndroidManifest.xml
 * son activité et son alias.
 * Masquer un outil (réglage « Outils affichés ») désactive seulement son alias : l'icône quitte l'écran d'accueil, l'outil
 * reste ouvrable depuis l'icône « Officine » (hub), synchronisé le matin, et Tâches reçoit toujours le menu Partager.
 * L'icône « Officine » n'est jamais masquée : on peut masquer tous les outils.
 */
final class Outils {
    private Outils() { }

    static final String[] NOMS = { "saison", "taches", "contrepoint" };
    static final String[] TITRES = { "Saison", "Tâches", "Contrepoint" };
    static final Class<?>[] ACTIVITES = { SaisonOutil.class, TachesOutil.class, ContrepointOutil.class };
    /** Icônes de l'écran d'accueil (alias). */
    static final String[] ICONES = { ".SaisonActivity", ".TachesActivity", ".ContrepointActivity" };

    /** Activité d'un outil, ou de l'icône « Officine » (hors de la table : ni masquable ni synchronisée). */
    static Class<?> activiteDe(String appli) {
        if ("officine".equals(appli)) return OfficineActivity.class;
        for (int i = 0; i < NOMS.length; i++) if (NOMS[i].equals(appli)) return ACTIVITES[i];
        return ACTIVITES[0];
    }

    static int rang(String appli) { return java.util.Arrays.asList(NOMS).indexOf(appli); }

    private static ComponentName icone(Context c, int i) {
        return new ComponentName(c.getPackageName(), Outils.class.getPackage().getName() + ICONES[i]);
    }

    /** L'icône de l'outil est-elle sur l'écran d'accueil ? */
    static boolean visible(Context c, int i) {
        return c.getPackageManager().getComponentEnabledSetting(icone(c, i)) != PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
    }

    /** [{appli, titre, visible, ici}] */
    static String liste(Context c, String ici) throws Exception {
        JSONArray a = new JSONArray();
        for (int i = 0; i < NOMS.length; i++) {
            JSONObject o = new JSONObject();
            o.put("appli", NOMS[i]);
            o.put("titre", TITRES[i]);
            o.put("visible", visible(c, i));
            o.put("ici", NOMS[i].equals(ici));
            a.put(o);
        }
        return a.toString();
    }

    /** Affiche ou masque l'icône d'un outil sur l'écran d'accueil (l'outil lui-même reste là). */
    static void afficher(Context c, String appli, boolean voir) throws Exception {
        int k = rang(appli);
        if (k < 0) throw new Exception("outil inconnu : " + appli);
        c.getPackageManager().setComponentEnabledSetting(icone(c, k),
                voir ? PackageManager.COMPONENT_ENABLED_STATE_DEFAULT : PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP);
    }
}

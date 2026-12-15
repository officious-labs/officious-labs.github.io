package io.github.officiouslabs.compagnon;

import android.content.Context;
import android.webkit.CookieManager;

/**
 * OneDrive coupé sur ce téléphone (15/12/2026, décision de François). Le Compagnon ne touche plus jamais à OneDrive :
 * ni accès direct (OneDriveWeb), ni connexion, ni fichier lu ou écrit par l'appli OneDrive, ni envoi de pièce jointe,
 * ni synchro du matin (le réveil de 9 h est annulé et n'est plus réarmé). La session web de OneDrive (cookies) est
 * effacée à chaque ouverture et à chaque mise à jour. Un fichier du téléphone se lit et s'écrit comme avant.
 * Les pages (socle 1.25) refusent déjà ces appels ; ce garde-fou vaut pour une page plus ancienne.
 */
final class Coupure {
    private Coupure() { }

    static final boolean ONEDRIVE = true;
    static final String MESSAGE = "horsplage:OneDrive coupé sur ce téléphone";

    /** Oublie la session web de OneDrive gardée par la WebView (aucun autre cookie ne sert aux outils). */
    static void oublierSession(Context c) {
        if (!ONEDRIVE) return;
        try {
            CookieManager m = CookieManager.getInstance();
            m.removeAllCookies(null);
            m.flush();
        } catch (Exception ignored) { }
    }
}

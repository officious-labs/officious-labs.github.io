package io.github.officiouslabs.compagnon;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.security.SecureRandom;
import java.util.Calendar;

/**
 * Réveil de la synchro du matin (07/11/2026, décision 4 du 31/10) : du lundi au vendredi, heure du téléphone.
 * 01/12/2026 (décision de François) : à une heure tirée au hasard entre 9 h 00 et 9 h 30, à la seconde, chaque jour ;
 * une heure fixe (8 h 55, puis 9 h 00 – 9 h 02 dans le fichier) se remarquait dans l'historique de OneDrive. L'heure
 * tirée pour un jour est gardée tant qu'elle n'est pas passée : réarmer (ouverture d'un outil…) ne la change pas.
 * Alarme exacte « même en veille » (setExactAndAllowWhileIdle) : l'appli déclare USE_EXACT_ALARM (Android 13 et plus,
 * accordée à l'installation, sans réglage à toucher ; l'appli n'est pas sur le Play Store, dont seul le règlement la
 * réserve aux réveils et agendas) et SCHEDULE_EXACT_ALARM jusqu'à Android 12L (accordée d'office). Une alarme exacte est
 * aussi ce qui autorise Android 12 et plus à lancer le service de premier plan depuis l'arrière-plan. Si Android la
 * refuse malgré tout : fenêtre de 10 minutes à partir de l'heure tirée (setWindow), sans garantie que le service puisse
 * démarrer.
 * Réarmée après chaque passage, au démarrage du téléphone, après une mise à jour (MajRecue) et à chaque ouverture.
 */
public class Reveil extends BroadcastReceiver {
    static final String ACTION = "io.github.officiouslabs.compagnon.REVEIL";

    @Override
    public void onReceive(Context ctx, Intent recu) {
        armer(ctx); // le prochain jour ouvré (OneDrive coupé : annule le réveil)
        if (Coupure.ONEDRIVE) return; // 15/12/2026 : plus de synchro du matin
        if (ACTION.equals(recu.getAction())) SynchroMatin.lancer(ctx);
    }

    static final long DEBUT_H = 9, FENETRE = 30 * 60 * 1000L;
    private static final SecureRandom HASARD = new SecureRandom();

    /** Début de la fenêtre (9 h 00) du prochain jour ouvré (lundi à vendredi) dont la fenêtre n'a pas encore commencé. */
    static long prochainJour(long maintenant) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(maintenant);
        c.set(Calendar.HOUR_OF_DAY, (int) DEBUT_H);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        if (c.getTimeInMillis() <= maintenant) c.add(Calendar.DAY_OF_MONTH, 1);
        while (c.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY || c.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)
            c.add(Calendar.DAY_OF_MONTH, 1);
        return c.getTimeInMillis();
    }

    /** Entre 9 h 00 et 9 h 30 ce jour-là (une heure tirée par un Compagnon d'avant, 8 h 55, ne l'est pas). */
    static boolean dansFenetre(long t) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(t);
        c.set(Calendar.HOUR_OF_DAY, (int) DEBUT_H);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return t >= c.getTimeInMillis() && t < c.getTimeInMillis() + FENETRE;
    }

    /** Heure du prochain réveil : celle déjà tirée si elle est encore à venir (aujourd'hui ou le prochain jour ouvré) et
     *  dans la fenêtre ; sinon une heure tirée au hasard dans la fenêtre du prochain jour ouvré (9 h 00 – 9 h 30, à la
     *  seconde). Une fois 9 h passées, c'est le jour ouvré suivant : jamais deux passages le même jour. */
    static long prochain(long maintenant, long dejaTiree) {
        long debut = prochainJour(maintenant);
        /* encore à venir : celle d'aujourd'hui (téléphone redémarré à 9 h 05, réveil tiré pour 9 h 20) ou du prochain jour */
        if (dejaTiree > maintenant && dejaTiree < debut + FENETRE && dansFenetre(dejaTiree)) return dejaTiree;
        return debut + 1000L * HASARD.nextInt((int) (FENETRE / 1000));
    }

    static void armer(Context c) {
        try {
            AlarmManager am = c.getSystemService(AlarmManager.class);
            Intent i = new Intent(c, Reveil.class).setAction(ACTION);
            PendingIntent pi = PendingIntent.getBroadcast(c, 0, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            if (Coupure.ONEDRIVE) { // 15/12/2026 : OneDrive coupé, plus de réveil à 9 h
                am.cancel(pi);
                c.getSharedPreferences("compagnon", Context.MODE_PRIVATE).edit().remove("reveil").apply();
                return;
            }
            long t = prochain(System.currentTimeMillis(), c.getSharedPreferences("compagnon", Context.MODE_PRIVATE).getLong("reveil", 0));
            boolean exacte = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms();
            if (exacte) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pi);
            else am.setWindow(AlarmManager.RTC_WAKEUP, t, 10 * 60 * 1000L, pi);
            c.getSharedPreferences("compagnon", Context.MODE_PRIVATE).edit()
                    .putLong("reveil", t).putBoolean("reveilExact", exacte).apply();
        } catch (Exception ignored) { }
    }
}

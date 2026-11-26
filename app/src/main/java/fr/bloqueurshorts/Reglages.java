package fr.bloqueurshorts;

import android.content.Context;
import android.content.SharedPreferences;

/** Réglages partagés entre l'écran de l'appli et le service. */
final class Reglages {
    static final String YOUTUBE_ACTIF = "youtube_actif";
    static final String INSTAGRAM_ACTIF = "instagram_actif";
    static final String COMPTEUR = "compteur";

    private Reglages() {}

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("reglages", Context.MODE_PRIVATE);
    }
}

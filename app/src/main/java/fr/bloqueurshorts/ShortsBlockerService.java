package fr.bloqueurshorts;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.List;

/**
 * Regarde l'écran de YouTube et d'Instagram. Dès qu'un lecteur de Shorts ou de Reels
 * est affiché, appuie sur Retour à la place de l'utilisateur.
 *
 * La détection repose sur les identifiants internes des écrans de ces applis.
 * Si YouTube ou Instagram les renomment lors d'une mise à jour, il suffit
 * de compléter les listes ci-dessous.
 */
public class ShortsBlockerService extends AccessibilityService {

    static final String YOUTUBE = "com.google.android.youtube";
    static final String INSTAGRAM = "com.instagram.android";

    /** Écrans du lecteur YouTube Shorts. */
    private static final String[] IDS_YOUTUBE = {
            "reel_recycler",
            "reel_player_page_container",
            "reel_watch_player",
            "reel_watch_fragment_root",
    };

    /** Écrans du lecteur Instagram Reels. */
    private static final String[] IDS_INSTAGRAM = {
            "clips_viewer_view_pager",
            "clips_viewer_container",
            "clips_video_container",
    };

    /** Délai minimal entre deux analyses de l'écran (les évènements arrivent en rafale). */
    private static final long INTERVALLE_ANALYSE_MS = 250;
    /** Délai laissé à l'appli pour réagir après un appui sur Retour. */
    private static final long DELAI_APRES_RETOUR_MS = 700;
    /** Si l'on est encore dans les Shorts après plusieurs Retours rapprochés, on renvoie à l'accueil. */
    private static final long FENETRE_RAFALE_MS = 3000;
    private static final int RETOURS_AVANT_ACCUEIL = 3;

    private long derniereAnalyse = 0;
    private long dernierRetour = 0;
    private int retoursRapproches = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        CharSequence pkg = event.getPackageName();
        if (pkg == null) return;
        String appli = pkg.toString();

        SharedPreferences prefs = Reglages.prefs(this);
        String[] ids;
        if (YOUTUBE.equals(appli)) {
            if (!prefs.getBoolean(Reglages.YOUTUBE_ACTIF, true)) return;
            ids = IDS_YOUTUBE;
        } else if (INSTAGRAM.equals(appli)) {
            if (!prefs.getBoolean(Reglages.INSTAGRAM_ACTIF, true)) return;
            ids = IDS_INSTAGRAM;
        } else {
            return;
        }

        long maintenant = SystemClock.uptimeMillis();
        if (maintenant - derniereAnalyse < INTERVALLE_ANALYSE_MS) return;
        if (maintenant - dernierRetour < DELAI_APRES_RETOUR_MS) return;
        derniereAnalyse = maintenant;

        AccessibilityNodeInfo racine = getRootInActiveWindow();
        if (racine == null) return;
        if (racine.getPackageName() == null || !appli.equals(racine.getPackageName().toString())) return;

        if (!afficheUnLecteur(racine, appli, ids)) return;

        boolean nouvelleRafale = maintenant - dernierRetour > FENETRE_RAFALE_MS;
        retoursRapproches = nouvelleRafale ? 1 : retoursRapproches + 1;
        dernierRetour = maintenant;

        if (nouvelleRafale) {
            prefs.edit().putInt(Reglages.COMPTEUR, prefs.getInt(Reglages.COMPTEUR, 0) + 1).apply();
        }

        if (retoursRapproches >= RETOURS_AVANT_ACCUEIL) {
            retoursRapproches = 0;
            performGlobalAction(GLOBAL_ACTION_HOME);
        } else {
            performGlobalAction(GLOBAL_ACTION_BACK);
        }
    }

    private static boolean afficheUnLecteur(AccessibilityNodeInfo racine, String appli, String[] ids) {
        for (String id : ids) {
            List<AccessibilityNodeInfo> trouves =
                    racine.findAccessibilityNodeInfosByViewId(appli + ":id/" + id);
            if (trouves == null) continue;
            for (AccessibilityNodeInfo noeud : trouves) {
                if (noeud != null && noeud.isVisibleToUser()) return true;
            }
        }
        return false;
    }

    @Override
    public void onInterrupt() {
        // Rien à interrompre : le service n'émet ni son ni retour vocal.
    }
}

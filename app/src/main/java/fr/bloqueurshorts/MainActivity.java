package fr.bloqueurshorts;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/** Écran unique : état du blocage, réglages, et aide à l'activation. */
public class MainActivity extends Activity {

    private TextView etat;
    private TextView compteur;
    private Button boutonActiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = Reglages.prefs(this);

        LinearLayout colonne = new LinearLayout(this);
        colonne.setOrientation(LinearLayout.VERTICAL);
        int marge = dp(20);
        colonne.setPadding(marge, dp(40), marge, marge);

        TextView titre = texte(getString(R.string.app_name), 26);
        titre.setTypeface(Typeface.DEFAULT_BOLD);
        colonne.addView(titre);

        etat = texte("", 18);
        etat.setPadding(0, dp(16), 0, dp(8));
        colonne.addView(etat);

        boutonActiver = new Button(this);
        boutonActiver.setText("Activer dans les réglages d'accessibilité");
        boutonActiver.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        colonne.addView(boutonActiver);

        Switch youtube = new Switch(this);
        youtube.setText("Quitter les Shorts YouTube");
        youtube.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        youtube.setChecked(prefs.getBoolean(Reglages.YOUTUBE_ACTIF, true));
        youtube.setOnCheckedChangeListener((b, coche) ->
                prefs.edit().putBoolean(Reglages.YOUTUBE_ACTIF, coche).apply());
        youtube.setPadding(0, dp(24), 0, dp(12));
        colonne.addView(youtube);

        Switch instagram = new Switch(this);
        instagram.setText("Quitter les Reels Instagram");
        instagram.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        instagram.setChecked(prefs.getBoolean(Reglages.INSTAGRAM_ACTIF, true));
        instagram.setOnCheckedChangeListener((b, coche) ->
                prefs.edit().putBoolean(Reglages.INSTAGRAM_ACTIF, coche).apply());
        instagram.setPadding(0, dp(12), 0, dp(12));
        colonne.addView(instagram);

        compteur = texte("", 15);
        compteur.setPadding(0, dp(12), 0, dp(24));
        colonne.addView(compteur);

        TextView aideTitre = texte("Si l'interrupteur est grisé dans les réglages", 17);
        aideTitre.setTypeface(Typeface.DEFAULT_BOLD);
        colonne.addView(aideTitre);

        TextView aide = texte(
                "Android bloque l'accessibilité pour les applis installées hors du Play Store. "
                        + "Pour la débloquer :\n\n"
                        + "1. Essayez une première fois d'activer « Bloqueur Shorts » dans l'accessibilité "
                        + "(un message « Paramètre restreint » s'affiche).\n"
                        + "2. Touchez le bouton ci-dessous pour ouvrir les infos de l'appli.\n"
                        + "3. Touchez ⋮ en haut à droite, puis « Autoriser les paramètres restreints ».\n"
                        + "4. Revenez dans l'accessibilité et activez « Bloqueur Shorts ».", 15);
        aide.setPadding(0, dp(8), 0, dp(8));
        colonne.addView(aide);

        Button boutonInfos = new Button(this);
        boutonInfos.setText("Ouvrir les infos de l'appli");
        boutonInfos.setOnClickListener(v -> startActivity(new Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", getPackageName(), null))));
        colonne.addView(boutonInfos);

        ScrollView defilement = new ScrollView(this);
        defilement.addView(colonne);
        setContentView(defilement);
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean actif = serviceActive();
        etat.setText(actif
                ? "✅ Blocage actif"
                : "⚠️ Blocage inactif : activez « Bloqueur Shorts » dans l'accessibilité.");
        boutonActiver.setText(actif
                ? "Ouvrir les réglages d'accessibilité"
                : "Activer dans les réglages d'accessibilité");
        int n = Reglages.prefs(this).getInt(Reglages.COMPTEUR, 0);
        compteur.setText(n == 0
                ? "Aucun Short ni Reel quitté pour l'instant."
                : n + (n == 1 ? " Short ou Reel quitté." : " Shorts ou Reels quittés."));
    }

    private boolean serviceActive() {
        String actives = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (TextUtils.isEmpty(actives)) return false;
        ComponentName moi = new ComponentName(this, ShortsBlockerService.class);
        TextUtils.SimpleStringSplitter morceaux = new TextUtils.SimpleStringSplitter(':');
        morceaux.setString(actives);
        for (String s : morceaux) {
            ComponentName c = ComponentName.unflattenFromString(s);
            if (moi.equals(c)) return true;
        }
        return false;
    }

    private TextView texte(String contenu, int tailleSp) {
        TextView t = new TextView(this);
        t.setText(contenu);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, tailleSp);
        t.setGravity(Gravity.START);
        return t;
    }

    private int dp(int valeur) {
        return Math.round(valeur * getResources().getDisplayMetrics().density);
    }
}

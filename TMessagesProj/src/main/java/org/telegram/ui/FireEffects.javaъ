package org.telegram.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.animation.AnticipateOvershootInterpolator;
import android.view.animation.BounceInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.OvershootInterpolator;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.ui.ActionBar.BottomSheet;

import java.util.Random;

public final class FireEffects {

    public static final String PREFS_NAME = "firegram_effects";
    public static final String PREF_KEY = "effect_id";
    public static final int DEFAULT_EFFECT = 2;

    public static final String[] EFFECT_NAMES = new String[]{
            "0. Стандартный (Выкл)",
            "1. По очереди снизу (3 сек)",
            "2. Самолётик с виражом (3 сек)",
            "3. Пружина iOS (3 сек)",
            "4. Вылет слева",
            "5. Вылет справа",
            "6. Вылет сверху",
            "7. Вылет снизу",
            "8. Волна слева направо",
            "9. Волна справа налево",
            "10. Каскад слева",
            "11. Каскад справа",
            "12. Каскад сверху",
            "13. Каскад снизу",
            "14. Спираль внутрь",
            "15. Спираль наружу",
            "16. Диагональ сверху-слева",
            "17. Диагональ сверху-справа",
            "18. Диагональ снизу-слева",
            "19. Диагональ снизу-справа",
            "20. Катапульта",
            "21. Маятник",
            "22. Отскок снизу",
            "23. Отскок сверху",
            "24. Отскок слева",
            "25. Отскок справа",
            "26. Бумажный самолётик",
            "27. Воздушный шарик",
            "28. Магнит",
            "29. Пружина с наклоном",
            "30. Пульс",
            "31. Масштаб из центра",
            "32. Масштаб из угла",
            "33. Сжатие в центр",
            "34. Растяжение по горизонтали",
            "35. Растяжение по вертикали",
            "36. Слайд с вращением",
            "37. Вращение по часовой",
            "38. Вращение против часовой",
            "39. Зигзаг",
            "40. Волчок",
            "41. Падение с отскоком",
            "42. Взлёт",
            "43. Плавное всплытие",
            "44. Резкий вход",
            "45. Мягкий вход",
            "46. Эластичный вход",
            "47. Затухающий вход",
            "48. Телепорт",
            "49. Случайный эффект"
    };

    private static final int EFFECT_COUNT = 50;
    private static final long DURATION = 3000L;
    private static final long STAGGER_STEP = 150L;
    private static final long CONSECUTIVE_WINDOW = 500L;

    private static int consecutiveCount = 0;
    private static long lastMessageTime = 0L;
    private static final Random RANDOM = new Random();

    private FireEffects() {
    }

    public static SharedPreferences getPrefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static int getSelectedEffect() {
        int id = getPrefs().getInt(PREF_KEY, DEFAULT_EFFECT);
        return (id < 0 || id >= EFFECT_COUNT) ? DEFAULT_EFFECT : id;
    }

    public static void setSelectedEffect(int id) {
        if (id < 0 || id >= EFFECT_COUNT) id = DEFAULT_EFFECT;
        getPrefs().edit().putInt(PREF_KEY, id).apply();
    }

    public static void showSelectorDialog(Context context) {
        if (context == null) return;
        BottomSheet.Builder builder = new BottomSheet.Builder(context);
        builder.setTitle("FireGram: Эффект сообщений", true);
        builder.setItems(EFFECT_NAMES, (dialog, which) -> setSelectedEffect(which));
        builder.create().show();
    }

    public static void resetView(View view) {
        if (view == null) return;
        view.animate().cancel();
        view.animate().setStartDelay(0L).setDuration(0L).setInterpolator(null);
        view.setAlpha(1f);
        view.setScaleX(1f);
        view.setScaleY(1f);
        view.setTranslationX(0f);
        view.setTranslationY(0f);
        view.setRotation(0f);
    }

    private static void updateConsecutiveCounter() {
        long now = System.currentTimeMillis();
        if (now - lastMessageTime <= CONSECUTIVE_WINDOW) {
            consecutiveCount++;
        } else {
            consecutiveCount = 0;
        }
        lastMessageTime = now;
    }

    private static long staggeredDelay() {
        return (long) consecutiveCount * STAGGER_STEP;
    }

    private static void start(View view, long delay, Interpolator interpolator) {
        view.animate().setDuration(DURATION).setStartDelay(delay).setInterpolator(interpolator).start();
    }

    public static void applyAppearEffect(View view, boolean isOut) {
        if (view == null) return;
        resetView(view);
        updateConsecutiveCounter();

        int effect = getSelectedEffect();
        if (effect == 49) effect = 1 + RANDOM.nextInt(48);
        if (effect == 0) return;

        final float density = view.getResources().getDisplayMetrics().density;
        final int width = view.getWidth() > 0 ? view.getWidth() : (int) (200 * density);
        final int height = view.getHeight() > 0 ? view.getHeight() : (int) (60 * density);

        Interpolator over = new OvershootInterpolator(1.2f);
        Interpolator decel = new DecelerateInterpolator(1.5f);
        Interpolator bounce = new BounceInterpolator();
        Interpolator spring = new AnticipateOvershootInterpolator(1.2f);

        switch (effect) {
            case 1:
                view.setAlpha(0f); view.setTranslationY(height * 1.5f);
                view.animate().alpha(1f).translationY(0f);
                start(view, staggeredDelay(), decel);
                break;
            case 2:
                view.setAlpha(0f); view.setTranslationX(-width * 0.8f); view.setTranslationY(height * 0.6f); view.setRotation(-18f);
                view.animate().alpha(1f).translationX(0f).translationY(0f).rotation(0f);
                start(view, 0L, over);
                break;
            case 3:
                view.setAlpha(0f); view.setScaleX(0.6f); view.setScaleY(0.6f); view.setTranslationY(height * 0.4f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f);
                start(view, 0L, spring);
                break;
            case 4:
                view.setAlpha(0f); view.setTranslationX(-width * 1.2f);
                view.animate().alpha(1f).translationX(0f);
                start(view, staggeredDelay(), decel);
                break;
            case 5:
                view.setAlpha(0f); view.setTranslationX(width * 1.2f);
                view.animate().alpha(1f).translationX(0f);
                start(view, staggeredDelay(), decel);
                break;
            case 6:
                view.setAlpha(0f); view.setTranslationY(-height * 1.5f);
                view.animate().alpha(1f).translationY(0f);
                start(view, staggeredDelay(), decel);
                break;
            case 7:
                view.setAlpha(0f); view.setTranslationY(height * 1.5f);
                view.animate().alpha(1f).translationY(0f);
                start(view, staggeredDelay(), decel);
                break;
            case 8:
                view.setAlpha(0f); view.setTranslationX(-width * 1.2f); view.setTranslationY(height * 0.3f);
                view.animate().alpha(1f).translationX(0f).translationY(0f);
                start(view, staggeredDelay(), over);
                break;
            case 9:
                view.setAlpha(0f); view.setTranslationX(width * 1.2f); view.setTranslationY(height * 0.3f);
                view.animate().alpha(1f).translationX(0f).translationY(0f);
                start(view, staggeredDelay(), over);
                break;
            case 10:
                view.setAlpha(0f); view.setTranslationX(-width * 1.2f); view.setRotation(-10f);
                view.animate().alpha(1f).translationX(0f).rotation(0f);
                start(view, staggeredDelay(), over);
                break;
            case 11:
                view.setAlpha(0f); view.setTranslationX(width * 1.2f); view.setRotation(10f);
                view.animate().alpha(1f).translationX(0f).rotation(0f);
                start(view, staggeredDelay(), over);
                break;
            case 12:
                view.setAlpha(0f); view.setTranslationY(-height * 1.5f); view.setRotation(-8f);
                view.animate().alpha(1f).translationY(0f).rotation(0f);
                start(view, staggeredDelay(), over);
                break;
            case 13:
                view.setAlpha(0f); view.setTranslationY(height * 1.5f); view.setRotation(8f);
                view.animate().alpha(1f).translationY(0f).rotation(0f);
                start(view, staggeredDelay(), over);
                break;
            case 14:
                view.setAlpha(0f); view.setScaleX(1.8f); view.setScaleY(1.8f); view.setRotation(120f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).rotation(0f);
                start(view, 0L, decel);
                break;
            case 15:
                view.setAlpha(0f); view.setScaleX(0.4f); view.setScaleY(0.4f); view.setRotation(-120f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).rotation(0f);
                start(view, 0L, over);
                break;
            case 16:
                view.setAlpha(0f); view.setTranslationX(-width * 1.2f); view.setTranslationY(-height * 1.5f);
                view.animate().alpha(1f).translationX(0f).translationY(0f);
                start(view, staggeredDelay(), decel);
                break;
            case 17:
                view.setAlpha(0f); view.setTranslationX(width * 1.2f); view.setTranslationY(-height * 1.5f);
                view.animate().alpha(1f).translationX(0f).translationY(0f);
                start(view, staggeredDelay(), decel);
                break;
            case 18:
                view.setAlpha(0f); view.setTranslationX(-width * 1.2f); view.setTranslationY(height * 1.5f);
                view.animate().alpha(1f).translationX(0f).translationY(0f);
                start(view, staggeredDelay(), decel);
                break;
            case 19:
                view.setAlpha(0f); view.setTranslationX(width * 1.2f); view.setTranslationY(height * 1.5f);
                view.animate().alpha(1f).translationX(0f).translationY(0f);
                start(view, staggeredDelay(), decel);
                break;
            case 20:
                view.setAlpha(0f); view.setTranslationY(height * 2.5f); view.setScaleX(0.7f); view.setScaleY(0.7f);
                view.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f);
                start(view, 0L, over);
                break;
            case 21:
                view.setAlpha(0f); view.setRotation(-30f); view.setTranslationX(-width * 0.3f);
                view.animate().alpha(1f).rotation(0f).translationX(0f);
                start(view, 0L, spring);
                break;
            case 22:
                view.setAlpha(0f); view.setTranslationY(height * 1.6f);
                view.animate().alpha(1f).translationY(0f);
                start(view, 0L, bounce);
                break;
            case 23:
                view.setAlpha(0f); view.setTranslationY(-height * 1.6f);
                view.animate().alpha(1f).translationY(0f);
                start(view, 0L, bounce);
                break;
            case 24:
                view.setAlpha(0f); view.setTranslationX(-width * 1.4f);
                view.animate().alpha(1f).translationX(0f);
                start(view, 0L, bounce);
                break;
            case 25:
                view.setAlpha(0f); view.setTranslationX(width * 1.4f);
                view.animate().alpha(1f).translationX(0f);
                start(view, 0L, bounce);
                break;
            case 26:
                view.setAlpha(0f); view.setTranslationX(-width * 1.4f); view.setTranslationY(height * 0.8f); view.setRotation(-25f); view.setScaleX(0.8f); view.setScaleY(0.8f);
                view.animate().alpha(1f).translationX(0f).translationY(0f).rotation(0f).scaleX(1f).scaleY(1f);
                start(view, 0L, decel);
                break;
            case 27:
                view.setAlpha(0f); view.setTranslationY(height * 1.8f); view.setScaleX(0.85f); view.setScaleY(0.85f); view.setRotation(-6f);
                view.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f).rotation(0f);
                start(view, 0L, spring);
                break;
            case 28:
                view.setAlpha(0f); view.setTranslationX(width * 0.8f); view.setTranslationY(-height * 0.4f); view.setScaleX(1.1f); view.setScaleY(1.1f);
                view.animate().alpha(1f).translationX(0f).translationY(0f).scaleX(1f).scaleY(1f);
                start(view, 0L, decel);
                break;
            case 29:
                view.setAlpha(0f); view.setScaleX(0.7f); view.setScaleY(0.7f); view.setRotation(-12f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).rotation(0f);
                start(view, 0L, spring);
                break;
            case 30:
                view.setAlpha(0f); view.setScaleX(0.4f); view.setScaleY(0.4f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f);
                start(view, 0L, over);
                break;
            case 31:
                view.setAlpha(0f); view.setScaleX(0.3f); view.setScaleY(0.3f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f);
                start(view, 0L, over);
                break;
            case 32:
                view.setAlpha(0f); view.setScaleX(0.3f); view.setScaleY(0.3f); view.setTranslationX(-width * 0.4f); view.setTranslationY(-height * 0.4f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).translationX(0f).translationY(0f);
                start(view, 0L, over);
                break;
            case 33:
                view.setAlpha(0f); view.setScaleX(1.6f); view.setScaleY(1.6f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f);
                start(view, 0L, decel);
                break;
            case 34:
                view.setAlpha(0f); view.setScaleX(0.2f);
                view.animate().alpha(1f).scaleX(1f);
                start(view, 0L, over);
                break;
            case 35:
                view.setAlpha(0f); view.setScaleY(0.2f);
                view.animate().alpha(1f).scaleY(1f);
                start(view, 0L, over);
                break;
            case 36:
                view.setAlpha(0f); view.setTranslationX(-width * 1.2f); view.setRotation(-45f);
                view.animate().alpha(1f).translationX(0f).rotation(0f);
                start(view, 0L, over);
                break;
            case 37:
                view.setAlpha(0f); view.setRotation(-90f); view.setScaleX(0.7f); view.setScaleY(0.7f);
                view.animate().alpha(1f).rotation(0f).scaleX(1f).scaleY(1f);
                start(view, 0L, decel);
                break;
            case 38:
                view.setAlpha(0f); view.setRotation(90f); view.setScaleX(0.7f); view.setScaleY(0.7f);
                view.animate().alpha(1f).rotation(0f).scaleX(1f).scaleY(1f);
                start(view, 0L, decel);
                break;
            case 39:
                view.setAlpha(0f); view.setTranslationX(-width * 1.2f); view.setTranslationY(height * 0.5f); view.setRotation(15f);
                view.animate().alpha(1f).translationX(0f).translationY(0f).rotation(0f);
                start(view, 0L, over);
                break;
            case 40:
                view.setAlpha(0f); view.setRotation(360f); view.setScaleX(0.5f); view.setScaleY(0.5f);
                view.animate().alpha(1f).rotation(0f).scaleX(1f).scaleY(1f);
                start(view, 0L, decel);
                break;
            case 41:
                view.setAlpha(0f); view.setTranslationY(-height * 2f); view.setRotation(10f);
                view.animate().alpha(1f).translationY(0f).rotation(0f);
                start(view, 0L, bounce);
                break;
            case 42:
                view.setAlpha(0f); view.setTranslationY(height * 1.8f); view.setScaleX(0.8f); view.setScaleY(0.8f);
                view.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f);
                start(view, 0L, spring);
                break;
            case 43:
                view.setAlpha(0f); view.setTranslationY(height * 0.8f);
                view.animate().alpha(1f).translationY(0f);
                start(view, 0L, decel);
                break;
            case 44:
                view.setAlpha(0f); view.setScaleX(0.85f); view.setScaleY(0.85f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f);
                start(view, 0L, decel);
                break;
            case 45:
                view.setAlpha(0f);
                view.animate().alpha(1f);
                start(view, 0L, decel);
                break;
            case 46:
                view.setAlpha(0f); view.setScaleX(0.5f); view.setScaleY(0.5f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f);
                start(view, 0L, spring);
                break;
            case 47:
                view.setAlpha(0f); view.setTranslationX(width * 0.5f);
                view.animate().alpha(1f).translationX(0f);
                start(view, 0L, decel);
                break;
            case 48:
                view.setAlpha(0f); view.setScaleX(0.05f); view.setScaleY(0.05f); view.setRotation(180f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).rotation(0f);
                start(view, 0L, over);
                break;
        }
    }
}
     

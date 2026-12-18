package org.telegram.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.animation.AnticipateOvershootInterpolator;
import android.view.animation.BounceInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.OvershootInterpolator;

import org.telegram.messenger.ApplicationLoader;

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
        if (id < 0 || id >= EFFECT_COUNT) {
            id = DEFAULT_EFFECT;
        }
        return id;
    }

    public static void setSelectedEffect(int id) {
        if (id < 0 || id >= EFFECT_COUNT) {
            id = DEFAULT_EFFECT;
        }
        getPrefs().edit().putInt(PREF_KEY, id).apply();
    }

    public static void showSelectorDialog(Context context) {
        if (context == null) {
            return;
        }
        int selected = getSelectedEffect();
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Эффект появления сообщений");
        builder.setSingleChoiceItems(EFFECT_NAMES, selected, (dialog, which) -> {
            setSelectedEffect(which);
            dialog.dismiss();
        });
        builder.setNegativeButton("Отмена", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    public static void resetView(View view) {
        if (view == null) {
            return;
        }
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

    private static Interpolator overshoot() {
        return new OvershootInterpolator(1.2f);
    }

    private static Interpolator decelerate() {
        return new DecelerateInterpolator(1.5f);
    }

    private static Interpolator bounce() {
        return new BounceInterpolator();
    }

    private static Interpolator anticipateOvershoot() {
        return new AnticipateOvershootInterpolator(1.2f);
    }

    private static void start(View view, long delay, Interpolator interpolator) {
        view.animate()
                .setDuration(DURATION)
                .setStartDelay(delay)
                .setInterpolator(interpolator)
                .start();
    }

    public static void applyAppearEffect(View view, boolean isOut) {
        if (view == null) {
            return;
        }
        resetView(view);
        updateConsecutiveCounter();

        int effect = getSelectedEffect();
        if (effect == 49) {
            effect = 1 + RANDOM.nextInt(48);
        }

        if (effect == 0) {
            view.setAlpha(1f);
            return;
        }

        final float density = view.getResources().getDisplayMetrics().density;
        final int width = view.getWidth() > 0 ? view.getWidth() : (int) (200 * density);
        final int height = view.getHeight() > 0 ? view.getHeight() : (int) (60 * density);

        switch (effect) {
            case 1: {
                // По очереди снизу
                view.setAlpha(0f);
                view.setTranslationY(height * 1.5f);
                view.animate().alpha(1f).translationY(0f);
                start(view, staggeredDelay(), decelerate());
                break;
            }
            case 2: {
                // Самолётик с виражом
                view.setAlpha(0f);
                view.setTranslationX(-width * 0.8f);
                view.setTranslationY(height * 0.6f);
                view.setRotation(-18f);
                view.animate().alpha(1f).translationX(0f).translationY(0f).rotation(0f);
                start(view, 0L, overshoot());
                break;
            }
            case 3: {
                // Пружина iOS
                view.setAlpha(0f);
                view.setScaleX(0.6f);
                view.setScaleY(0.6f);
                view.setTranslationY(height * 0.4f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f);
                start(view, 0L, anticipateOvershoot());
                break;
            }
            case 4: {
                // Вылет слева
                view.setAlpha(0f);
                view.setTranslationX(-width * 1.2f);
                view.animate().alpha(1f).translationX(0f);
                start(view, staggeredDelay(), decelerate());
                break;
            }
            case 5: {
                // Вылет справа
                view.setAlpha(0f);
                view.setTranslationX(width * 1.2f);
                view.animate().alpha(1f).translationX(0f);
                start(view, staggeredDelay(), decelerate());
                break;
            }
            case 6: {
                // Вылет сверху
                view.setAlpha(0f);
                view.setTranslationY(-height * 1.5f);
                view.animate().alpha(1f).translationY(0f);
                start(view, staggeredDelay(), decelerate());
                break;
            }
            case 7: {
                // Вылет снизу
                view.setAlpha(0f);
                view.setTranslationY(height * 1.5f);
                view.animate().alpha(1f).translationY(0f);
                start(view, staggeredDelay(), decelerate());
                break;
            }
            case 8: {
                // Волна слева направо
                view.setAlpha(0f);
                view.setTranslationX(-width * 1.2f);
                view.setTranslationY(height * 0.3f);
                view.animate().alpha(1f).translationX(0f).translationY(0f);
                start(view, staggeredDelay(), overshoot());
                break;
            }
            case 9: {
                // Волна справа налево
                view.setAlpha(0f);
                view.setTranslationX(width * 1.2f);
                view.setTranslationY(height * 0.3f);
                view.animate().alpha(1f).translationX(0f).translationY(0f);
                start(view, staggeredDelay(), overshoot());
                break;
            }
            case 10: {
                // Каскад слева
                view.setAlpha(0f);
                view.setTranslationX(-width * 1.2f);
                view.setRotation(-10f);
                view.animate().alpha(1f).translationX(0f).rotation(0f);
                start(view, staggeredDelay(), overshoot());
                break;
            }
            case 11: {
                // Каскад справа
                view.setAlpha(0f);
                view.setTranslationX(width * 1.2f);
                view.setRotation(10f);
                view.animate().alpha(1f).translationX(0f).rotation(0f);
                start(view, staggeredDelay(), overshoot());
                break;
            }
            case 12: {
                // Каскад сверху
                view.setAlpha(0f);
                view.setTranslationY(-height * 1.5f);
                view.setRotation(-8f);
                view.animate().alpha(1f).translationY(0f).rotation(0f);
                start(view, staggeredDelay(), overshoot());
                break;
            }
            case 13: {
                // Каскад снизу
                view.setAlpha(0f);
                view.setTranslationY(height * 1.5f);
                view.setRotation(8f);
                view.animate().alpha(1f).translationY(0f).rotation(0f);
                start(view, staggeredDelay(), overshoot());
                break;
            }
            case 14: {
                // Спираль внутрь
                view.setAlpha(0f);
                view.setScaleX(1.8f);
                view.setScaleY(1.8f);
                view.setRotation(120f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).rotation(0f);
                start(view, 0L, decelerate());
                break;
            }
            case 15: {
                // Спираль наружу
                view.setAlpha(0f);
                view.setScaleX(0.4f);
                view.setScaleY(0.4f);
                view.setRotation(-120f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).rotation(0f);
                start(view, 0L, overshoot());
                break;
            }
            case 16: {
                // Диагональ сверху-слева
                view.setAlpha(0f);
                view.setTranslationX(-width * 1.2f);
                view.setTranslationY(-height * 1.5f);
                view.animate().alpha(1f).translationX(0f).translationY(0f);
                start(view, staggeredDelay(), decelerate());
                break;
            }
            case 17: {
                // Диагональ сверху-справа
                view.setAlpha(0f);
                view.setTranslationX(width * 1.2f);
                view.setTranslationY(-height * 1.5f);
                view.animate().alpha(1f).translationX(0f).translationY(0f);
                start(view, staggeredDelay(), decelerate());
                break;
            }
            case 18: {
                // Диагональ снизу-слева
                view.setAlpha(0f);
                view.setTranslationX(-width * 1.2f);
                view.setTranslationY(height * 1.5f);
                view.animate().alpha(1f).translationX(0f).translationY(0f);
                start(view, staggeredDelay(), decelerate());
                break;
            }
            case 19: {
                // Диагональ снизу-справа
                view.setAlpha(0f);
                view.setTranslationX(width * 1.2f);
                view.setTranslationY(height * 1.5f);
                view.animate().alpha(1f).translationX(0f).translationY(0f);
                start(view, staggeredDelay(), decelerate());
                break;
            }
            case 20: {
                // Катапульта
                view.setAlpha(0f);
                view.setTranslationY(height * 2.5f);
                view.setScaleX(0.7f);
                view.setScaleY(0.7f);
                view.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f);
                start(view, 0L, overshoot());
                break;
            }
            case 21: {
                // Маятник
                view.setAlpha(0f);
                view.setRotation(-30f);
                view.setTranslationX(-width * 0.3f);
                view.animate().alpha(1f).rotation(0f).translationX(0f);
                start(view, 0L, anticipateOvershoot());
                break;
            }
            case 22: {
                // Отскок снизу
                view.setAlpha(0f);
                view.setTranslationY(height * 1.6f);
                view.animate().alpha(1f).translationY(0f);
                start(view, 0L, bounce());
                break;
            }
            case 23: {
                // Отскок сверху
                view.setAlpha(0f);
                view.setTranslationY(-height * 1.6f);
                view.animate().alpha(1f).translationY(0f);
                start(view, 0L, bounce());
                break;
            }
            case 24: {
                // Отскок слева
                view.setAlpha(0f);
                view.setTranslationX(-width * 1.4f);
                view.animate().alpha(1f).translationX(0f);
                start(view, 0L, bounce());
                break;
            }
            case 25: {
                // Отскок справа
                view.setAlpha(0f);
                view.setTranslationX(width * 1.4f);
                view.animate().alpha(1f).translationX(0f);
                start(view, 0L, bounce());
                break;
            }
            case 26: {
                // Бумажный самолётик
                view.setAlpha(0f);
                view.setTranslationX(-width * 1.4f);
                view.setTranslationY(height * 0.8f);
                view.setRotation(-25f);
                view.setScaleX(0.8f);
                view.setScaleY(0.8f);
                view.animate().alpha(1f).translationX(0f).translationY(0f)
                        .rotation(0f).scaleX(1f).scaleY(1f);
                start(view, 0L, decelerate());
                break;
            }
            case 27: {
                // Воздушный шарик
                view.setAlpha(0f);
                view.setTranslationY(height * 1.8f);
                view.setScaleX(0.85f);
                view.setScaleY(0.85f);
                view.setRotation(-6f);
                view.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f).rotation(0f);
                start(view, 0L, anticipateOvershoot());
                break;
            }
            case 28: {
                // Магнит
                view.setAlpha(0f);
                view.setTranslationX(width * 0.8f);
                view.setTranslationY(-height * 0.4f);
                view.setScaleX(1.1f);
                view.setScaleY(1.1f);
                view.animate().alpha(1f).translationX(0f).translationY(0f).scaleX(1f).scaleY(1f);
                start(view, 0L, decelerate());
                break;
            }
            case 29: {
                // Пружина с наклоном
                view.setAlpha(0f);
                view.setScaleX(0.7f);
                view.setScaleY(0.7f);
                view.setRotation(-12f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).rotation(0f);
                start(view, 0L, anticipateOvershoot());
                break;
            }
            case 30: {
                // Пульс
                view.setAlpha(0f);
                view.setScaleX(0.4f);
                view.setScaleY(0.4f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f);
                start(view, 0L, overshoot());
                break;
            }
            case 31: {
                // Масштаб из центра
                view.setAlpha(0f);
                view.setScaleX(0.3f);
                view.setScaleY(0.3f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f);
                start(view, 0L, overshoot());
                break;
            }
            case 32: {
                // Масштаб из угла
                view.setAlpha(0f);
                view.setScaleX(0.3f);
                view.setScaleY(0.3f);
                view.setTranslationX(-width * 0.4f);
                view.setTranslationY(-height * 0.4f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).translationX(0f).translationY(0f);
                start(view, 0L, overshoot());
                break;
            }
            case 33: {
                // Сжатие в центр
                view.setAlpha(0f);
                view.setScaleX(1.6f);
                view.setScaleY(1.6f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f);
                start(view, 0L, decelerate());
                break;
            }
            case 34: {
                // Растяжение по горизонтали
                view.setAlpha(0f);
                view.setScaleX(0.2f);
                view.setScaleY(1f);
                view.animate().alpha(1f).scaleX(1f);
                start(view, 0L, overshoot());
                break;
            }
            case 35: {
                // Растяжение по вертикали
                view.setAlpha(0f);
                view.setScaleX(1f);
                view.setScaleY(0.2f);
                view.animate().alpha(1f).scaleY(1f);
                start(view, 0L, overshoot());
                break;
            }
            case 36: {
                // Слайд с вращением
                view.setAlpha(0f);
                view.setTranslationX(-width * 1.2f);
                view.setRotation(-45f);
                view.animate().alpha(1f).translationX(0f).rotation(0f);
                start(view, 0L, overshoot());
                break;
            }
            case 37: {
                // Вращение по часовой
                view.setAlpha(0f);
                view.setRotation(-90f);
                view.setScaleX(0.7f);
                view.setScaleY(0.7f);
                view.animate().alpha(1f).rotation(0f).scaleX(1f).scaleY(1f);
                start(view, 0L, decelerate());
                break;
            }
            case 38: {
                // Вращение против часовой
                view.setAlpha(0f);
                view.setRotation(90f);
                view.setScaleX(0.7f);
                view.setScaleY(0.7f);
                view.animate().alpha(1f).rotation(0f).scaleX(1f).scaleY(1f);
                start(view, 0L, decelerate());
                break;
            }
            case 39: {
                // Зигзаг
                view.setAlpha(0f);
                view.setTranslationX(-width * 1.2f);
                view.setTranslationY(height * 0.5f);
                view.setRotation(15f);
                view.animate().alpha(1f).translationX(0f).translationY(0f).rotation(0f);
                start(view, 0L, overshoot());
                break;
            }
            case 40: {
                // Волчок
                view.setAlpha(0f);
                view.setRotation(360f);
                view.setScaleX(0.5f);
                view.setScaleY(0.5f);
                view.animate().alpha(1f).rotation(0f).scaleX(1f).scaleY(1f);
                start(view, 0L, decelerate());
                break;
            }
            case 41: {
                // Падение с отскоком
                view.setAlpha(0f);
                view.setTranslationY(-height * 2f);
                view.setRotation(10f);
                view.animate().alpha(1f).translationY(0f).rotation(0f);
                start(view, 0L, bounce());
                break;
            }
            case 42: {
                // Взлёт
                view.setAlpha(0f);
                view.setTranslationY(height * 1.8f);
                view.setScaleX(0.8f);
                view.setScaleY(0.8f);
                view.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f);
                start(view, 0L, anticipateOvershoot());
                break;
            }
            case 43: {
                // Плавное всплытие
                view.setAlpha(0f);
                view.setTranslationY(height * 0.8f);
                view.animate().alpha(1f).translationY(0f);
                start(view, 0L, decelerate());
                break;
            }
            case 44: {
                // Резкий вход
                view.setAlpha(0f);
                view.setScaleX(0.85f);
                view.setScaleY(0.85f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f);
                start(view, 0L, decelerate());
                break;
            }
            case 45: {
                // Мягкий вход
                view.setAlpha(0f);
                view.animate().alpha(1f);
                start(view, 0L, decelerate());
                break;
            }
            case 46: {
                // Эластичный вход
                view.setAlpha(0f);
                view.setScaleX(0.5f);
                view.setScaleY(0.5f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f);
                start(view, 0L, anticipateOvershoot());
                break;
            }
            case 47: {
                // Затухающий вход
                view.setAlpha(0f);
                view.setTranslationX(width * 0.5f);
                view.animate().alpha(1f).translationX(0f);
                start(view, 0L, decelerate());
                break;
            }
            case 48: {
                // Телепорт
                view.setAlpha(0f);
                view.setScaleX(0.05f);
                view.setScaleY(0.05f);
                view.setRotation(180f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).rotation(0f);
                start(view, 0L, overshoot());
                break;
            }
            default: {
                view.setAlpha(1f);
                break;
            }
        }
    }
}

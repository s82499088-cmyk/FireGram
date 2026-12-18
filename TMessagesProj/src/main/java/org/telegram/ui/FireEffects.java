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
            "Стандартный (выкл)",
            "По очереди снизу",
            "Самолёт с наклоном",
            "Пружина iOS",
            "Вылет слева",
            "Вылет справа",
            "Вылет сверху",
            "Вылет снизу",
            "3D-поворот по X",
            "3D-поворот по Y",
            "Спираль внутрь",
            "Спираль наружу",
            "Волна слева направо",
            "Волна справа налево",
            "Каскад слева",
            "Каскад справа",
            "Каскад сверху",
            "Каскад снизу",
            "Гравитация вниз",
            "Гравитация вверх",
            "Телепорт",
            "Бумажный самолётик",
            "Пружина с наклоном",
            "Пульс",
            "Отскок снизу",
            "Отскок сверху",
            "Отскок слева",
            "Отскок справа",
            "Вращение по часовой",
            "Вращение против часовой",
            "Масштаб из центра",
            "Масштаб из угла",
            "Сжатие в центр",
            "Растяжение по горизонтали",
            "Растяжение по вертикали",
            "Слайд с вращением",
            "Переворот карточки",
            "Кувырок вперёд",
            "Кувырок назад",
            "Зигзаг",
            "Маятник",
            "Волчок",
            "Падение с отскоком",
            "Взлёт",
            "Плавное всплытие",
            "Резкий вход",
            "Мягкий вход",
            "Эластичный вход",
            "Затухающий вход",
            "Случайный эффект"
    };

    private static final int EFFECT_COUNT = 50;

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

    private static void resetView(View view) {
        view.setAlpha(1f);
        view.setScaleX(1f);
        view.setScaleY(1f);
        view.setTranslationX(0f);
        view.setTranslationY(0f);
        view.setRotation(0f);
        view.setRotationX(0f);
        view.setRotationY(0f);
        view.animate().cancel();
        view.animate().setStartDelay(0L).setDuration(0L).setInterpolator(null);
    }

    private static void updateConsecutiveCounter() {
        long now = System.currentTimeMillis();
        if (now - lastMessageTime <= 400L) {
            consecutiveCount++;
        } else {
            consecutiveCount = 0;
        }
        lastMessageTime = now;
    }

    private static long staggeredDelay(long baseStep) {
        return (long) consecutiveCount * baseStep;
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

    private static void start(View view, long duration, long delay, Interpolator interpolator) {
        view.animate()
                .setDuration(duration)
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
                long delay = staggeredDelay(70L);
                view.setAlpha(0f);
                view.setTranslationY(height * 1.5f);
                view.animate().alpha(1f).translationY(0f);
                start(view, 320L, delay, decelerate());
                break;
            }
            case 2: {
                // Самолёт с наклоном
                view.setAlpha(0f);
                view.setTranslationX(-width * 0.8f);
                view.setTranslationY(height * 0.6f);
                view.setRotation(-18f);
                view.animate().alpha(1f).translationX(0f).translationY(0f).rotation(0f);
                start(view, 420L, 0L, overshoot());
                break;
            }
            case 3: {
                // Пружина iOS
                view.setAlpha(0f);
                view.setScaleX(0.6f);
                view.setScaleY(0.6f);
                view.setTranslationY(height * 0.4f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f);
                start(view, 460L, 0L, anticipateOvershoot());
                break;
            }
            case 4: {
                // Вылет слева
                view.setAlpha(0f);
                view.setTranslationX(-width * 1.2f);
                view.animate().alpha(1f).translationX(0f);
                start(view, 360L, staggeredDelay(60L), decelerate());
                break;
            }
            case 5: {
                // Вылет справа
                view.setAlpha(0f);
                view.setTranslationX(width * 1.2f);
                view.animate().alpha(1f).translationX(0f);
                start(view, 360L, staggeredDelay(60L), decelerate());
                break;
            }
            case 6: {
                // Вылет сверху
                view.setAlpha(0f);
                view.setTranslationY(-height * 1.5f);
                view.animate().alpha(1f).translationY(0f);
                start(view, 340L, staggeredDelay(60L), decelerate());
                break;
            }
            case 7: {
                // Вылет снизу
                view.setAlpha(0f);
                view.setTranslationY(height * 1.5f);
                view.animate().alpha(1f).translationY(0f);
                start(view, 340L, staggeredDelay(60L), decelerate());
                break;
            }
            case 8: {
                // 3D-поворот по X
                view.setAlpha(0f);
                view.setRotationX(90f);
                view.setTranslationY(height * 0.2f);
                view.animate().alpha(1f).rotationX(0f).translationY(0f);
                start(view, 400L, 0L, overshoot());
                break;
            }
            case 9: {
                // 3D-поворот по Y
                view.setAlpha(0f);
                view.setRotationY(-90f);
                view.animate().alpha(1f).rotationY(0f);
                start(view, 400L, 0L, overshoot());
                break;
            }
            case 10: {
                // Спираль внутрь
                view.setAlpha(0f);
                view.setScaleX(1.8f);
                view.setScaleY(1.8f);
                view.setRotation(120f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).rotation(0f);
                start(view, 450L, 0L, decelerate());
                break;
            }
            case 11: {
                // Спираль наружу
                view.setAlpha(0f);
                view.setScaleX(0.4f);
                view.setScaleY(0.4f);
                view.setRotation(-120f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).rotation(0f);
                start(view, 450L, 0L, overshoot());
                break;
            }
            case 12: {
                // Волна слева направо
                view.setAlpha(0f);
                view.setTranslationX(-width * 1.2f);
                view.setTranslationY(height * 0.3f);
                view.animate().alpha(1f).translationX(0f).translationY(0f);
                start(view, 400L, staggeredDelay(50L), overshoot());
                break;
            }
            case 13: {
                // Волна справа налево
                view.setAlpha(0f);
                view.setTranslationX(width * 1.2f);
                view.setTranslationY(height * 0.3f);
                view.animate().alpha(1f).translationX(0f).translationY(0f);
                start(view, 400L, staggeredDelay(50L), overshoot());
                break;
            }
            case 14: {
                // Каскад слева
                view.setAlpha(0f);
                view.setTranslationX(-width * 1.2f);
                view.setRotation(-10f);
                view.animate().alpha(1f).translationX(0f).rotation(0f);
                start(view, 380L, staggeredDelay(80L), overshoot());
                break;
            }
            case 15: {
                // Каскад справа
                view.setAlpha(0f);
                view.setTranslationX(width * 1.2f);
                view.setRotation(10f);
                view.animate().alpha(1f).translationX(0f).rotation(0f);
                start(view, 380L, staggeredDelay(80L), overshoot());
                break;
            }
            case 16: {
                // Каскад сверху
                view.setAlpha(0f);
                view.setTranslationY(-height * 1.5f);
                view.setRotationX(20f);
                view.animate().alpha(1f).translationY(0f).rotationX(0f);
                start(view, 380L, staggeredDelay(80L), overshoot());
                break;
            }
            case 17: {
                // Каскад снизу
                view.setAlpha(0f);
                view.setTranslationY(height * 1.5f);
                view.setRotationX(-20f);
                view.animate().alpha(1f).translationY(0f).rotationX(0f);
                start(view, 380L, staggeredDelay(80L), overshoot());
                break;
            }
            case 18: {
                // Гравитация вниз
                view.setAlpha(0f);
                view.setTranslationY(-height * 2f);
                view.animate().alpha(1f).translationY(0f);
                start(view, 500L, 0L, bounce());
                break;
            }
            case 19: {
                // Гравитация вверх
                view.setAlpha(0f);
                view.setTranslationY(height * 2f);
                view.animate().alpha(1f).translationY(0f);
                start(view, 500L, 0L, bounce());
                break;
            }
            case 20: {
                // Телепорт
                view.setAlpha(0f);
                view.setScaleX(0.05f);
                view.setScaleY(0.05f);
                view.setRotation(180f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).rotation(0f);
                start(view, 300L, 0L, overshoot());
                break;
            }
            case 21: {
                // Бумажный самолётик
                view.setAlpha(0f);
                view.setTranslationX(-width * 1.4f);
                view.setTranslationY(height * 0.8f);
                view.setRotation(-25f);
                view.setScaleX(0.8f);
                view.setScaleY(0.8f);
                view.animate().alpha(1f).translationX(0f).translationY(0f)
                        .rotation(0f).scaleX(1f).scaleY(1f);
                start(view, 520L, 0L, decelerate());
                break;
            }
            case 22: {
                // Пружина с наклоном
                view.setAlpha(0f);
                view.setScaleX(0.7f);
                view.setScaleY(0.7f);
                view.setRotation(-12f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).rotation(0f);
                start(view, 480L, 0L, anticipateOvershoot());
                break;
            }
            case 23: {
                // Пульс
                view.setAlpha(0f);
                view.setScaleX(0.4f);
                view.setScaleY(0.4f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f);
                start(view, 380L, 0L, overshoot());
                break;
            }
            case 24: {
                // Отскок снизу
                view.setAlpha(0f);
                view.setTranslationY(height * 1.6f);
                view.animate().alpha(1f).translationY(0f);
                start(view, 460L, 0L, bounce());
                break;
            }
            case 25: {
                // Отскок сверху
                view.setAlpha(0f);
                view.setTranslationY(-height * 1.6f);
                view.animate().alpha(1f).translationY(0f);
                start(view, 460L, 0L, bounce());
                break;
            }
            case 26: {
                // Отскок слева
                view.setAlpha(0f);
                view.setTranslationX(-width * 1.4f);
                view.animate().alpha(1f).translationX(0f);
                start(view, 460L, 0L, bounce());
                break;
            }
            case 27: {
                // Отскок справа
                view.setAlpha(0f);
                view.setTranslationX(width * 1.4f);
                view.animate().alpha(1f).translationX(0f);
                start(view, 460L, 0L, bounce());
                break;
            }
            case 28: {
                // Вращение по часовой
                view.setAlpha(0f);
                view.setRotation(-90f);
                view.setScaleX(0.7f);
                view.setScaleY(0.7f);
                view.animate().alpha(1f).rotation(0f).scaleX(1f).scaleY(1f);
                start(view, 420L, 0L, decelerate());
                break;
            }
            case 29: {
                // Вращение против часовой
                view.setAlpha(0f);
                view.setRotation(90f);
                view.setScaleX(0.7f);
                view.setScaleY(0.7f);
                view.animate().alpha(1f).rotation(0f).scaleX(1f).scaleY(1f);
                start(view, 420L, 0L, decelerate());
                break;
            }
            case 30: {
                // Масштаб из центра
                view.setAlpha(0f);
                view.setScaleX(0.3f);
                view.setScaleY(0.3f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f);
                start(view, 360L, 0L, overshoot());
                break;
            }
            case 31: {
                // Масштаб из угла
                view.setAlpha(0f);
                view.setScaleX(0.3f);
                view.setScaleY(0.3f);
                view.setTranslationX(-width * 0.4f);
                view.setTranslationY(-height * 0.4f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).translationX(0f).translationY(0f);
                start(view, 400L, 0L, overshoot());
                break;
            }
            case 32: {
                // Сжатие в центр
                view.setAlpha(0f);
                view.setScaleX(1.6f);
                view.setScaleY(1.6f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f);
                start(view, 340L, 0L, decelerate());
                break;
            }
            case 33: {
                // Растяжение по горизонтали
                view.setAlpha(0f);
                view.setScaleX(0.2f);
                view.setScaleY(1f);
                view.animate().alpha(1f).scaleX(1f);
                start(view, 360L, 0L, overshoot());
                break;
            }
            case 34: {
                // Растяжение по вертикали
                view.setAlpha(0f);
                view.setScaleX(1f);
                view.setScaleY(0.2f);
                view.animate().alpha(1f).scaleY(1f);
                start(view, 360L, 0L, overshoot());
                break;
            }
            case 35: {
                // Слайд с вращением
                view.setAlpha(0f);
                view.setTranslationX(-width * 1.2f);
                view.setRotation(-45f);
                view.animate().alpha(1f).translationX(0f).rotation(0f);
                start(view, 440L, 0L, overshoot());
                break;
            }
            case 36: {
                // Переворот карточки
                view.setAlpha(0f);
                view.setRotationY(90f);
                view.setScaleX(0.9f);
                view.animate().alpha(1f).rotationY(0f).scaleX(1f);
                start(view, 460L, 0L, overshoot());
                break;
            }
            case 37: {
                // Кувырок вперёд
                view.setAlpha(0f);
                view.setRotationX(-180f);
                view.setTranslationY(height * 0.4f);
                view.animate().alpha(1f).rotationX(0f).translationY(0f);
                start(view, 520L, 0L, decelerate());
                break;
            }
            case 38: {
                // Кувырок назад
                view.setAlpha(0f);
                view.setRotationX(180f);
                view.setTranslationY(-height * 0.4f);
                view.animate().alpha(1f).rotationX(0f).translationY(0f);
                start(view, 520L, 0L, decelerate());
                break;
            }
            case 39: {
                // Зигзаг
                view.setAlpha(0f);
                view.setTranslationX(-width * 1.2f);
                view.setTranslationY(height * 0.5f);
                view.setRotation(15f);
                view.animate().alpha(1f).translationX(0f).translationY(0f).rotation(0f);
                start(view, 500L, 0L, overshoot());
                break;
            }
            case 40: {
                // Маятник
                view.setAlpha(0f);
                view.setRotation(-30f);
                view.setTranslationX(-width * 0.3f);
                view.animate().alpha(1f).rotation(0f).translationX(0f);
                start(view, 480L, 0L, anticipateOvershoot());
                break;
            }
            case 41: {
                // Волчок
                view.setAlpha(0f);
                view.setRotation(360f);
                view.setScaleX(0.5f);
                view.setScaleY(0.5f);
                view.animate().alpha(1f).rotation(0f).scaleX(1f).scaleY(1f);
                start(view, 560L, 0L, decelerate());
                break;
            }
            case 42: {
                // Падение с отскоком
                view.setAlpha(0f);
                view.setTranslationY(-height * 2f);
                view.setRotation(10f);
                view.animate().alpha(1f).translationY(0f).rotation(0f);
                start(view, 540L, 0L, bounce());
                break;
            }
            case 43: {
                // Взлёт
                view.setAlpha(0f);
                view.setTranslationY(height * 1.8f);
                view.setScaleX(0.8f);
                view.setScaleY(0.8f);
                view.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f);
                start(view, 460L, 0L, anticipateOvershoot());
                break;
            }
            case 44: {
                // Плавное всплытие
                view.setAlpha(0f);
                view.setTranslationY(height * 0.8f);
                view.animate().alpha(1f).translationY(0f);
                start(view, 520L, 0L, decelerate());
                break;
            }
            case 45: {
                // Резкий вход
                view.setAlpha(0f);
                view.setScaleX(0.85f);
                view.setScaleY(0.85f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f);
                start(view, 180L, 0L, decelerate());
                break;
            }
            case 46: {
                // Мягкий вход
                view.setAlpha(0f);
                view.animate().alpha(1f);
                start(view, 600L, 0L, decelerate());
                break;
            }
            case 47: {
                // Эластичный вход
                view.setAlpha(0f);
                view.setScaleX(0.5f);
                view.setScaleY(0.5f);
                view.animate().alpha(1f).scaleX(1f).scaleY(1f);
                start(view, 520L, 0L, anticipateOvershoot());
                break;
            }
            case 48: {
                // Затухающий вход
                view.setAlpha(0f);
                view.setTranslationX(width * 0.5f);
                view.animate().alpha(1f).translationX(0f);
                start(view, 650L, 0L, decelerate());
                break;
            }
            default: {
                view.setAlpha(1f);
                break;
            }
        }
    }
}

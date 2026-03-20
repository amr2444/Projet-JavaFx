package com.pfm.baccalaureat.util;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.media.AudioClip;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.util.Duration;

public final class UiConfig {

    private static final String STYLE_PATH = "/css/style.css";
    private static final AudioClip CLICK_SOUND = loadClip("/sounds/click.wav");
    private static final AudioClip SUCCESS_SOUND = loadClip("/sounds/success.wav");
    private static final AudioClip ERROR_SOUND = loadClip("/sounds/error.wav");

    private UiConfig() {
    }

    public static void apply(Scene scene) {
        apply(scene, Config.getOrDefault("ui.theme", "Clair"), isEnabled("ui.animations", true));
    }

    public static void applyPreview(Scene scene, String theme, boolean animationsEnabled) {
        apply(scene, theme, animationsEnabled);
    }

    private static void apply(Scene scene, String theme, boolean animationsEnabled) {
        if (scene == null) {
            return;
        }

        String stylesheet = UiConfig.class.getResource(STYLE_PATH).toExternalForm();
        if (!scene.getStylesheets().contains(stylesheet)) {
            scene.getStylesheets().add(stylesheet);
        }

        Parent root = scene.getRoot();
        if (root == null) {
            return;
        }

        root.getStyleClass().removeAll("theme-clair", "theme-sombre", "theme-bleu");
        root.getStyleClass().add(resolveThemeClass(theme));

        if (animationsEnabled) {
            animate(root);
        } else {
            root.setOpacity(1);
            root.setTranslateY(0);
        }
    }

    public static void playClick() {
        play(CLICK_SOUND);
    }

    public static void playSuccess() {
        play(SUCCESS_SOUND);
    }

    public static void playError() {
        play(ERROR_SOUND);
    }

    public static void playPreviewSound() {
        if (SUCCESS_SOUND != null) {
            SUCCESS_SOUND.play();
        }
    }

    private static void play(AudioClip clip) {
        if (clip != null && isEnabled("ui.sounds", false)) {
            clip.play();
        }
    }

    private static boolean isEnabled(String key, boolean defaultValue) {
        return Boolean.parseBoolean(Config.getOrDefault(key, String.valueOf(defaultValue)));
    }

    private static String resolveThemeClass(String themeValue) {
        String theme = themeValue == null ? "clair" : themeValue.trim().toLowerCase();
        return switch (theme) {
            case "sombre" -> "theme-sombre";
            case "bleu" -> "theme-bleu";
            default -> "theme-clair";
        };
    }

    private static void animate(Parent root) {
        root.setOpacity(0);
        root.setTranslateY(12);

        FadeTransition fade = new FadeTransition(Duration.millis(240), root);
        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(240), root);
        slide.setFromY(12);
        slide.setToY(0);

        new ParallelTransition(fade, slide).play();
    }

    private static AudioClip loadClip(String path) {
        try {
            return new AudioClip(UiConfig.class.getResource(path).toExternalForm());
        } catch (Exception e) {
            return null;
        }
    }
}

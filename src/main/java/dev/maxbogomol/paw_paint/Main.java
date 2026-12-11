package dev.maxbogomol.paw_paint;

import dev.maxbogomol.paw_paint.ui.PawPaint;

public class Main {

    static void main(String[] args) {
        PawPaint.instance = new PawPaint();
        PawPaint.instance.runApplication(args);
    }
}

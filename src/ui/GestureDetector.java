package ui;

import java.awt.Point;

/**
 * Mengenali gerakan mouse pada pet: digoyang, dielus, dan diklik beruntun.
 * Kelas ini hanya menghitung; reaksi pet tetap diatur oleh PetWindow.
 */
public class GestureDetector {

    // goyang: arah drag bolak-balik cepat
    private int lastX, lastDir, reversals;
    private long shakeStart;
    // elus: gesek mouse di atas pet tanpa klik
    private double strokeDist;
    private long strokeStart;
    private Point lastMove;
    // klik beruntun
    private int tapCount;
    private long tapStart;

    // mulai menghitung goyangan dari posisi saat mouse ditekan
    public void startDrag(int screenX, long now) {
        lastX = screenX;
        lastDir = 0;
        reversals = 0;
        shakeStart = now;
    }

    // @return true kalau pet baru saja digoyang (6x bolak-balik dalam 1,5 detik)
    public boolean dragTo(int screenX, long now) {
        if (Math.abs(screenX - lastX) <= 10) return false;
        int dir = screenX > lastX ? 1 : -1;
        if (now - shakeStart > 1500) { reversals = 0; shakeStart = now; }
        if (lastDir != 0 && dir != lastDir) reversals++;
        lastDir = dir;
        lastX = screenX;
        if (reversals >= 6) { reversals = 0; shakeStart = now; return true; }
        return false;
    }

    // @return true kalau mouse sudah cukup jauh digesek di atas pet dalam 2 detik (dielus)
    public boolean mouseMoved(Point p, long now) {
        if (lastMove != null) strokeDist += lastMove.distance(p);
        lastMove = p;
        if (now - strokeStart > 2000) { strokeDist = 0; strokeStart = now; }
        if (strokeDist > 400) { strokeDist = 0; strokeStart = now; return true; }
        return false;
    }

    public void mouseExited() { lastMove = null; }

    // @return true kalau ini klik ke-5 dalam 3 detik (pet jadi kesal)
    public boolean tap(long now) {
        if (now - tapStart > 3000) { tapCount = 0; tapStart = now; }
        if (++tapCount >= 5) { tapCount = 0; return true; }
        return false;
    }
}

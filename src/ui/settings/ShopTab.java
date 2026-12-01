package ui.settings;

import ui.widget.MiniIcon;
import ui.widget.PixelLabel;
import ui.widget.WrapLayout;
import app.Lang;
import game.Stats;
import pet.Pet;
import ui.PetWindow;
import ui.UI;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// tab "Toko": beli aksesoris pakai koin, atau pakai aksesoris yang sudah dimiliki
public class ShopTab extends JPanel {

    private final PetWindow pw;
    private final Stats stats;
    private final Runnable save;
    private final Runnable onChanged;
    private final PixelLabel title;
    private final List<ShopCard> cards = new ArrayList<>();

    public ShopTab(PetWindow pw, Stats stats, Runnable save, Runnable onChanged) {
        super(new BorderLayout(0, 10));
        this.pw = pw;
        this.stats = stats;
        this.save = save;
        this.onChanged = onChanged;
        setOpaque(false);

        title = new PixelLabel(Lang.t("shop.title", stats.getCoins()), 16f, UI.YELLOW);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        top.add(new MiniIcon(MiniIcon.Type.COIN));
        top.add(title);
        add(top, BorderLayout.NORTH);

        JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 14, 12));
        grid.setOpaque(false);
        for (Pet.Accessory acc : Pet.Accessory.values()) {
            ShopCard sc = new ShopCard(acc, stats, pw::getPet);
            sc.addActionListener(e -> onClick(acc));
            cards.add(sc);
            grid.add(sc);
        }
        add(grid, BorderLayout.CENTER);
    }

    private void onClick(Pet.Accessory acc) {
        if (stats.hasAccessory(acc)) {              // sudah punya: tinggal dipakai
            stats.setEquippedAccessory(acc);
            pw.getPet().setAccessory(acc);
        } else if (stats.buyAccessory(acc)) {       // koin cukup: beli lalu pakai
            pw.getPet().setAccessory(acc);
            pw.celebrate(acc.getLabel() + "!", false);
        } else {
            UI.info(this, Lang.t("shop.broke", acc.price));
            return;
        }
        save.run();
        onChanged.run();
    }

    // perbarui jumlah koin dan status tiap kartu
    public void refresh() {
        title.setText(Lang.t("shop.title", stats.getCoins()));
        for (ShopCard sc : cards) sc.repaint();
    }

    public void tick(int frame) {
        for (ShopCard sc : cards) sc.setFrame(frame);
    }
}

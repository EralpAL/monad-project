package com.eralp.base.ui.view;

import com.eralp.base.domain.Hasta;
import com.eralp.base.domain.Kisi;
import com.eralp.base.domain.Personel;
import com.eralp.base.service.HastaPersonelService;
import com.eralp.base.service.HastaService;
import com.eralp.base.service.PersonelService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import jakarta.annotation.security.PermitAll;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

import java.util.List;

@PermitAll
@Route("personel-hasta-iliskisi")
@Menu(order = 3, icon = "vaadin:link", title = "Atamalar")
@PageTitle("Atamalar | Monad")
public class HastaPersonelView extends VerticalLayout {
    private final HastaService hastalar;
    private final PersonelService personeller;
    private final HastaPersonelService atamalar;
    private final ComboBox<Personel> personel = new ComboBox<>("Personel");
    private final ComboBox<Hasta> hasta = new ComboBox<>("Hasta");
    private final Grid<Personel> personelGrid;
    private final Grid<Hasta> hastaGrid;

    public HastaPersonelView(HastaService hastalar, PersonelService personeller, HastaPersonelService atamalar) {
        this.hastalar = hastalar;
        this.personeller = personeller;
        this.atamalar = atamalar;
        setSizeFull();
        personel.setItemLabelGenerator(Kisi::etiket);
        hasta.setItemLabelGenerator(Kisi::etiket);
        var ata = new Button("Hasta ata", e -> ata());
        ata.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        var form = new HorizontalLayout(personel, hasta, ata);
        form.setWidthFull();
        form.setWrap(true);
        form.setAlignItems(Alignment.END);
        form.expand(personel, hasta);

        personelGrid = tablo(p -> goster(p, atamalar.hastalar(p.getId())), personeller::save);
        hastaGrid = tablo(h -> goster(h, atamalar.personeller(h.getId())), hastalar::save);
        var personelTab = new Tab("Personel");
        var tabs = new Tabs(personelTab, new Tab("Hastalar"));
        hastaGrid.setVisible(false);
        tabs.addSelectedChangeListener(e -> {
            boolean secili = e.getSelectedTab() == personelTab;
            personelGrid.setVisible(secili);
            hastaGrid.setVisible(!secili);
        });
        add(new H2("Hasta atamaları"), form, tabs);
        addAndExpand(personelGrid, hastaGrid);
        yenile();
    }

    private <T extends Kisi> Grid<T> tablo(Consumer<T> goster, Consumer<T> kaydet) {
        var grid = new Grid<T>();
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.addColumn(Kisi::getAd).setHeader("Ad").setSortable(true);
        grid.addColumn(Kisi::getSoyad).setHeader("Soyad").setSortable(true);
        grid.addColumn(Kisi::kimlikOzeti).setHeader("T.C. kimlik no");
        grid.addComponentColumn(k -> new HorizontalLayout(
                new Button("Atamaları gör", e -> goster.accept(k)),
                new Button("Düzenle", e -> duzenle(k, kaydet))))
                .setHeader("İşlemler").setAutoWidth(true).setFlexGrow(0);
        return grid;
    }

    private void yenile() {
        var p = personeller.findAll();
        var h = hastalar.findAll();
        personel.setItems(p);
        hasta.setItems(h);
        personelGrid.setItems(p);
        hastaGrid.setItems(h);
    }

    private void ata() {
        if (hasta.isEmpty() || personel.isEmpty()) {
            Notification.show("Hasta ve personel seçin.");
            return;
        }
        switch (atamalar.ata(hasta.getValue().getId(), personel.getValue().getId())) {
            case ATANDI -> {
                Notification.show("Hasta atandı.");
                hasta.clear();
            }
            case ZATEN_ATANMIS -> Notification.show("Bu hasta zaten atanmış. Önce mevcut atamayı kaldırın.");
            case KAYIT_BULUNAMADI -> {
                Notification.show("Kayıt bulunamadı. Listeler yenilendi.");
                yenile();
            }
        }
    }

    private void goster(Kisi kisi, List<? extends Kisi> liste) {
        var dialog = new Dialog();
        dialog.setHeaderTitle(kisi.etiket());
        var icerik = new VerticalLayout();
        icerik.setPadding(false);
        if (liste.isEmpty()) {
            icerik.add(new Span("Henüz atama yok."));
        }
        for (Kisi hedef : liste) {
            String pid = kisi instanceof Personel ? kisi.getId() : hedef.getId();
            String hid = kisi instanceof Hasta ? kisi.getId() : hedef.getId();
            var kaldir = new Button("Kaldır", e -> onayla(dialog, "Bu atama kaldırılsın mı?",
                    () -> atamalar.kaldir(pid, hid)));
            var satir = new HorizontalLayout(new Span(hedef.etiket()), kaldir);
            satir.setAlignItems(Alignment.CENTER);
            icerik.add(satir);
        }
        if (kisi instanceof Personel && liste.size() > 1) {
            dialog.getFooter().add(new Button("Tümünü kaldır", e -> onayla(dialog,
                    "Bu personelin tüm atamaları kaldırılsın mı?", () -> atamalar.tumunuKaldir(kisi.getId()))));
        }
        dialog.add(icerik);
        dialog.getFooter().add(new Button("Kapat", e -> dialog.close()));
        dialog.open();
    }

    private void onayla(Dialog dialog, String soru, LongSupplier islem) {
        var onay = new ConfirmDialog();
        onay.setHeader(soru);
        onay.setText("Hasta ve personel kayıtları korunacak.");
        onay.setCancelable(true);
        onay.setCancelText("Vazgeç");
        onay.setConfirmText("Kaldır");
        onay.setConfirmButtonTheme("error primary");
        onay.addConfirmListener(e -> {
            long sayi = islem.getAsLong();
            Notification.show(sayi == 0 ? "Atama bulunamadı." : sayi + " atama kaldırıldı.");
            dialog.close();
        });
        onay.open();
    }

    private <T extends Kisi> void duzenle(T kisi, Consumer<T> kaydet) {
        var dialog = new Dialog();
        dialog.setHeaderTitle(kisi instanceof Hasta ? "Hastayı düzenle" : "Personeli düzenle");
        var ad = new TextField("Ad");
        var soyad = new TextField("Soyad");
        var tc = new TextField("T.C. kimlik no");
        ad.setValue(Objects.toString(kisi.getAd(), ""));
        soyad.setValue(Objects.toString(kisi.getSoyad(), ""));
        tc.setValue(Objects.toString(kisi.getTc(), ""));
        tc.setMaxLength(11);
        tc.setAllowedCharPattern("[0-9]");
        dialog.add(new VerticalLayout(ad, soyad, tc));
        var buton = new Button("Kaydet", e -> {
            if (ad.getValue().isBlank() || soyad.getValue().isBlank() || !tc.getValue().matches("[0-9]{11}")) {
                Notification.show("Ad, soyad ve 11 haneli kimlik numarası girin.");
                return;
            }
            kisi.setAd(ad.getValue().strip());
            kisi.setSoyad(soyad.getValue().strip());
            kisi.setTc(tc.getValue());
            kaydet.accept(kisi);
            dialog.close();
            yenile();
            Notification.show("Kayıt güncellendi.");
        });
        buton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.getFooter().add(new Button("Vazgeç", e -> dialog.close()), buton);
        dialog.open();
    }
}

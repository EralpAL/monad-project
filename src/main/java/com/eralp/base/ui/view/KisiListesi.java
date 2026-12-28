package com.eralp.base.ui.view;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import com.eralp.base.domain.Kisi;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;

abstract class KisiListesi<T extends Kisi> extends VerticalLayout {
    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    KisiListesi(String baslik, List<T> kayitlar) {
        setSizeFull();
        var grid = new Grid<T>();
        grid.addColumn(Kisi::getAd).setHeader("Ad").setSortable(true);
        grid.addColumn(Kisi::getSoyad).setHeader("Soyad").setSortable(true);
        grid.addColumn(Kisi::kimlikOzeti).setHeader("T.C. kimlik no");
        grid.setEmptyStateText("Eşleşen kayıt yok.");

        var ad = filtre("Ad");
        var soyad = filtre("Soyad");
        var tc = filtre("Kimlik no");
        var satir = grid.appendHeaderRow();
        satir.getCells().get(0).setComponent(ad);
        satir.getCells().get(1).setComponent(soyad);
        satir.getCells().get(2).setComponent(tc);
        var liste = grid.setItems(kayitlar);
        for (var alan : List.of(ad, soyad, tc)) {
            alan.addValueChangeListener(e -> liste.setFilter(kisi ->
                    eslesir(kisi.getAd(), ad) && eslesir(kisi.getSoyad(), soyad) && eslesir(kisi.getTc(), tc)));
        }
        add(new H2(baslik));
        addAndExpand(grid);
    }

    private static TextField filtre(String ad) {
        var alan = new TextField();
        alan.setAriaLabel(ad + " filtresi");
        alan.setPlaceholder(ad + " ara");
        alan.setClearButtonVisible(true);
        alan.setValueChangeMode(ValueChangeMode.LAZY);
        alan.setWidthFull();
        return alan;
    }

    private static boolean eslesir(String deger, TextField alan) {
        return Objects.toString(deger, "").toLowerCase(TR).contains(alan.getValue().strip().toLowerCase(TR));
    }
}

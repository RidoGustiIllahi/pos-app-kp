/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pos.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
/**
 *
 * @author Pongo
 */
public class CurrencyFormatter {
    private static final DecimalFormatSymbols SYMBOLS;
    private static final DecimalFormat FORMAT;

    static {
        SYMBOLS = new DecimalFormatSymbols(new Locale("in", "ID"));
        SYMBOLS.setGroupingSeparator('.');   // titik sebagai pemisah ribuan
        SYMBOLS.setDecimalSeparator(',');    // koma untuk desimal
        FORMAT = new DecimalFormat("#,##0", SYMBOLS);
    }

    public static String format(BigDecimal amount) {
        if (amount == null) return "Rp 0";
        return "Rp " + FORMAT.format(amount);
    }
}

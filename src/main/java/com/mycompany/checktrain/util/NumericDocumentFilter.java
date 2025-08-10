/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;

/**
 *
 * @author oscar
 */
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.DocumentFilter.FilterBypass;

/**
 * NumericDocumentFilter: limita longitud y dígitos.
 * Permite punto decimal si allowDecimal=true.
 */
public class NumericDocumentFilter extends DocumentFilter {
    private final int maxLength;
    private final boolean allowDecimal;

    /**
     * @param maxLength    máximo número de caracteres
     * @param allowDecimal true para permitir punto decimal, false solo dígitos
     */
    public NumericDocumentFilter(int maxLength, boolean allowDecimal) {
        this.maxLength    = maxLength;
        this.allowDecimal = allowDecimal;
    }

    private boolean isValid(String text) {
        String pattern = allowDecimal ? "[0-9]*\\.?[0-9]*" : "\\d*";
        return text.matches(pattern) && text.length() <= maxLength;
    }

    @Override
    public void insertString(FilterBypass fb, int offs, String str, AttributeSet a)
            throws BadLocationException {
        if (str == null) return;
        StringBuilder sb = new StringBuilder(
            fb.getDocument().getText(0, fb.getDocument().getLength())
        );
        sb.insert(offs, str);
        if (isValid(sb.toString())) {
            super.insertString(fb, offs, str, a);
        }
    }

    @Override
    public void replace(FilterBypass fb, int offs, int len, String str, AttributeSet a)
            throws BadLocationException {
        if (str == null) return;
        StringBuilder sb = new StringBuilder(
            fb.getDocument().getText(0, fb.getDocument().getLength())
        );
        sb.replace(offs, offs + len, str);
        if (isValid(sb.toString())) {
            super.replace(fb, offs, len, str, a);
        }
    }

    @Override
    public void remove(FilterBypass fb, int offs, int len)
            throws BadLocationException {
        super.remove(fb, offs, len);
    }
}

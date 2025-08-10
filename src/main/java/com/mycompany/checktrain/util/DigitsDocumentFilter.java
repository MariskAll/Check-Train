/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.DocumentFilter.FilterBypass;
/**
 *
 * @author aiman
 */
public class DigitsDocumentFilter extends DocumentFilter{
  private final int maxLength; 
  
  public DigitsDocumentFilter (int maxLength){
      this.maxLength = maxLength;
  }
  @Override
  public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException{
      if (string==null){
          return;
      }
      if (!string.matches("\\d*")) { // \\d* significa cero o más dígitos. Si no coincide, hay no-dígitos.
            return;
        }
     StringBuilder sb = new StringBuilder(fb.getDocument().getLength() + string.length());
        sb.append(fb.getDocument().getText(0, fb.getDocument().getLength()));
        sb.insert(offset, string);

       // Si la longitud actual más la longitud de la nueva cadena excede el máximo
        // entonces no permitimos la inserción.
        if ((fb.getDocument().getLength() + string.length()) <= maxLength) {
            super.insertString(fb, offset, string, attr);
        }  
    }
  
  @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
        if (text == null) {
            return;
        }
        if (!text.matches("\\d*")) { // \\d* significa cero o más dígitos. Si no coincide, hay no-dígitos.
            return;
        }
        // Calcula la longitud resultante del documento después del reemplazo.
        int currentLength = fb.getDocument().getLength();
        int newLength = currentLength - length + text.length();

        // Si la nueva longitud no excede la longitud máxima, permite el reemplazo.
        if (newLength <= maxLength) {
            super.replace(fb, offset, length, text, attrs);
        }
    }

    @Override
    public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
        super.remove(fb, offset, length);
    }
  
}

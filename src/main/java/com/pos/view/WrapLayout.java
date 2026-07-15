/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pos.view;

import java.awt.*;

/**
 * Layout manager yang mengatur komponen secara horizontal dan membungkus
 * ke baris berikutnya jika tidak cukup ruang (seperti wrap di CSS).
 * 
 * @author Pongo
 */
public class WrapLayout extends FlowLayout {
    
    public WrapLayout() {
        super(FlowLayout.LEFT, 6, 6);
    }

    @Override
    public Dimension preferredLayoutSize(Container target) {
        return layoutSize(target, true);
    }
    
    @Override
    public Dimension minimumLayoutSize(Container target) {
        return layoutSize(target, false);
    }

    private Dimension layoutSize(Container target, boolean preferred) {
        synchronized (target.getTreeLock()) {
            int targetWidth = target.getSize().width;
            if (targetWidth == 0) {
                targetWidth = Integer.MAX_VALUE;
            }

            int hgap = getHgap();
            int vgap = getVgap();
            Insets insets = target.getInsets();
            int maxWidth = targetWidth - (insets.left + insets.right + hgap * 2);

            int height = 0;
            int rowWidth = 0;
            int rowHeight = 0;
            
            for (Component m : target.getComponents()) {
                if (!m.isVisible()) {
                    continue;
                }
                Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                
                if (rowWidth + d.width > maxWidth) {
                    height += rowHeight + vgap;
                    rowWidth = 0;
                    rowHeight = 0;
                }
                
                rowWidth += d.width + hgap;
                rowHeight = Math.max(rowHeight, d.height);
            }
            
            height += rowHeight + insets.top + insets.bottom + vgap * 2;
            return new Dimension(maxWidth, height);
        }
    }
}
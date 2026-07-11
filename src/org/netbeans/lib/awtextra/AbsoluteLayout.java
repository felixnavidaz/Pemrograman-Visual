package org.netbeans.lib.awtextra;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.LayoutManager2;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class AbsoluteLayout implements LayoutManager2, Serializable {

    private final Map<Component, AbsoluteConstraints> constraints = new HashMap<Component, AbsoluteConstraints>();

    @Override
    public void addLayoutComponent(String name, Component comp) {
        // Not used by this layout.
    }

    @Override
    public void removeLayoutComponent(Component comp) {
        constraints.remove(comp);
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        return calculateLayoutSize(parent, true);
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        return calculateLayoutSize(parent, false);
    }

    @Override
    public void layoutContainer(Container parent) {
        for (Component comp : parent.getComponents()) {
            if (!comp.isVisible()) {
                continue;
            }
            AbsoluteConstraints ac = constraints.get(comp);
            if (ac != null) {
                int width = ac.width;
                int height = ac.height;
                if (width == -1 || height == -1) {
                    Dimension pref = comp.getPreferredSize();
                    if (width == -1) {
                        width = pref.width;
                    }
                    if (height == -1) {
                        height = pref.height;
                    }
                }
                comp.setBounds(ac.x, ac.y, width, height);
            } else {
                Dimension pref = comp.getPreferredSize();
                comp.setBounds(0, 0, pref.width, pref.height);
            }
        }
    }

    @Override
    public void addLayoutComponent(Component comp, Object constr) {
        if (constr instanceof AbsoluteConstraints) {
            constraints.put(comp, (AbsoluteConstraints) constr);
        } else if (constr == null) {
            constraints.put(comp, new AbsoluteConstraints(0, 0, -1, -1));
        } else {
            throw new IllegalArgumentException("Constraints must be an AbsoluteConstraints instance");
        }
    }

    @Override
    public Dimension maximumLayoutSize(Container target) {
        return new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE);
    }

    @Override
    public float getLayoutAlignmentX(Container target) {
        return 0.5f;
    }

    @Override
    public float getLayoutAlignmentY(Container target) {
        return 0.5f;
    }

    @Override
    public void invalidateLayout(Container target) {
        // Nothing to invalidate.
    }

    private Dimension calculateLayoutSize(Container parent, boolean preferred) {
        int width = 0;
        int height = 0;
        for (Component comp : parent.getComponents()) {
            if (!comp.isVisible()) {
                continue;
            }
            AbsoluteConstraints ac = constraints.get(comp);
            if (ac != null) {
                int cw = ac.width;
                int ch = ac.height;
                if (cw == -1 || ch == -1) {
                    Dimension size = preferred ? comp.getPreferredSize() : comp.getMinimumSize();
                    if (cw == -1) {
                        cw = size.width;
                    }
                    if (ch == -1) {
                        ch = size.height;
                    }
                }
                width = Math.max(width, ac.x + cw);
                height = Math.max(height, ac.y + ch);
            } else {
                Dimension size = preferred ? comp.getPreferredSize() : comp.getMinimumSize();
                width = Math.max(width, size.width);
                height = Math.max(height, size.height);
            }
        }
        return new Dimension(width, height);
    }
}

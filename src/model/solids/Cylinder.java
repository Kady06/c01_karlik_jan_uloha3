package model.solids;

import model.Solid;
import transforms.Point3D;

public class Cylinder extends Solid {

    public Cylinder(int segments) {
        super("Válec", 0x66ddff);
        segments = Math.max(8, segments);

        double radius = 0.8;
        double height = 1.6;


        for (int i = 0; i < segments; i++) {
            double a = 2 * Math.PI * i / segments;
            double x = radius * Math.cos(a);
            double z = radius * Math.sin(a);
            vertexBuffer.add(new Point3D(x, -height / 2, z));
            vertexBuffer.add(new Point3D(x, height / 2, z));
        }

        for (int i = 0; i < segments; i++) {
            int next = (i + 1) % segments;
            int bottom = i * 2;
            int top = bottom + 1;
            int nextBottom = next * 2;
            int nextTop = nextBottom + 1;

            addEdge(bottom, nextBottom);
            addEdge(top, nextTop);
            addEdge(bottom, top);
        }

        setTranslation(0, 0.8, 0);
    }
}

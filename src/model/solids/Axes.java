package model.solids;

import model.Solid;
import transforms.Point3D;

public class Axes extends Solid {

    public static final int COLOR_X = 0xff3333;
    public static final int COLOR_Y = 0x33ff66;
    public static final int COLOR_Z = 0x3399ff;

    public Axes(double length) {
        super("Osy XYZ", 0xffffff);
        transformable = false;

        vertexBuffer.add(new Point3D(0, 0, 0));
        vertexBuffer.add(new Point3D(length, 0, 0));
        vertexBuffer.add(new Point3D(0, length, 0));
        vertexBuffer.add(new Point3D(0, 0, length));


        addEdge(0, 1);
        addEdge(0, 2);
        addEdge(0, 3);
    }

    public int getAxisColor(int edgeIndex) {
        return switch (edgeIndex) {
            case 0 -> COLOR_X;
            case 1 -> COLOR_Y;
            default -> COLOR_Z;
        };
    }
}

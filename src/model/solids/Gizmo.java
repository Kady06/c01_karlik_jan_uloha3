package model.solids;

import model.Solid;
import transforms.Point3D;

public class Gizmo extends Solid {

    public static final int COLOR_X = 0xff2222;
    public static final int COLOR_Y = 0x22ff44;
    public static final int COLOR_Z = 0x2288ff;

    public Gizmo(double length) {
        super("Gizmo", 0xffffff);
        transformable = false;

        vertexBuffer.add(new Point3D(0, 0, 0));
        vertexBuffer.add(new Point3D(length, 0, 0));
        vertexBuffer.add(new Point3D(0, length, 0));
        vertexBuffer.add(new Point3D(0, 0, length));

        double tip = length * 0.18;
        vertexBuffer.add(new Point3D(length, tip, 0));
        vertexBuffer.add(new Point3D(length, -tip, 0));
        vertexBuffer.add(new Point3D(0, length, tip));
        vertexBuffer.add(new Point3D(0, length, -tip));
        vertexBuffer.add(new Point3D(tip, 0, length));
        vertexBuffer.add(new Point3D(-tip, 0, length));

        addEdge(0, 1);
        addEdge(0, 2);
        addEdge(0, 3);
        addEdge(1, 4);
        addEdge(1, 5);
        addEdge(2, 6);
        addEdge(2, 7);
        addEdge(3, 8);
        addEdge(3, 9);
    }

    public int getAxisColor(int edgeIndex) {
        if (edgeIndex == 0 || edgeIndex == 3 || edgeIndex == 4) {
            return COLOR_X;
        }
        if (edgeIndex == 1 || edgeIndex == 5 || edgeIndex == 6) {
            return COLOR_Y;
        }
        return COLOR_Z;
    }
}

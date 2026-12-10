package model.solids;

import model.Solid;
import transforms.Point3D;

public class Cube extends Solid {

    public static final Point3D VERTEX_A = new Point3D(-1, -1, -1);
    public static final Point3D VERTEX_G = new Point3D(1, 1, 1);

    public Cube() {
        super("Krychle", 0xaaaaaa);

        vertexBuffer.add(new Point3D(-1, -1, -1));
        vertexBuffer.add(new Point3D(1, -1, -1));
        vertexBuffer.add(new Point3D(1, 1, -1));
        vertexBuffer.add(new Point3D(-1, 1, -1));
        vertexBuffer.add(new Point3D(-1, -1, 1));
        vertexBuffer.add(new Point3D(1, -1, 1));
        vertexBuffer.add(new Point3D(1, 1, 1));
        vertexBuffer.add(new Point3D(-1, 1, 1));

        addEdge(0, 1);
        addEdge(1, 2);
        addEdge(2, 3);
        addEdge(3, 0);
        addEdge(4, 5);
        addEdge(5, 6);
        addEdge(6, 7);
        addEdge(7, 4);
        addEdge(0, 4);
        addEdge(1, 5);
        addEdge(2, 6);
        addEdge(3, 7);

        setTranslation(0, 0.5, -3.5);
    }
}

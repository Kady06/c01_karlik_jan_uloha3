package model.solids;

import model.Solid;
import transforms.Point3D;

public class Pyramid extends Solid {

    public Pyramid() {
        super("Pyramida", 0xffaa44);


        vertexBuffer.add(new Point3D(-1, -0.5, -1));
        vertexBuffer.add(new Point3D(1, -0.5, -1));
        vertexBuffer.add(new Point3D(1, -0.5, 1));
        vertexBuffer.add(new Point3D(-1, -0.5, 1));

        vertexBuffer.add(new Point3D(0, 1.0, 0));


        addEdge(0, 1);
        addEdge(1, 2);
        addEdge(2, 3);
        addEdge(3, 0);

        addEdge(0, 4);
        addEdge(1, 4);
        addEdge(2, 4);
        addEdge(3, 4);

        setTranslation(-3, 0.5, 0);
    }
}

package com.ohm.client.vfx;

import com.lowdragmc.photon.client.gameobject.emitter.data.model.PhotonMesh;

/** Folha das receitas: cópias soltas de uma {@link Shapes.Form} numa malha só, com normais de verdade, para o contorno e o relevo da matéria. */
final class Fold extends Living {
    private final Shapes.Form form;
    private final int copies, along, across;
    private final Recipe.Frame frame;
    private final double[] p = new double[3];

    Fold(Stage stage, Shapes.Form form, Shapes.Light light, int copies, int along, int across, int repeat, double tile, Recipe.Frame frame, float born) {
        super(stage, grid(form, light, copies, along, across, repeat, tile), born);
        this.form = form;
        this.copies = copies;
        this.along = along;
        this.across = across;
        this.frame = frame;
        pose();
    }

    /** @param tile lado do ladrilho em blocos quando a folha é chão; 0 estica a imagem pela folha */
    private static PhotonMesh grid(Shapes.Form form, Shapes.Light light, int copies, int along, int across, int repeat, double tile) {
        PhotonMesh.Builder b = new PhotonMesh.Builder();
        double[] o = new double[3];
        int w = across + 1, per = (along + 1) * w;
        for (int i = 0; i < copies; i++) for (int a = 0; a <= along; a++) for (int c = 0; c <= across; c++) {
            double u = a / (double) along, v = c / (double) across, x = u * repeat + (copies > 2 ? i * 0.37 : 0), y = v;
            if (tile > 0) { form.at(i, u, v, 99, o); x = o[0] / tile; y = o[2] / tile; }
            b.vertex(0, 0, 0, (float) x, (float) y, 0, 1, 0, (float) light.at(u, v));
        }
        for (int i = 0; i < copies; i++) for (int a = 0; a < along; a++) for (int c = 0; c < across; c++) { int n = i * per + a * w + c; b.quad(n, n + w, n + w + 1, n + 1); }
        return b.build();
    }

    @Override
    protected void shape(float age) {
        int w = across + 1, per = (along + 1) * w;
        for (int i = 0, n = 0; i < copies; i++) for (int a = 0; a <= along; a++) for (int c = 0; c <= across; c++, n++) {
            form.at(i, a / (double) along, c / (double) across, age, p);
            frame.point(p, geometry, PhotonMesh.geometryOffset(n));
        }
        for (int i = 0, n = 0; i < copies; i++) for (int a = 0; a <= along; a++) for (int c = 0; c <= across; c++, n++) {
            int s = i * per, e = at(s + Math.min(along, a + 1) * w + c), f = at(s + Math.max(0, a - 1) * w + c), g = at(s + a * w + Math.min(across, c + 1)), h = at(s + a * w + Math.max(0, c - 1)), k = at(n);
            float ax = geometry[e] - geometry[f], ay = geometry[e + 1] - geometry[f + 1], az = geometry[e + 2] - geometry[f + 2], bx = geometry[g] - geometry[h], by = geometry[g + 1] - geometry[h + 1], bz = geometry[g + 2] - geometry[h + 2];
            float x = ay * bz - az * by, y = az * bx - ax * bz, z = ax * by - ay * bx, m = (float) Math.sqrt(x * x + y * y + z * z);
            geometry[k + 3] = m < 1e-9f ? 0 : x / m;
            geometry[k + 4] = m < 1e-9f ? 1 : y / m;
            geometry[k + 5] = m < 1e-9f ? 0 : z / m;
        }
    }

    private static int at(int n) { return PhotonMesh.geometryOffset(n); }
}

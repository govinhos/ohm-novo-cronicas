package com.ohm.client.vfx;

import com.lowdragmc.photon.client.gameobject.emitter.data.model.PhotonMesh;

import java.util.HashMap;
import java.util.Map;

/** Malha viva de uma {@link Geo.Form}: uma grade só, sem normais. Para superfície com volume e luz, ver {@link Fold} e {@link Body}. */
final class Sheet extends Living {
    private static final Map<Integer, PhotonMesh> grids = new HashMap<>();

    private final Geo.Form form;
    private final int along, across;
    private final double[] p = new double[3];

    /** @param repeat quantas vezes o pincel cabe em {@code u} */
    Sheet(Stage stage, Geo.Form form, int along, int across, int repeat, float born) {
        super(stage, grids.computeIfAbsent(along << 16 | across << 8 | repeat, k -> grid(along, across, repeat)), born);
        this.form = form;
        this.along = along;
        this.across = across;
        pose();
    }

    private static PhotonMesh grid(int along, int across, int repeat) {
        PhotonMesh.Builder b = new PhotonMesh.Builder();
        for (int i = 0; i <= along; i++) for (int j = 0; j <= across; j++) b.vertex(0, 0, 0, i / (float) along * repeat, j / (float) across, 0, 1, 0, 1);
        int w = across + 1;
        for (int i = 0; i < along; i++) for (int j = 0; j < across; j++) b.quad(i * w + j, (i + 1) * w + j, (i + 1) * w + j + 1, i * w + j + 1);
        return b.build();
    }

    @Override
    protected void shape(float age) {
        for (int i = 0, n = 0; i <= along; i++) for (int j = 0; j <= across; j++, n++) {
            form.at(i / (double) along, j / (double) across, age, p);
            int k = PhotonMesh.geometryOffset(n);
            geometry[k] = (float) p[0];
            geometry[k + 1] = (float) p[1];
            geometry[k + 2] = (float) p[2];
            geometry[k + 4] = 1;
        }
    }
}

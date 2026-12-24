package com.ohm.client.vfx;

import com.lowdragmc.photon.client.gameobject.emitter.data.model.IDynamicMesh;
import com.lowdragmc.photon.client.gameobject.emitter.data.model.PhotonMesh;

import java.util.HashMap;
import java.util.Map;

/** Malha viva de uma {@link Geo.Form}: a grade nunca muda, os pontos são refeitos uma vez por quadro e só se alguém for desenhá-los. */
final class Sheet implements IDynamicMesh {
    private static final Map<Integer, PhotonMesh> grids = new HashMap<>();

    private final Geo.Form form;
    private final PhotonMesh grid;
    private final int along, across;
    private final float born;
    private final float[] geometry;
    private final double[] p = new double[3];
    private long revision = 1;
    private final Stage stage;
    private float drawn = -1;
    private boolean dead;

    /** @param repeat quantas vezes o pincel cabe em {@code u} */
    Sheet(Stage stage, Geo.Form form, int along, int across, int repeat, float born) {
        this.stage = stage;
        this.form = form;
        this.along = along;
        this.across = across;
        this.born = born;
        grid = grids.computeIfAbsent(along << 16 | across << 8 | repeat, k -> grid(along, across, repeat));
        geometry = new float[grid.vertexCount() * PhotonMesh.FLOATS_PER_GEOMETRY];
        pose();
    }

    private static PhotonMesh grid(int along, int across, int repeat) {
        PhotonMesh.Builder b = new PhotonMesh.Builder();
        for (int i = 0; i <= along; i++) for (int j = 0; j <= across; j++) b.vertex(0, 0, 0, i / (float) along * repeat, j / (float) across, 0, 1, 0, 1);
        int w = across + 1;
        for (int i = 0; i < along; i++) for (int j = 0; j < across; j++) b.quad(i * w + j, (i + 1) * w + j, (i + 1) * w + j + 1, i * w + j + 1);
        return b.build();
    }

    /** Quem chama é o desenho do Photon: um erro daqui sairia do nosso alcance e derrubaria o jogo. A folha some e só o efeito dela é desligado. */
    private void pose() {
        drawn = Vfx.time;
        if (!dead) try { shape(); return; } catch (RuntimeException e) { dead = true; stage.failed(e); }
        java.util.Arrays.fill(geometry, 0);
    }

    private void shape() {
        float age = Math.max(0, Vfx.time - born);
        for (int i = 0, n = 0; i <= along; i++) for (int j = 0; j <= across; j++, n++) {
            form.at(i / (double) along, j / (double) across, age, p);
            int k = PhotonMesh.geometryOffset(n);
            geometry[k] = (float) p[0];
            geometry[k + 1] = (float) p[1];
            geometry[k + 2] = (float) p[2];
            geometry[k + 4] = 1;
        }
    }

    @Override public PhotonMesh topology() { return grid; }
    @Override public long revision() { if (Vfx.time != drawn) { pose(); revision++; } return revision; }
    @Override public float[] geometry() { return geometry; }
    /** O Photon vai desenhar esta malha neste quadro: a única prova que temos de que ela chegou ao fim do caminho. */
    @Override public void onDrawn() { stage.drawn(); }
}

package com.ohm.client.vfx;

import com.lowdragmc.photon.client.gameobject.emitter.data.model.IDynamicMesh;
import com.lowdragmc.photon.client.gameobject.emitter.data.model.PhotonMesh;

/** Malha que se refaz uma vez por quadro, e só se alguém for desenhá-la. A topologia nunca muda. */
abstract class Living implements IDynamicMesh {
    protected final Stage stage;
    protected final PhotonMesh mesh;
    protected final float[] geometry;
    private final float born;
    private long revision = 1;
    private float drawn = -1;
    private boolean dead;

    Living(Stage stage, PhotonMesh mesh, float born) {
        this.stage = stage;
        this.mesh = mesh;
        this.born = born;
        geometry = new float[mesh.vertexCount() * PhotonMesh.FLOATS_PER_GEOMETRY];
    }

    /** Escreve em {@link #geometry} os pontos e as normais desta idade, em ticks. */
    protected abstract void shape(float age);

    /** Quem chama é o desenho do Photon: um erro daqui sairia do nosso alcance e derrubaria o jogo. A malha some e só o efeito dela é desligado. */
    protected final void pose() {
        drawn = Vfx.time;
        if (!dead) try { shape(Math.max(0, Vfx.time - born)); return; } catch (RuntimeException e) { dead = true; stage.failed(e); }
        java.util.Arrays.fill(geometry, 0);
    }

    @Override public PhotonMesh topology() { return mesh; }
    @Override public long revision() { if (Vfx.time != drawn) { pose(); revision++; } return revision; }
    @Override public float[] geometry() { return geometry; }
    /** O Photon vai desenhar esta malha neste quadro: a única prova que temos de que ela chegou ao fim do caminho. */
    @Override public void onDrawn() { stage.drawn(); }
}

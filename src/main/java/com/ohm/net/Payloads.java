package com.ohm.net;

import com.ohm.OhmMod;
import com.ohm.campaign.JourneyData;
import com.ohm.profile.OhmProfile;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

/** Pacotes pequenos e validados. Cliente envia intenções; servidor decide. */
public final class Payloads {
    private Payloads() {}

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> typeOf(String n) {
        return new CustomPacketPayload.Type<>(OhmMod.id(n));
    }

    /** 0.7.1 (doc 016 P0·1): cliente → servidor: um pedido de conversa por clique, com identificador próprio. */
    public record TalkReq(int req, int entity) implements CustomPacketPayload {
        public static final Type<TalkReq> TYPE = typeOf("talk_req");
        public static final StreamCodec<ByteBuf, TalkReq> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, TalkReq::req, ByteBufCodecs.VAR_INT, TalkReq::entity, TalkReq::new);

        @Override
        public Type<TalkReq> type() {
            return TYPE;
        }
    }

    /** 0.7.1: servidor → cliente: resposta ao pedido (aceito ou recusado); recusa solta o jogador na hora. */
    public record TalkAns(int req, boolean ok) implements CustomPacketPayload {
        public static final Type<TalkAns> TYPE = typeOf("talk_ans");
        public static final StreamCodec<ByteBuf, TalkAns> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, TalkAns::req, ByteBufCodecs.BOOL, TalkAns::ok, TalkAns::new);

        @Override
        public Type<TalkAns> type() {
            return TYPE;
        }
    }

    /** Cliente → servidor: intenção nomeada ("start", "opening_done", "ride_done", "skip", "technique"...). */
    public record Action(String action, int arg) implements CustomPacketPayload {
        public static final Type<Action> TYPE = typeOf("action");
        public static final StreamCodec<ByteBuf, Action> CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(32), Action::action, ByteBufCodecs.VAR_INT, Action::arg, Action::new);

        @Override
        public Type<Action> type() {
            return TYPE;
        }
    }

    /** Cliente → servidor: salvar e confirmar o perfil criado na carroça. */
    public record SaveProfile(OhmProfile profile) implements CustomPacketPayload {
        public static final Type<SaveProfile> TYPE = typeOf("save_profile");
        public static final StreamCodec<ByteBuf, SaveProfile> CODEC = OhmProfile.STREAM_CODEC.map(SaveProfile::new, SaveProfile::profile);

        @Override
        public Type<SaveProfile> type() {
            return TYPE;
        }
    }

    /** Servidor → clientes: aparência confirmada de um jogador. */
    public record ProfileSync(UUID player, OhmProfile profile) implements CustomPacketPayload {
        public static final Type<ProfileSync> TYPE = typeOf("profile_sync");
        public static final StreamCodec<ByteBuf, ProfileSync> CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, ProfileSync::player, OhmProfile.STREAM_CODEC, ProfileSync::profile, ProfileSync::new);

        @Override
        public Type<ProfileSync> type() {
            return TYPE;
        }
    }

    /** Servidor → dono: estado da jornada (objetivos derivam dele). */
    public record Journey(JourneyData data, int resonance, int potions, int tutorial, int energy) implements CustomPacketPayload {
        public static final Type<Journey> TYPE = typeOf("journey");
        public static final StreamCodec<ByteBuf, Journey> CODEC = StreamCodec.composite(
                JourneyData.STREAM_CODEC, Journey::data, ByteBufCodecs.VAR_INT, Journey::resonance, ByteBufCodecs.VAR_INT, Journey::potions,
                ByteBufCodecs.VAR_INT, Journey::tutorial, ByteBufCodecs.VAR_INT, Journey::energy, Journey::new);

        @Override
        public Type<Journey> type() {
            return TYPE;
        }
    }

    /** Servidor → dono: tocar uma sequência de câmera. */
    public record Cine(String name) implements CustomPacketPayload {
        public static final Type<Cine> TYPE = typeOf("cine");
        public static final StreamCodec<ByteBuf, Cine> CODEC = ByteBufCodecs.stringUtf8(32).map(Cine::new, Cine::name);

        @Override
        public Type<Cine> type() {
            return TYPE;
        }
    }

    /** Servidor → dono: fala contextual (legenda) ou dica. kind 0 = fala, 1 = dica, 2 = aviso. */
    public record Say(int kind, String speaker, String line) implements CustomPacketPayload {
        public static final Type<Say> TYPE = typeOf("say");
        public static final StreamCodec<ByteBuf, Say> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Say::kind, ByteBufCodecs.stringUtf8(64), Say::speaker, ByteBufCodecs.stringUtf8(64), Say::line, Say::new);

        @Override
        public Type<Say> type() {
            return TYPE;
        }
    }

    /**
     * Servidor → dono: menu de escolha da conversa (0.6.3, doc 009 P0). Antes ia dentro de {@link Say} e passava
     * do limite de 64 caracteres (desconexão com o ferido). Agora cada chave tem limite próprio e a lista é curta.
     */
    public record Choice(int session, int choice, java.util.List<String> keys) implements CustomPacketPayload {
        public static final int MAX_KEYS = 5, MAX_KEY = 64;
        public static final Type<Choice> TYPE = typeOf("choice");
        public static final StreamCodec<ByteBuf, Choice> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Choice::session, ByteBufCodecs.VAR_INT, Choice::choice,
                ByteBufCodecs.stringUtf8(MAX_KEY).apply(ByteBufCodecs.list(MAX_KEYS)), Choice::keys, Choice::new);

        /** Cabe no codec? (o servidor confere antes de enviar; nada é truncado). */
        public boolean fits() {
            if (keys.isEmpty() || keys.size() > MAX_KEYS) return false;
            for (String k : keys) if (k == null || k.isEmpty() || k.length() > MAX_KEY) return false;
            return true;
        }

        @Override
        public Type<Choice> type() {
            return TYPE;
        }
    }

    /**
     * 0.10.16: um tick da sequência no ar, só para quem participa. {@code target} −1: acabou. {@code phase} 1 indo até o alvo, 2 suspenso, 3 caindo com ele.
     * {@code pull}: parte do caminho até {@code slot} que o corpo anda neste tick; no fim da sequência, a velocidade com que continua a descer.
     */
    public record Air(int target, int phase, int impulse, int left, float pull, org.joml.Vector3f slot, org.joml.Vector3f at) implements CustomPacketPayload {
        public static final Type<Air> TYPE = typeOf("air");
        public static final StreamCodec<ByteBuf, Air> CODEC = StreamCodec.of((b, a) -> {
            b.writeInt(a.target).writeByte(a.phase).writeByte(a.impulse).writeShort(a.left).writeFloat(a.pull);
            b.writeFloat(a.slot.x()).writeFloat(a.slot.y()).writeFloat(a.slot.z()).writeFloat(a.at.x()).writeFloat(a.at.y()).writeFloat(a.at.z());
        }, b -> new Air(b.readInt(), b.readByte(), b.readByte(), b.readShort(), b.readFloat(), new org.joml.Vector3f(b.readFloat(), b.readFloat(), b.readFloat()),
                new org.joml.Vector3f(b.readFloat(), b.readFloat(), b.readFloat())));

        @Override
        public Type<Air> type() {
            return TYPE;
        }
    }

    /**
     * 0.9.0: servidor → dono: cópia de um conjunto de dados que só a ficha, a HUD ou o pátio mostram. Um formato só para
     * todos ("maestria", "guilda", "ganho", "patio", "relatorio"); vai quando muda, nunca por tick.
     */
    public record State(String kind, net.minecraft.nbt.CompoundTag tag) implements CustomPacketPayload {
        public static final Type<State> TYPE = typeOf("state");
        public static final StreamCodec<ByteBuf, State> CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(16), State::kind, ByteBufCodecs.COMPOUND_TAG, State::tag, State::new);

        @Override
        public Type<State> type() {
            return TYPE;
        }
    }

    /** 0.9.1: cliente → servidor: criar (id 0), editar ou apagar uma marca do mapa. O servidor confere tudo (campaign/Atlas). */
    public record MarkEdit(int id, boolean remove, int x, int z, int icon, String name) implements CustomPacketPayload {
        public static final Type<MarkEdit> TYPE = typeOf("mark_edit");
        public static final StreamCodec<ByteBuf, MarkEdit> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, MarkEdit::id, ByteBufCodecs.BOOL, MarkEdit::remove, ByteBufCodecs.VAR_INT, MarkEdit::x,
                ByteBufCodecs.VAR_INT, MarkEdit::z, ByteBufCodecs.VAR_INT, MarkEdit::icon, ByteBufCodecs.stringUtf8(32), MarkEdit::name, MarkEdit::new);

        @Override
        public Type<MarkEdit> type() {
            return TYPE;
        }
    }

    /** Servidor → dono: conversa aberta com um NPC (entity = id da entidade) ou encerrada (entity = -1). */
    public record Talk(int session, int entity) implements CustomPacketPayload {
        public static final Type<Talk> TYPE = typeOf("talk");
        public static final StreamCodec<ByteBuf, Talk> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Talk::session, ByteBufCodecs.VAR_INT, Talk::entity, Talk::new);

        @Override
        public Type<Talk> type() {
            return TYPE;
        }
    }
}

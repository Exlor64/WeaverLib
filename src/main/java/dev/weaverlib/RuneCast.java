package dev.weaverlib;

import dev.weaverlib.rune.AonDrawing;
import dev.weaverlib.rune.AonDrawing.Point;
import dev.weaverlib.rune.FocusSpell;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record RuneCast(List<List<List<Point>>> glyphs, List<String> arguments) implements CustomPacketPayload {
    public static final Type<RuneCast> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(WeaverLib.ID, "rune_cast"));
    public static final StreamCodec<ByteBuf, RuneCast> CODEC =
        StreamCodec.of(RuneCast::encode, RuneCast::decode);

    public RuneCast {
        if (glyphs.isEmpty() || glyphs.size() > AonDrawing.MAX_GLYPHS) {
            throw new IllegalArgumentException("Invalid rune glyph count");
        }
        if (arguments.size() != glyphs.size()
                || arguments.stream().anyMatch(value -> value.getBytes(StandardCharsets.UTF_8).length > FocusSpell.MAX_ARGUMENT_BYTES)) {
            throw new IllegalArgumentException("Invalid rune arguments");
        }
        if(pointCount(glyphs)>AonDrawing.MAX_TOTAL_POINTS)throw new IllegalArgumentException("Too much rune ink");
        arguments = List.copyOf(arguments);
        glyphs = glyphs.stream().map(AonDrawing::copyStrokes).toList();
    }

    private static void encode(ByteBuf buffer, RuneCast payload) {
        buffer.writeByte(payload.glyphs.size());
        for (int i = 0; i < payload.glyphs.size(); i++) {
            writeGlyph(buffer, payload.glyphs.get(i));
            byte[] bytes = payload.arguments.get(i).getBytes(StandardCharsets.UTF_8);
            buffer.writeByte(bytes.length);
            buffer.writeBytes(bytes);
        }
    }

    private static void writeGlyph(ByteBuf buffer, List<List<Point>> strokes) {
        buffer.writeByte(strokes.size());
        for (List<Point> stroke : strokes) {
            buffer.writeByte(stroke.size());
            for (Point point : stroke) {
                buffer.writeShort((int) Math.round(point.x() * 65535));
                buffer.writeShort((int) Math.round(point.y() * 65535));
            }
        }
    }

    private static RuneCast decode(ByteBuf buffer) {
        int glyphCount = buffer.readUnsignedByte();
        if (glyphCount < 1 || glyphCount > AonDrawing.MAX_GLYPHS) {
            throw new IllegalArgumentException("Invalid rune glyph count");
        }
        var glyphs = new ArrayList<List<List<Point>>>(glyphCount);
        var arguments = new ArrayList<String>(glyphCount);
        int total=0;
        for (int index = 0; index < glyphCount; index++) {
            var glyph=readGlyph(buffer);total+=glyph.stream().mapToInt(List::size).sum();
            if(total>AonDrawing.MAX_TOTAL_POINTS)throw new IllegalArgumentException("Too much rune ink");
            glyphs.add(glyph);
            int length = buffer.readUnsignedByte();
            if (length > FocusSpell.MAX_ARGUMENT_BYTES) {
                throw new IllegalArgumentException("Rune arguments too long");
            }
            arguments.add(buffer.readCharSequence(length, StandardCharsets.UTF_8).toString());
        }
        return new RuneCast(glyphs, arguments);
    }

    private static List<List<Point>> readGlyph(ByteBuf buffer) {
        int strokeCount = buffer.readUnsignedByte();
        if (strokeCount < 1 || strokeCount > AonDrawing.MAX_STROKES) {
            throw new IllegalArgumentException("Invalid rune stroke count");
        }
        var drawing = new ArrayList<List<Point>>(strokeCount);
        for (int index = 0; index < strokeCount; index++) {
            int pointCount = buffer.readUnsignedByte();
            if (pointCount < 2 || pointCount > AonDrawing.MAX_POINTS) {
                throw new IllegalArgumentException("Invalid rune point count");
            }
            var stroke = new ArrayList<Point>(pointCount);
            for (int point = 0; point < pointCount; point++) {
                stroke.add(new Point(buffer.readUnsignedShort() / 65535.0, buffer.readUnsignedShort() / 65535.0));
            }
            drawing.add(stroke);
        }
        return drawing;
    }

    private static int pointCount(List<List<List<Point>>> glyphs) {
        return glyphs.stream().flatMap(List::stream).mapToInt(List::size).sum();
    }

    @Override
    public Type<RuneCast> type() {
        return TYPE;
    }
}

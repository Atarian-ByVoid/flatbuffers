package com.flatbuffers.evangelion.service;

import com.google.gson.Gson;
import com.flatbuffers.Pilot;
import com.flatbuffers.evangelion.model.PilotJson;
import com.google.flatbuffers.FlatBufferBuilder;
import org.springframework.stereotype.Service;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.ChartUtils;
import org.jfree.data.category.DefaultCategoryDataset;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

@Service
public class BenchmarkService {

    private final Gson gson = new Gson();

    public byte[] runBenchmark() throws IOException {
        PilotJson jsonObj = new PilotJson(1, "Shinji Ikari", "Unit-01");

        System.out.println("=== Iniciando Benchmark ===");

        // ===== JSON =====
        System.out.println("\n--- JSON ---");
        long startJson = System.nanoTime();
        String jsonString = gson.toJson(jsonObj);
        byte[] jsonBytes = jsonString.getBytes();
        System.out.println("Serializado JSON: " + jsonString);
        PilotJson jsonBack = gson.fromJson(jsonString, PilotJson.class);
        System.out.println("Desserializado JSON: " + jsonBack);
        long endJson = System.nanoTime();
        System.out.println("JSON tamanho (bytes): " + jsonBytes.length);
        System.out.println("JSON tempo total (ns): " + (endJson - startJson));

        // ===== FlatBuffers =====
        System.out.println("\n--- FlatBuffers ---");
        long startFlat = System.nanoTime();
        FlatBufferBuilder builder = new FlatBufferBuilder(1024);
        int nameOffset = builder.createString("Shinji Ikari");
        int evaOffset = builder.createString("Unit-01");
        Pilot.startPilot(builder);
        Pilot.addId(builder, 1);
        Pilot.addName(builder, nameOffset);
        Pilot.addEvaUnit(builder, evaOffset);
        int pilot = Pilot.endPilot(builder);
        builder.finish(pilot);
        ByteBuffer flatBytes = builder.dataBuffer();
        System.out.println("Serializado FlatBuffer tamanho: " + flatBytes.remaining() + " bytes");
        Pilot pilotBack = Pilot.getRootAsPilot(flatBytes);
        System.out.println("Desserializado FlatBuffer: id=" + pilotBack.id() +
                ", name=" + pilotBack.name() +
                ", evaUnit=" + pilotBack.evaUnit());
        long endFlat = System.nanoTime();
        System.out.println("FlatBuffer tempo total (ns): " + (endFlat - startFlat));

        // ===== Gerar gráfico =====
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(endJson - startJson, "Tempo (ns)", "JSON");
        dataset.addValue(endFlat - startFlat, "Tempo (ns)", "FlatBuffers");
        dataset.addValue(jsonBytes.length, "Tamanho (bytes)", "JSON");
        dataset.addValue(flatBytes.remaining(), "Tamanho (bytes)", "FlatBuffers");

        JFreeChart chart = ChartFactory.createBarChart(
                "Benchmark JSON vs FlatBuffers",
                "Formato",
                "Valores",
                dataset
        );

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ChartUtils.writeChartAsPNG(baos, chart, 800, 600);

        System.out.println("\n=== Benchmark Concluído ===");

        return baos.toByteArray();
    }
}
